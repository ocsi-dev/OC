package org.ocsigram.lite.common

import kotlinx.coroutines.CoroutineExceptionHandler

val appExceptionHandler = CoroutineExceptionHandler { _, throwable ->
    AppLogger.e("Coroutine", "Unhandled exception", throwable)
}
