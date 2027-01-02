package com.mofukey

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import ui.feice.mochi.ios.Ios
import ui.feice.mochi.m3.Material
import ui.feice.mochi.m3.M3ControlStyle
import ui.feice.mochi.nothing.Nothing
import ui.feice.mochi.theme.MochiGlass
import ui.feice.mochi.theme.MochiGlassStyle
import ui.feice.mochi.theme.MochiGraphics
import ui.feice.mochi.theme.MochiGraphicsLevel
import ui.feice.mochi.theme.MochiListStyle
import ui.feice.mochi.theme.MochiLook
import ui.feice.mochi.theme.MochiLookColors
import ui.feice.mochi.theme.MochiLooks
import ui.feice.mochi.theme.MochiTopBarStyle
import ui.feice.mochi.theme.defaultTextStyles
import ui.feice.mochi.theme.withSerifDisplay

enum class AppearanceMode { System, Light, Dark }

private const val DefaultGlassTintArgb = 0xFF0A84FF.toInt()

enum class MofukeyThemePreset(val label: String) {
    Mochi("Mochi"),
    Material("Material 3"),
    Ios("iOS"),
    Nothing("Nothing"),
    ;

    val look: MochiLook
        get() = when (this) {
            Mochi -> MochiLooks.Mochi
            Material -> MochiLooks.Material
            Ios -> MochiLooks.Ios
            Nothing -> MochiLooks.Nothing
        }
}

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

