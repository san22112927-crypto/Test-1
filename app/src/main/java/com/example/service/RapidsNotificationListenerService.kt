package com.example.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.notifications.NotificationSummaryRepository

class RapidsNotificationListenerService : NotificationListenerService() {

  private val repository by lazy { NotificationSummaryRepository.getInstance(applicationContext) }

  override fun onListenerConnected() {
    super.onListenerConnected()
    repository.setConnected(true)
    refreshAll()
  }

  override fun onListenerDisconnected() {
    super.onListenerDisconnected()
    repository.setConnected(false)
    repository.updateFromActiveNotifications(emptyArray())
  }

  override fun onNotificationPosted(sbn: StatusBarNotification?) {
    super.onNotificationPosted(sbn)
    refreshAll()
  }

  override fun onNotificationRemoved(sbn: StatusBarNotification?) {
    super.onNotificationRemoved(sbn)
    refreshAll()
  }

  private fun refreshAll() {
    val active = runCatching { activeNotifications }.getOrNull() ?: emptyArray()
    repository.updateFromActiveNotifications(active)
  }
}
