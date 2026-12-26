package com.mofukey

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.DefaultKeyColor
import ui.feice.mochi.theme.MochiGlass
import ui.feice.mochi.theme.MochiGlassStyle
import ui.feice.mochi.theme.MochiGraphics
import ui.feice.mochi.theme.MochiGraphicsLevel
import ui.feice.mochi.theme.MochiMaterials
import ui.feice.mochi.theme.MochiScrollEdge
import ui.feice.mochi.theme.MochiTopBarStyle
import ui.feice.mochi.theme.PaletteStyle
import ui.feice.mochi.theme.ThemeController
import ui.feice.mochi.theme.mochiGlassMaterials

enum class AppearanceMode { System, Light, Dark }

enum class TabLabelMode { All, SelectedOnly, IconsOnly }

val ColorSchemeMode.appearanceMode: AppearanceMode
    get() = when (this) {
        ColorSchemeMode.System, ColorSchemeMode.MonetSystem -> AppearanceMode.System
        ColorSchemeMode.Light, ColorSchemeMode.MonetLight -> AppearanceMode.Light
        ColorSchemeMode.Dark, ColorSchemeMode.MonetDark -> AppearanceMode.Dark
    }

val ColorSchemeMode.usesWallpaper: Boolean
    get() = when (this) {
        ColorSchemeMode.MonetSystem, ColorSchemeMode.MonetLight, ColorSchemeMode.MonetDark -> true
        else -> false
    }

fun colorSchemeModeOf(appearance: AppearanceMode, wallpaper: Boolean): ColorSchemeMode = when (appearance) {
    AppearanceMode.System -> if (wallpaper) ColorSchemeMode.MonetSystem else ColorSchemeMode.System
    AppearanceMode.Light -> if (wallpaper) ColorSchemeMode.MonetLight else ColorSchemeMode.Light
    AppearanceMode.Dark -> if (wallpaper) ColorSchemeMode.MonetDark else ColorSchemeMode.Dark
}

fun ColorSchemeMode.withoutWallpaper(): ColorSchemeMode = when (this) {
    ColorSchemeMode.MonetSystem -> ColorSchemeMode.System
    ColorSchemeMode.MonetLight -> ColorSchemeMode.Light
    ColorSchemeMode.MonetDark -> ColorSchemeMode.Dark
    else -> this
}

data class MofukeyThemeSettings(
    val colorSchemeMode: ColorSchemeMode = ColorSchemeMode.MonetSystem,
    val keyColorArgb: Int = DefaultKeyColor.toArgb(),
    val paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    val contrastLevel: Float = 0f,
    val pureBlackDark: Boolean = false,
    val glassEnabled: Boolean = false,
    val glassStyle: MochiGlassStyle = MochiGlassStyle.Regular,
    val glassAdaptive: Boolean = true,
    val glassTintEnabled: Boolean = false,
    val glassTintArgb: Int = 0xFF0A84FF.toInt(),
    val scrollEdgeEnabled: Boolean = true,
    val scrollEdgeStyle: MochiTopBarStyle = MochiTopBarStyle.Frosted,
    val graphicsLevel: MochiGraphicsLevel = MochiGraphicsLevel.High,
    val glslEnabled: Boolean = true,
    val forceGlsl: Boolean = false,
    val legacyFullLiquidGlass: Boolean = false,
    val tabLabelMode: TabLabelMode = TabLabelMode.All,
    val tabAdaptiveNavigation: Boolean = true,
    val tabFloatingRail: Boolean = false,
    val tabCollapseOnScroll: Boolean = true,
    val tabSwipeEnabled: Boolean = true,
    val tabMotionEnabled: Boolean = true,
)

fun MofukeyThemeSettings.toMaterials(): MochiMaterials {
    val edge = if (scrollEdgeEnabled) MochiScrollEdge.of(scrollEdgeStyle) else null
    if (!glassEnabled) return MochiMaterials(scrollEdge = edge)

    val glass = MochiGlass(
        style = glassStyle,
        tint = if (glassTintEnabled) Color(glassTintArgb) else null,
        adaptive = glassAdaptive,
    )
    return mochiGlassMaterials(glass = glass, scrollEdge = edge)
}

