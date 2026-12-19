package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.launch

private data class OnboardingPage(
  val badge: String,
  val title: String,
  val subtitle: String,
  val accent: Color,
  val secondary: Color,
)

private val ONBOARDING_PAGES =
  listOf(
    OnboardingPage(
      badge = "GLACIAL MINIMAL DESIGN",
      title = "Meet LAWNCHER",
      subtitle = "A calm, wallpaper-first Android home screen shaped around effortless one-handed reach and tactile motion.",
      accent = Color(0xFF38BDF8),
      secondary = Color(0xFF0E7490),
    ),
    OnboardingPage(
      badge = "LEFT SWIPE • HORIZONTAL STRIP",
      title = "Horizontal Widget Deck",
      subtitle = "Swipe from the left edge for a clean horizontal row of custom widgets & folders—and pin swappable stacked widgets on your wallpaper.",
      accent = Color(0xFFA78BFA),
      secondary = Color(0xFF4F46E5),
    ),
    OnboardingPage(
      badge = "RIGHT SWIPE • ZERO CLUTTER",
      title = "A–Z App Blocks & Direct +",
      subtitle = "Swipe from the right for clean A–Z blocks with Safety & Settings tucked under S, plus instant-launch gestures on the + button.",
      accent = Color(0xFF34D399),
      secondary = Color(0xFF059669),
    ),
    OnboardingPage(
      badge = "15 UI SURFACES • 130+ THEMES",
      title = "One Tap. Whole Visual System.",
      subtitle = "Switch complete identities—PS5 & gaming consoles, daylight paper, 100 clocks, 105+ fonts & Bento cards—anytime.",
      accent = Color(0xFFF59E0B),
      secondary = Color(0xFFB45309),
    ),
  )

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
  audioEnabled: Boolean,
  onToggleAudio: (Boolean) -> Unit,
  onSkip: () -> Unit,
  onFinish: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pagerState = rememberPagerState(pageCount = { ONBOARDING_PAGES.size })
  val scope = rememberCoroutineScope()
  val activePage = ONBOARDING_PAGES[pagerState.currentPage]

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF05070B), Color(0xFF0B101A), Color(0xFF05070B))
          )
        )
        .systemBarsPadding()
        .testTag("onboarding_screen")
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 600.dp)
          .align(Alignment.Center)
          .padding(horizontal = 24.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Control Row: Audio Mute Toggle + Skip CTA
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.08f),
          modifier =
            Modifier.clip(CircleShape)
              .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
              .clickable { onToggleAudio(!audioEnabled) }
              .testTag("onboarding_audio_toggle"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Icon(
              imageVector = if (audioEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
              contentDescription = if (audioEnabled) "Mute intro audio" else "Play intro audio",
              tint = if (audioEnabled) activePage.accent else Color.White.copy(alpha = 0.55f),
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = if (audioEnabled) "Ambient On" else "Muted",
              color = Color.White.copy(alpha = 0.85f),
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
            )
          }
        }

        TextButton(
          onClick = onSkip,
          modifier = Modifier.testTag("onboarding_skip_btn"),
        ) {
          Text("Skip", color = Color.White.copy(alpha = 0.78f), fontWeight = FontWeight.Medium)
        }
      }

      // Main Illustrated Carousel
      HorizontalPager(
        state = pagerState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
      ) { index ->
        val page = ONBOARDING_PAGES[index]
        Column(
          modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          OnboardingVisualCard(
            pageIndex = index,
            accent = page.accent,
            secondary = page.secondary,
          )

          Spacer(Modifier.height(30.dp))

          Surface(
            shape = CircleShape,
            color = page.accent.copy(alpha = 0.15f),
            modifier = Modifier.border(1.dp, page.accent.copy(alpha = 0.38f), CircleShape),
          ) {
            Text(
              text = page.badge,
              color = page.accent,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.2.sp,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
          }

          Spacer(Modifier.height(14.dp))

          Text(
            text = page.title,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )

          Spacer(Modifier.height(10.dp))

          Text(
            text = page.subtitle,
            color = Color(0xFFA1A1AA),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp),
          )
        }
      }

      // Bottom Progress Pills + Next / Enter Button
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
          repeat(ONBOARDING_PAGES.size) { i ->
            val selected = pagerState.currentPage == i
            Box(
              modifier =
                Modifier.size(width = if (selected) 24.dp else 8.dp, height = 8.dp)
                  .clip(CircleShape)
                  .background(if (selected) activePage.accent else Color.White.copy(alpha = 0.22f))
                  .clickable { scope.launch { pagerState.animateScrollToPage(i) } }
            )
          }
        }

        val isLast = pagerState.currentPage == ONBOARDING_PAGES.lastIndex
        AnimatedContent(
          targetState = isLast,
          transitionSpec = { fadeIn(tween(150)).togetherWith(fadeOut(tween(120))) },
          label = "onboarding_cta",
        ) { last ->
          if (last) {
            Button(
              onClick = onFinish,
              shape = CircleShape,
              contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
              modifier = Modifier.testTag("onboarding_finish_btn"),
            ) {
              Text("Enter LAWNCHER", fontWeight = FontWeight.SemiBold)
              Spacer(Modifier.width(8.dp))
              Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          } else {
            FilledTonalButton(
              onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) } },
              shape = CircleShape,
              contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
              modifier = Modifier.testTag("onboarding_next_btn"),
            ) {
              Text("Next", fontWeight = FontWeight.SemiBold)
              Spacer(Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingVisualCard(
  pageIndex: Int,
  accent: Color,
  secondary: Color,
) {
  Box(
    modifier =
      Modifier.size(width = 230.dp, height = 270.dp)
        .clip(RoundedCornerShape(32.dp))
        .background(
          Brush.linearGradient(
            listOf(secondary.copy(alpha = 0.28f), Color(0xFF0E131D), accent.copy(alpha = 0.14f))
          )
        )
        .border(1.5.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(32.dp))
        .padding(18.dp),
  ) {
    when (pageIndex) {
      0 -> {
        Image(
          painter = painterResource(R.drawable.lawncher_logo),
          contentDescription = "LAWNCHER Logo",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp)),
        )
      }
      1 -> {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.10f))
                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(10.dp),
          ) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(16.dp))
                  .background(accent.copy(alpha = 0.22f))
                  .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            )
            Box(
              modifier =
                Modifier.weight(1f)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(16.dp))
                  .background(Color.White.copy(alpha = 0.08f))
                  .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(48.dp)) {
            Box(
              modifier =
                Modifier.weight(1f)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.White.copy(alpha = 0.08f))
            )
            Box(
              modifier =
                Modifier.weight(1f)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(14.dp))
                  .background(accent.copy(alpha = 0.16f))
            )
          }
        }
      }
      2 -> {
        Box(modifier = Modifier.fillMaxSize()) {
          Column(
            modifier = Modifier.fillMaxSize().padding(end = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            listOf(92.dp, 74.dp, 108.dp, 82.dp).forEach { barWidth ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(22.dp)
                      .clip(RoundedCornerShape(7.dp))
                      .background(Color.White.copy(alpha = 0.14f))
                )
                Box(
                  modifier =
                    Modifier.height(8.dp)
                      .width(barWidth)
                      .clip(CircleShape)
                      .background(Color.White.copy(alpha = 0.65f))
                )
              }
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(accent.copy(alpha = 0.25f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
              }
              Box(
                modifier =
                  Modifier.height(8.dp)
                    .width(96.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.8f))
              )
            }
          }
          Box(
            modifier =
              Modifier.align(Alignment.CenterEnd)
                .width(4.dp)
                .height(140.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.72f))
          )
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .size(34.dp)
                .clip(CircleShape)
                .background(accent),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF07090D), modifier = Modifier.size(18.dp))
          }
        }
      }
      else -> {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
          val swatches = listOf(Color(0xFFDC2626), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFF34D399), Color(0xFFF59E0B), Color(0xFFFB7185))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            swatches.forEach { swatch ->
              Box(
                modifier =
                  Modifier.size(24.dp)
                    .clip(CircleShape)
                    .background(swatch)
                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
              )
            }
          }
          Spacer(Modifier.height(6.dp))
          listOf("Swiss Railway Grid", "Brutalist Concrete", "Washi Editorial").forEachIndexed { idx, label ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (idx == 0) accent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.08f))
                  .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                  .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
              Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
              Icon(Icons.Rounded.Palette, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }
  }
}
