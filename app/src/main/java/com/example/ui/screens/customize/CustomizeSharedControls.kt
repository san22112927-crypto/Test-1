package com.example.ui.screens.customize

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FontCategory
import com.example.model.LauncherFont
import com.example.model.toComposeColor
import com.example.ui.theme.toFontFamily
import kotlin.math.roundToInt

val StudioPaletteSwatches: List<Long> =
  listOf(
    0xFFFAFAFA,
    0xFFF4F4F5,
    0xFFECECE6,
    0xFFE4E4E7,
    0xFFA3E635,
    0xFF34D399,
    0xFF2DD4BF,
    0xFF22D3EE,
    0xFF60A5FA,
    0xFF818CF8,
    0xFFC084FC,
    0xFFE879F9,
    0xFFFB7185,
    0xFFF59E0B,
    0xFF9A3412,
    0xFF71717A,
    0xFF18181B,
    0xFF09090B,
    0xFF000000,
  )

private val FontWeightOptions: List<Pair<Int, String>> =
  listOf(
    300 to "Light",
    400 to "Regular",
    500 to "Medium",
    600 to "SemiBold",
    700 to "Bold",
    900 to "Black",
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScaffold(
  title: String,
  onBack: () -> Unit,
  actions: @Composable RowScope.() -> Unit = {},
  scrollable: Boolean = true,
  content: @Composable ColumnScope.() -> Unit,
) {
  BackHandler(onBack = onBack)

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Navigate back")
          }
        },
        actions = actions,
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
          ),
      )
    },
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    val colModifier =
      Modifier.fillMaxSize()
        .padding(innerPadding)
        .let { if (scrollable) it.verticalScroll(rememberScrollState()) else it }
        .padding(horizontal = 16.dp, vertical = 10.dp)

    Column(
      modifier = colModifier,
      verticalArrangement = Arrangement.spacedBy(16.dp),
      content = content,
    )
  }
}

@Composable
fun StudioCard(
  title: String,
  subtitle: String? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Column(modifier = Modifier.padding(horizontal = 6.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surfaceContainer,
      tonalElevation = 1.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
      )
    }
  }
}

@Composable
fun LabeledSwitchRow(
  label: String,
  description: String? = null,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable { onCheckedChange(!checked) }
        .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
      if (!description.isNullOrBlank()) {
        Text(
          description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
fun LabeledSliderRow(
  label: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  valueDisplay: String = value.roundToInt().toString(),
  onValueChange: (Float) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
          text = valueDisplay,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
      }
    }
    Slider(
      value = value.coerceIn(valueRange.start, valueRange.endInclusive),
      onValueChange = onValueChange,
      valueRange = valueRange,
    )
  }
}

@Composable
fun <T> ChipSelectorRow(
  label: String,
  options: List<T>,
  selected: T,
  labelProvider: (T) -> String,
  onSelect: (T) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(options) { option ->
        FilterChip(
          selected = option == selected,
          onClick = { onSelect(option) },
          label = { Text(labelProvider(option)) },
          shape = CircleShape,
        )
      }
    }
  }
}

@Composable
fun FontWeightSelectorRow(
  label: String,
  selectedWeight: Int,
  onSelect: (Int) -> Unit,
) {
  ChipSelectorRow(
    label = label,
    options = FontWeightOptions,
    selected = FontWeightOptions.minByOrNull { kotlin.math.abs(it.first - selectedWeight) } ?: FontWeightOptions[2],
    labelProvider = { it.second },
    onSelect = { onSelect(it.first) },
  )
}