@Stable
class MofukeySettingsState(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var settings by mutableStateOf(preferences.readThemeSettings())
        private set

    val controller = ThemeController(
        colorSchemeMode = settings.colorSchemeMode,
        keyColor = Color(settings.keyColorArgb),
        paletteStyle = settings.paletteStyle,
        contrastLevel = settings.contrastLevel.toDouble(),
        pureBlackDark = settings.pureBlackDark,
    )

    init {
        applyGraphics(settings)
    }

    fun update(
        persist: Boolean = true,
        transform: (MofukeyThemeSettings) -> MofukeyThemeSettings,
    ) {
        val next = transform(settings)
        if (next == settings) return
        settings = next
        controller.colorSchemeMode = next.colorSchemeMode
        controller.keyColor = Color(next.keyColorArgb)
        controller.paletteStyle = next.paletteStyle
        controller.contrastLevel = next.contrastLevel.toDouble()
        controller.pureBlackDark = next.pureBlackDark
        applyGraphics(next)
        if (persist) preferences.writeThemeSettings(next)
    }

    fun persist() {
        preferences.writeThemeSettings(settings)
    }

    fun reset() {
        update { MofukeyThemeSettings() }
    }

    private fun applyGraphics(value: MofukeyThemeSettings) {
        MochiGraphics.level = value.graphicsLevel
        MochiGraphics.glslEnabled = value.glslEnabled
        MochiGraphics.forceGlsl = value.forceGlsl
        MochiGraphics.legacyFullLiquidGlass = value.legacyFullLiquidGlass
    }

    private companion object {
        const val PREFERENCES_NAME = "mofukey_theme"
    }
}

@Stable
class MofukeyProfileState(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    var avatarPath by mutableStateOf(preferences.getString(KEY_AVATAR, null))
        private set

    var coverPath by mutableStateOf(preferences.getString(KEY_COVER, null))
        private set

    var profile by mutableStateOf(preferences.readProfile())
        private set

    fun setAvatar(path: String) {
        avatarPath = path
        preferences.edit().putString(KEY_AVATAR, path).apply()
    }

    fun setCover(path: String) {
        coverPath = path
        preferences.edit().putString(KEY_COVER, path).apply()
    }

    fun clearImages() {
        avatarPath = null
        coverPath = null
        preferences.edit().remove(KEY_AVATAR).remove(KEY_COVER).apply()
        profileImageFile(appContext, AvatarFileName).delete()
        profileImageFile(appContext, CoverFileName).delete()
    }

    fun updateProfile(transform: (MofukeyProfile) -> MofukeyProfile) {
        val next = transform(profile)
        if (next == profile) return
        profile = next
        preferences.writeProfile(next)
    }

    private companion object {
        const val PREFERENCES_NAME = "mofukey_profile"
        const val KEY_AVATAR = "avatar_path"
        const val KEY_COVER = "cover_path"
        const val KEY_NAME = "display_name"
        const val KEY_BIO = "bio"
        const val KEY_FRAME = "avatar_frame"
        const val KEY_TITLE = "selected_title"
        const val KEY_MEMBERSHIP = "membership"
        const val KEY_NAME_MARK = "name_mark"
        const val KEY_COINS = "coins"
        const val KEY_OWNED_FRAMES = "owned_frames"
        const val KEY_OWNED_TITLES = "owned_titles"
        const val KEY_OWNED_MARKS = "owned_marks"
        const val KEY_OWNED_MEMBERSHIPS = "owned_memberships"
    }
}

