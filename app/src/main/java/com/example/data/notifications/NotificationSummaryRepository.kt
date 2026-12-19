package com.example.data.notifications

import android.app.Notification
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.service.notification.StatusBarNotification
import com.example.model.AppNotificationSummary
import com.example.service.RapidsNotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotificationSummaryRepository private constructor(private val context: Context) {

  private val _summaries = MutableStateFlow<Map<String, AppNotificationSummary>>(emptyMap())
  val summaries: StateFlow<Map<String, AppNotificationSummary>> = _summaries.asStateFlow()

  private val _listenerConnected = MutableStateFlow(false)
  val listenerConnected: StateFlow<Boolean> = _listenerConnected.asStateFlow()

  private val replyActionMap = mutableMapOf<String, Pair<Notification.Action, RemoteInput>>()

  fun isNotificationAccessGranted(): Boolean {
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
      ?: return false
    val expected = ComponentName(context, RapidsNotificationListenerService::class.java).flattenToString()
    return flat.split(":").any { it.equals(expected, ignoreCase = true) || it.contains(context.packageName) }
  }

  fun setConnected(connected: Boolean) {
    _listenerConnected.value = connected
  }

  fun updateFromActiveNotifications(active: Array<StatusBarNotification>) {
    replyActionMap.clear()
    val grouped =
      active
        .filter { !it.isOngoing && it.packageName != context.packageName }
        .groupBy { it.packageName }

    val mapped = mutableMapOf<String, AppNotificationSummary>()
    grouped.forEach { (pkg, sbns) ->
      val sorted = sbns.sortedByDescending { it.postTime }
      val latest = sorted.first()
      val extras = latest.notification.extras

      val conversationTitle = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
      val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
      val text =
        extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
          ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
          ?: ""

      val messages =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
          extras.getParcelableArray(Notification.EXTRA_MESSAGES)
        } else {
          null
        }

      val messageCount =
        if (messages != null && messages.isNotEmpty()) {
          maxOf(messages.size, sbns.size)
        } else {
          sbns.sumOf { sbn -> maxOf(1, sbn.notification.number) }
        }

      val conversationCount =
        sbns.mapNotNull { it.notification.extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString() ?: it.tag ?: it.key }
          .distinct()
          .size
          .coerceAtLeast(1)

      val replyPair = findInlineReplyAction(latest.notification)
      if (replyPair != null) {
        replyActionMap[pkg] = replyPair
      }

      val senderOrTitle = conversationTitle?.takeIf { it.isNotBlank() } ?: title?.takeIf { it.isNotBlank() } ?: "Notification"
      mapped[pkg] =
        AppNotificationSummary(
          packageName = pkg,
          senderOrTitle = senderOrTitle,
          previewText = text.trim(),
          messageCount = messageCount,
          conversationCount = conversationCount,
          hasReplyAction = replyPair != null,
          latestKey = latest.key,
          postTime = latest.postTime,
        )
    }

    _summaries.value = mapped
  }

  fun sendInlineReply(packageName: String, message: String): Boolean {
    val trimmed = message.trim()
    if (trimmed.isEmpty()) return false
    val (action, remoteInput) = replyActionMap[packageName] ?: return false
    return runCatching {
      val fillIn = Intent()
      val bundle = Bundle().apply { putCharSequence(remoteInput.resultKey, trimmed) }
      RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillIn, bundle)
      action.actionIntent.send(context, 0, fillIn)
      true
    }.getOrDefault(false)
  }

  private fun findInlineReplyAction(notification: Notification): Pair<Notification.Action, RemoteInput>? {
    val actions = notification.actions ?: return null
    for (action in actions) {
      val remoteInputs = action.remoteInputs ?: continue
      val input = remoteInputs.firstOrNull { it.allowFreeFormInput }
      if (input != null && action.actionIntent != null) {
        return action to input
      }
    }
    return null
  }

  companion object {
    @Volatile private var instance: NotificationSummaryRepository? = null

    fun getInstance(context: Context): NotificationSummaryRepository =
      instance
        ?: synchronized(this) {
          instance
            ?: NotificationSummaryRepository(context.applicationContext).also { instance = it }
        }
  }
}
