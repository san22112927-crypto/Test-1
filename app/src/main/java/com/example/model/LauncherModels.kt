package com.example.model

import android.graphics.Bitmap
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R

enum class FontCategory(val displayName: String) {
  ALL("All"),
  SANS_CLEAN("Clean Sans"),
  DISPLAY_GEO("Display & Geometric"),
  EDITORIAL_SERIF("Editorial Serif"),
  MONO_TECH("Mono & Terminal"),
  HANDWRITTEN_RETRO("Sketch & Retro"),
}

enum class LauncherFont(
  val displayName: String,
  val fontResId: Int?,
  val category: FontCategory = FontCategory.SANS_CLEAN,
) {
  // Clean Sans & Material You (30)
  INTER("Inter", R.font.inter, FontCategory.SANS_CLEAN),
  DM_SANS("DM Sans", R.font.dm_sans, FontCategory.SANS_CLEAN),
  MANROPE("Manrope", R.font.manrope, FontCategory.SANS_CLEAN),
  PLUS_JAKARTA_SANS("Plus Jakarta", R.font.plus_jakarta_sans, FontCategory.SANS_CLEAN),
  OUTFIT("Outfit", R.font.outfit, FontCategory.SANS_CLEAN),
  SORA("Sora", R.font.sora, FontCategory.SANS_CLEAN),
  POPPINS("Poppins", R.font.poppins, FontCategory.SANS_CLEAN),
  RUBIK("Rubik", R.font.rubik, FontCategory.SANS_CLEAN),
  NUNITO("Nunito", R.font.nunito, FontCategory.SANS_CLEAN),
  ROBOTO("Roboto", R.font.roboto, FontCategory.SANS_CLEAN),
  OPEN_SANS("Open Sans", R.font.open_sans, FontCategory.SANS_CLEAN),
  LATO("Lato", R.font.lato, FontCategory.SANS_CLEAN),
  MONTSERRAT("Montserrat", R.font.montserrat, FontCategory.SANS_CLEAN),
  RALEWAY("Raleway", R.font.raleway, FontCategory.SANS_CLEAN),
  WORK_SANS("Work Sans", R.font.work_sans, FontCategory.SANS_CLEAN),
  QUICKSAND("Quicksand", R.font.quicksand, FontCategory.SANS_CLEAN),
  MULISH("Mulish", R.font.mulish, FontCategory.SANS_CLEAN),
  BARLOW("Barlow", R.font.barlow, FontCategory.SANS_CLEAN),
  KARLA("Karla", R.font.karla, FontCategory.SANS_CLEAN),
  FIGTREE("Figtree", R.font.figtree, FontCategory.SANS_CLEAN),
  URBANIST("Urbanist", R.font.urbanist, FontCategory.SANS_CLEAN),
  LEXEND("Lexend", R.font.lexend, FontCategory.SANS_CLEAN),
  JOST("Jost", R.font.jost, FontCategory.SANS_CLEAN),
  ONEST("Onest", R.font.onest, FontCategory.SANS_CLEAN),
  BRICOLAGE_GROTESQUE("Bricolage", R.font.bricolage_grotesque, FontCategory.SANS_CLEAN),
  INSTRUMENT_SANS("Instrument Sans", R.font.instrument_sans, FontCategory.SANS_CLEAN),
  GEIST("Geist", R.font.geist, FontCategory.SANS_CLEAN),
  ALBERT_SANS("Albert Sans", R.font.albert_sans, FontCategory.SANS_CLEAN),
  CABIN("Cabin", R.font.cabin, FontCategory.SANS_CLEAN),
  COMFORTAA("Comfortaa", R.font.comfortaa, FontCategory.SANS_CLEAN),

  // Display, Geometric & Futuristic (24)
  SPACE_GROTESK("Space Grotesk", R.font.space_grotesk, FontCategory.DISPLAY_GEO),
  SYNE("Syne Display", R.font.syne, FontCategory.DISPLAY_GEO),
  ARCHIVO_BLACK("Archivo Black", R.font.archivo_black, FontCategory.DISPLAY_GEO),
  OSWALD("Oswald Tall", R.font.oswald, FontCategory.DISPLAY_GEO),
  ANTON("Anton Bold", R.font.anton, FontCategory.DISPLAY_GEO),
  BEBAS_NEUE("Bebas Display", R.font.bebas_neue, FontCategory.DISPLAY_GEO),
  RIGHTEOUS("Righteous", R.font.righteous, FontCategory.DISPLAY_GEO),
  JOSEFIN_SANS("Josefin Sans", R.font.josefin_sans, FontCategory.DISPLAY_GEO),
  TEKO("Teko Condensed", R.font.teko, FontCategory.DISPLAY_GEO),
  FJALLA_ONE("Fjalla One", R.font.fjalla_one, FontCategory.DISPLAY_GEO),
  RUSSO_ONE("Russo One", R.font.russo_one, FontCategory.DISPLAY_GEO),
  ORBITRON("Orbitron Sci-Fi", R.font.orbitron, FontCategory.DISPLAY_GEO),
  AUDIOWIDE("Audiowide", R.font.audiowide, FontCategory.DISPLAY_GEO),
  MICHROMA("Michroma Wide", R.font.michroma, FontCategory.DISPLAY_GEO),
  EXO_2("Exo 2", R.font.exo_2, FontCategory.DISPLAY_GEO),
  RAJDHANI("Rajdhani HUD", R.font.rajdhani, FontCategory.DISPLAY_GEO),
  CHAKRA_PETCH("Chakra Petch", R.font.chakra_petch, FontCategory.DISPLAY_GEO),
  UNBOUNDED("Unbounded", R.font.unbounded, FontCategory.DISPLAY_GEO),
  KANIT("Kanit", R.font.kanit, FontCategory.DISPLAY_GEO),
  PROMPT("Prompt", R.font.prompt, FontCategory.DISPLAY_GEO),
  BUNGEE("Bungee Block", R.font.bungee, FontCategory.DISPLAY_GEO),
  TITAN_ONE("Titan One", R.font.titan_one, FontCategory.DISPLAY_GEO),
  LILITA_ONE("Lilita One", R.font.lilita_one, FontCategory.DISPLAY_GEO),
  SYNCOPATE("Syncopate", R.font.syncopate, FontCategory.DISPLAY_GEO),

  // Editorial Serif (21)
  PLAYFAIR_DISPLAY("Playfair Serif", R.font.playfair_display, FontCategory.EDITORIAL_SERIF),
  CORMORANT_GARAMOND("Cormorant Serif", R.font.cormorant_garamond, FontCategory.EDITORIAL_SERIF),
  INSTRUMENT_SERIF("Instrument Serif", R.font.instrument_serif, FontCategory.EDITORIAL_SERIF),
  FRAUNCES("Fraunces Soft", R.font.fraunces, FontCategory.EDITORIAL_SERIF),
  BODONI_MODA("Bodoni Editorial", R.font.bodoni_moda, FontCategory.EDITORIAL_SERIF),
  CINZEL("Cinzel Classic", R.font.cinzel, FontCategory.EDITORIAL_SERIF),
  MERRIWEATHER("Merriweather", R.font.merriweather, FontCategory.EDITORIAL_SERIF),
  LORA("Lora Serif", R.font.lora, FontCategory.EDITORIAL_SERIF),
  PT_SERIF("PT Serif", R.font.pt_serif, FontCategory.EDITORIAL_SERIF),
  EB_GARAMOND("EB Garamond", R.font.eb_garamond, FontCategory.EDITORIAL_SERIF),
  LIBRE_BASKERVILLE("Baskerville", R.font.libre_baskerville, FontCategory.EDITORIAL_SERIF),
  CRIMSON_PRO("Crimson Pro", R.font.crimson_pro, FontCategory.EDITORIAL_SERIF),
  SOURCE_SERIF_4("Source Serif 4", R.font.source_serif_4, FontCategory.EDITORIAL_SERIF),
  SPECTRAL("Spectral", R.font.spectral, FontCategory.EDITORIAL_SERIF),
  DM_SERIF_DISPLAY("DM Serif Display", R.font.dm_serif_display, FontCategory.EDITORIAL_SERIF),
  ABRIL_FATFACE("Abril Fatface", R.font.abril_fatface, FontCategory.EDITORIAL_SERIF),
  YESEVA_ONE("Yeseva One", R.font.yeseva_one, FontCategory.EDITORIAL_SERIF),
  PRATA("Prata Serif", R.font.prata, FontCategory.EDITORIAL_SERIF),
  MARCELLUS("Marcellus", R.font.marcellus, FontCategory.EDITORIAL_SERIF),
  BITTER("Bitter Slab", R.font.bitter, FontCategory.EDITORIAL_SERIF),
  ARVO("Arvo Slab", R.font.arvo, FontCategory.EDITORIAL_SERIF),

  // Monospace, Dot Matrix & Terminal (14)
  JETBRAINS_MONO("JetBrains Mono", R.font.jetbrains_mono, FontCategory.MONO_TECH),
  SPACE_MONO("Space Mono", R.font.space_mono, FontCategory.MONO_TECH),
  IBM_PLEX_MONO("IBM Plex Mono", R.font.ibm_plex_mono, FontCategory.MONO_TECH),
  FIRA_CODE("Fira Code", R.font.fira_code, FontCategory.MONO_TECH),
  ROBOTO_MONO("Roboto Mono", R.font.roboto_mono, FontCategory.MONO_TECH),
  SOURCE_CODE_PRO("Source Code Pro", R.font.source_code_pro, FontCategory.MONO_TECH),
  INCONSOLATA("Inconsolata", R.font.inconsolata, FontCategory.MONO_TECH),
  SHARE_TECH_MONO("Share Tech Mono", R.font.share_tech_mono, FontCategory.MONO_TECH),
  COUSINE("Cousine Mono", R.font.cousine, FontCategory.MONO_TECH),
  OVERPASS_MONO("Overpass Mono", R.font.overpass_mono, FontCategory.MONO_TECH),
  VT323("VT323 Terminal", R.font.vt323, FontCategory.MONO_TECH),
  PRESS_START_2P("Press Start 2P", R.font.press_start_2p, FontCategory.MONO_TECH),
  SILKSCREEN("Silkscreen Dot", R.font.silkscreen, FontCategory.MONO_TECH),
  DOT_GOTHIC_16("DotGothic16", R.font.dotgothic16, FontCategory.MONO_TECH),

  // Handwritten, Sketch & Script (10)
  CAVEAT("Caveat Sketch", R.font.caveat, FontCategory.HANDWRITTEN_RETRO),
  PACIFICO("Pacifico Script", R.font.pacifico, FontCategory.HANDWRITTEN_RETRO),
  PATRICK_HAND("Patrick Hand", R.font.patrick_hand, FontCategory.HANDWRITTEN_RETRO),
  INDIE_FLOWER("Indie Flower", R.font.indie_flower, FontCategory.HANDWRITTEN_RETRO),
  SHADOWS_INTO_LIGHT("Shadows Script", R.font.shadows_into_light, FontCategory.HANDWRITTEN_RETRO),
  KALAM("Kalam Sketch", R.font.kalam, FontCategory.HANDWRITTEN_RETRO),
  PERMANENT_MARKER("Permanent Marker", R.font.permanent_marker, FontCategory.HANDWRITTEN_RETRO),
  ARCHITECTS_DAUGHTER("Architects Draft", R.font.architects_daughter, FontCategory.HANDWRITTEN_RETRO),
  AMATIC_SC("Amatic Hand", R.font.amatic_sc, FontCategory.HANDWRITTEN_RETRO),
  SATISFY("Satisfy Brush", R.font.satisfy, FontCategory.HANDWRITTEN_RETRO),

  // Extra Installed Editorial, Terminal & Futuristic Display Fonts (6)
  DM_MONO("DM Mono", R.font.dm_mono, FontCategory.MONO_TECH),
  MAJOR_MONO_DISPLAY("Major Mono", R.font.major_mono_display, FontCategory.MONO_TECH),
  GILDA_DISPLAY("Gilda Editorial", R.font.gilda_display, FontCategory.EDITORIAL_SERIF),
  NEWSREADER("Newsreader", R.font.newsreader, FontCategory.EDITORIAL_SERIF),
  SPECIAL_ELITE("Special Elite", R.font.special_elite, FontCategory.HANDWRITTEN_RETRO),
  ZEN_DOTS("Zen Dots", R.font.zen_dots, FontCategory.DISPLAY_GEO),

  // System Fallback (1) -> Total 106 (105 bundled TTF + System)
  SYSTEM_DEFAULT("System Default", null, FontCategory.SANS_CLEAN),
}

