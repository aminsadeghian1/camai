package com.camai.android.navigation

import java.net.URI

sealed interface CamaiDeepLinkResult {
    data class Destination(val destination: CamaiDestination) : CamaiDeepLinkResult

    data object Rejected : CamaiDeepLinkResult
}

object CamaiDeepLink {
    const val Scheme = "camai"
    const val Host = "open"

    fun parse(rawUri: String?): CamaiDeepLinkResult {
        if (rawUri.isNullOrBlank()) return CamaiDeepLinkResult.Rejected
        val uri = runCatching { URI(rawUri) }.getOrNull()
            ?: return CamaiDeepLinkResult.Rejected

        if (!uri.scheme.equals(Scheme, ignoreCase = true)) return CamaiDeepLinkResult.Rejected
        if (!uri.host.equals(Host, ignoreCase = true)) return CamaiDeepLinkResult.Rejected
        if (uri.rawQuery != null || uri.rawFragment != null) return CamaiDeepLinkResult.Rejected

        val segments = uri.path
            ?.trim('/')
            ?.split('/')
            ?.filter { segment -> segment.isNotEmpty() }
            ?: return CamaiDeepLinkResult.Rejected
        if (segments.size != 1) return CamaiDeepLinkResult.Rejected

        val destination = CamaiDestination.fromRoute(segments.single())
            ?: return CamaiDeepLinkResult.Rejected
        if (destination == CamaiDestination.NotFound) return CamaiDeepLinkResult.Rejected

        return CamaiDeepLinkResult.Destination(destination)
    }
}
