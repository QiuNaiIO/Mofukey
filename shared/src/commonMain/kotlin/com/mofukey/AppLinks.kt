package com.mofukey

internal const val MofukeyBackendDomain = "circle.mofukey.top"

internal fun postShareUrl(postId: String): String =
    "https://$MofukeyBackendDomain/post/$postId"

internal fun profileShareUrl(handle: String): String =
    "https://$MofukeyBackendDomain/u/$handle"
