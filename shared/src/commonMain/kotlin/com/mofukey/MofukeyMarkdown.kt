package com.mofukey

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ui.feice.mochi.markdown.MochiMarkdown

@Composable
internal fun MarkdownText(
    text: String,
    modifier: Modifier = Modifier,
) {
    MochiMarkdown(
        text = text,
        modifier = modifier,
    )
}