data class MofukeyThemeSettings(
    val look: MofukeyThemePreset = MofukeyThemePreset.Mochi,
    val appearance: AppearanceMode = AppearanceMode.System,
    val pureBlackDark: Boolean? = null,
    val tonalSurfaces: Boolean? = null,
    val listStyle: MochiListStyle? = null,
    val m3Controls: Boolean? = null,
    val serifDisplay: Boolean = false,
    val glassEnabled: Boolean? = null,
    val glassStyle: MochiGlassStyle? = null,
    val glassAdaptive: Boolean? = null,
    val glassTintEnabled: Boolean? = null,
    val glassTintArgb: Int? = null,
    val glassSpacing: Float? = null,
    val scrollEdgeEnabled: Boolean? = null,
    val scrollEdgeStyle: MochiTopBarStyle? = null,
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

fun MofukeyThemeSettings.selectLook(value: MofukeyThemePreset): MofukeyThemeSettings = copy(
    look = value,
    pureBlackDark = null,
    tonalSurfaces = null,
    listStyle = null,
    m3Controls = null,
    serifDisplay = false,
    glassEnabled = null,
    glassStyle = null,
    glassAdaptive = null,
    glassTintEnabled = null,
    glassTintArgb = null,
    glassSpacing = null,
    scrollEdgeEnabled = null,
    scrollEdgeStyle = null,
)

val MofukeyThemeSettings.effectivePureBlackDark: Boolean
    get() = pureBlackDark ?: look.look.pureBlackDark ?: (look == MofukeyThemePreset.Ios)

val MofukeyThemeSettings.effectiveListStyle: MochiListStyle
    get() = listStyle ?: look.look.lists

val MofukeyThemeSettings.effectiveTonalSurfaces: Boolean
    get() = tonalSurfaces ?: look.look.colors.tonalSurfaces

val MofukeyThemeSettings.effectiveM3Controls: Boolean
    get() = m3Controls ?: (look.look.controls != null)

val MofukeyThemeSettings.effectiveGlassEnabled: Boolean
    get() = glassEnabled ?: (look.look.glass != null)

val MofukeyThemeSettings.effectiveGlassStyle: MochiGlassStyle
    get() = glassStyle ?: look.look.glass?.style ?: MochiGlassStyle.Regular

val MofukeyThemeSettings.effectiveGlassAdaptive: Boolean
    get() = glassAdaptive ?: look.look.glass?.adaptive ?: true

val MofukeyThemeSettings.effectiveGlassTintEnabled: Boolean
    get() = glassTintEnabled ?: (look.look.glass?.tint != null)

val MofukeyThemeSettings.effectiveGlassTintArgb: Int
    get() = glassTintArgb ?: look.look.glass?.tint?.toArgb() ?: DefaultGlassTintArgb

val MofukeyThemeSettings.effectiveGlassSpacing: Float
    get() = glassSpacing ?: look.look.glass?.spacing?.value ?: 8f

val MofukeyThemeSettings.effectiveScrollEdgeEnabled: Boolean
    get() = scrollEdgeEnabled ?: (look.look.topBar != null)

val MofukeyThemeSettings.effectiveScrollEdgeStyle: MochiTopBarStyle
    get() = scrollEdgeStyle ?: look.look.topBar ?: MochiTopBarStyle.Frosted

fun MofukeyThemeSettings.toLook(): MochiLook {
    val base = look.look
    val customGlass = if (effectiveGlassEnabled) {
        MochiGlass(
            style = effectiveGlassStyle,
            tint = if (effectiveGlassTintEnabled) Color(effectiveGlassTintArgb) else null,
            adaptive = effectiveGlassAdaptive,
            spacing = effectiveGlassSpacing.dp,
        )
    } else {
        null
    }
    return base.customize {
        pureBlackDark = this@toLook.pureBlackDark
        if (look == MofukeyThemePreset.Mochi || look == MofukeyThemePreset.Material) {
            colors = MochiLookColors.wallpaper(tonalSurfaces = effectiveTonalSurfaces)
        }
        if (serifDisplay) {
            textStyles = defaultTextStyles().withSerifDisplay()
        }
        lists = effectiveListStyle
        controls = if (effectiveM3Controls) M3ControlStyle else null
        this.glass = customGlass
        topBar = if (effectiveScrollEdgeEnabled) effectiveScrollEdgeStyle else null
    }
}

@Stable
class MofukeySettingsState(private val store: KeyValueStore) {
    var settings by mutableStateOf(store.readThemeSettings())
        private set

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
        val nextProfile = profile.copy(
            nameBadgeText = "",
            nameBadgeImagePath = null,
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
    val legacyMode = getString(KEY_COLOR_SCHEME_MODE, null)
    val appearance = getString(KEY_APPEARANCE, null)
        ?.let { stored -> AppearanceMode.entries.firstOrNull { it.name == stored } }
        ?: when {
            legacyMode?.endsWith("Light") == true -> AppearanceMode.Light
            legacyMode?.endsWith("Dark") == true -> AppearanceMode.Dark
            else -> AppearanceMode.System
        }
    return MofukeyThemeSettings(
        look = enumValue(KEY_THEME_LOOK, defaults.look),
        appearance = appearance,
        pureBlackDark = getOptionalBoolean(KEY_THEME_PURE_BLACK),
        tonalSurfaces = getOptionalBoolean(KEY_THEME_TONAL_SURFACES),
        listStyle = optionalEnum(KEY_THEME_LIST_STYLE),
        m3Controls = getOptionalBoolean(KEY_THEME_M3_CONTROLS),
        serifDisplay = getBoolean(KEY_THEME_SERIF, defaults.serifDisplay),
        glassEnabled = getOptionalBoolean(KEY_THEME_GLASS_ENABLED),
        glassStyle = optionalEnum(KEY_THEME_GLASS_STYLE),
        glassAdaptive = getOptionalBoolean(KEY_THEME_GLASS_ADAPTIVE),
        glassTintEnabled = getOptionalBoolean(KEY_THEME_GLASS_TINT_ENABLED),
        glassTintArgb = getInt(KEY_THEME_GLASS_TINT, Int.MIN_VALUE).takeUnless { it == Int.MIN_VALUE },
        glassSpacing = getFloat(KEY_THEME_GLASS_SPACING, -1f).takeUnless { it < 0f },
        scrollEdgeEnabled = getOptionalBoolean(KEY_THEME_SCROLL_EDGE_ENABLED),
        scrollEdgeStyle = optionalEnum(KEY_THEME_SCROLL_EDGE_STYLE),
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
    putString(KEY_THEME_LOOK, value.look.name)
    putString(KEY_APPEARANCE, value.appearance.name)
    putOptionalBoolean(KEY_THEME_PURE_BLACK, value.pureBlackDark)
    putOptionalBoolean(KEY_THEME_TONAL_SURFACES, value.tonalSurfaces)
    putOptional(KEY_THEME_LIST_STYLE, value.listStyle?.name)
    putOptionalBoolean(KEY_THEME_M3_CONTROLS, value.m3Controls)
    putBoolean(KEY_THEME_SERIF, value.serifDisplay)
    putOptionalBoolean(KEY_THEME_GLASS_ENABLED, value.glassEnabled)
    putOptional(KEY_THEME_GLASS_STYLE, value.glassStyle?.name)
    putOptionalBoolean(KEY_THEME_GLASS_ADAPTIVE, value.glassAdaptive)
    putOptionalBoolean(KEY_THEME_GLASS_TINT_ENABLED, value.glassTintEnabled)
    putOptionalInt(KEY_THEME_GLASS_TINT, value.glassTintArgb)
    putOptionalFloat(KEY_THEME_GLASS_SPACING, value.glassSpacing)
    putOptionalBoolean(KEY_THEME_SCROLL_EDGE_ENABLED, value.scrollEdgeEnabled)
    putOptional(KEY_THEME_SCROLL_EDGE_STYLE, value.scrollEdgeStyle?.name)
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

private fun KeyValueStore.getOptionalBoolean(key: String): Boolean? =
    when (getInt(key, -1)) {
        1 -> true
        0 -> false
        else -> null
    }

private inline fun <reified T : Enum<T>> KeyValueStore.optionalEnum(key: String): T? =
    getString(key, null)?.let { stored -> enumValues<T>().firstOrNull { it.name == stored } }

private fun KeyValueStore.putOptional(key: String, value: String?) {
    if (value == null) remove(key) else putString(key, value)
}

private fun KeyValueStore.putOptionalBoolean(key: String, value: Boolean?) {
    if (value == null) remove(key) else putInt(key, if (value) 1 else 0)
}

private fun KeyValueStore.putOptionalInt(key: String, value: Int?) {
    if (value == null) remove(key) else putInt(key, value)
}

private fun KeyValueStore.putOptionalFloat(key: String, value: Float?) {
    if (value == null) remove(key) else putFloat(key, value)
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
private const val KEY_THEME_LOOK = "theme_look"
private const val KEY_APPEARANCE = "appearance_mode"
private const val KEY_THEME_PURE_BLACK = "theme_pure_black"
private const val KEY_THEME_TONAL_SURFACES = "theme_tonal_surfaces"
private const val KEY_THEME_LIST_STYLE = "theme_list_style"
private const val KEY_THEME_M3_CONTROLS = "theme_m3_controls"
private const val KEY_THEME_SERIF = "theme_serif_display"
private const val KEY_THEME_GLASS_ENABLED = "theme_glass_enabled"
private const val KEY_THEME_GLASS_STYLE = "theme_glass_style"
private const val KEY_THEME_GLASS_ADAPTIVE = "theme_glass_adaptive"
private const val KEY_THEME_GLASS_TINT_ENABLED = "theme_glass_tint_enabled"
private const val KEY_THEME_GLASS_TINT = "theme_glass_tint"
private const val KEY_THEME_GLASS_SPACING = "theme_glass_spacing"
private const val KEY_THEME_SCROLL_EDGE_ENABLED = "theme_scroll_edge_enabled"
private const val KEY_THEME_SCROLL_EDGE_STYLE = "theme_scroll_edge_style"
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
