package io.github.gitgeshizzle.karoob54.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate

/**
 * karoo-ext's ViewEmitter silently drops an updateView that comes within ~900 ms of the
 * previous one. Fields that only redraw on change would then stay stuck on a stale value
 * (seen at start-up: several state changes in a burst left fields showing "—").
 *
 * Collects at most one value per [intervalMs] and always delivers the latest one: while
 * [render] waits out the interval, newer values are conflated rather than lost.
 */
suspend fun <T> Flow<T>.collectThrottled(intervalMs: Long = VIEW_UPDATE_INTERVAL_MS, render: (T) -> Unit) {
    conflate().collect {
        render(it)
        delay(intervalMs)
    }
}

/** Just above karoo-ext's 900 ms updateView limit. */
const val VIEW_UPDATE_INTERVAL_MS = 1_000L
