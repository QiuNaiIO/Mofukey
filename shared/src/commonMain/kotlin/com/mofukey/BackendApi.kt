package com.mofukey

import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

internal fun reportPayload(
    targetType: String,
    targetId: String,
    reason: String,
    content: String,
    reporter: String,
): String = buildJsonObject {
    put("targetType", targetType)
    put("targetId", targetId)
    put("reason", reason)
    put("content", content)
    put("reporter", reporter)
}.toString()
