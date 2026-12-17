package com.shopapp.data.remote

import com.shopapp.BuildConfig

fun resolveMediaUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    val trimmed = path.trim()
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return trimmed
    }

    val origin = BuildConfig.API_BASE_URL
        .trimEnd('/')
        .removeSuffix("/api")
        .trimEnd('/')

    val normalizedPath = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
    return "$origin$normalizedPath"
}
