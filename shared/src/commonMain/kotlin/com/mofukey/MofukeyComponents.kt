package com.mofukey

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

@Composable
internal fun MofukeyAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    frame: AvatarFrame = AvatarFrame.None,
    image: ImageBitmap? = null,
    imageKey: String? = null,
    initial: String = "M",
    contentDescription: String? = null,
) {
    val frameBrush = frame.brush()
    val base = modifier
        .size(size)
        .then(
            if (contentDescription != null) {
                Modifier.semantics { this.contentDescription = contentDescription }
            } else {
                Modifier
            },
        )
    val outer = if (frameBrush != null) {
        base
            .background(frameBrush, CircleShape)
            .padding(3.dp)
    } else {
        base
    }

    Box(
        modifier = outer
            .clip(CircleShape)
            .background(MochiTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        when {
            image != null -> Image(
                bitmap = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            imageKey != null -> MofukeyImage(
                key = imageKey,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            else -> Text(
                text = initial.take(1).uppercase(),
                style = if (size >= 72.dp) {
                    MochiTheme.textStyles.headlineMedium.prominent()
                } else {
                    MochiTheme.textStyles.navTitle.prominent()
                },
                color = MochiTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
internal fun NameMarkBadge(mark: NameMark, modifier: Modifier = Modifier) {
    when {
        mark.symbol != null -> Text(
            text = mark.symbol,
            style = MochiTheme.textStyles.footnote,
            modifier = modifier.semantics { contentDescription = mark.label },
        )

        mark.glyph != null -> MochiLucideIcon(
            name = mark.glyph,
            size = 14.dp,
            tint = MochiTheme.colorScheme.primary,
            contentDescription = mark.label,
            modifier = modifier,
        )
    }
}

@Composable
internal fun ProfileNameBadge(
    profile: MofukeyProfile,
    modifier: Modifier = Modifier,
) {
    if (!profile.hasMemberBadgeSlot) return
    val image = rememberProfileImage(profile.nameBadgeImagePath)
    when {
        profile.nameBadgeImagePath != null && image != null -> Image(
            bitmap = image,
            contentDescription = "名字标志",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(17.dp)
                .clip(CircleShape),
        )

        profile.nameBadgeText.isNotBlank() -> Text(
            text = profile.nameBadgeText,
            style = MochiTheme.textStyles.footnote,
            modifier = modifier,
        )
    }
}

@Composable
internal fun UserNameBadge(
    user: SocialUser,
    modifier: Modifier = Modifier,
) {
    if (user.membership == MemberTier.Free) return
    val image = rememberProfileImage(user.badgeImagePath)
    when {
        user.badgeImagePath != null && image != null -> Image(
            bitmap = image,
            contentDescription = "名字标志",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(17.dp)
                .clip(CircleShape),
        )

        !user.badgeText.isNullOrBlank() -> Text(
            text = user.badgeText,
            style = MochiTheme.textStyles.footnote,
            modifier = modifier,
        )

        user.nameMark != NameMark.None -> NameMarkBadge(user.nameMark, modifier)
    }
}

@Composable
internal fun SocialAvatar(
    user: SocialUser,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = "${user.name}的头像",
) {
    val image = rememberProfileImage(user.avatarPath)
    MofukeyAvatar(
        modifier = modifier,
        size = size,
        frame = user.frame,
        image = image,
        imageKey = user.avatarKey.takeIf { image == null },
        initial = user.name,
        contentDescription = contentDescription,
    )
}

@Composable
internal fun MofukeyLogo(
    modifier: Modifier = Modifier,
    size: Dp = 108.dp,
    contentDescription: String = "Mofukey 项目 logo",
) {
    val logoImage = LocalPlatformImages.current.rememberSampleImage("app_logo")
    Box(
        modifier = modifier
            .size(size)
            .clip(MochiRoundedRectangle(size * 0.26f))
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        if (logoImage != null) {
            Image(
                bitmap = logoImage,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MochiTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "M",
                    style = MochiTheme.textStyles.headlineLarge.prominent(),
                    color = MochiTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}

@Composable
internal fun LevelBadge(level: Int, modifier: Modifier = Modifier) {
    val color = when (level) {
        0, 1 -> Color(0xFF8A8F98)
        2 -> Color(0xFF3BA55D)
        3 -> Color(0xFF3888D8)
        4 -> Color(0xFFE3A018)
        5 -> Color(0xFFE26A2B)
        else -> Color(0xFFD64545)
    }
    Box(
        modifier = modifier
            .clip(MochiCapsule)
            .background(color)
            .padding(horizontal = 6.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "LV$level",
            style = MochiTheme.textStyles.labelSmall,
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
internal fun UserLevelBadge(experience: Int, modifier: Modifier = Modifier) {
    LevelBadge(MofukeyLevels.levelFor(experience), modifier)
}

@Composable
internal fun MembershipBadge(tier: MemberTier, modifier: Modifier = Modifier) {
    if (tier == MemberTier.Free) return
    val annual = tier == MemberTier.Annual
    val container = if (annual) MochiTheme.colorScheme.primaryContainer else MochiTheme.colorScheme.secondaryContainer
    val content = if (annual) MochiTheme.colorScheme.onPrimaryContainer else MochiTheme.colorScheme.onSecondaryContainer

    Row(
        modifier = modifier
            .clip(MochiCapsule)
            .background(container)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MochiLucideIcon("crown", size = 12.dp, tint = content)
        Spacer(Modifier.width(3.dp))
        Text(
            text = tier.label,
            style = MochiTheme.textStyles.labelSmall,
            color = content,
            maxLines = 1,
        )
    }
}

@Composable
internal fun TitleBadge(title: String, modifier: Modifier = Modifier) {
    if (title.isBlank()) return
    Box(
        modifier = modifier
            .clip(MochiCapsule)
            .background(MochiTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = title,
            style = MochiTheme.textStyles.labelSmall,
            color = MochiTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
        )
    }
}

private fun AvatarFrame.brush(): Brush? = when (this) {
    AvatarFrame.None -> null
    AvatarFrame.Gold -> Brush.sweepGradient(
        listOf(
            Color(0xFFFFE49A),
            Color(0xFFC9922E),
            Color(0xFFFFF5C8),
            Color(0xFFB77A16),
            Color(0xFFFFE49A),
        ),
    )

    AvatarFrame.Ocean -> Brush.sweepGradient(
        listOf(
            Color(0xFF8CE7FF),
            Color(0xFF247BA0),
            Color(0xFFB8F4FF),
            Color(0xFF1E6091),
            Color(0xFF8CE7FF),
        ),
    )

    AvatarFrame.Sakura -> Brush.sweepGradient(
        listOf(
            Color(0xFFFFD1E0),
            Color(0xFFE77FA3),
            Color(0xFFFFF0F6),
            Color(0xFFD65C87),
            Color(0xFFFFD1E0),
        ),
    )

    AvatarFrame.Neon -> Brush.sweepGradient(
        listOf(
            Color(0xFF52F5FF),
            Color(0xFF8A5CFF),
            Color(0xFFFF5CE1),
            Color(0xFF52F5FF),
            Color(0xFF8A5CFF),
        ),
    )
}
