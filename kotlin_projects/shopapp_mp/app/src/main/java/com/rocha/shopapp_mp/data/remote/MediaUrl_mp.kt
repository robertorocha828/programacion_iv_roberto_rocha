package com.rocha.shopapp_mp.data.remote

import com.rocha.shopapp_mp.BuildConfig



fun resolveMediaUrl(path: String?): String? {
    if (path.isNullOrBlank()) return null
    if (path.startsWith("http://") || path.startsWith("https://")) return path

    val origin = BuildConfig.API_BASE_URL.trimEnd('/').removeSuffix("/api")
    return origin + if (path.startsWith("/")) path else "/$path"
}