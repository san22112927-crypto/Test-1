package com.example.data.preferences

import com.example.model.*
import org.json.JSONObject

object ThemeJsonCodec {

  private data class CollectionBlueprint(
    val id: String,
    val name: String,
    val desc: String,
    val category: String,
    val accent: Long,
    val clockStyle: ClockStyle,
    val clockFont: LauncherFont,
    val clockSize: Float = 28f,
    val clockX: Float = 0.06f,
    val clockY: Float = 0.06f,
    val clockColor: Long = 0xFFFFFFFF,
    val depth: Boolean = false,
    val depthSplit: Float = 0.42f,
    val use24h: Boolean = false,
    val showDate: Boolean = true,
    val iconStyle: AppIconStyle = AppIconStyle.SYSTEM,
    val listFont: LauncherFont = LauncherFont.INTER,
    val listAlign: ListAlignment = ListAlignment.START,
    val listAnim: ListAnimation = ListAnimation.FLUID_FADE,
    val listBg: Long = 0xFF060709,
    val listBgAlpha: Float = 0.14f,
    val listText: Long = 0xFFFFFFFF,
    val rowHeight: Float = 52f,
    val alphaLayout: AlphabetLayout = AlphabetLayout.STRAIGHT_VERTICAL,
    val alphaPos: AlphabetPosition = AlphabetPosition.RIGHT,
    val alphaFont: LauncherFont = LauncherFont.DM_SANS,
    val alphaColor: Long = 0xFFD4D4D8,
    val alphaActive: Long = accent,
    val alphaBg: Long = 0xFF060709,
    val alphaBgAlpha: Float = 0.0f,
    val alphaShape: ButtonShape = ButtonShape.PILL,
    val alphaGlow: Boolean = false,
    val wallSource: WallpaperSource = WallpaperSource.BUNDLED,
    val bundledId: String = BundledWallpaper.F1_PADDOCK.id,
    val liveId: String = LiveWallpaperPreset.AURORA_SILK.id,
    val dimAlpha: Float = 0.0f,
    val effect: WallpaperEffect = WallpaperEffect.NONE,
    val fbShape: ButtonShape = ButtonShape.CIRCLE,
    val fbColor: Long = accent,
    val fbIconColor: Long = 0xFF060709,
    val fbEffect: VisualEffectStyle = VisualEffectStyle.FROST,
    val musicBg: Long = 0xFF101216,
    val musicText: Long = 0xFFFFFFFF,
    val musicShape: ButtonShape = ButtonShape.SQUIRCLE,
    val musicEffect: VisualEffectStyle = VisualEffectStyle.FROST,
    val clockWeight: Int = 600,
    val clockTracking: Float = 0f,
    val clockAlign: ListAlignment = ListAlignment.START,
    val listWeight: Int = 500,
    val listTracking: Float = 0f,
    val listGridCols: Int = 1,
    val iconRadius: Float = 11f,
    val alphaWeight: Int = 700,
    val wdColumns: Int = 2,
    val wdSpacing: Float = 12f,
    val wdRadius: Float = 22f,
    val wdAlpha: Float = 0.84f,
    val wdBorders: Boolean = true,
    val uiSurface: LauncherUiSurface = LauncherUiSurface.WALLPAPER_MINIMAL,
    val clockOrientation: ClockOrientation = ClockOrientation.HORIZONTAL,
  )

  private fun b(bp: CollectionBlueprint): ModularTheme =
    ModularTheme(
      id = bp.id,
      name = bp.name,
      description = bp.desc,
      isBuiltIn = true,
      category = bp.category,
      accentColorArgb = bp.accent,
      uiSurface = bp.uiSurface,
      clock = ClockSettings(
        style = bp.clockStyle,
        orientation = bp.clockOrientation,
        font = bp.clockFont,
        sizeSp = bp.clockSize,
        fontWeight = bp.clockWeight,
        letterSpacingSp = bp.clockTracking,
        alignment = bp.clockAlign,
        xFraction = bp.clockX,
        yFraction = bp.clockY,
        colorArgb = bp.clockColor,
        accentColorArgb = bp.accent,
        alpha = 0.98f,
        shadowEnabled = bp.clockColor != 0xFF18181B && bp.clockColor != 0xFF111214 && bp.clockColor != 0xFF1C1917,
        depthLayerEnabled = bp.depth,
        depthSplitRatio = bp.depthSplit,
        showDate = bp.showDate,
        use24Hour = bp.use24h,
      ),
      appList = AppListSettings(
        iconStyle = bp.iconStyle,
        iconCornerRadiusDp = bp.iconRadius,
        font = bp.listFont,
        fontWeight = bp.listWeight,
        letterSpacingSp = bp.listTracking,
        gridColumns = bp.listGridCols,
        alignment = bp.listAlign,
        animation = bp.listAnim,
        rowHeightDp = bp.rowHeight,
        backgroundColorArgb = bp.listBg,
        backgroundAlpha = bp.listBgAlpha,
        textColorArgb = bp.listText,
      ),
      widgetDashboard = WidgetDashboardSettings(
        gridMode = true,
        columns = bp.wdColumns,
        gridSpacingDp = bp.wdSpacing,
        cardCornerRadiusDp = bp.wdRadius,
        cardAlpha = bp.wdAlpha,
        showCardBorders = bp.wdBorders,
      ),
      alphabetNav = AlphabetNavSettings(
        layout = bp.alphaLayout,
        position = bp.alphaPos,
        font = bp.alphaFont,
        fontWeight = bp.alphaWeight,
        colorArgb = bp.alphaColor,
        activeColorArgb = bp.alphaActive,
        backgroundColorArgb = bp.alphaBg,
        backgroundAlpha = bp.alphaBgAlpha,
        shape = bp.alphaShape,
        glowEnabled = bp.alphaGlow,
      ),
      wallpaper = WallpaperSettings(
        source = bp.wallSource,
        bundledId = bp.bundledId,
        livePresetId = bp.liveId,
        dimAlpha = bp.dimAlpha,
        effect = bp.effect,
        effectIntensity = 0.38f,
      ),
      floatingButton = FloatingButtonSettings(
        shape = bp.fbShape,
        colorArgb = bp.fbColor,
        iconColorArgb = bp.fbIconColor,
        effect = bp.fbEffect,
      ),
      musicPlayer = MusicPlayerSettings(
        shape = bp.musicShape,
        backgroundColorArgb = bp.musicBg,
        accentColorArgb = bp.accent,
        textColorArgb = bp.musicText,
        font = bp.listFont,
        effect = bp.musicEffect,
      ),
    )

