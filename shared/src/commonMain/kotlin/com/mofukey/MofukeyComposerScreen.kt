package com.mofukey

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.toImmutableList
import ui.feice.mochi.basic.MochiBarButton
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.Text
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListPickerRow
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.theme.MochiTheme

@Composable
internal fun PostComposerScreen(
    socialState: MofukeySocialState,
    profileState: MofukeyProfileState,
    initialBoardId: String?,
    onPublished: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val boardOptions = remember { Boards.map { it.name }.toImmutableList() }
    val initialIndex = Boards.indexOfFirst { it.id == initialBoardId }.takeIf { it >= 0 } ?: 0
    var boardIndex by rememberSaveable { mutableIntStateOf(initialIndex) }
    var text by rememberSaveable { mutableStateOf("") }
    var preview by rememberSaveable { mutableStateOf(false) }

    MochiLazyCompactTitleScaffold(
        title = "发布动态",
        navigationIcon = { MochiBackButton() },
        actions = {
            MochiBarButton(
                text = "发布",
                onClick = {
                    socialState.publishPost(
                        boardId = Boards[boardIndex].id,
                        text = text,
                    )
                    onMessage("动态已发布到「${Boards[boardIndex].name}」")
                    onPublished()
                },
                enabled = text.isNotBlank(),
                navId = "compose.publish",
            )
        },
        contentSpacing = 16.dp,
    ) {
        item {
            MochiListSection(header = "发布到") {
                MochiListPickerRow(
                    title = "圈子",
                    options = boardOptions,
                    selectedIndex = boardIndex,
                    onSelect = { boardIndex = it },
                )
            }
        }
        item {
            MochiListSection(
                header = "正文",
                footer = "支持 Markdown：标题、粗体、斜体、删除线、行内代码、代码块、列表、引用、链接和分割线。",
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MochiListDefaults.RowPadding, vertical = 14.dp),
                ) {
                    if (preview) {
                        MarkdownText(
                            text = text.ifBlank { "还没有内容。" },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        MochiTextField(
                            value = text,
                            onValueChange = { if (it.length <= 1000) text = it },
                            placeholder = "分享此刻的想法…",
                            singleLine = false,
                            maxLines = 10,
                            maxLength = 1000,
                        )
                    }
                }
            }
        }
        item {
            MochiListSection {
                MochiListRow(
                    title = "Markdown 预览",
                    subtitle = if (preview) "当前显示渲染结果" else "当前显示编辑框",
                    trailing = {
                        MochiSwitch(
                            checked = preview,
                            onCheckedChange = { preview = it },
                        )
                    },
                )
                MochiListRow(
                    title = "发布身份",
                    value = profileState.profile.displayName,
                )
            }
        }
    }
}