private fun SharedPreferences.readThemeSettings(): MofukeyThemeSettings {
    val defaults = MofukeyThemeSettings()
    return MofukeyThemeSettings(
        colorSchemeMode = enumValue(KEY_COLOR_SCHEME_MODE, defaults.colorSchemeMode),
        keyColorArgb = getInt(KEY_COLOR, defaults.keyColorArgb),
        paletteStyle = enumValue(KEY_PALETTE_STYLE, defaults.paletteStyle),
        contrastLevel = getFloat(KEY_CONTRAST, defaults.contrastLevel),
        pureBlackDark = getBoolean(KEY_PURE_BLACK, defaults.pureBlackDark),
        glassEnabled = getBoolean(KEY_GLASS_ENABLED, defaults.glassEnabled),
        glassStyle = enumValue(KEY_GLASS_STYLE, defaults.glassStyle),
        glassAdaptive = getBoolean(KEY_GLASS_ADAPTIVE, defaults.glassAdaptive),
        glassTintEnabled = getBoolean(KEY_GLASS_TINT_ENABLED, defaults.glassTintEnabled),
        glassTintArgb = getInt(KEY_GLASS_TINT, defaults.glassTintArgb),
        scrollEdgeEnabled = getBoolean(KEY_SCROLL_EDGE_ENABLED, defaults.scrollEdgeEnabled),
        scrollEdgeStyle = enumValue(KEY_SCROLL_EDGE_STYLE, defaults.scrollEdgeStyle),
        graphicsLevel = enumValue(KEY_GRAPHICS_LEVEL, defaults.graphicsLevel),
        glslEnabled = getBoolean(KEY_GLSL_ENABLED, defaults.glslEnabled),
        forceGlsl = getBoolean(KEY_FORCE_GLSL, defaults.forceGlsl),
        legacyFullLiquidGlass = getBoolean(KEY_LEGACY_FULL_GLASS, defaults.legacyFullLiquidGlass),
        tabLabelMode = enumValue(KEY_TAB_LABEL_MODE, defaults.tabLabelMode),
        tabAdaptiveNavigation = getBoolean(KEY_TAB_ADAPTIVE, defaults.tabAdaptiveNavigation),
        tabFloatingRail = getBoolean(KEY_TAB_FLOATING_RAIL, defaults.tabFloatingRail),
        tabCollapseOnScroll = getBoolean(KEY_TAB_COLLAPSE, defaults.tabCollapseOnScroll),
        tabSwipeEnabled = getBoolean(KEY_TAB_SWIPE, defaults.tabSwipeEnabled),
        tabMotionEnabled = getBoolean(KEY_TAB_MOTION, defaults.tabMotionEnabled),
    )
}

private fun SharedPreferences.writeThemeSettings(value: MofukeyThemeSettings) {
    edit()
        .putString(KEY_COLOR_SCHEME_MODE, value.colorSchemeMode.name)
        .putInt(KEY_COLOR, value.keyColorArgb)
        .putString(KEY_PALETTE_STYLE, value.paletteStyle.name)
        .putFloat(KEY_CONTRAST, value.contrastLevel)
        .putBoolean(KEY_PURE_BLACK, value.pureBlackDark)
        .putBoolean(KEY_GLASS_ENABLED, value.glassEnabled)
        .putString(KEY_GLASS_STYLE, value.glassStyle.name)
        .putBoolean(KEY_GLASS_ADAPTIVE, value.glassAdaptive)
        .putBoolean(KEY_GLASS_TINT_ENABLED, value.glassTintEnabled)
        .putInt(KEY_GLASS_TINT, value.glassTintArgb)
        .putBoolean(KEY_SCROLL_EDGE_ENABLED, value.scrollEdgeEnabled)
        .putString(KEY_SCROLL_EDGE_STYLE, value.scrollEdgeStyle.name)
        .putString(KEY_GRAPHICS_LEVEL, value.graphicsLevel.name)
        .putBoolean(KEY_GLSL_ENABLED, value.glslEnabled)
        .putBoolean(KEY_FORCE_GLSL, value.forceGlsl)
        .putBoolean(KEY_LEGACY_FULL_GLASS, value.legacyFullLiquidGlass)
        .putString(KEY_TAB_LABEL_MODE, value.tabLabelMode.name)
        .putBoolean(KEY_TAB_ADAPTIVE, value.tabAdaptiveNavigation)
        .putBoolean(KEY_TAB_FLOATING_RAIL, value.tabFloatingRail)
        .putBoolean(KEY_TAB_COLLAPSE, value.tabCollapseOnScroll)
        .putBoolean(KEY_TAB_SWIPE, value.tabSwipeEnabled)
        .putBoolean(KEY_TAB_MOTION, value.tabMotionEnabled)
        .apply()
}

