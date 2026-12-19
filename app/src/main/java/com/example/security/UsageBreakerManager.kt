package com.example.security

import android.content.Context
import com.example.data.local.AppCustomizationDao
import com.example.data.local.AppUsageRuleDao
import com.example.data.local.AppUsageRuleEntity
import com.example.model.AppUsageRule
import com.example.model.UsageBreakerSettings
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UsageBreakerManager(
  private val context: Context,
  private val ruleDao: AppUsageRuleDao,
  private val appCustomizationDao: AppCustomizationDao,
) {
  private val localLaunchCounts = ConcurrentHashMap<String, Int>()
  private var lastDayBucket: Long = currentDayBucket()

  val rulesFlow: Flow<Map<String, AppUsageRule>> =
    ruleDao.observeAll().map { entities ->
      entities.associate { e ->
        e.packageName to AppUsageRule(
          packageName = e.packageName,
          dailyLimitMinutes = e.dailyLimitMinutes,
          mindfulPauseEnabled = e.mindfulPauseEnabled,
          allowPassUntilMillis = e.allowPassUntilMillis,
        )
      }
    }

  /**
   * Usage Breaker works completely locally via launcher launch counters without demanding
   * Android special-access Usage Stats permissions.
   */
  fun hasUsageStatsPermission(): Boolean = true

  fun recordAppLaunch(packageName: String) {
    resetIfNewDay()
    localLaunchCounts.compute(packageName) { _, prev -> (prev ?: 0) + 3 }
  }

  suspend fun queryTodayUsageMinutes(): Map<String, Int> {
    resetIfNewDay()
    return localLaunchCounts.toMap()
  }

  private fun resetIfNewDay() {
    val today = currentDayBucket()
    if (today != lastDayBucket) {
      localLaunchCounts.clear()
      lastDayBucket = today
    }
  }

  private fun currentDayBucket(): Long = System.currentTimeMillis() / 86_400_000L

  enum class GateReason {
    NONE,
    GLOBAL_BREAK_ACTIVE,
    DAILY_LIMIT_REACHED,
    MINDFUL_PAUSE,
  }

  fun evaluateGate(
    packageName: String,
    settings: UsageBreakerSettings,
    rule: AppUsageRule?,
    usedMinutesToday: Int,
  ): GateReason {
    if (!settings.enabled) return GateReason.NONE
    val now = System.currentTimeMillis()
    if (rule != null && rule.allowPassUntilMillis > now) {
      return GateReason.NONE
    }
    if (settings.globalBreakUntilMillis > now && rule != null) {
      return GateReason.GLOBAL_BREAK_ACTIVE
    }
    if (rule != null && usedMinutesToday >= rule.dailyLimitMinutes && rule.dailyLimitMinutes > 0) {
      return GateReason.DAILY_LIMIT_REACHED
    }
    if (rule != null && rule.mindfulPauseEnabled) {
      return GateReason.MINDFUL_PAUSE
    }
    return GateReason.NONE
  }

  suspend fun setRule(packageName: String, dailyLimitMinutes: Int, mindfulPauseEnabled: Boolean) {
    ruleDao.upsert(
      AppUsageRuleEntity(
        packageName = packageName,
        dailyLimitMinutes = dailyLimitMinutes.coerceIn(5, 360),
        mindfulPauseEnabled = mindfulPauseEnabled,
        allowPassUntilMillis = 0L,
      )
    )
  }

  suspend fun removeRule(packageName: String) {
    ruleDao.deleteByPackage(packageName)
  }

  suspend fun grantTemporaryPass(packageName: String, minutes: Int) {
    val current = ruleDao.getByPackage(packageName)
    val passUntil = System.currentTimeMillis() + minutes.coerceAtLeast(1) * 60_000L
    ruleDao.upsert(
      AppUsageRuleEntity(
        packageName = packageName,
        dailyLimitMinutes = current?.dailyLimitMinutes ?: 30,
        mindfulPauseEnabled = current?.mindfulPauseEnabled ?: true,
        allowPassUntilMillis = passUntil,
      )
    )
  }
}