enum class ClockOrientation(val displayName: String, val degrees: Float) {
  HORIZONTAL("Horizontal", 0f),
  VERTICAL_UP("Vertical ↑", -90f),
  VERTICAL_DOWN("Vertical ↓", 90f),
  TILTED_LEFT("Tilted -8°", -8f),
  TILTED_RIGHT("Tilted +8°", 8f),
  STACKED("Stacked Vertical", 0f),
}

enum class ClockStyle(val displayName: String, val family: String = "Typography") {
  // 1. Signature & Swiss Typography (14)
  TOP_LEFT_COMPACT("Corner Minimal", "Swiss"),
  MINIMAL_INLINE("Clean Inline", "Swiss"),
  EDITORIAL_STACKED("Stacked Bold", "Editorial"),
  MONO_TECHNICAL("Technical Mono", "Mono"),
  SERIF_DISPLAY("Editorial Serif", "Editorial"),
  SWISS_SPLIT("Swiss Split", "Swiss"),
  PILL_CAPSULE("Glass Capsule", "Glass"),
  DUAL_TONE_HERO("Two-Tone Contrast", "Swiss"),
  OUTLINE_HOLLOW("Hollow Outline", "Swiss"),
  VERTICAL_RAIL("Vertical Margin", "Swiss"),
  SWISS_RAILWAY_BADGE("Zurich Station Badge", "Swiss"),
  OFFSET_ASYMMETRIC("Asymmetric Offset", "Swiss"),
  ULTRA_CONDENSED_TOWER("Condensed Skyscraper", "Swiss"),
  GIANT_WATERMARK("Watermark Ghost", "Swiss"),

