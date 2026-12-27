package com.mofukey

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSegmentedDefaults
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.Text
import ui.feice.mochi.icons.MochiLucideIcon
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.shape.MochiCapsule
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.prominent

@Composable
internal fun MofukeySplashScreen(onFinished: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
        label = "splash-progress",
    )
    val scale = 0.84f + progress * 0.16f

    LaunchedEffect(Unit) {
        started = true
        delay(3000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MochiTheme.colorScheme.primaryContainer)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MofukeyLogo(
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
                size = 116.dp,
            )
            Spacer(Modifier.height(22.dp))
            Text(
                text = "Mofukey",
                style = MochiTheme.textStyles.largeTitle,
                color = MochiTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "加载你的动态与记忆",
                style = MochiTheme.textStyles.body,
                color = MochiTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
            )
            Spacer(Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .width(132.dp)
                    .height(4.dp)
                    .clip(MochiCapsule)
                    .background(MochiTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(MochiCapsule)
                        .background(MochiTheme.colorScheme.primary),
                )
            }
        }
        MochiButton(
            onClick = onFinished,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 16.dp),
            style = MochiButtonStyle.Tonal,
        ) {
            Text("跳过")
        }
    }
}

@Composable
internal fun MofukeyAuthScreen(
    auth: MofukeyAuthState,
    profileState: MofukeyProfileState,
    onAuthenticated: () -> Unit,
) {
    var mode by rememberSaveable { mutableStateOf(0) }
    var displayName by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val registering = mode == 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MochiDefaults.groupedBackground())
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MofukeyLogo(size = 82.dp)
            Spacer(Modifier.height(18.dp))
            Text(
                text = if (registering) "创建 Mofukey 账号" else "欢迎回到 Mofukey",
                style = MochiTheme.textStyles.headlineMedium.prominent(),
                color = MochiTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "登录后同步你的主题、资料与动态记忆",
                style = MochiTheme.textStyles.subhead,
                color = MochiTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(24.dp))

        MochiSegmentedControl(
            selectedIndex = mode,
            onSelect = {
                mode = it
                error = null
            },
            items = persistentListOf("登录", "注册"),
            modifier = Modifier.fillMaxWidth(),
            behavior = MochiSegmentedDefaults.behavior(height = 34.dp),
        )

        Spacer(Modifier.height(14.dp))

        MochiListCard(
            showDividers = false,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MochiListDefaults.RowPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MochiTextField(
                    value = username,
                    onValueChange = {
                        if (it.length <= if (registering) 20 else 100) username = it
                        error = null
                    },
                    placeholder = if (registering) {
                        "用户名（5–15 位字母、数字、下划线）"
                    } else {
                        "用户名或邮箱"
                    },
                    maxLength = if (registering) 20 else 100,
                    leading = { MochiLucideIcon("at-sign", size = 20.dp) },
                )
                if (registering) {
                    MochiTextField(
                        value = displayName,
                        onValueChange = {
                            if (it.length <= 50) displayName = it
                            error = null
                        },
                        placeholder = "显示名称（昵称，最多 50 个字符）",
                        maxLength = 50,
                        leading = { MochiLucideIcon("user-round", size = 20.dp) },
                    )
                    MochiTextField(
                        value = email,
                        onValueChange = {
                            if (it.length <= 100) email = it
                            error = null
                        },
                        placeholder = "邮箱（可选，用于邮箱登录）",
                        maxLength = 100,
                        leading = { MochiLucideIcon("mail", size = 20.dp) },
                    )
                }
                MochiTextField(
                    value = password,
                    onValueChange = {
                        if (it.length <= 40) password = it
                        error = null
                    },
                    placeholder = "密码（至少 6 位）",
                    maxLength = 40,
                    secure = true,
                    leading = { MochiLucideIcon("lock", size = 20.dp) },
                )
                if (registering) {
                    MochiTextField(
                        value = confirmPassword,
                        onValueChange = {
                            if (it.length <= 40) confirmPassword = it
                            error = null
                        },
                        placeholder = "再次输入密码",
                        maxLength = 40,
                        secure = true,
                        leading = { MochiLucideIcon("lock", size = 20.dp) },
                    )
                }
                error?.let {
                    Text(
                        text = it,
                        style = MochiTheme.textStyles.footnote,
                        color = MochiTheme.colorScheme.error,
                    )
                }
                MochiButton(
                    onClick = {
                        val result = if (registering) {
                            auth.register(displayName, username, password, confirmPassword, email)
                        } else {
                            auth.login(username, password)
                        }
                        if (result.success) {
                            auth.currentDisplayName?.let { name ->
                                if (name.isNotBlank()) {
                                    profileState.updateProfile { it.copy(displayName = name) }
                                }
                            }
                            onAuthenticated()
                        } else {
                            error = result.message
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    style = MochiButtonStyle.Filled,
                ) {
                    Text(if (registering) "注册并进入" else "登录")
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = "本地演示账号：${MofukeyAuthState.DemoUsername} / ${MofukeyAuthState.DemoPassword}",
            style = MochiTheme.textStyles.footnote,
            color = MochiTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}
