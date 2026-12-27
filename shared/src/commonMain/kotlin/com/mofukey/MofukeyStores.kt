package com.mofukey

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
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

enum class MofukeyTab(
    val key: String,
    val label: String,
    val icon: String,
) {
    Home("home", "主页", "house"),
    Circles("circles", "圈子", "compass"),
    Messages("messages", "消息", "message-circle"),
    Me("me", "我的", "user"),
}

fun defaultTabOrder(): List<String> = MofukeyTab.entries.map { it.key }

fun normalizedTabOrder(order: List<String>): List<String> {
    val known = MofukeyTab.entries.map { it.key }.toSet()
    return (order.filter { it in known }.distinct() + defaultTabOrder().filter { it !in order }).toList()
}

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
    val tabOrder: List<String> = defaultTabOrder(),
    val tabCompact: Boolean = false,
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
class MofukeySettingsState(private val store: KeyValueStore) {
    var settings by mutableStateOf(store.readThemeSettings())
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
        if (persist) store.writeThemeSettings(next)
    }

    fun persist() {
        store.writeThemeSettings(settings)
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

}

@Stable
class MofukeyProfileState(private val store: KeyValueStore) {
    var avatarPath by mutableStateOf(store.getString(KEY_AVATAR))
        private set

    var coverPath by mutableStateOf(store.getString(KEY_COVER))
        private set

    var profile by mutableStateOf(store.readProfile())
        private set

    var pendingReview by mutableStateOf(store.readPendingReview())
        private set

    fun setAvatar(path: String) {
        avatarPath = path
        store.putString(KEY_AVATAR, path)
    }

    fun setCover(path: String) {
        coverPath = path
        store.putString(KEY_COVER, path)
    }

    fun clearImages() {
        avatarPath = null
        coverPath = null
        store.remove(KEY_AVATAR, KEY_COVER)
    }

    fun updateProfile(transform: (MofukeyProfile) -> MofukeyProfile) {
        val next = transform(profile)
        if (next == profile) return
        profile = next
        store.writeProfile(next)
    }

    fun submitReview(draft: ProfileReviewDraft) {
        pendingReview = draft
        store.putString(KEY_PENDING_REVIEW, MofukeyJson.encodeToString(draft))
    }

    fun clearReview() {
        pendingReview = null
        store.remove(KEY_PENDING_REVIEW)
    }

    /**
     * 保留会员购买与切换逻辑，当前商店不再展示会员入口，后续由独立会员页或活动接入。
     */
    fun buyMembership(tier: MemberTier): Boolean {
        val current = profile
        if (tier.name in current.ownedMemberships) {
            if (current.membership != tier) {
                updateProfile { it.copy(membership = tier) }
            }
            return true
        }
        if (current.coins < tier.price) return false
        updateProfile {
            it.copy(
                coins = it.coins - tier.price,
                ownedMemberships = it.ownedMemberships + tier.name,
                membership = tier,
            )
        }
        return true
    }

    fun approvePendingReview() {
        val draft = pendingReview ?: return
        avatarPath = draft.avatarPath
        coverPath = draft.coverPath
        storePath(KEY_AVATAR, draft.avatarPath)
        storePath(KEY_COVER, draft.coverPath)
        val canUseBadge = profile.hasMemberBadgeSlot
        val nextProfile = profile.copy(
            nameBadgeText = if (canUseBadge) draft.badgeText.orEmpty() else "",
            nameBadgeImagePath = if (canUseBadge) draft.badgeImagePath else null,
        )
        profile = nextProfile
        store.writeProfile(nextProfile)
        clearReview()
    }

    private fun storePath(key: String, value: String?) {
        if (value == null) store.remove(key) else store.putString(key, value)
    }

    private companion object {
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
        const val KEY_PENDING_REVIEW = "pending_profile_review"
    }
}

private fun KeyValueStore.readThemeSettings(): MofukeyThemeSettings {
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
        tabOrder = getString(KEY_TAB_ORDER, null)
            ?.split(',')
            ?.filter { it.isNotBlank() }
            ?.let(::normalizedTabOrder)
            ?: defaults.tabOrder,
        tabCompact = getBoolean(KEY_TAB_COMPACT, defaults.tabCompact),
    )
}