  // 2. Precision Analog Dials (16)
  ANALOG_MINIMAL("Analog Clean", "Analog"),
  ANALOG_SWISS_RAILWAY("Swiss Railway Dial", "Analog"),
  ANALOG_BAUHAUS("Bauhaus Primary Dial", "Analog"),
  ANALOG_CHRONOGRAPH("Triple Sub-Dial Chrono", "Analog"),
  ANALOG_DIVE_BEZEL("Dive Watch 60 Bezel", "Analog"),
  ANALOG_PILOT_AVIATOR("Aviator Cockpit Dial", "Analog"),
  ANALOG_ROMAN_CLASSIC("Roman Heritage Dial", "Analog"),
  ANALOG_SUNBURST("Sunburst Gold Dial", "Analog"),
  ANALOG_POLAR_RING("Polar 24H Ring Dial", "Analog"),
  ANALOG_DUAL_TIME("Dual-Hand GMT Dial", "Analog"),
  ANALOG_SKELETON_GEAR("Skeleton Frame Dial", "Analog"),
  ANALOG_SQUARE_TANK("Cartier Square Tank", "Analog"),
  ANALOG_SECTOR_DIAL("1930s Sector Dial", "Analog"),
  ANALOG_DAYLIGHT_DISK("Rotating Day/Night Disk", "Analog"),
  ANALOG_DOT_INDEX("Braun Dot Index Dial", "Analog"),
  ANALOG_NO_HANDS_ORBIT("Orbital Dot Hands", "Analog"),

  // 3. Mechanical, Flip & Segment Hardware (14)
  SPLIT_FLAP_FLIP("Airport Split-Flap", "Hardware"),
  NIXIE_TUBE_GLOW("Amber Nixie Tubes", "Hardware"),
  SEVEN_SEGMENT_LED("7-Segment LED", "Hardware"),
  FOURTEEN_SEGMENT_ALPHANUM("14-Segment Alphanum", "Hardware"),
  DOT_MATRIX("Dot Matrix", "Hardware"),
  SOLARI_BOARD("Solari Departure Board", "Hardware"),
  EINK_INK_SLAB("E-Ink Sharp Slab", "Hardware"),
  CASSETTE_COUNTER("Cassette Tape Counter", "Hardware"),
  VFD_CYAN_TUBE("VFD Cyan Vacuum Tube", "Hardware"),
  MECHANICAL_ODOMETER("Mechanical Odometer", "Hardware"),
  BRASS_PRESSURE_GAUGE("Pressure Gauge Dial", "Hardware"),
  TAPE_REEL_TIME("Reel-to-Reel Spools", "Hardware"),
  THERMOMETER_COLUMN("Mercury Column Bars", "Hardware"),
  ABACUS_BEADS("Binary Abacus Beads", "Hardware"),

  // 4. Binary, Code & Telemetry HUD (14)
  FUTURISTIC_HUD("Futuristic HUD", "HUD"),
  BINARY_MATRIX_DOTS("BCD Binary LED Grid", "HUD"),
  HEXADECIMAL_TIME("Hexadecimal Clock", "HUD"),
  MORSE_CODE_PULSE("Morse Code Signal", "HUD"),
  TERMINAL_BASH_PROMPT("Terminal \$ time", "HUD"),
  JSON_OBJECT_CLOCK("JSON Payload Readout", "HUD"),
  RADAR_SONAR_SWEEP("Sonar Radar Sweep", "HUD"),
  OSCILLOSCOPE_WAVE("Sine Oscilloscope", "HUD"),
  EQUALIZER_BARS("Audio EQ Time Bars", "HUD"),
  FLIGHT_ALTIMETER("Flight HUD Altimeter", "HUD"),
  F1_PIT_TELEMETRY("F1 Pit Wall Lap Timer", "HUD"),
  CYBER_BRACKET_VISOR("Cyber Tactical Visor", "HUD"),
  MATRIX_DATA_STREAM("Matrix Telemetry Rail", "HUD"),
  UTC_ZULU_DISPATCH("UTC Zulu Dispatch", "HUD"),

