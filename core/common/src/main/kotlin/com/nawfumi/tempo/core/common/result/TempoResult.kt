package com.nawfumi.tempo.core.common.result

import kotlinx.coroutines.CancellationException

/**
 * Outcome of a domain operation.
 *
 * Use cases return this instead of throwing so callers (and tests) can handle
 * validation and storage failures explicitly.
 */
sealed interface TempoResult<out T> {
    data class Success<T>(val value: T) : TempoResult<T>

    data class Failure(val error: TempoError) : TempoResult<Nothing>
}

/** A domain-level failure. */
sealed interface TempoError {
    val message: String

    /** User input is invalid. [field] identifies the offending input when known. */
    data class Validation(
        override val message: String,
        val field: String? = null,
    ) : TempoError

    /** The requested record does not exist (or is a tombstone). */
    data class NotFound(override val message: String) : TempoError

    /** Persistence or another unexpected failure. */
    data class Storage(
        override val message: String,
        val cause: Throwable? = null,
    ) : TempoError
}

/** Transforms a successful value, leaving failures untouched. */
inline fun <T, R> TempoResult<T>.map(transform: (T) -> R): TempoResult<R> = when (this) {
    is TempoResult.Success -> TempoResult.Success(transform(value))
    is TempoResult.Failure -> this
}

/** Runs [action] when the result is successful. */
inline fun <T> TempoResult<T>.onSuccess(action: (T) -> Unit): TempoResult<T> {
    if (this is TempoResult.Success) action(value)
    return this
}

/** Runs [action] when the result is a failure. */
inline fun <T> TempoResult<T>.onFailure(action: (TempoError) -> Unit): TempoResult<T> {
    if (this is TempoResult.Failure) action(error)
    return this
}

/** Returns the successful value, or `null` for a failure. */
fun <T> TempoResult<T>.getOrNull(): T? = (this as? TempoResult.Success)?.value

/**
 * Runs [block] and converts unexpected exceptions into a [TempoError.Storage].
 *
 * [CancellationException] is rethrown so coroutine cancellation keeps working.
 */
suspend inline fun <T> tempoCatching(crossinline block: suspend () -> T): TempoResult<T> =
    try {
        TempoResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        TempoResult.Failure(
            TempoError.Storage(e.message ?: "Unexpected error", e),
        )
    }
