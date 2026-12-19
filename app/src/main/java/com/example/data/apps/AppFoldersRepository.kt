package com.example.data.apps

import com.example.data.local.AppFolderDao
import com.example.data.local.AppFolderEntity
import com.example.model.AppFolder
import com.example.model.InstalledApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppFoldersRepository(
  private val folderDao: AppFolderDao,
) {

  val foldersFlow: Flow<List<AppFolder>> =
    folderDao.observeAll().map { entities ->
      entities.map { entity ->
        AppFolder(
          id = entity.id,
          name = entity.name,
          packages = entity.packagesCsv.split(',').map { it.trim() }.filter { it.isNotEmpty() },
          columns = entity.columns.coerceIn(2, 4),
          iconSizeDp = entity.iconSizeDp.coerceIn(24f, 64f),
          cardWidthFraction = entity.cardWidthFraction.coerceIn(0.38f, 1.0f),
          cardHeightDp = entity.cardHeightDp.coerceIn(110f, 340f),
          cornerRadiusDp = entity.cornerRadiusDp.coerceIn(0f, 36f),
          bgColorArgb = entity.bgColorArgb,
          bgAlpha = entity.bgAlpha.coerceIn(0.08f, 1.0f),
          accentColorArgb = entity.accentColorArgb,
          showLabels = entity.showLabels,
          sortOrder = entity.sortOrder,
          showInCloset = entity.showInCloset,
          showOnHome = entity.showOnHome,
        )
      }
    }

  suspend fun seedDefaultFoldersIfNeeded(installedApps: List<InstalledApp>) {
    if (folderDao.count() > 0 || installedApps.isEmpty()) return
    val visible = installedApps.filter { !it.isHidden }.take(12)
    if (visible.isEmpty()) return
    val primaryPackages = visible.take(4).joinToString(",") { it.packageName }
    folderDao.insert(
      AppFolderEntity(
        name = "Daily Cluster",
        packagesCsv = primaryPackages,
        columns = 4,
        iconSizeDp = 36f,
        cornerRadiusDp = 24f,
        bgColorArgb = 0xFF121622,
        bgAlpha = 0.78f,
        accentColorArgb = 0xFF60A5FA,
        showLabels = true,
        sortOrder = 0,
        showInCloset = true,
        showOnHome = false,
      )
    )
    val secondary = visible.drop(4).take(4)
    if (secondary.isNotEmpty()) {
      folderDao.insert(
        AppFolderEntity(
          name = "Quick Tools",
          packagesCsv = secondary.joinToString(",") { it.packageName },
          columns = 4,
          iconSizeDp = 36f,
          cornerRadiusDp = 24f,
          bgColorArgb = 0xFF141824,
          bgAlpha = 0.72f,
          accentColorArgb = 0xFF34D399,
          showLabels = true,
          sortOrder = 1,
          showInCloset = true,
          showOnHome = false,
        )
      )
    }
  }

  suspend fun createFolder(
    name: String,
    packages: List<String> = emptyList(),
    showInCloset: Boolean = true,
    showOnHome: Boolean = false,
  ): Long {
    val nextOrder = folderDao.count()
    return folderDao.insert(
      AppFolderEntity(
        name = name.trim().ifBlank { "New Folder" },
        packagesCsv = packages.distinct().joinToString(","),
        sortOrder = nextOrder,
        showInCloset = showInCloset,
        showOnHome = showOnHome,
      )
    )
  }

  suspend fun updateFolder(folder: AppFolder) {
    folderDao.upsert(
      AppFolderEntity(
        id = folder.id,
        name = folder.name.trim().ifBlank { "Folder" },
        packagesCsv = folder.packages.distinct().joinToString(","),
        columns = folder.columns.coerceIn(2, 4),
        iconSizeDp = folder.iconSizeDp.coerceIn(24f, 64f),
        cardWidthFraction = folder.cardWidthFraction.coerceIn(0.38f, 1.0f),
        cardHeightDp = folder.cardHeightDp.coerceIn(110f, 340f),
        cornerRadiusDp = folder.cornerRadiusDp.coerceIn(0f, 36f),
        bgColorArgb = folder.bgColorArgb,
        bgAlpha = folder.bgAlpha.coerceIn(0.08f, 1.0f),
        accentColorArgb = folder.accentColorArgb,
        showLabels = folder.showLabels,
        sortOrder = folder.sortOrder,
        showInCloset = folder.showInCloset,
        showOnHome = folder.showOnHome,
      )
    )
  }

  suspend fun deleteFolder(folderId: Long) {
    folderDao.deleteById(folderId)
  }
}