  // 5. Progress Arcs, Rings & Astronomy (14)
  ORBIT_RING("Orbit Arc", "Orbital"),
  CHRONO_KINETIC("Kinetic Poster", "Orbital"),
  SOLAR_ZENITH_ARC("Solar Horizon Arc", "Orbital"),
  LUNAR_PHASE_DIAL("Lunar Phase Ring", "Orbital"),
  DAY_PROGRESS_BAR("24H Day Progress Bar", "Orbital"),
  POMODORO_RING_60("60-Minute Arc Ring", "Orbital"),
  CONCENTRIC_HALO("Triple Concentric Halo", "Orbital"),
  SPIRAL_HELIX_DIAL("Fibonacci Spiral Arc", "Orbital"),
  HOURGLASS_SAND_BAR("Digital Hourglass Bar", "Orbital"),
  PENDULUM_SWING("Kinetic Pendulum Arc", "Orbital"),
  CONSTELLATION_NODES("Star Constellation", "Orbital"),
  TIDAL_SINUSOID("Tidal Wave Horizon", "Orbital"),
  SUNDIAL_GNOMON("Geometric Sundial", "Orbital"),
  ECLIPSE_CORONA("Solar Eclipse Corona", "Orbital"),

  // 6. Bento, Glass & Console Blocks (14)
  GEOMETRIC_GRID("Bauhaus Bento Grid", "Blocks"),
  GLASS_MORPHIC_SPLIT("Frosted Split Glass", "Blocks"),
  FROSTED_BENTO_QUAD("4-Tile Glass Bento", "Blocks"),
  PS5_FLOATING_PILL("PS5 Console Bar", "Console"),
  XBOX_BLADE_COUNTER("Xbox Series Blade", "Console"),
  STEAM_FPS_COUNTER("Steam Deck FPS Pill", "Console"),
  METRO_LIVE_TILE_CLOCK("Metro Rectangular Tile", "Console"),
  PILL_STACK_VERTICAL("Stacked Dual Pills", "Blocks"),
  CARD_STAMP_POSTAGE("Postage Stamp Perforated", "Blocks"),
  NEUMORPHIC_EMBOSS("Soft Embossed Tile", "Blocks"),
  BRUTALIST_BOX_STAMP("Brutalist Thick Frame", "Blocks"),
  MAC_MENU_BAR_TIME("Desktop Status Strip", "Console"),
  DOUBLE_BORDER_FRAME("Double Hairline Box", "Blocks"),
  FLOATING_RIBBON_TAG("Folded Ribbon Tag", "Blocks"),

  // 7. Word, Prose & Editorial Art (14)
  WORD_CLOCK("Word Clock", "Editorial"),
  WORD_MATRIX_GRID("Illuminated Word Matrix", "Editorial"),
  POETIC_TIME_OF_DAY("Poetic Daypart Prose", "Editorial"),
  FUZZY_QUARTER_PAST("Quarter-Past Conversational", "Editorial"),
  ROMAN_NUMERAL_DIGITAL("Roman Numerals (XII:XL)", "Editorial"),
  JAPANESE_KANJI_TIME("Japanese Kanji Time", "Editorial"),
  BRAILLE_TACTILE_DOTS("Braille Tactile Pattern", "Editorial"),
  NEWSPAPER_MASTHEAD("Broadsheet Masthead", "Editorial"),
  CALLIGRAPHY_SIGNATURE("Editorial Script Signature", "Editorial"),
  TYPEWRITER_SLIP("Typewriter Paper Slip", "Editorial"),
  CHALK_SLATE_SKETCH("Chalkboard Margin Note", "Editorial"),
  EDITORIAL_BYLINE("Magazine Spine Vertical", "Editorial"),
  ARCHITECT_DIMENSION("CAD Blueprint Dimension", "Editorial"),
  MINIMAL_DOT_COUNT("Tally Dots & Numerals", "Editorial"),

  NONE("No Clock", "Hidden"),
}

enum class LauncherUiSurface(
  val displayName: String,
  val tagline: String,
  val category: String,
  val isLightSurface: Boolean = false,
) {
  WALLPAPER_MINIMAL("Wallpaper Minimal", "Pure full-bleed wallpaper with clean clock & A–Z edge index", "Minimal"),
  PS5_CONSOLE_HUB("PlayStation 5 Hub", "Sleek floating top status bar, luminous hero card & horizontal console tile strip", "Console & Gaming"),
  XBOX_DYNAMIC_BLADES("Xbox Series Blades", "Carbon asymmetric live blades, accent trim & quick-jump bento dashboard", "Console & Gaming"),
  GAMING_STEAM_DECK("Steam Deck Setup", "Tactical RGB telemetry top bar, featured library card & quick-play deck", "Console & Gaming"),
  MONOLITH_NOIR("Monolith Noir", "Ultra-dark AMOLED editorial minimalism with thin 1dp hairlines & quick pin list", "Minimal"),
  DAYLIGHT_SWISS_LIGHT("Swiss Daylight", "Crisp bright daylight off-white grid surface with bold ink contrast & red accents", "Light & Paper", isLightSurface = true),
  NOTHING_GLYPH_OS("Nothing OS Glyph", "Industrial monochrome hardware pills, dot-matrix telemetry & crimson status dot", "Minimal"),
  APPLE_GLASS_BENTO("Frosted Glass Bento", "Layered translucent acrylic bento cards for calendar, music & 2x2 quick apps", "Glass & Desktop"),
  JAPANDI_EDITORIAL("Japandi Warm Paper", "Warm sandstone washi cards, serene greeting & tactile rounded oat app shelf", "Light & Paper", isLightSurface = true),
  RETRO_CRT_TERMINAL("Retro CRT Terminal", "Phosphor green CLI prompt header, ASCII bordered stats & instant app commands", "Retro & Cyber"),
  MAC_STAGE_DOCK("Desktop Stage & Dock", "Floating top desktop bar with rounded translucent app dock shelf along bottom", "Glass & Desktop"),
  CYBER_HUD_DECK("Cyberpunk Netrunner", "Cut-corner neon tactical brackets, live telemetry HUD & matrix launcher rail", "Retro & Cyber"),
  METRO_LIVE_TILES("Metro Live Tiles", "Bold edge-to-edge rectangular color-blocked live tiles with crisp lowercase headers", "Glass & Desktop"),
  EINK_PAPER_READER("E-Ink Digital Paper", "Zero-glare high-contrast black-on-paper distraction-free shelf with 1.5dp ink frames", "Light & Paper", isLightSurface = true),
  CINEMA_POSTER_STAGE("Cinema Spotlight", "Anamorphic widescreen stage, spotlight featured app poster & bottom filmstrip", "Editorial"),
}

