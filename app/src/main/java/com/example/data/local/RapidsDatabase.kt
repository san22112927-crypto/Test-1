package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_customizations")
data class AppCustomizationEntity(
  @PrimaryKey val appKey: String,
  val packageName: String,
  val activityName: String,
  val customLabel: String? = null,
  val isHidden: Boolean = false,
  val isLocked: Boolean = false,
  val isZenRestricted: Boolean = false,
  val hideNotificationPreview: Boolean? = null,
  val customIconKey: String? = null,
  val customIconUri: String? = null,
  val customIconShape: String? = null,
  val launchCount: Int = 0,
  val lastLaunchedAt: Long = 0L,
)

@Entity(tableName = "placed_widgets")
data class PlacedWidgetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val appWidgetId: Int = -1,
  val widgetType: String,
  val providerPackage: String = "",
  val providerClass: String = "",
  val label: String = "",
  val xFraction: Float = 0.06f,
  val yFraction: Float = 0.36f,
  val widthFraction: Float = 0.88f,
  val heightDp: Float = 140f,
  val alpha: Float = 0.88f,
  val cornerRadiusDp: Float = 20f,
  val showCardBackground: Boolean = true,
  val stackGroupId: String? = null,
  val stackOrder: Int = 0,
  val linkedFolderId: Long = 0L,
  val page: Int = 0,
  val columnSpan: Int = 1,
  val showOnHome: Boolean = false,
  val leftOrder: Int = 0,
  val shapeStyle: String = "ROUNDED",
  val orientation: String = "HORIZONTAL",
  val placementArea: String = if (showOnHome) "HOME_SCREEN" else "WIDGET_CLOSET",
)

@Entity(tableName = "theme_presets")
data class ThemePresetEntity(
  @PrimaryKey val id: String,
  val name: String,
  val description: String,
  val isBuiltIn: Boolean = false,
  val serializedJson: String,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "secret_gestures")
data class SecretGestureEntity(
  @PrimaryKey val id: String = "primary",
  val gestureType: String,
  val normalizedPointsJson: String,
  val recoveryPinHash: String? = null,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "app_folders")
data class AppFolderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val packagesCsv: String = "",
  val columns: Int = 2,
  val iconSizeDp: Float = 38f,
  val cardWidthFraction: Float = 0.46f,
  val cardHeightDp: Float = 178f,
  val cornerRadiusDp: Float = 20f,
  val bgColorArgb: Long = 0xFF101216,
  val bgAlpha: Float = 0.72f,
  val accentColorArgb: Long = 0xFFFFFFFF,
  val showLabels: Boolean = true,
  val sortOrder: Int = 0,
  val showInCloset: Boolean = true,
  val showOnHome: Boolean = false,
)

@Entity(tableName = "app_usage_rules")
data class AppUsageRuleEntity(
  @PrimaryKey val packageName: String,
  val dailyLimitMinutes: Int = 30,
  val mindfulPauseEnabled: Boolean = true,
  val allowPassUntilMillis: Long = 0L,
)

@Dao
interface AppCustomizationDao {
  @Query("SELECT * FROM app_customizations")
  fun observeAll(): Flow<List<AppCustomizationEntity>>

  @Query("SELECT * FROM app_customizations WHERE appKey = :appKey LIMIT 1")
  suspend fun getByKey(appKey: String): AppCustomizationEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: AppCustomizationEntity)

  @Query("DELETE FROM app_customizations WHERE appKey = :appKey")
  suspend fun deleteByKey(appKey: String)
}

@Dao
interface PlacedWidgetDao {
  @Query("SELECT * FROM placed_widgets ORDER BY id ASC")
  fun observeAll(): Flow<List<PlacedWidgetEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: PlacedWidgetEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: PlacedWidgetEntity)

  @Query("DELETE FROM placed_widgets WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface ThemePresetDao {
  @Query("SELECT * FROM theme_presets ORDER BY isBuiltIn DESC, updatedAt DESC")
  fun observeAll(): Flow<List<ThemePresetEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: ThemePresetEntity)

  @Query("DELETE FROM theme_presets WHERE id = :id AND isBuiltIn = 0")
  suspend fun deleteCustomTheme(id: String)
}

