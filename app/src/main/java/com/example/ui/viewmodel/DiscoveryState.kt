package com.jbuilds.bingemode.ui.viewmodel

import com.jbuilds.bingemode.data.model.Show
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException

enum class DiscoveryState { RESTORING, NEEDS_KEY, LOADING, READY, INVALID_KEY, FAILED }

internal fun discoveryStates(key: String, fetchFeed: suspend () -> Unit) = flow {
    if (key.isBlank()) {
        emit(DiscoveryState.NEEDS_KEY)
        return@flow
    }
    emit(DiscoveryState.LOADING)
    fetchFeed()
    emit(DiscoveryState.READY)
}.catch { error ->
    if (error !is Exception || error is kotlinx.coroutines.CancellationException) throw error
    val rejected = generateSequence<Throwable>(error) { it.cause }
        .filterIsInstance<HttpException>()
        .any { it.code() == 401 }
    emit(if (rejected) DiscoveryState.INVALID_KEY else DiscoveryState.FAILED)
}

internal sealed interface LatestSectionState {
    data object Loading : LatestSectionState
    data object Failed : LatestSectionState
    data class Loaded(val items: List<Show>) : LatestSectionState
}