enum class AlphabetLayout(val displayName: String) {
  STRAIGHT_VERTICAL("Straight Line"),
  CIRCULAR("Round Arc"),
  OVAL("Soft Oval"),
}

enum class AlphabetPosition(val displayName: String) {
  RIGHT("Right Edge"),
  LEFT("Left Edge"),
}

enum class ListAlignment(val displayName: String) {
  START("Left"),
  CENTER("Center"),
  END("Right"),
}

enum class ListAnimation(val displayName: String) {
  FLUID_FADE("Fluid Fade"),
  SLIDE_FROM_EDGE("Slide from Edge"),
  SCALE_POP("Scale Pop"),
  NONE("Instant (None)"),
}

enum class AppRowOrientation(val displayName: String) {
  ICON_START("Icon Left"),
  ICON_END("Icon Right"),
  ICON_TOP("Stacked Vertical"),
}

enum class AppListOrder(val displayName: String) {
  ALPHABETICAL("A → Z"),
  REVERSE_ALPHABETICAL("Z → A"),
  BOTTOM_UP("Bottom-Up"),
}

enum class WidgetShape(val displayName: String) {
  ROUNDED("Rounded"),
  PILL("Pill"),
  SQUIRCLE("Squircle"),
  CUT_CORNER("Cut Corner"),
  CIRCLE("Circle"),
  SQUARE("Square"),
}

enum class WidgetOrientation(val displayName: String) {
  HORIZONTAL("Landscape"),
  VERTICAL("Portrait"),
  SQUARE("Square"),
}

enum class ButtonShape(val displayName: String) {
  CIRCLE("Circle"),
  SQUIRCLE("Squircle"),
  PILL("Pill"),
  DIAMOND("Diamond"),
}

enum class VisualEffectStyle(val displayName: String) {
  NONE("Clean"),
  GLOW("Soft Glow"),
  RING("Thin Ring"),
  FROST("Translucent Glass"),
}

enum class FloatingActionType(val displayName: String) {
  NONE("Unassigned"),
  OPEN_QUICK_PANEL("Open Quick-Access Panel"),
  LAUNCH_APP("Launch Assigned App"),
  TOGGLE_MUSIC("Play / Pause Music"),
  TOGGLE_ZEN_MODE("Toggle Zen Mode"),
  PLAY_WELCOME_CHIME("Play Welcome Chime"),
  OPEN_USAGE_BREAKER("Open Usage Breaker"),
  OPEN_SYSTEM_SETTINGS("Open Android Settings"),
  OPEN_WIFI_SETTINGS("Open Wi-Fi Settings"),
  OPEN_CUSTOMIZE("Open Customize"),
  REVEAL_HIDDEN_APPS("Reveal Hidden Apps"),
  OPEN_APP_LIST("Open App List"),
  OPEN_WIDGET_FOLDERS("Open App Folders"),
}

enum class FloatingGestureSlot(val displayName: String) {
  SINGLE_TAP("Single Tap"),
  DOUBLE_TAP("Double Tap"),
  TRIPLE_TAP("Triple Tap"),
  LONG_PRESS("Long Press"),
  SWIPE_UP("Slide Up"),
  SWIPE_DOWN("Slide Down"),
  SWIPE_LEFT("Slide Left"),
  SWIPE_RIGHT("Slide Right"),
}

@Immutable
data class FloatingGestureBinding(
  val actionType: FloatingActionType = FloatingActionType.NONE,
  val targetPackage: String? = null,
  val targetActivity: String? = null,
  val customLabel: String? = null,
)

enum class WallpaperSource(val displayName: String) {
  BUNDLED("Depth Scenes"),
  LIVE_CANVAS("Live Motion Scenes"),
  CUSTOM_IMAGE("Custom Photo"),
  SYSTEM_LIVE("System Wallpaper"),
}

enum class LiveWallpaperPreset(
  val id: String,
  val displayName: String,
  val primaryArgb: Long,
  val secondaryArgb: Long,
  val accentArgb: Long,
) {
  AURORA_SILK("live_aurora", "Aurora Silk", 0xFF090D14, 0xFF13293D, 0xFF34D399),
  TOPOGRAPHY_INK("live_topo", "Topography Ink", 0xFF0A0B0E, 0xFF171A21, 0xFFE4E4E7),
  NOCTURNE_MESH("live_nocturne", "Nocturne Warmth", 0xFF0F0B0A, 0xFF281812, 0xFFF59E0B),
  TIDAL_ORBIT("live_orbit", "Tidal Orbit", 0xFF090D16, 0xFF162238, 0xFF60A5FA),
  PRISM_PAPER("live_paper", "Swiss Daylight", 0xFFECECE6, 0xFFD9DDD7, 0xFF18181B),
  SOLAR_ECLIPSE("live_eclipse", "Solar Eclipse", 0xFF050507, 0xFF1F1426, 0xFFFB7185),
  SYNTH_HORIZON("live_synth", "Synth Horizon", 0xFF0D041A, 0xFF2A0845, 0xFFFF2A85),
  MATCHA_MIST("live_matcha", "Wabi Matcha", 0xFF121813, 0xFF223026, 0xFFA3E635),
  SANDSTONE_WARM("live_sandstone", "Washi Sand", 0xFFF3EFE6, 0xFFE2D9C8, 0xFF7C2D12),
  CYBER_GRID("live_cyber", "Cyber Matrix", 0xFF050A08, 0xFF0D231B, 0xFF22D3EE),
}

enum class BundledWallpaper(
  val id: String,
  val displayName: String,
  val drawableResId: Int,
  val defaultDepthSplit: Float,
) {
  F1_PADDOCK("f1_paddock", "F1 Paddock Stand", R.drawable.default_f1_wallpaper, 0.36f),
  ALPINE_MIST("alpine_mist", "Alpine Mist", R.drawable.img_wall_alpine_mist, 0.38f),
  ZEN_STONE("zen_stone", "Zen Monolith", R.drawable.img_wall_zen_stone, 0.42f),
  OBSIDIAN_DUNES("obsidian_dunes", "Obsidian Dunes", R.drawable.img_wall_obsidian_dunes, 0.56f),
  GLACIAL_RAPIDS("glacial_rapids", "Glacial Rapids", R.drawable.img_wall_glacial_rapids, 0.48f),
}