@Dao
interface SecretGestureDao {
  @Query("SELECT * FROM secret_gestures WHERE id = 'primary' LIMIT 1")
  fun observePrimary(): Flow<SecretGestureEntity?>

  @Query("SELECT * FROM secret_gestures WHERE id = 'primary' LIMIT 1")
  suspend fun getPrimary(): SecretGestureEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: SecretGestureEntity)

  @Query("DELETE FROM secret_gestures WHERE id = 'primary'")
  suspend fun clearPrimary()
}

@Dao
interface AppFolderDao {
  @Query("SELECT * FROM app_folders ORDER BY sortOrder ASC, id ASC")
  fun observeAll(): Flow<List<AppFolderEntity>>

  @Query("SELECT COUNT(*) FROM app_folders")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: AppFolderEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: AppFolderEntity)

  @Query("DELETE FROM app_folders WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface AppUsageRuleDao {
  @Query("SELECT * FROM app_usage_rules")
  fun observeAll(): Flow<List<AppUsageRuleEntity>>

  @Query("SELECT * FROM app_usage_rules WHERE packageName = :packageName LIMIT 1")
  suspend fun getByPackage(packageName: String): AppUsageRuleEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: AppUsageRuleEntity)

  @Query("DELETE FROM app_usage_rules WHERE packageName = :packageName")
  suspend fun deleteByPackage(packageName: String)
}

@Database(
  entities = [
    AppCustomizationEntity::class,
    PlacedWidgetEntity::class,
    ThemePresetEntity::class,
    SecretGestureEntity::class,
    AppFolderEntity::class,
    AppUsageRuleEntity::class,
  ],
  version = 6,
  exportSchema = false,
)
abstract class RapidsDatabase : RoomDatabase() {
  abstract fun appCustomizationDao(): AppCustomizationDao
  abstract fun placedWidgetDao(): PlacedWidgetDao
  abstract fun themePresetDao(): ThemePresetDao
  abstract fun secretGestureDao(): SecretGestureDao
  abstract fun appFolderDao(): AppFolderDao
  abstract fun appUsageRuleDao(): AppUsageRuleDao

  companion object {
    @Volatile private var instance: RapidsDatabase? = null

    private val MIGRATION_2_3 =
      object : androidx.room.migration.Migration(2, 3) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE placed_widgets ADD COLUMN page INTEGER NOT NULL DEFAULT 0")
          db.execSQL("ALTER TABLE placed_widgets ADD COLUMN columnSpan INTEGER NOT NULL DEFAULT 1")
        }
      }

    private val MIGRATION_3_4 =
      object : androidx.room.migration.Migration(3, 4) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE placed_widgets ADD COLUMN showOnHome INTEGER NOT NULL DEFAULT 0")
          db.execSQL("ALTER TABLE placed_widgets ADD COLUMN leftOrder INTEGER NOT NULL DEFAULT 0")
        }
      }

    private val MIGRATION_4_5 =
      object : androidx.room.migration.Migration(4, 5) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE app_customizations ADD COLUMN customIconShape TEXT")
          db.execSQL("ALTER TABLE placed_widgets ADD COLUMN shapeStyle TEXT NOT NULL DEFAULT 'ROUNDED'")
          db.execSQL("ALTER TABLE placed_widgets ADD COLUMN orientation TEXT NOT NULL DEFAULT 'HORIZONTAL'")
        }
      }

    private val MIGRATION_5_6 =
      object : androidx.room.migration.Migration(5, 6) {
        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE placed_widgets ADD COLUMN placementArea TEXT NOT NULL DEFAULT 'WIDGET_CLOSET'")
          db.execSQL("UPDATE placed_widgets SET placementArea = CASE WHEN showOnHome = 1 THEN 'HOME_SCREEN' ELSE 'WIDGET_CLOSET' END")
          db.execSQL("ALTER TABLE app_folders ADD COLUMN showInCloset INTEGER NOT NULL DEFAULT 1")
          db.execSQL("ALTER TABLE app_folders ADD COLUMN showOnHome INTEGER NOT NULL DEFAULT 0")
        }
      }

    fun getInstance(context: Context): RapidsDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                RapidsDatabase::class.java,
                "rapids_launcher.db",
              )
              .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
              .build()
              .also { instance = it }
        }
  }
}