  private val cachedBuiltInThemes: List<ModularTheme> by lazy(LazyThreadSafetyMode.PUBLICATION) {
    buildList(120) {
      // =====================================================================
      // 0. RAPIDS SIGNATURE COLLECTION (6 flagship themes)
      // =====================================================================
      val signature = "LAWNCHER Signature"
      add(b(CollectionBlueprint("theme_rapids_signature", "LAWNCHER Signature", "Split Swiss glass timepiece over the signature F1 Paddock Stand scene with Inter list.", signature, 0xFF60A5FA, ClockStyle.SWISS_SPLIT, LauncherFont.SPACE_GROTESK, 34f, clockX = 0.06f, clockY = 0.05f, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.INTER, listGridCols = 1, alphaLayout = AlphabetLayout.OVAL, alphaFont = LauncherFont.DM_SANS, wallSource = WallpaperSource.BUNDLED, bundledId = BundledWallpaper.F1_PADDOCK.id, fbShape = ButtonShape.CIRCLE, fbColor = 0xFFFFFFFF, fbIconColor = 0xFF060709, iconRadius = 13f, wdRadius = 24f, wdAlpha = 0.86f)))
      add(b(CollectionBlueprint("theme_glass_prism_flagship", "Frosted Prism", "Refractive glassmorphic split clock over Alpine mist with circular icons & soft radius.", signature, 0xFF93C5FD, ClockStyle.GLASS_MORPHIC_SPLIT, LauncherFont.PLUS_JAKARTA_SANS, 32f, clockX = 0.06f, clockY = 0.06f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.PLUS_JAKARTA_SANS, listGridCols = 1, alphaLayout = AlphabetLayout.OVAL, bundledId = BundledWallpaper.ALPINE_MIST.id, effect = WallpaperEffect.SNOW, fbShape = ButtonShape.SQUIRCLE, iconRadius = 18f, wdRadius = 28f, wdSpacing = 14f, wdAlpha = 0.72f)))
      add(b(CollectionBlueprint("theme_chrono_titanium", "Titanium Chrono", "Kinetic 60-tick precision bezel with cyan accent, monochrome A–Z list & brushed radii.", signature, 0xFF22D3EE, ClockStyle.CHRONO_KINETIC, LauncherFont.GEIST, 36f, clockX = 0.50f, clockY = 0.14f, clockAlign = ListAlignment.CENTER, use24h = true, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.GEIST, listGridCols = 1, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, fbShape = ButtonShape.SQUIRCLE, iconRadius = 14f, wdRadius = 16f, wdAlpha = 0.90f)))
      add(b(CollectionBlueprint("theme_hud_telemetry", "Telemetry HUD", "Live second-sweep telemetry visor with Fira Code mono list, sharp corners & glow index.", signature, 0xFF34D399, ClockStyle.FUTURISTIC_HUD, LauncherFont.JETBRAINS_MONO, 34f, clockX = 0.06f, clockY = 0.06f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.FIRA_CODE, listGridCols = 1, alphaFont = LauncherFont.JETBRAINS_MONO, alphaGlow = true, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, fbShape = ButtonShape.DIAMOND, iconRadius = 6f, wdRadius = 8f, wdSpacing = 8f)))
      add(b(CollectionBlueprint("theme_bento_tile_clock", "Bauhaus Bento Tile", "Dual geometric clock blocks paired with Bricolage typography and bento widget cards.", signature, 0xFFF59E0B, ClockStyle.GEOMETRIC_GRID, LauncherFont.BRICOLAGE_GROTESQUE, 32f, clockX = 0.06f, clockY = 0.06f, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.OUTFIT, listGridCols = 1, listBgAlpha = 0.24f, bundledId = BundledWallpaper.ZEN_STONE.id, fbShape = ButtonShape.SQUIRCLE, iconRadius = 14f, wdRadius = 20f, wdSpacing = 12f)))
      add(b(CollectionBlueprint("theme_monolith_lime", "Avant-Garde Lime", "High-contrast obsidian minimalism lit by electric lime accents, crisp list & rapid snap.", signature, 0xFFA3E635, ClockStyle.DUAL_TONE_HERO, LauncherFont.UNBOUNDED, 46f, clockX = 0.06f, clockY = 0.07f, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.SPACE_GROTESK, listGridCols = 1, listAnim = ListAnimation.SCALE_POP, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, dimAlpha = 0.24f, fbIconColor = 0xFF052E16, wdRadius = 12f)))

      // =====================================================================
      // 0B. PINTEREST CURATED AESTHETIC (8 Pinterest-inspired minimalist setups)
      // =====================================================================
      val pinterest = "Pinterest Curated"
      add(b(CollectionBlueprint("theme_pin_japandi_oat", "Pinterest • Japandi Oat & Clay", "Warm sandstone washi palette, Cormorant Garamond serif clock, terracotta ink & calm oat list.", pinterest, 0xFFB45309, ClockStyle.SERIF_DISPLAY, LauncherFont.CORMORANT_GARAMOND, 62f, clockX = 0.5f, clockY = 0.16f, clockAlign = ListAlignment.CENTER, clockColor = 0xFF292524, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.PLUS_JAKARTA_SANS, listAlign = ListAlignment.START, listBg = 0xFFF6F1E7, listBgAlpha = 0.42f, listText = 0xFF1C1917, alphaColor = 0xFF78716C, alphaActive = 0xFFB45309, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, fbShape = ButtonShape.PILL, fbColor = 0xFF292524, fbIconColor = 0xFFF6F1E7, wdRadius = 24f, wdSpacing = 14f, musicBg = 0xFFFAF6EE, musicText = 0xFF1C1917, uiSurface = LauncherUiSurface.JAPANDI_EDITORIAL)))
      add(b(CollectionBlueprint("theme_pin_matcha_latte", "Pinterest • Matcha Dew Studio", "Muted sage green haze paired with soft Fraunces optical serif & clean DM Sans text drawer.", pinterest, 0xFF84CC16, ClockStyle.WORD_CLOCK, LauncherFont.FRAUNCES, 34f, clockX = 0.08f, clockY = 0.12f, clockColor = 0xFFECFCCB, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.DM_SANS, listBg = 0xFF0E1A12, listBgAlpha = 0.28f, listText = 0xFFF7FEE7, alphaFont = LauncherFont.DM_SANS, alphaLayout = AlphabetLayout.OVAL, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.MATCHA_MIST.id, effect = WallpaperEffect.FIREFLIES, fbShape = ButtonShape.SQUIRCLE, fbColor = 0xFF84CC16, fbIconColor = 0xFF0B1906, wdRadius = 26f, wdAlpha = 0.78f)))
      add(b(CollectionBlueprint("theme_pin_quiet_luxury", "Pinterest • Quiet Luxury Atelier", "Magazine Playfair Display depth clock layered cleanly behind misty peaks with slim mono line icons.", pinterest, 0xFFE7E5E4, ClockStyle.SERIF_DISPLAY, LauncherFont.PLAYFAIR_DISPLAY, 70f, clockX = 0.5f, clockY = 0.22f, clockAlign = ListAlignment.CENTER, depth = true, depthSplit = 0.40f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.INSTRUMENT_SANS, listBgAlpha = 0.18f, bundledId = BundledWallpaper.ALPINE_MIST.id, fbShape = ButtonShape.CIRCLE, fbColor = 0xFFF5F5F4, fbIconColor = 0xFF18181B, wdRadius = 22f)))
      add(b(CollectionBlueprint("theme_pin_dark_academia", "Pinterest • Dark Academia Ink", "Charcoal parchment noir with Libre Baskerville numerals, Lora prose drawer & warm gold highlights.", pinterest, 0xFFFDE68A, ClockStyle.EDITORIAL_STACKED, LauncherFont.LIBRE_BASKERVILLE, 48f, clockX = 0.08f, clockY = 0.12f, clockColor = 0xFFFEF3C7, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.LORA, listBg = 0xFF0D0B0A, listBgAlpha = 0.44f, listText = 0xFFFEF3C7, alphaColor = 0xFFA8A29E, alphaActive = 0xFFFDE68A, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, effect = WallpaperEffect.FIREFLIES, fbShape = ButtonShape.SQUIRCLE, fbColor = 0xFFFDE68A, fbIconColor = 0xFF1C1917)))
      add(b(CollectionBlueprint("theme_pin_vapor_lavender", "Pinterest • Ethereal Lilac Dream", "Airy lavender mist gradient paired with Instrument Serif clock & gentle Albert Sans vertical list.", pinterest, 0xFFC084FC, ClockStyle.ANALOG_MINIMAL, LauncherFont.INSTRUMENT_SERIF, 34f, clockX = 0.5f, clockY = 0.14f, clockAlign = ListAlignment.CENTER, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.ALBERT_SANS, alphaLayout = AlphabetLayout.OVAL, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id, fbShape = ButtonShape.PILL, fbColor = 0xFFE9D5FF, fbIconColor = 0xFF3B0764, wdRadius = 28f)))
      add(b(CollectionBlueprint("theme_pin_noir_detox", "Pinterest • Pure Noir Digital Detox", "Zero-distraction pitch black minimalism with crisp Space Grotesk headline & JetBrains Mono A–Z index.", pinterest, 0xFFFFFFFF, ClockStyle.MINIMAL_INLINE, LauncherFont.SPACE_GROTESK, 38f, clockX = 0.07f, clockY = 0.08f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.INTER, listBg = 0xFF000000, listBgAlpha = 0.50f, alphaFont = LauncherFont.JETBRAINS_MONO, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, dimAlpha = 0.35f, fbShape = ButtonShape.CIRCLE, fbColor = 0xFFFFFFFF, fbIconColor = 0xFF000000, wdRadius = 16f, uiSurface = LauncherUiSurface.MONOLITH_NOIR)))
      add(b(CollectionBlueprint("theme_pin_limestone_calm", "Pinterest • Travertine Zen", "Warm limestone stillness with engraved Cinzel numerals, monochrome tint icons & soft borders.", pinterest, 0xFFD6D3D1, ClockStyle.SERIF_DISPLAY, LauncherFont.CINZEL, 54f, clockX = 0.5f, clockY = 0.22f, clockAlign = ListAlignment.CENTER, depth = true, depthSplit = 0.42f, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.MARCELLUS, bundledId = BundledWallpaper.ZEN_STONE.id, fbShape = ButtonShape.SQUIRCLE, fbColor = 0xFFE7E5E4, fbIconColor = 0xFF1C1917)))
      add(b(CollectionBlueprint("theme_pin_pastel_bento", "Pinterest • Pastel Paper Bento", "Daylight cream bento layout with Bricolage Grotesque character & soft sky accent cards.", pinterest, 0xFF0284C7, ClockStyle.PILL_CAPSULE, LauncherFont.BRICOLAGE_GROTESQUE, 24f, clockColor = 0xFF0F172A, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.OUTFIT, listBg = 0xFFFFFFFF, listBgAlpha = 0.48f, listText = 0xFF0F172A, alphaColor = 0xFF64748B, alphaActive = 0xFF0284C7, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, fbShape = ButtonShape.SQUIRCLE, fbColor = 0xFF0284C7, fbIconColor = 0xFFFFFFFF, wdRadius = 26f, wdAlpha = 0.88f, musicBg = 0xFFFFFFFF, musicText = 0xFF0F172A, uiSurface = LauncherUiSurface.APPLE_GLASS_BENTO)))

      // =====================================================================
      // 1. NIAGARA MINIMALIST (10 themes)
      // =====================================================================
      val niagara = "Niagara Minimal"
      add(b(CollectionBlueprint("theme_quiet_mono", "Quiet Monochrome", "Corner compact Inter clock over obsidian stone with clear A–Z bar.", niagara, 0xFFFFFFFF, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.INTER, 26f)))
      add(b(CollectionBlueprint("theme_niagara_round", "Circular Breeze", "Round-arc alphabet curve with tidal motion & translucent Manrope list.", niagara, 0xFFA5B4FC, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.MANROPE, 24f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.MANROPE, alphaLayout = AlphabetLayout.CIRCULAR, alphaFont = LauncherFont.MANROPE, alphaBgAlpha = 0.08f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id, fbShape = ButtonShape.SQUIRCLE)))
      add(b(CollectionBlueprint("theme_aurora_live", "Aurora Silk Live", "Emerald aurora motion with inline Sora clock and glowing glass dock.", niagara, 0xFF34D399, ClockStyle.MINIMAL_INLINE, LauncherFont.SORA, 34f, listFont = LauncherFont.DM_SANS, alphaFont = LauncherFont.SORA, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.AURORA_SILK.id, fbShape = ButtonShape.PILL, fbIconColor = 0xFF032219, fbEffect = VisualEffectStyle.GLOW)))
      add(b(CollectionBlueprint("theme_whisper_text", "Whisper Pure Text", "Zero icons — pure typography list floating directly on Glacial Rapids.", niagara, 0xFFBAE6FD, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.URBANIST, 24f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.URBANIST, listBgAlpha = 0.06f, bundledId = BundledWallpaper.GLACIAL_RAPIDS.id, rowHeight = 48f)))
      add(b(CollectionBlueprint("theme_left_handed_flow", "Left-Hand Flow", "Mirrored left-edge A–Z scrubber and right-aligned app labels.", niagara, 0xFFFDE68A, ClockStyle.MINIMAL_INLINE, LauncherFont.OUTFIT, 30f, clockX = 0.88f, listAlign = ListAlignment.END, alphaPos = AlphabetPosition.LEFT, alphaLayout = AlphabetLayout.OVAL, listFont = LauncherFont.OUTFIT, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id)))
      add(b(CollectionBlueprint("theme_zero_distraction", "Pure Wallpaper Focus", "No clock at all — silent monochrome wall and whisper-thin index.", niagara, 0xFFE4E4E7, ClockStyle.NONE, LauncherFont.INTER, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.GEIST, listBgAlpha = 0.05f, bundledId = BundledWallpaper.ZEN_STONE.id)))
      add(b(CollectionBlueprint("theme_midnight_plum", "Nocturne Eclipse", "Solar eclipse gradient with right-curved plum alphabet and pill capsule.", niagara, 0xFFFB7185, ClockStyle.PILL_CAPSULE, LauncherFont.PLUS_JAKARTA_SANS, 22f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.PLUS_JAKARTA_SANS, alphaLayout = AlphabetLayout.CIRCULAR, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))
      add(b(CollectionBlueprint("theme_frost_fern", "Alpine Dew", "Frosted mist mountains, Lexend clarity, and drifting snow particles.", niagara, 0xFFCBD5E1, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.LEXEND, 25f, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.LEXEND, bundledId = BundledWallpaper.ALPINE_MIST.id, effect = WallpaperEffect.SNOW)))
      add(b(CollectionBlueprint("theme_slate_centered", "Centered Meditative", "Centered app column over still topographic ink lines.", niagara, 0xFF94A3B8, ClockStyle.MINIMAL_INLINE, LauncherFont.ONEST, 32f, clockX = 0.5f, listAlign = ListAlignment.CENTER, listFont = LauncherFont.ONEST, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, alphaBgAlpha = 0.0f)))
      add(b(CollectionBlueprint("theme_amber_walk", "Dusk Walker", "Firefly dusk dunes with soft Jost lettering and thin glowing A–Z.", niagara, 0xFFF59E0B, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.JOST, 26f, listFont = LauncherFont.JOST, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, effect = WallpaperEffect.FIREFLIES, alphaGlow = true)))

      // =====================================================================
      // 2. GOOGLE PIXEL & MATERIAL YOU (10 themes)
      // =====================================================================
      val pixel = "Pixel & Material You"
      add(b(CollectionBlueprint("theme_pixel_sage", "Pixel Sage Meadow", "Matcha organic canvas, Material pill clock & soft Google Sans-inspired Figtree.", pixel, 0xFFA3E635, ClockStyle.PILL_CAPSULE, LauncherFont.FIGTREE, 24f, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.FIGTREE, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.MATCHA_MIST.id, fbShape = ButtonShape.SQUIRCLE, musicShape = ButtonShape.PILL)))
      add(b(CollectionBlueprint("theme_pixel_terracotta", "Pixel Clay Warmth", "Washi terracotta warmth with rounded Albert Sans typography.", pixel, 0xFF9A3412, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.ALBERT_SANS, 26f, clockColor = 0xFF1C1917, listBg = 0xFFF3EFE6, listBgAlpha = 0.34f, listText = 0xFF1C1917, alphaColor = 0xFF78716C, alphaActive = 0xFF9A3412, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, fbColor = 0xFF9A3412, fbIconColor = 0xFFFFFFFF, musicBg = 0xFFFAF7F2, musicText = 0xFF1C1917)))
      add(b(CollectionBlueprint("theme_pixel_sky", "Material Sky Glass", "Airy sky blue over Alpine Mist with soft pill clock and frosted card.", pixel, 0xFF60A5FA, ClockStyle.PILL_CAPSULE, LauncherFont.PLUS_JAKARTA_SANS, 23f, listFont = LauncherFont.PLUS_JAKARTA_SANS, bundledId = BundledWallpaper.ALPINE_MIST.id, dimAlpha = 0.10f, fbShape = ButtonShape.PILL, musicShape = ButtonShape.PILL)))
      add(b(CollectionBlueprint("theme_pixel_lavender", "Material Iris Mist", "Pastel lavender highlight, gentle Comfortaa lettering & oval scrubber.", pixel, 0xFFC084FC, ClockStyle.ANALOG_MINIMAL, LauncherFont.COMFORTAA, 30f, clockX = 0.5f, clockY = 0.14f, listFont = LauncherFont.NUNITO, alphaLayout = AlphabetLayout.OVAL, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))
      add(b(CollectionBlueprint("theme_pixel_sun", "At-a-Glance Amber", "Clean Pixel morning corner layout with subtle warm firefly accents.", pixel, 0xFFFBBF24, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.WORK_SANS, 26f, listFont = LauncherFont.WORK_SANS, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id, effect = WallpaperEffect.FIREFLIES)))
      add(b(CollectionBlueprint("theme_pixel_porcelain", "Pixel Porcelain", "Daylight paper surface with crisp blue-slate tones and capsule player.", pixel, 0xFF2563EB, ClockStyle.MINIMAL_INLINE, LauncherFont.DM_SANS, 34f, clockColor = 0xFF0F172A, listBg = 0xFFFFFFFF, listBgAlpha = 0.42f, listText = 0xFF0F172A, alphaColor = 0xFF475569, alphaActive = 0xFF2563EB, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF0F172A)))
      add(b(CollectionBlueprint("theme_pixel_forest", "Emerald Canopy", "Deep forest tones paired with Poppins geometry and squircle edges.", pixel, 0xFF34D399, ClockStyle.EDITORIAL_STACKED, LauncherFont.POPPINS, 42f, listFont = LauncherFont.POPPINS, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.MATCHA_MIST.id, fbShape = ButtonShape.SQUIRCLE)))
      add(b(CollectionBlueprint("theme_pixel_rose", "Coral Blossom", "Soft rose accent on obsidian night with Instrument Sans body.", pixel, 0xFFF43F5E, ClockStyle.DUAL_TONE_HERO, LauncherFont.INSTRUMENT_SANS, 44f, clockX = 0.5f, clockY = 0.16f, listFont = LauncherFont.INSTRUMENT_SANS, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))
      add(b(CollectionBlueprint("theme_pixel_indigo", "Deep Indigo Orbit", "Tidal ring motion with Google-clean Inter & monochrome-circle icons.", pixel, 0xFF818CF8, ClockStyle.ORBIT_RING, LauncherFont.INTER, 32f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.INTER, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id)))
      add(b(CollectionBlueprint("theme_pixel_stone", "Pebble Contrast", "Muted taupe & stone hues paired with Cabin typography & rain particles.", pixel, 0xFFE7E5E4, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.CABIN, 26f, listFont = LauncherFont.CABIN, bundledId = BundledWallpaper.ZEN_STONE.id, effect = WallpaperEffect.RAIN)))

      // =====================================================================
      // 3. NOTHING OS & INDUSTRIAL MONO (10 themes)
      // =====================================================================
      val nothing = "Nothing OS & Tech"
      add(b(CollectionBlueprint("theme_nothing_dot", "Nothing Dot Classic", "Dot-matrix clock, stark black canvas, crimson signal red & pixel icons.", nothing, 0xFFEF4444, ClockStyle.DOT_MATRIX, LauncherFont.DOT_GOTHIC_16, 40f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.SHARE_TECH_MONO, alphaFont = LauncherFont.JETBRAINS_MONO, alphaGlow = true, alphaBgAlpha = 0.25f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, dimAlpha = 0.25f)))
      add(b(CollectionBlueprint("theme_nothing_bone", "Nothing White Glyph", "Pure alabaster hardware theme with dot clock & red focus dot.", nothing, 0xFFDC2626, ClockStyle.DOT_MATRIX, LauncherFont.SILKSCREEN, 36f, clockColor = 0xFF18181B, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.IBM_PLEX_MONO, listBg = 0xFFECECE6, listBgAlpha = 0.36f, listText = 0xFF111214, alphaColor = 0xFF52525B, alphaActive = 0xFFDC2626, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF111214)))
      add(b(CollectionBlueprint("theme_nothing_radar", "Radar Telemetry", "Rotating orbit clock + JetBrains Mono terminal list & 24h precision.", nothing, 0xFFFFFFFF, ClockStyle.ORBIT_RING, LauncherFont.JETBRAINS_MONO, 34f, clockX = 0.5f, clockY = 0.18f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.JETBRAINS_MONO, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id, dimAlpha = 0.18f)))
      add(b(CollectionBlueprint("theme_tokyo_topo", "Tokyo Ink", "Topographic ink contours paired with Space Mono capsule clock.", nothing, 0xFFE4E4E7, ClockStyle.PILL_CAPSULE, LauncherFont.SPACE_MONO, 22f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.SPACE_MONO, alphaFont = LauncherFont.SPACE_MONO, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, fbShape = ButtonShape.SQUIRCLE, fbColor = 0xFF27272A, fbIconColor = 0xFFFFFFFF, fbEffect = VisualEffectStyle.RING)))
      add(b(CollectionBlueprint("theme_industrial_blueprint", "Hardware Blueprint", "Cyan schematic lines, technical mono readout & diamond geometry.", nothing, 0xFF22D3EE, ClockStyle.MONO_TECHNICAL, LauncherFont.FIRA_CODE, 36f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.FIRA_CODE, alphaShape = ButtonShape.DIAMOND, alphaGlow = true, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, fbShape = ButtonShape.DIAMOND)))
      add(b(CollectionBlueprint("theme_minimal_analog_dial", "Industrial Dial", "Clean analog precision dial paired with IBM Plex Mono drawer.", nothing, 0xFFF4F4F5, ClockStyle.ANALOG_MINIMAL, LauncherFont.IBM_PLEX_MONO, 34f, clockX = 0.5f, clockY = 0.15f, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.IBM_PLEX_MONO, bundledId = BundledWallpaper.ZEN_STONE.id, dimAlpha = 0.15f)))
      add(b(CollectionBlueprint("theme_hollow_wireframe", "Wireframe Spec", "Hollow outlined numerals with Rajdhani HUD sans & square capsule.", nothing, 0xFF38BDF8, ClockStyle.OUTLINE_HOLLOW, LauncherFont.SYNE, 56f, clockX = 0.5f, clockY = 0.18f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.RAJDHANI, listAnim = ListAnimation.SLIDE_FROM_EDGE, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id)))
      add(b(CollectionBlueprint("theme_glyph_strip", "Glyph Strip", "Left-edge vertical telemetry clock with crisp pixelated icons.", nothing, 0xFFEF4444, ClockStyle.VERTICAL_RAIL, LauncherFont.SPACE_MONO, 36f, clockX = 0.08f, clockY = 0.18f, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.OVERPASS_MONO, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id)))
      add(b(CollectionBlueprint("theme_tachometer", "Carbon Tachometer", "Condensed Teko precision paired with monochrome-tinted app list.", nothing, 0xFFF59E0B, ClockStyle.MONO_TECHNICAL, LauncherFont.TEKO, 46f, use24h = true, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.BARLOW, bundledId = BundledWallpaper.ZEN_STONE.id, dimAlpha = 0.22f)))
      add(b(CollectionBlueprint("theme_nothing_redline", "Redline Matte", "Stealth matte obsidian with razor red accent and rapid snap transitions.", nothing, 0xFFDC2626, ClockStyle.SWISS_SPLIT, LauncherFont.CHAKRA_PETCH, 32f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.CHAKRA_PETCH, listAnim = ListAnimation.NONE, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, dimAlpha = 0.30f)))

      // =====================================================================
      // 4. SWISS INTERNATIONAL TYPOGRAPHY (10 themes)
      // =====================================================================
      val swiss = "Swiss Typography"
      add(b(CollectionBlueprint("theme_swiss_paper", "Swiss Daylight", "Off-white grid surface with sharp ink and Swiss Split numerals.", swiss, 0xFF18181B, ClockStyle.SWISS_SPLIT, LauncherFont.INTER, 30f, clockColor = 0xFF18181B, iconStyle = AppIconStyle.OUTLINE_MONO, listBg = 0xFFECECE6, listBgAlpha = 0.28f, listText = 0xFF111214, alphaColor = 0xFF52525B, alphaActive = 0xFF111214, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, fbColor = 0xFF18181B, fbIconColor = 0xFFFAFAFA, fbEffect = VisualEffectStyle.NONE, musicBg = 0xFFFFFFFF, musicText = 0xFF18181B)))
      add(b(CollectionBlueprint("theme_swiss_railway", "Zurich Station Dial", "Iconic Swiss railway analog watch with red second hand sweep.", swiss, 0xFFDC2626, ClockStyle.ANALOG_SWISS_RAILWAY, LauncherFont.INTER, 36f, clockX = 0.5f, clockY = 0.14f, clockColor = 0xFF18181B, iconStyle = AppIconStyle.TEXT_ONLY, listBg = 0xFFECECE6, listBgAlpha = 0.30f, listText = 0xFF111214, alphaColor = 0xFF52525B, alphaActive = 0xFFDC2626, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF111214)))
      add(b(CollectionBlueprint("theme_klein_blue", "International Klein", "Bold Archivo Black poster clock with Klein-blue energy on white paper.", swiss, 0xFF1D4ED8, ClockStyle.EDITORIAL_STACKED, LauncherFont.ARCHIVO_BLACK, 52f, clockColor = 0xFF1D4ED8, iconStyle = AppIconStyle.OUTLINE_MONO, listBg = 0xFFF8FAFC, listBgAlpha = 0.38f, listText = 0xFF0F172A, alphaColor = 0xFF334155, alphaActive = 0xFF1D4ED8, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF0F172A)))
      add(b(CollectionBlueprint("theme_helvetica_grid", "Basler Grotesk", "Asymmetric vertical margin rail clock on deep charcoal.", swiss, 0xFFFAFAFA, ClockStyle.VERTICAL_RAIL, LauncherFont.KARLA, 42f, clockX = 0.08f, clockY = 0.16f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.KARLA, bundledId = BundledWallpaper.ZEN_STONE.id, dimAlpha = 0.25f)))
      add(b(CollectionBlueprint("theme_signal_red_noir", "Signal Noir", "Brutalist Anton numerals with stark crimson accents on pitch black.", swiss, 0xFFEF4444, ClockStyle.DUAL_TONE_HERO, LauncherFont.ANTON, 58f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.BARLOW, listBgAlpha = 0.45f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, dimAlpha = 0.35f)))
      add(b(CollectionBlueprint("theme_bauhaus_primary", "Bauhaus Tri-Grid", "Constructivist Bebas Neue stack with bold geometric squircle dock.", swiss, 0xFFF59E0B, ClockStyle.EDITORIAL_STACKED, LauncherFont.BEBAS_NEUE, 54f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.JOST, listBg = 0xFF09090B, listBgAlpha = 0.28f, bundledId = BundledWallpaper.ZEN_STONE.id, fbShape = ButtonShape.SQUIRCLE)))
      add(b(CollectionBlueprint("theme_geneva_split", "Geneva Split 24H", "Precision 24-hour Swiss Split in Lato over clean Alpine stone.", swiss, 0xFF38BDF8, ClockStyle.SWISS_SPLIT, LauncherFont.LATO, 34f, use24h = true, listFont = LauncherFont.LATO, bundledId = BundledWallpaper.ALPINE_MIST.id)))
      add(b(CollectionBlueprint("theme_oswald_poster", "Kunsthalle Poster", "Tall condensed Oswald display in stark contrast outline style.", swiss, 0xFFFFFFFF, ClockStyle.OUTLINE_HOLLOW, LauncherFont.OSWALD, 64f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.OSWALD, bundledId = BundledWallpaper.GLACIAL_RAPIDS.id, dimAlpha = 0.18f)))
      add(b(CollectionBlueprint("theme_word_swiss", "Typographic Prose", "Pure spelled-out English Word Clock in clean Roboto over daylight.", swiss, 0xFF18181B, ClockStyle.WORD_CLOCK, LauncherFont.ROBOTO, 34f, clockX = 0.08f, clockY = 0.14f, clockColor = 0xFF18181B, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.ROBOTO, listBg = 0xFFECECE6, listBgAlpha = 0.35f, listText = 0xFF111214, alphaColor = 0xFF52525B, alphaActive = 0xFF18181B, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF18181B)))
      add(b(CollectionBlueprint("theme_brutalist_slab", "Brutal Slab", "Heavy Arvo slab numerals paired with zero-nonsense vertical drawer.", swiss, 0xFFE2E8F0, ClockStyle.DUAL_TONE_HERO, LauncherFont.ARVO, 46f, clockX = 0.5f, clockY = 0.18f, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.MULISH, bundledId = BundledWallpaper.ZEN_STONE.id, dimAlpha = 0.28f)))

      // =====================================================================
      // 5. EDITORIAL DEPTH & MAGAZINE (10 themes)
      // =====================================================================
      val editorial = "Editorial Depth"
      add(b(CollectionBlueprint("theme_depth_horizon", "Depth Horizon", "Mountain peak overlap with Playfair Display over Alpine Mist.", editorial, 0xFF93C5FD, ClockStyle.SERIF_DISPLAY, LauncherFont.PLAYFAIR_DISPLAY, 68f, clockX = 0.5f, clockY = 0.22f, clockColor = 0xFFEFF6FF, depth = true, depthSplit = 0.38f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.DM_SANS, alphaLayout = AlphabetLayout.OVAL, bundledId = BundledWallpaper.ALPINE_MIST.id, effect = WallpaperEffect.SNOW, fbEffect = VisualEffectStyle.RING, musicShape = ButtonShape.PILL)))
      add(b(CollectionBlueprint("theme_vogue_bodoni", "Bodoni Cover Vol.IV", "High-fashion Bodoni Moda layered behind Zen Monolith ridge.", editorial, 0xFFFDE68A, ClockStyle.SERIF_DISPLAY, LauncherFont.BODONI_MODA, 74f, clockX = 0.5f, clockY = 0.24f, clockColor = 0xFFFFFBEB, depth = true, depthSplit = 0.42f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.INSTRUMENT_SERIF, bundledId = BundledWallpaper.ZEN_STONE.id)))
      add(b(CollectionBlueprint("theme_kinfolk_sand", "Kinfolk Dune Edition", "Organic DM Serif Display layered behind Obsidian Dunes horizon.", editorial, 0xFFF59E0B, ClockStyle.SERIF_DISPLAY, LauncherFont.DM_SERIF_DISPLAY, 68f, clockX = 0.5f, clockY = 0.30f, clockColor = 0xFFFEF3C7, depth = true, depthSplit = 0.56f, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.LORA, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, effect = WallpaperEffect.FIREFLIES)))
      add(b(CollectionBlueprint("theme_glacial_cormorant", "Glacial Monograph", "Tall poetic Cormorant Garamond layered behind ice rapids peak.", editorial, 0xFF7DD3FC, ClockStyle.SERIF_DISPLAY, LauncherFont.CORMORANT_GARAMOND, 72f, clockX = 0.5f, clockY = 0.26f, clockColor = 0xFFF0F9FF, depth = true, depthSplit = 0.48f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.CORMORANT_GARAMOND, bundledId = BundledWallpaper.GLACIAL_RAPIDS.id)))
      add(b(CollectionBlueprint("theme_abril_nocturne", "Abril Midnight Issue", "Bold Abril Fatface cover typography over nocturnal gradient.", editorial, 0xFFF472B6, ClockStyle.SERIF_DISPLAY, LauncherFont.ABRIL_FATFACE, 64f, clockX = 0.5f, clockY = 0.18f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.SPECTRAL, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))
      add(b(CollectionBlueprint("theme_cinzel_roman", "Roman Stone Archive", "Inscribed Cinzel capitals anchored behind stone summit.", editorial, 0xFFE5E7EB, ClockStyle.SERIF_DISPLAY, LauncherFont.CINZEL, 58f, clockX = 0.5f, clockY = 0.24f, depth = true, depthSplit = 0.42f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.MARCELLUS, bundledId = BundledWallpaper.ZEN_STONE.id)))
      add(b(CollectionBlueprint("theme_fraunces_soft", "Fraunces Sunday", "Soft variable Fraunces serif over warm sandstone editorial canvas.", editorial, 0xFF9A3412, ClockStyle.SERIF_DISPLAY, LauncherFont.FRAUNCES, 60f, clockX = 0.5f, clockY = 0.18f, clockColor = 0xFF292524, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.CRIMSON_PRO, listBg = 0xFFF3EFE6, listBgAlpha = 0.35f, listText = 0xFF1C1917, alphaColor = 0xFF78716C, alphaActive = 0xFF9A3412, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, musicBg = 0xFFFAF7F2, musicText = 0xFF1C1917)))
      add(b(CollectionBlueprint("theme_baskerville_press", "Broadsheet Press", "Classic Libre Baskerville front-page layout with crisp rules.", editorial, 0xFFE4E4E7, ClockStyle.EDITORIAL_STACKED, LauncherFont.LIBRE_BASKERVILLE, 48f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.SOURCE_SERIF_4, bundledId = BundledWallpaper.ALPINE_MIST.id, dimAlpha = 0.22f)))
      add(b(CollectionBlueprint("theme_prata_runway", "Runway Prata", "Razor-thin high-contrast Prata numerals with curved oval A–Z.", editorial, 0xFFF9A8D4, ClockStyle.SERIF_DISPLAY, LauncherFont.PRATA, 66f, clockX = 0.5f, clockY = 0.20f, alphaLayout = AlphabetLayout.OVAL, listFont = LauncherFont.PT_SERIF, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id)))
      add(b(CollectionBlueprint("theme_yeseva_gallery", "Gallery Yeseva", "Sculptural Yeseva One layered behind sunlit obsidian ridge.", editorial, 0xFFFCD34D, ClockStyle.DUAL_TONE_HERO, LauncherFont.YESEVA_ONE, 58f, clockX = 0.5f, clockY = 0.28f, depth = true, depthSplit = 0.54f, listFont = LauncherFont.EB_GARAMOND, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id)))

      // =====================================================================
      // 6. JAPANESE WABI-SABI & ZEN (10 themes)
      // =====================================================================
      val wabi = "Wabi-Sabi & Zen"
      add(b(CollectionBlueprint("theme_wabi_matcha", "Kyoto Matcha Mist", "Earthy moss canvas, analog calm clock & quiet circular icons.", wabi, 0xFFA3E635, ClockStyle.ANALOG_MINIMAL, LauncherFont.MARCELLUS, 34f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.CORMORANT_GARAMOND, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.MATCHA_MIST.id, alphaLayout = AlphabetLayout.OVAL)))
      add(b(CollectionBlueprint("theme_washi_paper", "Raw Washi Linen", "Unbleached handmade washi paper with subtle charcoal calligraphy.", wabi, 0xFF57534E, ClockStyle.WORD_CLOCK, LauncherFont.EB_GARAMOND, 32f, clockX = 0.08f, clockY = 0.12f, clockColor = 0xFF292524, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.EB_GARAMOND, listBg = 0xFFF3EFE6, listBgAlpha = 0.30f, listText = 0xFF1C1917, alphaColor = 0xFF78716C, alphaActive = 0xFF44403C, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, musicBg = 0xFFF7F4EC, musicText = 0xFF1C1917)))
      add(b(CollectionBlueprint("theme_bamboo_rain", "Bamboo Night Rain", "Drifting night rain over dark moss with gentle Instrument Serif.", wabi, 0xFF6EE7B7, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.INSTRUMENT_SERIF, 28f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.INSTRUMENT_SERIF, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.MATCHA_MIST.id, effect = WallpaperEffect.RAIN)))
      add(b(CollectionBlueprint("theme_obsidian_amber", "Obsidian Dunes", "Warm ember amber against volcanic sand with round arc A–Z.", wabi, 0xFFF59E0B, ClockStyle.MINIMAL_INLINE, LauncherFont.OUTFIT, 44f, iconStyle = AppIconStyle.MONOCHROME_TINT, alphaLayout = AlphabetLayout.CIRCULAR, alphaFont = LauncherFont.SPACE_GROTESK, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, effect = WallpaperEffect.FIREFLIES)))
      add(b(CollectionBlueprint("theme_kintsugi_gold", "Kintsugi Gold Seam", "Deep lacquer obsidian veined with warm gold Spectral serif.", wabi, 0xFFFBBF24, ClockStyle.VERTICAL_RAIL, LauncherFont.SPECTRAL, 38f, clockColor = 0xFFFDE68A, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.SPECTRAL, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id)))
      add(b(CollectionBlueprint("theme_zen_sand_garden", "Karesansui Stone", "Raked sand stillness over Zen Monolith with soft Crimson Pro.", wabi, 0xFFD6D3D1, ClockStyle.ANALOG_MINIMAL, LauncherFont.CRIMSON_PRO, 32f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.CRIMSON_PRO, bundledId = BundledWallpaper.ZEN_STONE.id)))
      add(b(CollectionBlueprint("theme_tea_ceremony", "Hojicha Evening", "Roasted tea browns with calm Lora poetry and subtle drifting bubbles.", wabi, 0xFFFDBA74, ClockStyle.MINIMAL_INLINE, LauncherFont.LORA, 36f, listFont = LauncherFont.LORA, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id, effect = WallpaperEffect.BUBBLES)))
      add(b(CollectionBlueprint("theme_mist_valley", "Hakone Mist", "Cool morning alpine fog with airy Merriweather text.", wabi, 0xFF93C5FD, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.MERRIWEATHER, 24f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.MERRIWEATHER, bundledId = BundledWallpaper.ALPINE_MIST.id, effect = WallpaperEffect.SNOW)))
      add(b(CollectionBlueprint("theme_clay_kiln", "Terracotta Kiln", "Earthy kiln clay accent on textured warm sandstone.", wabi, 0xFFB45309, ClockStyle.PILL_CAPSULE, LauncherFont.BITTER, 22f, clockColor = 0xFF451A03, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.BITTER, listBg = 0xFFF3EFE6, listBgAlpha = 0.34f, listText = 0xFF292524, alphaColor = 0xFF78716C, alphaActive = 0xFFB45309, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, musicBg = 0xFFFDF8F2, musicText = 0xFF292524)))
      add(b(CollectionBlueprint("theme_silent_pond", "Furuike Pond", "Drifting fireflies over still emerald silk with hidden icon clutter.", wabi, 0xFF34D399, ClockStyle.WORD_CLOCK, LauncherFont.SOURCE_SERIF_4, 30f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.SOURCE_SERIF_4, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.AURORA_SILK.id, effect = WallpaperEffect.FIREFLIES)))

      // =====================================================================
      // 7. BENTO & FROSTED GLASS (10 themes)
      // =====================================================================
      val bento = "Bento Glass"
      add(b(CollectionBlueprint("theme_bento_obsidian", "Bento Dark Glass", "Crisp translucent glass modules floating over obsidian dunes.", bento, 0xFF38BDF8, ClockStyle.PILL_CAPSULE, LauncherFont.PLUS_JAKARTA_SANS, 24f, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.PLUS_JAKARTA_SANS, listBgAlpha = 0.32f, alphaBgAlpha = 0.24f, alphaGlow = true, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, fbShape = ButtonShape.SQUIRCLE, musicShape = ButtonShape.SQUIRCLE)))
      add(b(CollectionBlueprint("theme_bento_cream", "Bento Latte Card", "Warm cream cards with high-legibility dark ink & squircle tiles.", bento, 0xFF7C2D12, ClockStyle.PILL_CAPSULE, LauncherFont.OUTFIT, 24f, clockColor = 0xFF1C1917, listFont = LauncherFont.OUTFIT, listBg = 0xFFFAF7F2, listBgAlpha = 0.55f, listText = 0xFF1C1917, alphaColor = 0xFF78716C, alphaActive = 0xFF7C2D12, alphaBg = 0xFFFAF7F2, alphaBgAlpha = 0.45f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, fbShape = ButtonShape.SQUIRCLE, musicBg = 0xFFFFFFFF, musicText = 0xFF1C1917)))
      add(b(CollectionBlueprint("theme_bento_frost_ice", "Nordic Frosted", "Glacial glass backdrop behind clean Bricolage Grotesque typography.", bento, 0xFF7DD3FC, ClockStyle.DUAL_TONE_HERO, LauncherFont.BRICOLAGE_GROTESQUE, 46f, clockX = 0.5f, clockY = 0.16f, listFont = LauncherFont.BRICOLAGE_GROTESQUE, listBgAlpha = 0.28f, alphaBgAlpha = 0.18f, bundledId = BundledWallpaper.GLACIAL_RAPIDS.id, fbShape = ButtonShape.SQUIRCLE)))
      add(b(CollectionBlueprint("theme_bento_tidal", "Oceanic Module", "Tidal blue rings with rounded pill index bar & floating dock.", bento, 0xFF60A5FA, ClockStyle.ORBIT_RING, LauncherFont.URBANIST, 34f, clockX = 0.5f, clockY = 0.15f, listFont = LauncherFont.URBANIST, alphaLayout = AlphabetLayout.OVAL, alphaBgAlpha = 0.22f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id)))
      add(b(CollectionBlueprint("theme_bento_mint", "Mint Modular", "Emerald glass tint with Manrope UI and gentle drifting bubbles.", bento, 0xFF34D399, ClockStyle.MINIMAL_INLINE, LauncherFont.MANROPE, 34f, listFont = LauncherFont.MANROPE, listBg = 0xFF062019, listBgAlpha = 0.34f, alphaBg = 0xFF062019, alphaBgAlpha = 0.28f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.AURORA_SILK.id, effect = WallpaperEffect.BUBBLES)))
      add(b(CollectionBlueprint("theme_bento_velvet", "Velvet Plum Card", "Deep plum glass panels with Unbounded modern geometric headers.", bento, 0xFFE879F9, ClockStyle.PILL_CAPSULE, LauncherFont.UNBOUNDED, 22f, listFont = LauncherFont.NUNITO, listBg = 0xFF1E0B26, listBgAlpha = 0.36f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))
      add(b(CollectionBlueprint("theme_bento_graphite", "Graphite Studio", "Sleek graphite surface cards with Geist clarity & scale-pop drawer.", bento, 0xFFA1A1AA, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.GEIST, 26f, listFont = LauncherFont.GEIST, listAnim = ListAnimation.SCALE_POP, listBg = 0xFF18181B, listBgAlpha = 0.42f, alphaBgAlpha = 0.30f, bundledId = BundledWallpaper.ZEN_STONE.id)))
      add(b(CollectionBlueprint("theme_bento_honey", "Amber Glassware", "Translucent honey accents over warm nocturnal gradient mesh.", bento, 0xFFF59E0B, ClockStyle.EDITORIAL_STACKED, LauncherFont.RUBIK, 44f, listFont = LauncherFont.RUBIK, listBg = 0xFF1C120B, listBgAlpha = 0.32f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id)))
      add(b(CollectionBlueprint("theme_bento_quartz", "Rose Quartz Matte", "Soft dusty-rose highlights on daylight paper modules.", bento, 0xFFE11D48, ClockStyle.PILL_CAPSULE, LauncherFont.JOSEFIN_SANS, 24f, clockColor = 0xFF18181B, listFont = LauncherFont.QUICKSAND, listBg = 0xFFFFFFFF, listBgAlpha = 0.46f, listText = 0xFF18181B, alphaColor = 0xFF64748B, alphaActive = 0xFFE11D48, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF18181B)))
      add(b(CollectionBlueprint("theme_bento_cobalt", "Cobalt Blueprint", "Crisp royal cobalt cards with Prompt geometric display.", bento, 0xFF3B82F6, ClockStyle.SWISS_SPLIT, LauncherFont.PROMPT, 32f, listFont = LauncherFont.PROMPT, listBg = 0xFF0B1528, listBgAlpha = 0.36f, alphaBgAlpha = 0.25f, alphaGlow = true, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id)))

      // =====================================================================
      // 8. RETRO ARCADE, TERMINAL & CASSETTE (10 themes)
      // =====================================================================
      val retro = "Retro & Terminal"
      add(b(CollectionBlueprint("theme_phosphor_crt", "Green CRT Terminal", "Classic phosphor green VT323 terminal aesthetic on pure obsidian.", retro, 0xFF4ADE80, ClockStyle.MONO_TECHNICAL, LauncherFont.VT323, 46f, use24h = true, clockColor = 0xFF4ADE80, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.VT323, listText = 0xFF4ADE80, listBgAlpha = 0.48f, alphaFont = LauncherFont.VT323, alphaColor = 0xFF22C55E, alphaActive = 0xFF86EFAC, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, dimAlpha = 0.25f, fbShape = ButtonShape.DIAMOND, fbIconColor = 0xFF022C22, musicText = 0xFF4ADE80)))
      add(b(CollectionBlueprint("theme_amber_vcr", "Amber VCR 1984", "Warm amber monochrome monitor with Cousine & monospace scanlines.", retro, 0xFFF59E0B, ClockStyle.DOT_MATRIX, LauncherFont.SHARE_TECH_MONO, 42f, use24h = true, clockColor = 0xFFFBBF24, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.COUSINE, listText = 0xFFFDE68A, listBg = 0xFF1A1105, listBgAlpha = 0.40f, alphaActive = 0xFFF59E0B, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id)))
      add(b(CollectionBlueprint("theme_8bit_arcade", "8-Bit Cartridge", "Playful Press Start 2P bitmap arcade vibes & pop animations.", retro, 0xFFF43F5E, ClockStyle.DOT_MATRIX, LauncherFont.PRESS_START_2P, 30f, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.SILKSCREEN, listAnim = ListAnimation.SCALE_POP, alphaFont = LauncherFont.SILKSCREEN, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SYNTH_HORIZON.id)))
      add(b(CollectionBlueprint("theme_cassette_deck", "Cassette Futurism", "Tape-deck typography paired with Silkscreen & warm amber buttons.", retro, 0xFFFB923C, ClockStyle.PILL_CAPSULE, LauncherFont.OVERPASS_MONO, 24f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.IBM_PLEX_MONO, alphaLayout = AlphabetLayout.OVAL, bundledId = BundledWallpaper.ZEN_STONE.id, dimAlpha = 0.20f, fbShape = ButtonShape.SQUIRCLE)))
      add(b(CollectionBlueprint("theme_righteous_70s", "70s Vinyl Lounge", "Warm mustard & groove Righteous lettering over nocturnal mesh.", retro, 0xFFFBBF24, ClockStyle.DUAL_TONE_HERO, LauncherFont.RIGHTEOUS, 52f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.KANIT, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id, musicShape = ButtonShape.PILL)))
      add(b(CollectionBlueprint("theme_mac_system1", "Macintosh Classic", "Retro black-on-cream crisp grid inspired by early personal desktops.", retro, 0xFF18181B, ClockStyle.DOT_MATRIX, LauncherFont.SILKSCREEN, 34f, clockColor = 0xFF18181B, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.COUSINE, listBg = 0xFFECECE6, listBgAlpha = 0.45f, listText = 0xFF111214, alphaColor = 0xFF3F3F46, alphaActive = 0xFF000000, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, fbShape = ButtonShape.SQUIRCLE, musicBg = 0xFFFFFFFF, musicText = 0xFF111214)))
      add(b(CollectionBlueprint("theme_msdos_prompt", "Command Prompt >_", "High-speed source-code terminal drawer with instant zero-delay open.", retro, 0xFF38BDF8, ClockStyle.MONO_TECHNICAL, LauncherFont.SOURCE_CODE_PRO, 38f, use24h = true, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.SOURCE_CODE_PRO, listAnim = ListAnimation.NONE, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, dimAlpha = 0.25f)))
      add(b(CollectionBlueprint("theme_bungee_marquee", "Arcade Marquee", "Blocky Bungee headers paired with neon cyan pop-in app list.", retro, 0xFF22D3EE, ClockStyle.EDITORIAL_STACKED, LauncherFont.BUNGEE, 44f, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.INCONSOLATA, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id)))
      add(b(CollectionBlueprint("theme_fjalla_tape", "Walkman Orange", "Iconic metallic gray & orange Fjalla One cassette label.", retro, 0xFFEA580C, ClockStyle.SWISS_SPLIT, LauncherFont.FJALLA_ONE, 36f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.ROBOTO_MONO, bundledId = BundledWallpaper.ZEN_STONE.id, fbShape = ButtonShape.PILL)))
      add(b(CollectionBlueprint("theme_russo_cockpit", "80s Space Shuttle", "Bold Russo One cockpit instruments with 24h orbital clock.", retro, 0xFFE2E8F0, ClockStyle.ORBIT_RING, LauncherFont.RUSSO_ONE, 36f, clockX = 0.5f, clockY = 0.16f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.EXO_2, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id)))

      // =====================================================================
      // 9. SYNTHWAVE & CYBERPUNK HUD (10 themes)
      // =====================================================================
      val cyber = "Synthwave & Cyber"
      add(b(CollectionBlueprint("theme_synth_outrun", "Outrun 1986", "Electric magenta horizon grid with Audiowide display & curved index.", cyber, 0xFFFF2A85, ClockStyle.OUTLINE_HOLLOW, LauncherFont.AUDIOWIDE, 48f, clockX = 0.5f, clockY = 0.16f, clockColor = 0xFFFF6EC7, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.EXO_2, alphaLayout = AlphabetLayout.CIRCULAR, alphaActive = 0xFF00F0FF, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SYNTH_HORIZON.id, fbEffect = VisualEffectStyle.GLOW)))
      add(b(CollectionBlueprint("theme_cyber_netrunner", "Netrunner HUD", "Acid cyan tactical telemetry with Share Tech Mono & diamond trigger.", cyber, 0xFF22D3EE, ClockStyle.ORBIT_RING, LauncherFont.ORBITRON, 34f, clockX = 0.5f, clockY = 0.15f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.SHARE_TECH_MONO, alphaGlow = true, alphaShape = ButtonShape.DIAMOND, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, fbShape = ButtonShape.DIAMOND, fbEffect = VisualEffectStyle.GLOW)))
      add(b(CollectionBlueprint("theme_toxic_acid", "Acid Matrix", "Electric lime highlights on cyber grid with Chakra Petch HUD.", cyber, 0xFF39FF14, ClockStyle.MONO_TECHNICAL, LauncherFont.CHAKRA_PETCH, 40f, use24h = true, clockColor = 0xFF39FF14, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.CHAKRA_PETCH, listText = 0xFFDCFCE7, alphaActive = 0xFF39FF14, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, fbIconColor = 0xFF052E16)))
      add(b(CollectionBlueprint("theme_michroma_hyper", "Hyperdrive Chrome", "Ultra-wide Michroma futuristic chrome over eclipse background.", cyber, 0xFF818CF8, ClockStyle.DUAL_TONE_HERO, LauncherFont.MICHROMA, 34f, clockX = 0.5f, clockY = 0.16f, listFont = LauncherFont.SYNCOPATE, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))
      add(b(CollectionBlueprint("theme_laser_rain", "Neon Rain Alley", "Cyberpunk night rain falling over deep purple synth horizon.", cyber, 0xFF00F0FF, ClockStyle.VERTICAL_RAIL, LauncherFont.RAJDHANI, 42f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.RAJDHANI, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SYNTH_HORIZON.id, effect = WallpaperEffect.RAIN)))
      add(b(CollectionBlueprint("theme_katana_red", "Ronin Cyber Crimson", "Stark red katana slice against dark topographic grid.", cyber, 0xFFF43F5E, ClockStyle.SWISS_SPLIT, LauncherFont.UNBOUNDED, 30f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.SPACE_GROTESK, listAnim = ListAnimation.SLIDE_FROM_EDGE, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, dimAlpha = 0.22f)))
      add(b(CollectionBlueprint("theme_aurora_cyber", "Bioluminescent Net", "Glowing teal aurora with Orbitron numerals and translucent wave.", cyber, 0xFF2DD4BF, ClockStyle.PILL_CAPSULE, LauncherFont.ORBITRON, 24f, listFont = LauncherFont.EXO_2, alphaLayout = AlphabetLayout.OVAL, alphaGlow = true, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.AURORA_SILK.id)))
      add(b(CollectionBlueprint("theme_miami_sunset", "Laser Sunset 89", "Warm coral & violet glow with Syncopate wide titles.", cyber, 0xFFFB7185, ClockStyle.MINIMAL_INLINE, LauncherFont.SYNCOPATE, 30f, listFont = LauncherFont.SORA, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SYNTH_HORIZON.id)))
      add(b(CollectionBlueprint("theme_orbital_shield", "Orbital Defense", "Rotating orbital radar clock with firefly telemetry particles.", cyber, 0xFF38BDF8, ClockStyle.ORBIT_RING, LauncherFont.AUDIOWIDE, 32f, clockX = 0.5f, clockY = 0.16f, use24h = true, listFont = LauncherFont.JETBRAINS_MONO, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id, effect = WallpaperEffect.FIREFLIES)))
      add(b(CollectionBlueprint("theme_glitch_dot", "Glitch Dot Matrix", "DotGothic16 matrix numbers & retro pixel app glyphs.", cyber, 0xFFE879F9, ClockStyle.DOT_MATRIX, LauncherFont.DOT_GOTHIC_16, 40f, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.ROBOTO_MONO, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))

      // =====================================================================
      // 10. SKETCHBOOK, DOODLED & PLAYFUL INDIE (10 themes)
      // =====================================================================
      val sketch = "Sketch & Doodle"
      add(b(CollectionBlueprint("theme_notebook_doodle", "Doodle Sketchbook", "Hand-drawn Canvas sketch icons, Caveat writing & cream paper.", sketch, 0xFF2563EB, ClockStyle.MINIMAL_INLINE, LauncherFont.CAVEAT, 44f, clockColor = 0xFF1E293B, iconStyle = AppIconStyle.DOODLED, listFont = LauncherFont.PATRICK_HAND, listBg = 0xFFF3EFE6, listBgAlpha = 0.36f, listText = 0xFF1E293B, alphaFont = LauncherFont.CAVEAT, alphaColor = 0xFF475569, alphaActive = 0xFF2563EB, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, fbShape = ButtonShape.SQUIRCLE, musicBg = 0xFFFFFFFF, musicText = 0xFF1E293B)))
      add(b(CollectionBlueprint("theme_chalkboard_sketch", "Midnight Chalkboard", "White chalk doodles and Indie Flower script on slate charcoal.", sketch, 0xFFFDE68A, ClockStyle.MINIMAL_INLINE, LauncherFont.INDIE_FLOWER, 42f, iconStyle = AppIconStyle.DOODLED, listFont = LauncherFont.INDIE_FLOWER, alphaFont = LauncherFont.CAVEAT, bundledId = BundledWallpaper.ZEN_STONE.id, dimAlpha = 0.30f)))
      add(b(CollectionBlueprint("theme_architect_draft", "Architect Blueprint", "Drafting pen Architects Daughter font + crisp line-art doodles.", sketch, 0xFF60A5FA, ClockStyle.MONO_TECHNICAL, LauncherFont.ARCHITECTS_DAUGHTER, 38f, iconStyle = AppIconStyle.DOODLED, listFont = LauncherFont.ARCHITECTS_DAUGHTER, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id)))
      add(b(CollectionBlueprint("theme_marker_zine", "Punk Zine Marker", "Bold Permanent Marker titles with scale-pop animations & doodles.", sketch, 0xFFFB7185, ClockStyle.EDITORIAL_STACKED, LauncherFont.PERMANENT_MARKER, 44f, iconStyle = AppIconStyle.DOODLED, listFont = LauncherFont.KALAM, listAnim = ListAnimation.SCALE_POP, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id)))
      add(b(CollectionBlueprint("theme_lilita_bubble", "Bubblegum Pop", "Friendly Lilita One display with drifting bubbles and round arc A–Z.", sketch, 0xFFF472B6, ClockStyle.PILL_CAPSULE, LauncherFont.LILITA_ONE, 28f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.QUICKSAND, alphaLayout = AlphabetLayout.CIRCULAR, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.AURORA_SILK.id, effect = WallpaperEffect.BUBBLES)))
      add(b(CollectionBlueprint("theme_amatic_camp", "Campfire Field Notes", "Tall hand-lettered Amatic SC & drifting fireflies over dunes.", sketch, 0xFFFBBF24, ClockStyle.DUAL_TONE_HERO, LauncherFont.AMATIC_SC, 56f, clockX = 0.5f, clockY = 0.16f, iconStyle = AppIconStyle.DOODLED, listFont = LauncherFont.PATRICK_HAND, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, effect = WallpaperEffect.FIREFLIES)))
      add(b(CollectionBlueprint("theme_pacifico_coast", "Pacifico Coastline", "Surf-script Pacifico over Glacial Rapids with snow/sea mist.", sketch, 0xFF38BDF8, ClockStyle.MINIMAL_INLINE, LauncherFont.PACIFICO, 42f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.POPPINS, bundledId = BundledWallpaper.GLACIAL_RAPIDS.id, effect = WallpaperEffect.BUBBLES)))
      add(b(CollectionBlueprint("theme_satisfy_journal", "Ink Brush Journal", "Expressive Satisfy brush clock layered cleanly on warm linen.", sketch, 0xFF9A3412, ClockStyle.MINIMAL_INLINE, LauncherFont.SATISFY, 40f, clockColor = 0xFF292524, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.SHADOWS_INTO_LIGHT, listBg = 0xFFF3EFE6, listBgAlpha = 0.34f, listText = 0xFF292524, alphaColor = 0xFF78716C, alphaActive = 0xFF9A3412, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, musicBg = 0xFFFAF7F2, musicText = 0xFF292524)))
      add(b(CollectionBlueprint("theme_titan_cartoon", "Playful Comic Ink", "Chunky Titan One numerals + doodle glyphs + daylight paper.", sketch, 0xFF10B981, ClockStyle.PILL_CAPSULE, LauncherFont.TITAN_ONE, 26f, clockColor = 0xFF064E3B, iconStyle = AppIconStyle.DOODLED, listFont = LauncherFont.NUNITO, listBg = 0xFFECFDF5, listBgAlpha = 0.42f, listText = 0xFF064E3B, alphaColor = 0xFF047857, alphaActive = 0xFF059669, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF064E3B)))
      add(b(CollectionBlueprint("theme_kalam_studio", "Designer Pad", "Balanced Kalam handwriting + circular A–Z on alpine mist.", sketch, 0xFF93C5FD, ClockStyle.WORD_CLOCK, LauncherFont.KALAM, 34f, iconStyle = AppIconStyle.DOODLED, listFont = LauncherFont.KALAM, alphaLayout = AlphabetLayout.OVAL, bundledId = BundledWallpaper.ALPINE_MIST.id)))

      // =====================================================================
      // 11. ARCHITECTURAL, BRUTALIST & EXPERIMENTAL SYSTEMS (12 themes)
      // =====================================================================
      val avant = "Designer Systems"
      add(b(CollectionBlueprint("theme_swiss_timetable", "Swiss Railway Grid", "Asymmetric mathematical Swiss widget grid with tight Grotesk numerals, zero-radius cards & signal red.", avant, 0xFFEF4444, ClockStyle.SWISS_SPLIT, LauncherFont.INTER, 38f, clockWeight = 800, clockTracking = -0.04f, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.IBM_PLEX_MONO, listGridCols = 1, listBg = 0xFFF4F4F0, listBgAlpha = 0.44f, listText = 0xFF111111, clockColor = 0xFF111214, alphaColor = 0xFF3F3F46, alphaActive = 0xFFEF4444, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, fbShape = ButtonShape.SQUIRCLE, fbColor = 0xFFEF4444, fbIconColor = 0xFFFFFFFF, iconRadius = 2f, wdRadius = 4f, wdSpacing = 8f, wdAlpha = 0.94f, musicBg = 0xFFFFFFFF, musicText = 0xFF111214)))
      add(b(CollectionBlueprint("theme_brutalist_raw", "Brutalist Concrete", "Exposed structural borders, heavy Archivo Black typography, raw boxy geometry & instant pop.", avant, 0xFFCCFF00, ClockStyle.GEOMETRIC_GRID, LauncherFont.ARCHIVO_BLACK, 42f, clockWeight = 800, clockTracking = -0.03f, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.SPACE_GROTESK, listWeight = 700, listGridCols = 1, listAnim = ListAnimation.NONE, listBg = 0xFF050505, listBgAlpha = 0.62f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, fbShape = ButtonShape.DIAMOND, fbColor = 0xFFCCFF00, fbIconColor = 0xFF000000, iconRadius = 0f, wdRadius = 0f, wdSpacing = 6f, wdAlpha = 0.92f)))
      add(b(CollectionBlueprint("theme_dot_matrix_hardware", "Monochrome Dot Hardware", "Nothing-inspired clean dot-matrix numerals, translucent smoked bento cards & coral dot accents.", avant, 0xFFFF3B30, ClockStyle.DOT_MATRIX, LauncherFont.DOT_GOTHIC_16, 42f, use24h = true, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.JETBRAINS_MONO, listGridCols = 1, alphaFont = LauncherFont.DOT_GOTHIC_16, bundledId = BundledWallpaper.ZEN_STONE.id, fbShape = ButtonShape.CIRCLE, fbColor = 0xFFFF3B30, fbIconColor = 0xFFFFFFFF, iconRadius = 20f, wdRadius = 28f, wdSpacing = 14f, wdAlpha = 0.78f)))
      add(b(CollectionBlueprint("theme_washi_paper_zen", "Washi Editorial Paper", "Warm parchment ink contrast, Fraunces optical serif clock & peaceful wide spacing.", avant, 0xFF7C2D12, ClockStyle.EDITORIAL_STACKED, LauncherFont.FRAUNCES, 46f, clockColor = 0xFF1C1917, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.CRIMSON_PRO, listGridCols = 1, listAlign = ListAlignment.CENTER, listBg = 0xFFF3EFE6, listBgAlpha = 0.42f, listText = 0xFF1C1917, alphaColor = 0xFF78716C, alphaActive = 0xFF7C2D12, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, fbShape = ButtonShape.PILL, fbColor = 0xFF1C1917, fbIconColor = 0xFFF3EFE6, wdRadius = 18f, wdSpacing = 16f, musicBg = 0xFFFAF6EE, musicText = 0xFF1C1917)))
      add(b(CollectionBlueprint("theme_cobalt_blueprint_grid", "Electric Cobalt Blueprint", "Technical engineering blue cards with Space Mono tabular numbers & sharp CAD lines.", avant, 0xFF3B82F6, ClockStyle.FUTURISTIC_HUD, LauncherFont.IBM_PLEX_MONO, 34f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.IBM_PLEX_MONO, listGridCols = 1, listBg = 0xFF071124, listBgAlpha = 0.46f, alphaGlow = true, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id, fbShape = ButtonShape.SQUIRCLE, iconRadius = 6f, wdRadius = 6f, wdSpacing = 8f, wdAlpha = 0.88f)))
      add(b(CollectionBlueprint("theme_copper_atelier", "Copper Noir Atelier", "Luxury burnished bronze over Obsidian Dunes paired with Bodoni Moda gallery typography.", avant, 0xFFD97706, ClockStyle.SERIF_DISPLAY, LauncherFont.BODONI_MODA, 48f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.CORMORANT_GARAMOND, listGridCols = 1, listWeight = 600, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, fbShape = ButtonShape.CIRCLE, fbColor = 0xFFD97706, fbIconColor = 0xFF1A0F00, iconRadius = 24f, wdRadius = 22f, wdSpacing = 14f)))
      add(b(CollectionBlueprint("theme_aero_glacier", "Aero Frosted Glacier", "Airy cyan translucent tiles floating over icy Glacial Rapids with wide tracked Plus Jakarta.", avant, 0xFF38BDF8, ClockStyle.GLASS_MORPHIC_SPLIT, LauncherFont.PLUS_JAKARTA_SANS, 34f, clockTracking = 0.04f, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.PLUS_JAKARTA_SANS, listGridCols = 1, listBg = 0xFF0A1926, listBgAlpha = 0.24f, alphaLayout = AlphabetLayout.OVAL, bundledId = BundledWallpaper.GLACIAL_RAPIDS.id, effect = WallpaperEffect.SNOW, fbShape = ButtonShape.CIRCLE, iconRadius = 16f, wdRadius = 28f, wdSpacing = 14f, wdAlpha = 0.64f)))
      add(b(CollectionBlueprint("theme_matcha_organic", "Matcha Kyoto Atelier", "Organic botanical green bento cards with soft Outfit letterforms & gentle floating fireflies.", avant, 0xFF84CC16, ClockStyle.WORD_CLOCK, LauncherFont.OUTFIT, 34f, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.OUTFIT, listGridCols = 1, listBg = 0xFF0E1810, listBgAlpha = 0.34f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.MATCHA_MIST.id, effect = WallpaperEffect.FIREFLIES, fbShape = ButtonShape.PILL, fbColor = 0xFF84CC16, fbIconColor = 0xFF0D1A06, iconRadius = 20f, wdRadius = 26f, wdSpacing = 14f)))
      add(b(CollectionBlueprint("theme_noir_cinema", "2.39:1 Cinema Scope", "Anamorphic widescreen Cinzel numerals dimmed for midnight movie focus with centered A–Z list.", avant, 0xFFE4E4E7, ClockStyle.EDITORIAL_STACKED, LauncherFont.CINZEL, 46f, clockX = 0.5f, clockY = 0.16f, clockAlign = ListAlignment.CENTER, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.JOSEFIN_SANS, listGridCols = 1, listAlign = ListAlignment.CENTER, listBg = 0xFF050507, listBgAlpha = 0.54f, bundledId = BundledWallpaper.ALPINE_MIST.id, dimAlpha = 0.44f, fbShape = ButtonShape.PILL, wdRadius = 14f, wdAlpha = 0.90f)))
      add(b(CollectionBlueprint("theme_ultraviolet_prism", "Ultraviolet Studio", "Vibrant violet solar eclipse backdrop paired with Syne avant-garde geometry & round A–Z rail.", avant, 0xFFA855F7, ClockStyle.CHRONO_KINETIC, LauncherFont.SYNE, 36f, clockX = 0.5f, clockY = 0.15f, clockAlign = ListAlignment.CENTER, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.SYNE, listGridCols = 1, alphaLayout = AlphabetLayout.CIRCULAR, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SOLAR_ECLIPSE.id, fbShape = ButtonShape.SQUIRCLE, fbEffect = VisualEffectStyle.GLOW, iconRadius = 14f, wdRadius = 24f)))
      add(b(CollectionBlueprint("theme_swiss_micro_hud", "Micro Telemetry Pro", "Ultra-dense tabular Chakra Petch HUD with pixel glyph list & compact 3-col widget grid.", avant, 0xFF06B6D4, ClockStyle.MONO_TECHNICAL, LauncherFont.CHAKRA_PETCH, 38f, use24h = true, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.CHAKRA_PETCH, listGridCols = 1, listTracking = 0.04f, alphaFont = LauncherFont.CHAKRA_PETCH, alphaGlow = true, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, fbShape = ButtonShape.DIAMOND, iconRadius = 4f, wdRadius = 8f, wdSpacing = 6f, wdColumns = 3)))
      add(b(CollectionBlueprint("theme_daylight_studio_white", "Nordic Studio Daylight", "Crisp Scandinavian frosted light cards on alpine lightstone with clean Geist list proportions.", avant, 0xFF0F172A, ClockStyle.TOP_LEFT_COMPACT, LauncherFont.GEIST, 28f, clockColor = 0xFF0F172A, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.GEIST, listGridCols = 1, listBg = 0xFFF8FAFC, listBgAlpha = 0.50f, listText = 0xFF0F172A, alphaColor = 0xFF64748B, alphaActive = 0xFF0F172A, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, fbShape = ButtonShape.CIRCLE, fbColor = 0xFF0F172A, fbIconColor = 0xFFFFFFFF, iconRadius = 15f, wdRadius = 24f, wdSpacing = 12f, wdAlpha = 0.88f, musicBg = 0xFFFFFFFF, musicText = 0xFF0F172A, uiSurface = LauncherUiSurface.DAYLIGHT_SWISS_LIGHT)))

      // =====================================================================
      // 12. CONSOLE HUBS, GAMING & READY-MADE UI SURFACES (16 showcase themes)
      // =====================================================================
      val surfaces = "Console & UI Surfaces"
      add(b(CollectionBlueprint("theme_ui_ps5_hub", "PlayStation 5 Horizon", "PS5 console shelf shell with floating dual-sense clock pill, sapphire mist & sleek app strip.", surfaces, 0xFF38BDF8, ClockStyle.PS5_FLOATING_PILL, LauncherFont.PLUS_JAKARTA_SANS, 28f, clockX = 0.05f, clockY = 0.04f, listFont = LauncherFont.OUTFIT, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id, fbShape = ButtonShape.CIRCLE, uiSurface = LauncherUiSurface.PS5_CONSOLE_HUB)))
      add(b(CollectionBlueprint("theme_ui_xbox_blades", "Xbox Series Blades", "Carbon Xbox dashboard shell with emerald live tile trim, blade counter & rapid jump bar.", surfaces, 0xFF22C55E, ClockStyle.XBOX_BLADE_COUNTER, LauncherFont.BARLOW, 30f, clockX = 0.06f, clockY = 0.05f, listFont = LauncherFont.CHAKRA_PETCH, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, fbShape = ButtonShape.SQUIRCLE, fbColor = 0xFF22C55E, fbIconColor = 0xFF052E16, uiSurface = LauncherUiSurface.XBOX_DYNAMIC_BLADES)))
      add(b(CollectionBlueprint("theme_ui_steam_deck", "SteamOS Big Picture", "Steam Deck gaming setup with live FPS clock pill, tactical dark chrome & quick launch deck.", surfaces, 0xFF66C0F4, ClockStyle.STEAM_FPS_COUNTER, LauncherFont.RAJDHANI, 32f, clockX = 0.06f, clockY = 0.05f, use24h = true, listFont = LauncherFont.EXO_2, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, fbShape = ButtonShape.DIAMOND, uiSurface = LauncherUiSurface.GAMING_STEAM_DECK)))
      add(b(CollectionBlueprint("theme_ui_monolith_noir", "Monolith Ultra Noir", "True AMOLED obsidian shell with zero clutter hairline borders & high-contrast typography.", surfaces, 0xFFFFFFFF, ClockStyle.ULTRA_CONDENSED_TOWER, LauncherFont.BEBAS_NEUE, 54f, clockX = 0.06f, clockY = 0.07f, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.INTER, listBg = 0xFF000000, dimAlpha = 0.40f, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TOPOGRAPHY_INK.id, uiSurface = LauncherUiSurface.MONOLITH_NOIR)))
      add(b(CollectionBlueprint("theme_ui_swiss_daylight", "Swiss Daylight Poster", "Pure bright daylight Swiss grid surface with red railway badge clock & razor-sharp contrast.", surfaces, 0xFFEF4444, ClockStyle.SWISS_RAILWAY_BADGE, LauncherFont.INTER, 30f, clockColor = 0xFF111214, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.DM_MONO, listBg = 0xFFF4F4F0, listText = 0xFF111214, alphaColor = 0xFF52525B, alphaActive = 0xFFEF4444, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, musicBg = 0xFFFFFFFF, musicText = 0xFF111214, uiSurface = LauncherUiSurface.DAYLIGHT_SWISS_LIGHT)))
      add(b(CollectionBlueprint("theme_ui_nothing_glyph", "Nothing Glyph Matrix", "Industrial hardware shell with dot-matrix digits, crimson indicator dot & monochrome pills.", surfaces, 0xFFFF3B30, ClockStyle.DOT_MATRIX, LauncherFont.DOT_GOTHIC_16, 40f, use24h = true, iconStyle = AppIconStyle.MONOCHROME_TINT, listFont = LauncherFont.DM_MONO, bundledId = BundledWallpaper.ZEN_STONE.id, fbColor = 0xFFFF3B30, fbIconColor = 0xFFFFFFFF, uiSurface = LauncherUiSurface.NOTHING_GLYPH_OS)))
      add(b(CollectionBlueprint("theme_ui_apple_bento", "Frosted Glass Bento", "Translucent acrylic 2x2 bento card deck with frosted 4-tile clock & smooth rounded dock.", surfaces, 0xFF60A5FA, ClockStyle.FROSTED_BENTO_QUAD, LauncherFont.GEIST, 30f, iconStyle = AppIconStyle.SYSTEM, listFont = LauncherFont.PLUS_JAKARTA_SANS, bundledId = BundledWallpaper.ALPINE_MIST.id, wdRadius = 26f, uiSurface = LauncherUiSurface.APPLE_GLASS_BENTO)))
      add(b(CollectionBlueprint("theme_ui_japandi_washi", "Japandi Sanctuary", "Serene washi cream paper cards with Japanese Kanji timepiece & Newsreader editorial font.", surfaces, 0xFF9A3412, ClockStyle.JAPANESE_KANJI_TIME, LauncherFont.NEWSREADER, 34f, clockColor = 0xFF1C1917, iconStyle = AppIconStyle.TEXT_ONLY, listFont = LauncherFont.GILDA_DISPLAY, listBg = 0xFFF3EFE6, listText = 0xFF1C1917, alphaColor = 0xFF78716C, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SANDSTONE_WARM.id, musicBg = 0xFFFAF6EE, musicText = 0xFF1C1917, uiSurface = LauncherUiSurface.JAPANDI_EDITORIAL)))
      add(b(CollectionBlueprint("theme_ui_crt_terminal", "Retro CRT Terminal", "Phosphor terminal shell with live `$ date` bash prompt clock & JetBrains Mono list.", surfaces, 0xFF22C55E, ClockStyle.TERMINAL_BASH_PROMPT, LauncherFont.VT323, 34f, use24h = true, iconStyle = AppIconStyle.PIXEL_MONO, listFont = LauncherFont.DM_MONO, listText = 0xFF4ADE80, alphaColor = 0xFF16A34A, alphaActive = 0xFF4ADE80, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.CYBER_GRID.id, fbColor = 0xFF22C55E, fbIconColor = 0xFF04140A, uiSurface = LauncherUiSurface.RETRO_CRT_TERMINAL)))
      add(b(CollectionBlueprint("theme_ui_mac_dock", "Desktop Stage & Dock", "Clean top status strip clock paired with bottom translucent macOS-inspired dock shelf.", surfaces, 0xFF93C5FD, ClockStyle.MAC_MENU_BAR_TIME, LauncherFont.INTER, 24f, clockX = 0.06f, clockY = 0.04f, listFont = LauncherFont.MANROPE, bundledId = BundledWallpaper.GLACIAL_RAPIDS.id, uiSurface = LauncherUiSurface.MAC_STAGE_DOCK)))
      add(b(CollectionBlueprint("theme_ui_cyber_netrunner", "Cyberpunk Netrunner", "Cut-corner neon visor HUD shell with Sonar radar sweep clock & neon Zen Dots titles.", surfaces, 0xFF22D3EE, ClockStyle.RADAR_SONAR_SWEEP, LauncherFont.ZEN_DOTS, 34f, clockX = 0.08f, clockY = 0.07f, use24h = true, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.CHAKRA_PETCH, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.SYNTH_HORIZON.id, fbShape = ButtonShape.DIAMOND, uiSurface = LauncherUiSurface.CYBER_HUD_DECK)))
      add(b(CollectionBlueprint("theme_ui_metro_tiles", "Metro Live Tiles", "Bold edge-to-edge color-blocked live tiles paired with crisp Metro rectangular clock.", surfaces, 0xFF0EA5E9, ClockStyle.METRO_LIVE_TILE_CLOCK, LauncherFont.OUTFIT, 34f, listFont = LauncherFont.OUTFIT, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.TIDAL_ORBIT.id, wdRadius = 4f, uiSurface = LauncherUiSurface.METRO_LIVE_TILES)))
      add(b(CollectionBlueprint("theme_ui_eink_paper", "E-Ink Matte Reader", "Zero-glare black-on-paper distraction-free shelf with Special Elite typewriter slab clock.", surfaces, 0xFF18181B, ClockStyle.EINK_INK_SLAB, LauncherFont.SPECIAL_ELITE, 36f, clockColor = 0xFF141414, iconStyle = AppIconStyle.OUTLINE_MONO, listFont = LauncherFont.NEWSREADER, listBg = 0xFFF4F1EA, listText = 0xFF141414, alphaColor = 0xFF52525B, alphaActive = 0xFF141414, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.PRISM_PAPER.id, fbColor = 0xFF141414, fbIconColor = 0xFFF4F1EA, musicBg = 0xFFF4F1EA, musicText = 0xFF141414, uiSurface = LauncherUiSurface.EINK_PAPER_READER)))
      add(b(CollectionBlueprint("theme_ui_cinema_stage", "Cinema Spotlight 21:9", "Anamorphic film stage with Broadsheet Masthead clock & curated featured app spotlight.", surfaces, 0xFFFBBF24, ClockStyle.NEWSPAPER_MASTHEAD, LauncherFont.GILDA_DISPLAY, 40f, clockX = 0.5f, clockY = 0.10f, clockAlign = ListAlignment.CENTER, iconStyle = AppIconStyle.MINIMAL_CIRCLE, listFont = LauncherFont.JOSEFIN_SANS, bundledId = BundledWallpaper.OBSIDIAN_DUNES.id, uiSurface = LauncherUiSurface.CINEMA_POSTER_STAGE)))
      add(b(CollectionBlueprint("theme_clock_split_flap", "Airport Solari Lounge", "Split-flap mechanical airport departure clock with amber Nixie accents & warm wood tones.", surfaces, 0xFFFACC15, ClockStyle.SPLIT_FLAP_FLIP, LauncherFont.SPACE_GROTESK, 38f, use24h = true, listFont = LauncherFont.IBM_PLEX_MONO, wallSource = WallpaperSource.LIVE_CANVAS, liveId = LiveWallpaperPreset.NOCTURNE_MESH.id, uiSurface = LauncherUiSurface.WALLPAPER_MINIMAL)))
      add(b(CollectionBlueprint("theme_clock_f1_telemetry", "F1 Pit Wall Live", "High-velocity pit telemetry timer over F1 Paddock Stand with Major Mono tactical digits.", surfaces, 0xFFEF4444, ClockStyle.F1_PIT_TELEMETRY, LauncherFont.MAJOR_MONO_DISPLAY, 34f, use24h = true, listFont = LauncherFont.SPACE_GROTESK, bundledId = BundledWallpaper.F1_PADDOCK.id, uiSurface = LauncherUiSurface.WALLPAPER_MINIMAL)))
    }
  }

  fun builtInThemes(): List<ModularTheme> = cachedBuiltInThemes

  fun encode(theme: ModularTheme): String {
    val root = JSONObject()
    root.put("id", theme.id)
    root.put("name", theme.name)
    root.put("description", theme.description)
    root.put("category", theme.category)
    root.put("accentColorArgb", theme.accentColorArgb)
    root.put("uiSurface", theme.uiSurface.name)

    root.put(
      "clock",
      JSONObject().apply {
        put("style", theme.clock.style.name)
        put("orientation", theme.clock.orientation.name)
        put("font", theme.clock.font.name)
        put("sizeSp", theme.clock.sizeSp)
        put("fontWeight", theme.clock.fontWeight)
        put("letterSpacingSp", theme.clock.letterSpacingSp)
        put("alignment", theme.clock.alignment.name)
        put("xFraction", theme.clock.xFraction)
        put("yFraction", theme.clock.yFraction)
        put("colorArgb", theme.clock.colorArgb)
        put("accentColorArgb", theme.clock.accentColorArgb)
        put("alpha", theme.clock.alpha)
        put("shadowEnabled", theme.clock.shadowEnabled)
        put("depthLayerEnabled", theme.clock.depthLayerEnabled)
        put("depthSplitRatio", theme.clock.depthSplitRatio)
        put("showDate", theme.clock.showDate)
        put("use24Hour", theme.clock.use24Hour)
      },
    )

    root.put(
      "appList",
      JSONObject().apply {
        put("iconStyle", theme.appList.iconStyle.name)
        put("iconSizeDp", theme.appList.iconSizeDp)
        put("iconCornerRadiusDp", theme.appList.iconCornerRadiusDp)
        put("textSizeSp", theme.appList.textSizeSp)
        put("font", theme.appList.font.name)
        put("fontWeight", theme.appList.fontWeight)
        put("letterSpacingSp", theme.appList.letterSpacingSp)
        put("textAlpha", theme.appList.textAlpha)
        put("gridColumns", theme.appList.gridColumns)
        put("showSectionHeaders", theme.appList.showSectionHeaders)
        put("rowHeightDp", theme.appList.rowHeightDp)
        put("spacingDp", theme.appList.spacingDp)
        put("alignment", theme.appList.alignment.name)
        put("rowOrientation", theme.appList.rowOrientation.name)
        put("listOrder", theme.appList.listOrder.name)
        if (!theme.appList.globalIconPackPackage.isNullOrBlank()) {
          put("globalIconPackPackage", theme.appList.globalIconPackPackage)
        }
        put("backgroundAlpha", theme.appList.backgroundAlpha)
        put("backgroundColorArgb", theme.appList.backgroundColorArgb)
        put("textColorArgb", theme.appList.textColorArgb)
        put("animation", theme.appList.animation.name)
      },
    )

    root.put(
      "alphabetNav",
      JSONObject().apply {
        put("enabled", theme.alphabetNav.enabled)
        put("layout", theme.alphabetNav.layout.name)
        put("position", theme.alphabetNav.position.name)
        put("letterSizeSp", theme.alphabetNav.letterSizeSp)
        put("spacingDp", theme.alphabetNav.spacingDp)
        put("font", theme.alphabetNav.font.name)
        put("fontWeight", theme.alphabetNav.fontWeight)
        put("colorArgb", theme.alphabetNav.colorArgb)
        put("activeColorArgb", theme.alphabetNav.activeColorArgb)
        put("opacity", theme.alphabetNav.opacity)
        put("backgroundColorArgb", theme.alphabetNav.backgroundColorArgb)
        put("backgroundAlpha", theme.alphabetNav.backgroundAlpha)
        put("shape", theme.alphabetNav.shape.name)
        put("shadowEnabled", theme.alphabetNav.shadowEnabled)
        put("depthElevationDp", theme.alphabetNav.depthElevationDp)
        put("glowEnabled", theme.alphabetNav.glowEnabled)
        put("animateSelection", theme.alphabetNav.animateSelection)
      },
    )

    root.put(
      "wallpaper",
      JSONObject().apply {
        put("source", theme.wallpaper.source.name)
        put("bundledId", theme.wallpaper.bundledId)
        put("livePresetId", theme.wallpaper.livePresetId)
        put("dimAlpha", theme.wallpaper.dimAlpha)
        put("effect", theme.wallpaper.effect.name)
        put("effectSpeed", theme.wallpaper.effectSpeed)
        put("effectIntensity", theme.wallpaper.effectIntensity)
        put("effectVisibility", theme.wallpaper.effectVisibility)
      },
    )

    root.put(
      "floatingButton",
      JSONObject().apply {
        put("sizeDp", theme.floatingButton.sizeDp)
        put("shape", theme.floatingButton.shape.name)
        put("colorArgb", theme.floatingButton.colorArgb)
        put("iconColorArgb", theme.floatingButton.iconColorArgb)
        put("alpha", theme.floatingButton.alpha)
        put("shadowEnabled", theme.floatingButton.shadowEnabled)
        put("effect", theme.floatingButton.effect.name)
        put("animateInteractions", theme.floatingButton.animateInteractions)
      },
    )

    root.put(
      "widgetDashboard",
      JSONObject().apply {
        put("gridMode", theme.widgetDashboard.gridMode)
        put("columns", theme.widgetDashboard.columns)
        put("gridSpacingDp", theme.widgetDashboard.gridSpacingDp)
        put("cardCornerRadiusDp", theme.widgetDashboard.cardCornerRadiusDp)
        put("cardAlpha", theme.widgetDashboard.cardAlpha)
        put("showCardBorders", theme.widgetDashboard.showCardBorders)
        put("showPageIndicator", theme.widgetDashboard.showPageIndicator)
      },
    )

    root.put(
      "musicPlayer",
      JSONObject().apply {
        put("shape", theme.musicPlayer.shape.name)
        put("backgroundColorArgb", theme.musicPlayer.backgroundColorArgb)
        put("backgroundAlpha", theme.musicPlayer.backgroundAlpha)
        put("accentColorArgb", theme.musicPlayer.accentColorArgb)
        put("textColorArgb", theme.musicPlayer.textColorArgb)
        put("font", theme.musicPlayer.font.name)
        put("effect", theme.musicPlayer.effect.name)
      },
    )

    return root.toString(2)
  }

  fun decode(rawJson: String, overrideId: String? = null): ModularTheme? {
    return runCatching {
      val root = JSONObject(rawJson)
      val c = root.optJSONObject("clock")
      val a = root.optJSONObject("appList")
      val al = root.optJSONObject("alphabetNav")
      val w = root.optJSONObject("wallpaper")
      val f = root.optJSONObject("floatingButton")
      val m = root.optJSONObject("musicPlayer")
      val wd = root.optJSONObject("widgetDashboard")

      ModularTheme(
        id = overrideId ?: root.optString("id").ifBlank { "imported_${System.currentTimeMillis()}" },
        name = root.optString("name").ifBlank { "Imported Theme" },
        description = root.optString("description").ifBlank { "Custom RapidsLauncher theme" },
        isBuiltIn = false,
        category = root.optString("category").ifBlank { "Custom" },
        accentColorArgb = root.optLong("accentColorArgb", 0xFFFFFFFF),
        uiSurface = enumOrDefault(root.optString("uiSurface"), LauncherUiSurface.WALLPAPER_MINIMAL),
        clock = ClockSettings(
          style = enumOrDefault(c?.optString("style"), ClockStyle.TOP_LEFT_COMPACT),
          orientation = enumOrDefault(c?.optString("orientation"), ClockOrientation.HORIZONTAL),
          font = enumOrDefault(c?.optString("font"), LauncherFont.INTER),
          sizeSp = c?.optDouble("sizeSp", 26.0)?.toFloat() ?: 26f,
          fontWeight = c?.optInt("fontWeight", 600) ?: 600,
          letterSpacingSp = c?.optDouble("letterSpacingSp", 0.0)?.toFloat() ?: 0f,
          alignment = enumOrDefault(c?.optString("alignment"), ListAlignment.START),
          xFraction = c?.optDouble("xFraction", 0.06)?.toFloat() ?: 0.06f,
          yFraction = c?.optDouble("yFraction", 0.05)?.toFloat() ?: 0.05f,
          colorArgb = c?.optLong("colorArgb", 0xFFFFFFFF) ?: 0xFFFFFFFF,
          accentColorArgb = c?.optLong("accentColorArgb", 0xFF60A5FA) ?: 0xFF60A5FA,
          alpha = c?.optDouble("alpha", 0.98)?.toFloat() ?: 0.98f,
          shadowEnabled = c?.optBoolean("shadowEnabled", true) ?: true,
          depthLayerEnabled = c?.optBoolean("depthLayerEnabled", false) ?: false,
          depthSplitRatio = c?.optDouble("depthSplitRatio", 0.42)?.toFloat() ?: 0.42f,
          showDate = c?.optBoolean("showDate", true) ?: true,
          use24Hour = c?.optBoolean("use24Hour", false) ?: false,
        ),
        appList = AppListSettings(
          iconStyle = enumOrDefault(a?.optString("iconStyle"), AppIconStyle.SYSTEM),
          iconSizeDp = a?.optDouble("iconSizeDp", 38.0)?.toFloat() ?: 38f,
          iconCornerRadiusDp = a?.optDouble("iconCornerRadiusDp", 11.0)?.toFloat() ?: 11f,
          textSizeSp = a?.optDouble("textSizeSp", 18.0)?.toFloat() ?: 18f,
          font = enumOrDefault(a?.optString("font"), LauncherFont.INTER),
          fontWeight = a?.optInt("fontWeight", 500) ?: 500,
          letterSpacingSp = a?.optDouble("letterSpacingSp", 0.0)?.toFloat() ?: 0f,
          textAlpha = a?.optDouble("textAlpha", 1.0)?.toFloat() ?: 1f,
          gridColumns = (a?.optInt("gridColumns", 1) ?: 1).coerceIn(1, 3),
          showSectionHeaders = a?.optBoolean("showSectionHeaders", true) ?: true,
          rowHeightDp = a?.optDouble("rowHeightDp", 52.0)?.toFloat() ?: 52f,
          spacingDp = a?.optDouble("spacingDp", 4.0)?.toFloat() ?: 4f,
          alignment = enumOrDefault(a?.optString("alignment"), ListAlignment.START),
          rowOrientation = enumOrDefault(a?.optString("rowOrientation"), AppRowOrientation.ICON_START),
          listOrder = enumOrDefault(a?.optString("listOrder"), AppListOrder.ALPHABETICAL),
          globalIconPackPackage = a?.optString("globalIconPackPackage")?.takeIf { it.isNotBlank() },
          backgroundAlpha = a?.optDouble("backgroundAlpha", 0.14)?.toFloat() ?: 0.14f,
          backgroundColorArgb = a?.optLong("backgroundColorArgb", 0xFF000000) ?: 0xFF000000,
          textColorArgb = a?.optLong("textColorArgb", 0xFFFFFFFF) ?: 0xFFFFFFFF,
          animation = enumOrDefault(a?.optString("animation"), ListAnimation.FLUID_FADE),
        ),
        alphabetNav = AlphabetNavSettings(
          enabled = al?.optBoolean("enabled", true) ?: true,
          layout = enumOrDefault(al?.optString("layout"), AlphabetLayout.STRAIGHT_VERTICAL),
          position = enumOrDefault(al?.optString("position"), AlphabetPosition.RIGHT),
          letterSizeSp = al?.optDouble("letterSizeSp", 11.5)?.toFloat() ?: 11.5f,
          spacingDp = al?.optDouble("spacingDp", 1.5)?.toFloat() ?: 1.5f,
          font = enumOrDefault(al?.optString("font"), LauncherFont.DM_SANS),
          fontWeight = al?.optInt("fontWeight", 700) ?: 700,
          colorArgb = al?.optLong("colorArgb", 0xFFE4E4E7) ?: 0xFFE4E4E7,
          activeColorArgb = al?.optLong("activeColorArgb", 0xFFFFFFFF) ?: 0xFFFFFFFF,
          opacity = al?.optDouble("opacity", 0.92)?.toFloat() ?: 0.92f,
          backgroundColorArgb = al?.optLong("backgroundColorArgb", 0xFF060709) ?: 0xFF060709,
          backgroundAlpha = al?.optDouble("backgroundAlpha", 0.0)?.toFloat() ?: 0.0f,
          shape = enumOrDefault(al?.optString("shape"), ButtonShape.PILL),
          shadowEnabled = al?.optBoolean("shadowEnabled", true) ?: true,
          depthElevationDp = al?.optDouble("depthElevationDp", 0.0)?.toFloat() ?: 0f,
          glowEnabled = al?.optBoolean("glowEnabled", false) ?: false,
          animateSelection = al?.optBoolean("animateSelection", true) ?: true,
        ),
        wallpaper = WallpaperSettings(
          source = enumOrDefault(w?.optString("source"), WallpaperSource.BUNDLED),
          bundledId = w?.optString("bundledId")?.ifBlank { BundledWallpaper.F1_PADDOCK.id }
            ?: BundledWallpaper.F1_PADDOCK.id,
          livePresetId = w?.optString("livePresetId")?.ifBlank { LiveWallpaperPreset.AURORA_SILK.id }
            ?: LiveWallpaperPreset.AURORA_SILK.id,
          dimAlpha = w?.optDouble("dimAlpha", 0.0)?.toFloat() ?: 0.0f,
          effect = enumOrDefault(w?.optString("effect"), WallpaperEffect.NONE),
          effectSpeed = w?.optDouble("effectSpeed", 1.0)?.toFloat() ?: 1.0f,
          effectIntensity = w?.optDouble("effectIntensity", 0.55)?.toFloat() ?: 0.55f,
          effectVisibility = w?.optDouble("effectVisibility", 0.75)?.toFloat() ?: 0.75f,
        ),
        floatingButton = FloatingButtonSettings(
          sizeDp = f?.optDouble("sizeDp", 56.0)?.toFloat() ?: 56f,
          shape = enumOrDefault(f?.optString("shape"), ButtonShape.CIRCLE),
          colorArgb = f?.optLong("colorArgb", 0xFFFFFFFF) ?: 0xFFFFFFFF,
          iconColorArgb = f?.optLong("iconColorArgb", 0xFF060709) ?: 0xFF060709,
          alpha = f?.optDouble("alpha", 0.94)?.toFloat() ?: 0.94f,
          shadowEnabled = f?.optBoolean("shadowEnabled", false) ?: false,
          effect = enumOrDefault(f?.optString("effect"), VisualEffectStyle.FROST),
          animateInteractions = f?.optBoolean("animateInteractions", true) ?: true,
        ),
        widgetDashboard = WidgetDashboardSettings(
          gridMode = wd?.optBoolean("gridMode", true) ?: true,
          columns = (wd?.optInt("columns", 2) ?: 2).coerceIn(1, 3),
          gridSpacingDp = wd?.optDouble("gridSpacingDp", 12.0)?.toFloat() ?: 12f,
          cardCornerRadiusDp = wd?.optDouble("cardCornerRadiusDp", 22.0)?.toFloat() ?: 22f,
          cardAlpha = wd?.optDouble("cardAlpha", 0.84)?.toFloat() ?: 0.84f,
          showCardBorders = wd?.optBoolean("showCardBorders", true) ?: true,
          showPageIndicator = wd?.optBoolean("showPageIndicator", true) ?: true,
        ),
        musicPlayer = MusicPlayerSettings(
          shape = enumOrDefault(m?.optString("shape"), ButtonShape.SQUIRCLE),
          backgroundColorArgb = m?.optLong("backgroundColorArgb", 0xFF101216) ?: 0xFF101216,
          backgroundAlpha = m?.optDouble("backgroundAlpha", 0.78)?.toFloat() ?: 0.78f,
          accentColorArgb = m?.optLong("accentColorArgb", 0xFFFFFFFF) ?: 0xFFFFFFFF,
          textColorArgb = m?.optLong("textColorArgb", 0xFFFFFFFF) ?: 0xFFFFFFFF,
          font = enumOrDefault(m?.optString("font"), LauncherFont.INTER),
          effect = enumOrDefault(m?.optString("effect"), VisualEffectStyle.FROST),
        ),
      )
    }.getOrNull()
  }

  private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T {
    if (name.isNullOrBlank()) return default
    return enumValues<T>().firstOrNull { it.name == name } ?: default
  }
}