enum class WallpaperEffect(val displayName: String) {
  NONE("None"),
  SNOW("Snowfall"),
  RAIN("Night Rain"),
  BUBBLES("Drifting Bubbles"),
  FIREFLIES("Ambient Fireflies"),
}

enum class SecretGestureType(val displayName: String) {
  LETTER("Draw a Letter"),
  CUSTOM_PATH("Draw Custom Symbol"),
  SWIPE_PATTERN("Finger Movement Pattern"),
  TWO_FINGER_TAP("Two-Finger Tap"),
}

enum class SecretGestureAction(val displayName: String) {
  REVEAL_HIDDEN_APPS("Reveal Hidden Apps"),
  OPEN_COLLECTION("Open Hidden Collection"),
  OPEN_PRIVATE_SECTION("Open Private Vault"),
}

enum class WallpaperTapAction(val displayName: String) {
  NONE("Do Nothing"),
  OPEN_APP_LIST("Open App List"),
  TOGGLE_CLOCK("Toggle Clock Visibility"),
  OPEN_CUSTOMIZE("Open Customize"),
}

enum class NotificationPrivacyDefault(val displayName: String) {
  SHOW_PREVIEW("Show Message Preview"),
  HIDE_SENSITIVE("Hide Sender & Body (Count Only)"),
  COUNT_ONLY("Show Unread Count Only"),
}

enum class NotificationMoreAction(val displayName: String) {
  EXPAND_IN_LIST("Expand Preview in List"),
  OPEN_INLINE_SHEET("Open Notification Sheet"),
  OPEN_APP("Launch Application"),
}

enum class MusicPlayerMode(val displayName: String) {
  COMPACT("Compact"),
  EXPANDED("Expanded"),
}

enum class AppIconStyle(val displayName: String) {
  SYSTEM("System Icons"),
  DOODLED("Doodled Sketch"),
  OUTLINE_MONO("Clean Line Art"),
  PIXEL_MONO("Retro Glyph"),
  MONOCHROME_TINT("Monochrome"),
  MINIMAL_CIRCLE("Minimal Circle"),
  TEXT_ONLY("Text Only"),
}

enum class WelcomeSoundStyle(val displayName: String) {
  WARM_CHORD("Warm Ambient Chord"),
  CRYSTAL_HARP("Crystal Harp"),
  SOFT_BELL("Soft Rain Bell"),
  OFF("Off"),
}

@Immutable
data class AppShortcutInfo(
  val id: String,
  val shortLabel: String,
  val longLabel: String,
  val packageName: String,
)

@Immutable
data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val customLabel: String? = null,
  val isHidden: Boolean = false,
  val isLocked: Boolean = false,
  val isZenRestricted: Boolean = false,
  val hideNotificationPreview: Boolean? = null,
  val customIconKey: String? = null,
  val customIconUri: String? = null,
  val customIconShape: WidgetShape? = null,
  val shortcuts: List<AppShortcutInfo> = emptyList(),
  val isSystemApp: Boolean = false,
) {
  val key: String get() = "$packageName/$activityName"
  val displayName: String get() = customLabel?.takeIf { it.isNotBlank() } ?: label
  val indexLetter: String
    get() {
      val first = displayName.trim().firstOrNull()?.uppercaseChar() ?: '#'
      return if (first in 'A'..'Z') first.toString() else "#"
    }
}

@Immutable
data class ClockSettings(
  val style: ClockStyle = ClockStyle.SWISS_SPLIT,
  val orientation: ClockOrientation = ClockOrientation.HORIZONTAL,
  val font: LauncherFont = LauncherFont.INTER,
  val sizeSp: Float = 32f,
  val fontWeight: Int = 600,
  val letterSpacingSp: Float = 0f,
  val alignment: ListAlignment = ListAlignment.START,
  val xFraction: Float = 0.06f,
  val yFraction: Float = 0.05f,
  val colorArgb: Long = 0xFFFFFFFF,
  val accentColorArgb: Long = 0xFF60A5FA,
  val alpha: Float = 0.98f,
  val shadowEnabled: Boolean = true,
  val depthLayerEnabled: Boolean = false,
  val depthSplitRatio: Float = 0.42f,
  val showDate: Boolean = true,
  val use24Hour: Boolean = false,
  val animateSeconds: Boolean = false,
)

@Immutable
data class AppListSettings(
  val iconStyle: AppIconStyle = AppIconStyle.SYSTEM,
  val iconSizeDp: Float = 38f,
  val iconCornerRadiusDp: Float = 11f,
  val textSizeSp: Float = 18f,
  val font: LauncherFont = LauncherFont.INTER,
  val fontWeight: Int = 500,
  val letterSpacingSp: Float = 0f,
  val textAlpha: Float = 1f,
  val rowHeightDp: Float = 54f,
  val spacingDp: Float = 6f,
  val gridColumns: Int = 1,
  val showSectionHeaders: Boolean = true,
  val alignment: ListAlignment = ListAlignment.START,
  val rowOrientation: AppRowOrientation = AppRowOrientation.ICON_START,
  val listOrder: AppListOrder = AppListOrder.ALPHABETICAL,
  val globalIconPackPackage: String? = null,
  val backgroundAlpha: Float = 0.22f,
  val backgroundColorArgb: Long = 0xFF06070B,
  val textColorArgb: Long = 0xFFFFFFFF,
  val animation: ListAnimation = ListAnimation.FLUID_FADE,
)

@Immutable
data class AlphabetNavSettings(
  val enabled: Boolean = true,
  val layout: AlphabetLayout = AlphabetLayout.STRAIGHT_VERTICAL,
  val position: AlphabetPosition = AlphabetPosition.RIGHT,
  val letterSizeSp: Float = 11.5f,
  val fontWeight: Int = 700,
  val spacingDp: Float = 1.5f,
  val font: LauncherFont = LauncherFont.DM_SANS,
  val colorArgb: Long = 0xFFE4E4E7,
  val activeColorArgb: Long = 0xFFFFFFFF,
  val opacity: Float = 0.92f,
  val backgroundColorArgb: Long = 0xFF060709,
  val backgroundAlpha: Float = 0.0f,
  val shape: ButtonShape = ButtonShape.PILL,
  val shadowEnabled: Boolean = true,
  val depthElevationDp: Float = 0f,
  val glowEnabled: Boolean = false,
  val animateSelection: Boolean = true,
)