private fun SharedPreferences.readProfile(): MofukeyProfile {
    val defaults = MofukeyProfile()
    return MofukeyProfile(
        displayName = getString("display_name", null) ?: defaults.displayName,
        bio = getString("bio", null) ?: defaults.bio,
        frame = enumValue("avatar_frame", defaults.frame),
        title = getString("selected_title", null) ?: defaults.title,
        membership = enumValue("membership", defaults.membership),
        nameMark = enumValue("name_mark", defaults.nameMark),
        coins = getInt("coins", defaults.coins),
        ownedFrames = getStringSet("owned_frames", null)?.toSet() ?: defaults.ownedFrames,
        ownedTitles = getStringSet("owned_titles", null)?.toSet() ?: defaults.ownedTitles,
        ownedMarks = getStringSet("owned_marks", null)?.toSet() ?: defaults.ownedMarks,
        ownedMemberships = getStringSet("owned_memberships", null)?.toSet() ?: defaults.ownedMemberships,
    )
}

private fun SharedPreferences.writeProfile(value: MofukeyProfile) {
    edit()
        .putString("display_name", value.displayName)
        .putString("bio", value.bio)
        .putString("avatar_frame", value.frame.name)
        .putString("selected_title", value.title)
        .putString("membership", value.membership.name)
        .putString("name_mark", value.nameMark.name)
        .putInt("coins", value.coins)
        .putStringSet("owned_frames", value.ownedFrames)
        .putStringSet("owned_titles", value.ownedTitles)
        .putStringSet("owned_marks", value.ownedMarks)
        .putStringSet("owned_memberships", value.ownedMemberships)
        .apply()
}

private inline fun <reified T : Enum<T>> SharedPreferences.enumValue(key: String, fallback: T): T {
    val stored = getString(key, null) ?: return fallback
    return enumValues<T>().firstOrNull { it.name == stored } ?: fallback
}

private const val KEY_COLOR_SCHEME_MODE = "color_scheme_mode"
private const val KEY_COLOR = "key_color"
private const val KEY_PALETTE_STYLE = "palette_style"
private const val KEY_CONTRAST = "contrast_level"
private const val KEY_PURE_BLACK = "pure_black_dark"
private const val KEY_GLASS_ENABLED = "glass_enabled"
private const val KEY_GLASS_STYLE = "glass_style"
private const val KEY_GLASS_ADAPTIVE = "glass_adaptive"
private const val KEY_GLASS_TINT_ENABLED = "glass_tint_enabled"
private const val KEY_GLASS_TINT = "glass_tint"
private const val KEY_SCROLL_EDGE_ENABLED = "scroll_edge_enabled"
private const val KEY_SCROLL_EDGE_STYLE = "scroll_edge_style"
private const val KEY_GRAPHICS_LEVEL = "graphics_level"
private const val KEY_GLSL_ENABLED = "glsl_enabled"
private const val KEY_FORCE_GLSL = "force_glsl"
private const val KEY_LEGACY_FULL_GLASS = "legacy_full_glass"
private const val KEY_TAB_LABEL_MODE = "tab_label_mode"
private const val KEY_TAB_ADAPTIVE = "tab_adaptive_navigation"
private const val KEY_TAB_FLOATING_RAIL = "tab_floating_rail"
private const val KEY_TAB_COLLAPSE = "tab_collapse_on_scroll"
private const val KEY_TAB_SWIPE = "tab_swipe_enabled"
private const val KEY_TAB_MOTION = "tab_motion_enabled"
