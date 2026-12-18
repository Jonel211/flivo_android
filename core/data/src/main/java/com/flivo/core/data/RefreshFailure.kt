package com.flivo.core.data

import com.flivo.core.network.ApiError
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

object RefreshPolicy {
    const val MINIMUM_INTERVAL_MS: Long = 5_000L
    const val POLLING_INTERVAL_MS: Long = 30_000L
}

object RefreshFailure {
    fun isCancellation(error: Throwable): Boolean = error is CancellationException

    fun isAvailabilityFailure(error: Throwable): Boolean {
        if (error is ApiError.HttpError) {
            return error.status == 429 || error.status >= 500
        }
        return error is SocketTimeoutException ||
            error is UnknownHostException ||
            error is ConnectException ||
            error is IOException
    }
}