@Composable
fun FontSelectorRow(
  label: String,
  selected: LauncherFont,
  onSelect: (LauncherFont) -> Unit,
) {
  var showFontBrowser by remember { mutableStateOf(false) }

  val quickPicks =
    remember(selected) {
      val core =
        listOf(
          LauncherFont.INTER,
          LauncherFont.FIGTREE,
          LauncherFont.DM_SANS,
          LauncherFont.SPACE_GROTESK,
          LauncherFont.PLAYFAIR_DISPLAY,
          LauncherFont.JETBRAINS_MONO,
          LauncherFont.DOT_GOTHIC_16,
          LauncherFont.CAVEAT,
        )
      if (selected in core) core else listOf(selected) + core
    }

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Text(
          text = "${selected.displayName} • ${selected.category.displayName}",
          fontFamily = selected.toFontFamily(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      FilledTonalButton(
        onClick = { showFontBrowser = true },
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        modifier = Modifier.height(36.dp),
      ) {
        Icon(Icons.Rounded.FontDownload, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("All ${LauncherFont.entries.size} Fonts", fontSize = 12.sp)
      }
    }

    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(quickPicks, key = { it.name }) { font ->
        FilterChip(
          selected = font == selected,
          onClick = { onSelect(font) },
          label = { Text(font.displayName, fontFamily = font.toFontFamily()) },
          shape = CircleShape,
        )
      }
    }
  }

  if (showFontBrowser) {
    var activeCategory by remember { mutableStateOf(FontCategory.ALL) }
    var activeInitial by remember { mutableStateOf<String?>(null) }

    val categoryFonts =
      remember(activeCategory) {
        LauncherFont.entries.filter { activeCategory == FontCategory.ALL || it.category == activeCategory }
      }

    val availableInitials =
      remember(categoryFonts) {
        categoryFonts.map { it.displayName.first().uppercaseChar().toString() }.distinct().sorted()
      }

    val matchingFonts =
      remember(categoryFonts, activeInitial) {
        if (activeInitial == null) categoryFonts
        else categoryFonts.filter { it.displayName.startsWith(activeInitial!!, ignoreCase = true) }
      }

    AlertDialog(
      onDismissRequest = { showFontBrowser = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          Text("Typefaces (${matchingFonts.size})")
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(FontCategory.entries, key = { it.name }) { cat ->
              FilterChip(
                selected = activeCategory == cat,
                onClick = {
                  activeCategory = cat
                  activeInitial = null
                },
                label = { Text(cat.displayName, fontSize = 11.sp) },
                shape = CircleShape,
              )
            }
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            item(key = "all_initials") {
              FilterChip(
                selected = activeInitial == null,
                onClick = { activeInitial = null },
                label = { Text("A–Z", fontSize = 11.sp) },
                shape = CircleShape,
              )
            }
            items(availableInitials, key = { it }) { letter ->
              FilterChip(
                selected = activeInitial == letter,
                onClick = { activeInitial = if (activeInitial == letter) null else letter },
                label = { Text(letter, fontSize = 11.sp) },
                shape = CircleShape,
              )
            }
          }

          LazyColumn(
            modifier = Modifier.fillMaxWidth().height(320.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(matchingFonts, key = { it.name }) { font ->
              val isChosen = font == selected
              Surface(
                shape = RoundedCornerShape(16.dp),
                color =
                  if (isChosen) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                      onSelect(font)
                      showFontBrowser = false
                    },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = font.displayName,
                      fontFamily = font.toFontFamily(),
                      fontSize = 17.sp,
                      fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "${font.category.displayName} • 10:24 Rapids",
                      fontFamily = font.toFontFamily(),
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  if (isChosen) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Selected font",
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showFontBrowser = false }) { Text("Close") }
      },
    )
  }
}

@Composable
fun ColorSwatchRow(
  label: String,
  selectedArgb: Long,
  onSelect: (Long) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(StudioPaletteSwatches, key = { it }) { argb ->
        val isSelected = argb == selectedArgb
        val color = argb.toComposeColor()
        val isDark = color.luminance() < 0.35f
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(CircleShape)
              .background(color)
              .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              )
              .clickable { onSelect(argb) },
          contentAlignment = Alignment.Center,
        ) {
          if (isSelected) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = "Selected color",
              tint = if (isDark) Color.White else Color(0xFF09090B),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}