@Immutable
data class FloatingButtonSettings(
  val enabled: Boolean = true,
  val xFraction: Float = 0.94f,
  val yFraction: Float = 0.94f,
  val sizeDp: Float = 56f,
  val shape: ButtonShape = ButtonShape.CIRCLE,
  val colorArgb: Long = 0xFFFFFFFF,
  val iconColorArgb: Long = 0xFF060709,
  val alpha: Float = 0.94f,
  val panelAlpha: Float = 0.92f,
  val shadowEnabled: Boolean = true,
  val effect: VisualEffectStyle = VisualEffectStyle.FROST,
  val animateInteractions: Boolean = true,
  val bindings: Map<FloatingGestureSlot, FloatingGestureBinding> = defaultFloatingBindings(),
  val quickShortcuts: List<FloatingGestureBinding> = defaultQuickShortcuts(),
  val customImagePath: String? = null,
) {
  companion object {
    fun defaultFloatingBindings(): Map<FloatingGestureSlot, FloatingGestureBinding> =
      FloatingGestureSlot.entries.associateWith { slot ->
        when (slot) {
          FloatingGestureSlot.SINGLE_TAP -> FloatingGestureBinding(FloatingActionType.LAUNCH_APP)
          FloatingGestureSlot.LONG_PRESS -> FloatingGestureBinding(FloatingActionType.OPEN_SYSTEM_SETTINGS)
          FloatingGestureSlot.SWIPE_UP -> FloatingGestureBinding(FloatingActionType.OPEN_APP_LIST)
          FloatingGestureSlot.SWIPE_LEFT -> FloatingGestureBinding(FloatingActionType.OPEN_WIDGET_FOLDERS)
          FloatingGestureSlot.SWIPE_RIGHT -> FloatingGestureBinding(FloatingActionType.OPEN_CUSTOMIZE)
          FloatingGestureSlot.SWIPE_DOWN -> FloatingGestureBinding(FloatingActionType.TOGGLE_MUSIC)
          else -> FloatingGestureBinding(FloatingActionType.NONE)
        }
      }

    fun defaultQuickShortcuts(): List<FloatingGestureBinding> =
      listOf(
        FloatingGestureBinding(FloatingActionType.OPEN_APP_LIST, customLabel = "All Apps"),
        FloatingGestureBinding(FloatingActionType.OPEN_WIDGET_FOLDERS, customLabel = "Folders"),
        FloatingGestureBinding(FloatingActionType.OPEN_CUSTOMIZE, customLabel = "Studio"),
        FloatingGestureBinding(FloatingActionType.TOGGLE_ZEN_MODE, customLabel = "Zen Focus"),
      )
  }
}

@Immutable
data class WallpaperSettings(
  val source: WallpaperSource = WallpaperSource.BUNDLED,
  val bundledId: String = BundledWallpaper.F1_PADDOCK.id,
  val livePresetId: String = LiveWallpaperPreset.AURORA_SILK.id,
  val customUri: String? = null,
  val dimAlpha: Float = 0.0f,
  val effect: WallpaperEffect = WallpaperEffect.NONE,
  val effectSpeed: Float = 1.0f,
  val effectIntensity: Float = 0.55f,
  val effectVisibility: Float = 0.75f,
  val batterySaverMode: Boolean = false,
)

@Immutable
data class MusicPlayerSettings(
  val enabled: Boolean = true,
  val alwaysShowWhenIdle: Boolean = false,
  val mode: MusicPlayerMode = MusicPlayerMode.COMPACT,
  val xFraction: Float = 0.5f,
  val yFraction: Float = 0.72f,
  val widthFraction: Float = 0.86f,
  val shape: ButtonShape = ButtonShape.SQUIRCLE,
  val backgroundColorArgb: Long = 0xFF101216,
  val backgroundAlpha: Float = 0.78f,
  val accentColorArgb: Long = 0xFFFFFFFF,
  val textColorArgb: Long = 0xFFFFFFFF,
  val font: LauncherFont = LauncherFont.INTER,
  val effect: VisualEffectStyle = VisualEffectStyle.FROST,
)

@Immutable
data class SecretGestureSettings(
  val enabled: Boolean = false,
  val areaX: Float = 0.15f,
  val areaY: Float = 0.52f,
  val areaWidth: Float = 0.70f,
  val areaHeight: Float = 0.30f,
  val gestureType: SecretGestureType = SecretGestureType.LETTER,
  val action: SecretGestureAction = SecretGestureAction.REVEAL_HIDDEN_APPS,
  val hapticFeedback: Boolean = true,
  val visualTrailFeedback: Boolean = true,
  val targetCollectionPackages: Set<String> = emptySet(),
  val hasRecordedGesture: Boolean = false,
  val hasRecoveryPin: Boolean = false,
)

@Immutable
data class NotificationSettings(
  val showSummariesInAppList: Boolean = true,
  val defaultPrivacy: NotificationPrivacyDefault = NotificationPrivacyDefault.SHOW_PREVIEW,
  val moreAction: NotificationMoreAction = NotificationMoreAction.EXPAND_IN_LIST,
  val inlineReplyEnabled: Boolean = true,
)

@Immutable
data class AppLockSettings(
  val enabled: Boolean = false,
  val graceTimeoutSeconds: Int = 30,
  val allowDeviceCredentialFallback: Boolean = true,
)

@Immutable
data class ZenModeSettings(
  val active: Boolean = false,
  val endsAtEpochMillis: Long = 0L,
  val defaultDurationMinutes: Int = 30,
  val scheduleEnabled: Boolean = false,
  val scheduleStartHour: Int = 22,
  val scheduleEndHour: Int = 7,
  val exceptionPackages: Set<String> = emptySet(),
)

@Immutable
data class UsageBreakerSettings(
  val enabled: Boolean = true,
  val pauseDelaySeconds: Int = 5,
  val globalBreakUntilMillis: Long = 0L,
  val dailyScreenGoalMinutes: Int = 180,
)

