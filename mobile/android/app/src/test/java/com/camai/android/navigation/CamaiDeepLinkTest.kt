package com.camai.android.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class CamaiDeepLinkTest {

    @Test
    fun `resolves every registered destination`() {
        CamaiDestination.all
            .filter { destination -> destination != CamaiDestination.NotFound }
            .forEach { destination ->
                assertEquals(
                    CamaiDeepLinkResult.Destination(destination),
                    CamaiDeepLink.parse("camai://open/${destination.route}"),
                )
            }
    }

    @Test
    fun `rejects unknown destinations`() {
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("camai://open/bogus"))
    }

    @Test
    fun `rejects the not-found route as a target`() {
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("camai://open/not_found"))
    }

    @Test
    fun `rejects wrong scheme or host`() {
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("https://open/home"))
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("camai://other/home"))
    }

    @Test
    fun `rejects arguments, fragments, and extra segments`() {
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("camai://open/home?id=123"))
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("camai://open/home#section"))
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("camai://open/home/extra"))
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("camai://open/"))
    }

    @Test
    fun `rejects missing and malformed input`() {
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse(null))
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse(""))
        assertEquals(CamaiDeepLinkResult.Rejected, CamaiDeepLink.parse("not a uri"))
    }
}
