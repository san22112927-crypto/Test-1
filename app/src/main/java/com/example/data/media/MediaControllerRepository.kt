package com.example.data.media

import android.content.ComponentName
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import com.example.model.MediaPlaybackState
import com.example.service.RapidsNotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaControllerRepository(private val context: Context) {

  private val mediaSessionManager =
    context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
  private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
  private val listenerComponent = ComponentName(context, RapidsNotificationListenerService::class.java)
  private val mainHandler = Handler(Looper.getMainLooper())

  private val _playbackState = MutableStateFlow(MediaPlaybackState())
  val playbackState: StateFlow<MediaPlaybackState> = _playbackState.asStateFlow()

  private val _hasSessionPermission = MutableStateFlow(false)
  val hasSessionPermission: StateFlow<Boolean> = _hasSessionPermission.asStateFlow()

  private var activeController: MediaController? = null
  private var sessionListenerRegistered = false

  private val controllerCallback =
    object : MediaController.Callback() {
      override fun onPlaybackStateChanged(state: PlaybackState?) {
        publishControllerState(activeController)
      }

      override fun onMetadataChanged(metadata: MediaMetadata?) {
        publishControllerState(activeController)
      }

      override fun onQueueChanged(queue: MutableList<android.media.session.MediaSession.QueueItem>?) {
        publishControllerState(activeController)
      }

      override fun onSessionDestroyed() {
        refreshSessions()
      }
    }

  private val sessionsChangedListener =
    MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
      attachPrimaryController(controllers.orEmpty())
    }

  fun refreshSessions() {
    val manager = mediaSessionManager ?: return
    try {
      val controllers = manager.getActiveSessions(listenerComponent)
      _hasSessionPermission.value = true
      if (!sessionListenerRegistered) {
        manager.addOnActiveSessionsChangedListener(sessionsChangedListener, listenerComponent, mainHandler)
        sessionListenerRegistered = true
      }
      attachPrimaryController(controllers)
    } catch (_: SecurityException) {
      _hasSessionPermission.value = false
      _playbackState.value = MediaPlaybackState(
        isActive = false,
        outputDeviceName = resolveOutputDeviceName(),
      )
    }
  }

  private fun attachPrimaryController(controllers: List<MediaController>) {
    activeController?.unregisterCallback(controllerCallback)
    val chosen =
      controllers.firstOrNull {
        it.playbackState?.state == PlaybackState.STATE_PLAYING
      } ?: controllers.firstOrNull()

    activeController = chosen
    chosen?.registerCallback(controllerCallback, mainHandler)
    publishControllerState(chosen)
  }

  private fun publishControllerState(controller: MediaController?) {
    if (controller == null) {
      _playbackState.value = MediaPlaybackState(
        isActive = false,
        outputDeviceName = resolveOutputDeviceName(),
      )
      return
    }

    val meta = controller.metadata
    val pb = controller.playbackState
    val actions = pb?.actions ?: 0L
    val isPlaying = pb?.state == PlaybackState.STATE_PLAYING

    val title =
      meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
        ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        ?: ""
    val artist =
      meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
        ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
        ?: ""
    val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM) ?: ""
    val artwork =
      meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
        ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

    val appLabel =
      runCatching {
        val ai = context.packageManager.getApplicationInfo(controller.packageName, 0)
        context.packageManager.getApplicationLabel(ai).toString()
      }.getOrNull()

    val queueTitles =
      controller.queue
        ?.mapNotNull { item -> item.description?.title?.toString()?.takeIf { it.isNotBlank() } }
        ?.take(6)
        ?: emptyList()

    _playbackState.value =
      MediaPlaybackState(
        isActive = title.isNotBlank() || pb != null,
        packageName = controller.packageName,
        appLabel = appLabel,
        title = title,
        artist = artist,
        album = album,
        isPlaying = isPlaying,
        artwork = artwork,
        durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L,
        positionMs = pb?.position ?: 0L,
        queueTitles = queueTitles,
        outputDeviceName = resolveOutputDeviceName(),
        canPlayPause =
          (actions and (PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE)) != 0L ||
            pb != null,
        canSkipNext = (actions and PlaybackState.ACTION_SKIP_TO_NEXT) != 0L,
        canSkipPrevious = (actions and PlaybackState.ACTION_SKIP_TO_PREVIOUS) != 0L,
      )
  }

  fun togglePlayPause() {
    val controller = activeController
    if (controller != null) {
      val state = controller.playbackState?.state
      if (state == PlaybackState.STATE_PLAYING) {
        controller.transportControls.pause()
      } else {
        controller.transportControls.play()
      }
      return
    }
    dispatchFallbackMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
  }

  fun skipNext() {
    val controller = activeController
    if (controller != null) {
      controller.transportControls.skipToNext()
    } else {
      dispatchFallbackMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
    }
  }

  fun skipPrevious() {
    val controller = activeController
    if (controller != null) {
      controller.transportControls.skipToPrevious()
    } else {
      dispatchFallbackMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }
  }

  fun openActiveMediaApp() {
    val pkg = activeController?.packageName ?: return
    val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return
    intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
  }

  private fun dispatchFallbackMediaKey(keyCode: Int) {
    val am = audioManager ?: return
    am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
    am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
  }

  fun resolveOutputDeviceName(): String {
    val am = audioManager ?: return "Phone Speaker"
    val outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
    val btOrWired =
      outputs.firstOrNull {
        it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
          it.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
          it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER ||
          it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
          it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
          it.type == AudioDeviceInfo.TYPE_USB_HEADSET
      }
    if (btOrWired != null) {
      val name =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
          btOrWired.productName?.toString()?.takeIf { it.isNotBlank() }
        } else {
          null
        }
      return name
        ?: when (btOrWired.type) {
          AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_BLE_SPEAKER ->
            "Bluetooth Audio"
          else -> "Wired Headphones"
        }
    }
    return "Phone Speaker"
  }
}
