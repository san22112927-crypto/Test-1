# Preserve Room entities, DAOs, and generated database classes
-keep class com.example.data.local.** { *; }
-keepclassmembers class * extends androidx.room.RoomDatabase {
  <init>();
}

# Preserve Parcelable & View/AppWidget reflection callbacks
-keepclassmembers class * implements android.os.Parcelable {
  public static final android.os.Parcelable$Creator *;
}

# Keep NotificationListenerService and MediaSession callbacks
-keep class com.example.service.** { *; }
-keep class com.example.notifications.** { *; }
-keep class com.example.media.** { *; }
-keep class com.example.widget.** { *; }

# Keep stack trace line numbers cleanly for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