private fun KeyValueStore.writeThemeSettings(value: MofukeyThemeSettings) {
    putString(KEY_COLOR_SCHEME_MODE, value.colorSchemeMode.name)
    putInt(KEY_COLOR, value.keyColorArgb)
    putString(KEY_PALETTE_STYLE, value.paletteStyle.name)
    putFloat(KEY_CONTRAST, value.contrastLevel)
    putBoolean(KEY_PURE_BLACK, value.pureBlackDark)
    putBoolean(KEY_GLASS_ENABLED, value.glassEnabled)
    putString(KEY_GLASS_STYLE, value.glassStyle.name)
    putBoolean(KEY_GLASS_ADAPTIVE, value.glassAdaptive)
    putBoolean(KEY_GLASS_TINT_ENABLED, value.glassTintEnabled)
    putInt(KEY_GLASS_TINT, value.glassTintArgb)
    putBoolean(KEY_SCROLL_EDGE_ENABLED, value.scrollEdgeEnabled)
    putString(KEY_SCROLL_EDGE_STYLE, value.scrollEdgeStyle.name)
    putString(KEY_GRAPHICS_LEVEL, value.graphicsLevel.name)
    putBoolean(KEY_GLSL_ENABLED, value.glslEnabled)
    putBoolean(KEY_FORCE_GLSL, value.forceGlsl)
    putBoolean(KEY_LEGACY_FULL_GLASS, value.legacyFullLiquidGlass)
    putString(KEY_TAB_LABEL_MODE, value.tabLabelMode.name)
    putBoolean(KEY_TAB_ADAPTIVE, value.tabAdaptiveNavigation)
    putBoolean(KEY_TAB_FLOATING_RAIL, value.tabFloatingRail)
    putBoolean(KEY_TAB_COLLAPSE, value.tabCollapseOnScroll)
    putBoolean(KEY_TAB_SWIPE, value.tabSwipeEnabled)
    putBoolean(KEY_TAB_MOTION, value.tabMotionEnabled)
    putString(KEY_TAB_ORDER, value.tabOrder.joinToString(","))
    putBoolean(KEY_TAB_COMPACT, value.tabCompact)
}

private fun KeyValueStore.readProfile(): MofukeyProfile {
    val defaults = MofukeyProfile()
    return MofukeyProfile(
        displayName = getString("display_name", null) ?: defaults.displayName,
        bio = getString("bio", null) ?: defaults.bio,
        frame = enumValue("avatar_frame", defaults.frame),
        title = getString("selected_title", null) ?: defaults.title,
        membership = enumValue("membership", defaults.membership),
        nameMark = enumValue("name_mark", defaults.nameMark),
        nameBadgeText = getString("name_badge_text", null) ?: defaults.nameBadgeText,
        nameBadgeImagePath = getString("name_badge_image_path", null)?.takeIf { it.isNotEmpty() },
        coins = getInt("coins", defaults.coins),
        ownedFrames = getStringSet("owned_frames", emptySet()).ifEmpty { defaults.ownedFrames },
        ownedTitles = getStringSet("owned_titles", emptySet()).ifEmpty { defaults.ownedTitles },
        ownedMarks = getStringSet("owned_marks", emptySet()).ifEmpty { defaults.ownedMarks },
        ownedMemberships = getStringSet("owned_memberships", emptySet()).ifEmpty { defaults.ownedMemberships },
    )
}

private fun KeyValueStore.writeProfile(value: MofukeyProfile) {
    putString("display_name", value.displayName)
    putString("bio", value.bio)
    putString("avatar_frame", value.frame.name)
    putString("selected_title", value.title)
    putString("membership", value.membership.name)
    putString("name_mark", value.nameMark.name)
    putString("name_badge_text", value.nameBadgeText)
    putString("name_badge_image_path", value.nameBadgeImagePath.orEmpty())
    putInt("coins", value.coins)
    putStringSet("owned_frames", value.ownedFrames)
    putStringSet("owned_titles", value.ownedTitles)
    putStringSet("owned_marks", value.ownedMarks)
    putStringSet("owned_memberships", value.ownedMemberships)
}

private fun KeyValueStore.readPendingReview(): ProfileReviewDraft? {
    val raw = getString("pending_profile_review") ?: return null
    return runCatching { MofukeyJson.decodeFromString<ProfileReviewDraft>(raw) }.getOrNull()
}

private inline fun <reified T : Enum<T>> KeyValueStore.enumValue(key: String, fallback: T): T {
    val stored = getString(key) ?: return fallback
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
private const val KEY_TAB_ORDER = "tab_order"
private const val KEY_TAB_COMPACT = "tab_compact"
