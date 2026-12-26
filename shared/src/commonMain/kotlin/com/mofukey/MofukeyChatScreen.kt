package com.mofukey

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import ui.feice.mochi.basic.MochiComposerBar
import ui.feice.mochi.basic.MochiToolbarScaffold
import ui.feice.mochi.basic.Text
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiTitleBar
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme

private data class ChatLine(val text: String, val mine: Boolean)

@Composable
internal fun ChatDetailScreen(userId: String) {
    val user = SampleUsers.firstOrNull { it.id == userId }
    if (user == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MochiDefaults.groupedBackground()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MochiTitleBar(
                title = "聊天",
                navigationIcon = { MochiBackButton() },
            )
            Text(
                text = "找不到这个聊天对象。",
                modifier = Modifier.padding(24.dp),
            )
        }
        return
    }

    var draft by rememberSaveable { mutableStateOf("") }
    val messages = remember(user.id) {
        mutableStateListOf(
            ChatLine("今晚的风很适合散步。", mine = false),
            ChatLine("要不要一起去看看？", mine = false),
            ChatLine("好呀，等我把手头的事忙完。", mine = true),
        )
    }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    MochiToolbarScaffold(
        modifier = Modifier.fillMaxSize(),
        toolbar = {
            MochiComposerBar(
                value = draft,
                onValueChange = { draft = it },
                onSend = {
                    if (draft.isNotBlank()) {
                        messages += ChatLine(draft.trim(), mine = true)
                        draft = ""
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
                placeholder = "给 ${user.name} 发消息…",
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MochiDefaults.groupedBackground()),
        ) {
            MochiTitleBar(
                title = user.name,
                navigationIcon = { MochiBackButton() },
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 108.dp),
            ) {
                items(messages.size, key = { messages[it].hashCode() + it }) { index ->
                    val line = messages[index]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (line.mine) Arrangement.End else Arrangement.Start,
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .clip(MochiRoundedRectangle(18.dp))
                                .background(
                                    if (line.mine) {
                                        MochiTheme.colorScheme.primary
                                    } else {
                                        MochiTheme.colorScheme.surfaceContainerHigh
                                    },
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = line.text,
                                style = MochiTheme.textStyles.body,
                                color = if (line.mine) {
                                    MochiTheme.colorScheme.onPrimary
                                } else {
                                    MochiTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