@Immutable
data class AppUsageRule(
  val packageName: String,
  val dailyLimitMinutes: Int = 30,
  val mindfulPauseEnabled: Boolean = true,
  val allowPassUntilMillis: Long = 0L,
)

@Immutable
data class AppUsageSummary(
  val packageName: String,
  val minutesUsedToday: Int,
  val rule: AppUsageRule?,
)

@Immutable
data class GeneralSettings(
  val onboardingCompleted: Boolean = false,
  val onboardingAudioEnabled: Boolean = true,
  val defaultHomePromptDismissed: Boolean = false,
  val wallpaperTapAction: WallpaperTapAction = WallpaperTapAction.NONE,
  val hapticFeedback: Boolean = true,
  val highContrastMode: Boolean = false,
  val welcomeSound: WelcomeSoundStyle = WelcomeSoundStyle.WARM_CHORD,
)

@Immutable
data class WidgetDashboardSettings(
  val gridMode: Boolean = true,
  val columns: Int = 2,
  val gridSpacingDp: Float = 12f,
  val cardCornerRadiusDp: Float = 22f,
  val cardAlpha: Float = 0.84f,
  val showCardBorders: Boolean = true,
  val showPageIndicator: Boolean = true,
)

@Immutable
data class LauncherSettings(
  val activeThemeId: String = "theme_rapids_signature",
  val uiSurface: LauncherUiSurface = LauncherUiSurface.WALLPAPER_MINIMAL,
  val clock: ClockSettings = ClockSettings(),
  val appList: AppListSettings = AppListSettings(),
  val alphabetNav: AlphabetNavSettings = AlphabetNavSettings(),
  val floatingButton: FloatingButtonSettings = FloatingButtonSettings(),
  val wallpaper: WallpaperSettings = WallpaperSettings(),
  val musicPlayer: MusicPlayerSettings = MusicPlayerSettings(),
  val widgetDashboard: WidgetDashboardSettings = WidgetDashboardSettings(),
  val secretGesture: SecretGestureSettings = SecretGestureSettings(),
  val notifications: NotificationSettings = NotificationSettings(),
  val appLock: AppLockSettings = AppLockSettings(),
  val zenMode: ZenModeSettings = ZenModeSettings(),
  val usageBreaker: UsageBreakerSettings = UsageBreakerSettings(),
  val general: GeneralSettings = GeneralSettings(),
)

enum class ThemeModuleType(val displayName: String) {
  UI_SURFACE("UI Surface Shell"),
  CLOCK("Clock"),
  FONT("Typography"),
  ICONS("App List & Icons"),
  WIDGET_GRID("Widget Grid"),
  ALPHABET("Alphabet Nav"),
  WALLPAPER_EFFECTS("Wallpaper & Effects"),
  FLOATING_BUTTON("Shortcut Button"),
  MUSIC_PLAYER("Music Player"),
}

@Immutable
data class ModularTheme(
  val id: String,
  val name: String,
  val description: String,
  val isBuiltIn: Boolean = false,
  val category: String = "Custom",
  val accentColorArgb: Long = 0xFFFFFFFF,
  val uiSurface: LauncherUiSurface = LauncherUiSurface.WALLPAPER_MINIMAL,
  val clock: ClockSettings = ClockSettings(),
  val appList: AppListSettings = AppListSettings(),
  val widgetDashboard: WidgetDashboardSettings = WidgetDashboardSettings(),
  val alphabetNav: AlphabetNavSettings = AlphabetNavSettings(),
  val wallpaper: WallpaperSettings = WallpaperSettings(),
  val floatingButton: FloatingButtonSettings = FloatingButtonSettings(),
  val musicPlayer: MusicPlayerSettings = MusicPlayerSettings(),
)

enum class WidgetPlacementArea(val displayName: String) {
  HOME_SCREEN("Main Screen"),
  WIDGET_CLOSET("Widget Closet"),
}

@Immutable
data class AppFolder(
  val id: Long = 0L,
  val name: String,
  val packages: List<String> = emptyList(),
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

@Immutable
data class PlacedWidget(
  val id: Long = 0L,
  val appWidgetId: Int = -1,
  val widgetType: WidgetType = WidgetType.ANDROID_APP_WIDGET,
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
  val widgetShape: WidgetShape = WidgetShape.ROUNDED,
  val orientation: WidgetOrientation = WidgetOrientation.HORIZONTAL,
  val placementArea: WidgetPlacementArea = if (showOnHome) WidgetPlacementArea.HOME_SCREEN else WidgetPlacementArea.WIDGET_CLOSET,
)

enum class WidgetType(val displayName: String) {
  ANDROID_APP_WIDGET("System Widget"),
  BUILTIN_CLOCK("Digital Clock"),
  BUILTIN_MUSIC("Now Playing"),
  BUILTIN_CALENDAR("Day & Date"),
  BUILTIN_NOTES("Quick Note"),
  BUILTIN_SYSTEM_INFO("Battery, RAM & Storage"),
  BUILTIN_WEATHER_ATMOS("Daylight & Phase"),
  BUILTIN_USAGE_BREAKER("Usage Breaker & Focus"),
  BUILTIN_STEP_TIMER("Focus Timer (25m)"),
  BUILTIN_QUICK_TOGGLES("Quick Settings Bar"),
  BUILTIN_QUOTES_MANTRA("Daily Intention"),
  BUILTIN_APP_FOLDER("App Folder Widget"),
}

@Immutable
data class MediaPlaybackState(
  val isActive: Boolean = false,
  val packageName: String? = null,
  val appLabel: String? = null,
  val title: String = "",
  val artist: String = "",
  val album: String = "",
  val isPlaying: Boolean = false,
  val artwork: Bitmap? = null,
  val durationMs: Long = 0L,
  val positionMs: Long = 0L,
  val queueTitles: List<String> = emptyList(),
  val outputDeviceName: String = "Phone Speaker",
  val canPlayPause: Boolean = false,
  val canSkipNext: Boolean = false,
  val canSkipPrevious: Boolean = false,
)

@Immutable
data class AppNotificationSummary(
  val packageName: String,
  val senderOrTitle: String,
  val previewText: String,
  val messageCount: Int,
  val conversationCount: Int,
  val hasReplyAction: Boolean,
  val latestKey: String,
  val postTime: Long,
)

fun Long.toComposeColor(): Color = Color(this.toInt())
