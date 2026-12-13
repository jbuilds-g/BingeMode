package com.jbuilds.bingemode.ui.viewmodel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class DiscoveryStateTest {
    @Test
    fun blankKeysSkipTheFeed() = runBlocking {
        for (key in listOf("", "  \n")) {
            val states = discoveryStates(key) { error("Unexpected fetch") }.toList()
            assertEquals(listOf(DiscoveryState.NEEDS_KEY), states)
        }
    }

    @Test
    fun configuredKeyLoadsOnceThenShowsFeed() = runBlocking {
        var calls = 0
        val states = discoveryStates("key") { calls++ }.toList()
        assertEquals(1, calls)
        assertEquals(listOf(DiscoveryState.LOADING, DiscoveryState.READY), states)
    }

    @Test
    fun rejectedKeyReopensSetup() = runBlocking {
        val states = discoveryStates("bad") {
            val response = Response.error<Unit>(401, "".toResponseBody())
            throw RuntimeException("TMDB request failed", HttpException(response))
        }.toList()
        assertEquals(listOf(DiscoveryState.LOADING, DiscoveryState.INVALID_KEY), states)
    }

    @Test
    fun networkFailureOffersRetry() = runBlocking {
        val states = discoveryStates("key") { throw IOException() }.toList()
        assertEquals(listOf(DiscoveryState.LOADING, DiscoveryState.FAILED), states)
    }

    @Test(expected = CancellationException::class)
    fun cancellationDoesNotBecomeAnError() {
        runBlocking {
            discoveryStates("key") { throw CancellationException() }.toList()
        }
    }
}
