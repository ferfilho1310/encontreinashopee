package br.com.encontreinashopee.core.common

import kotlin.coroutines.cancellation.CancellationException

/** Igual a runCatching, mas deixa o cancelamento de corrotinas seguir normalmente. */
inline fun <T> suspendRunCatching(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        Result.failure(throwable)
    }
