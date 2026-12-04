/*
package utils


import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.sync.Mutex
import kotlin.coroutines.sync.withLock
import kotlin.time.Duration
import kotlin.time.TimeSource

enum class AnsiColor(val code: String) {
    RESET("\u001B[0m"),
    BOLD("\u001B[1m"),
    RED("\u001B[31m"),
    GREEN("\u001B[32m"),
    YELLOW("\u001B[33m"),
    CYAN("\u001B[36m"),
    BG_RED("\u001B[41m"),
    BG_GREEN("\u001B[42m");

    fun paint(text: String, enabled: Boolean = true): String =
        if (enabled) "$code$text${RESET.code}" else text
}

sealed interface CircuitState {
    data object Closed : CircuitState
    data class Open(val openedAt: TimeSource.Monotonic.ValueTimeMark) : CircuitState
    data object HalfOpen : CircuitState
}

class CircuitOpenException(
    val serviceName: String
) : IllegalStateException("Circuit breaker open for $serviceName")

class CallTraceContext(val traceId: String) : AbstractCoroutineContextElement(Key) {
    companion object Key : CoroutineContext.Key<CallTraceContext>
}

class ColoredCircuitBreaker(
    private val serviceName: String,
    private val failureThreshold: Int = 5,
    private val openDuration: Duration,
    private val timeSource: TimeSource = TimeSource.Monotonic,
    private val useColor: Boolean = true,
    private val log: (String) -> Unit = ::println
) {
    private val mutex = Mutex()
    private var state: CircuitState = CircuitState.Closed
    private var consecutiveFailures: Int = 0

    suspend fun <T> execute(block: suspend () -> T): T {
        val traceId = currentCoroutineContext()[CallTraceContext]?.traceId ?: "no-trace"
        beforeCall(traceId)
        return try {
            val result = block()
            onSuccess(traceId)
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            onFailure(traceId, e)
            throw e
        }
    }

    private fun currentCoroutineContext() {
        TODO("Not yet implemented")
    }

    private suspend fun beforeCall(traceId: String) = mutex.withLock {
        val current = state
        if (current is CircuitState.Open) {
            if (current.openedAt.elapsedNow() >= openDuration) {
                state = CircuitState.HalfOpen
                log(
                    "${AnsiColor.CYAN.paint("[TRACE:$traceId]", useColor)} " +
                            "${AnsiColor.YELLOW.paint(AnsiColor.BOLD.paint("[HALF-OPEN]", useColor), useColor)} " +
                            "$serviceName probing downstream"
                )
            } else {
                log(
                    "${AnsiColor.CYAN.paint("[TRACE:$traceId]", useColor)} " +
                            "${AnsiColor.RED.paint("[OPEN-REJECT]", useColor)} $serviceName blocked call"
                )
                throw CircuitOpenException(serviceName)
            }
        }
    }

    private suspend fun onSuccess(traceId: String) = mutex.withLock {
        val wasNotClosed = state !is CircuitState.Closed || consecutiveFailures > 0
        consecutiveFailures = 0
        state = CircuitState.Closed
        if (wasNotClosed) {
            log(
                "${AnsiColor.CYAN.paint("[TRACE:$traceId]", useColor)} " +
                        "${AnsiColor.BG_GREEN.paint(AnsiColor.BOLD.paint(" CLOSED ", useColor), useColor)} " +
                        "${AnsiColor.GREEN.paint("$serviceName recovered", useColor)}"
            )
        }
    }

    private suspend fun onFailure(traceId: String, error: Throwable) = mutex.withLock {
        consecutiveFailures += 1
        val shouldOpen = state is CircuitState.HalfOpen || consecutiveFailures >= failureThreshold
        if (shouldOpen) {
            state = CircuitState.Open(timeSource.markNow() as TimeSource.Monotonic.ValueTimeMark)
            log(
                "${AnsiColor.CYAN.paint("[TRACE:$traceId]", useColor)} " +
                        "${AnsiColor.BG_RED.paint(AnsiColor.BOLD.paint(" OPEN ", useColor), useColor)} " +
                        "${AnsiColor.RED.paint("$serviceName tripped after $consecutiveFailures failures (${error.message})", useColor)}"
            )
        } else {
            log(
                "${AnsiColor.CYAN.paint("[TRACE:$traceId]", useColor)} " +
                        "${AnsiColor.YELLOW.paint("[FAILURE $consecutiveFailures/$failureThreshold]", useColor)} " +
                        "$serviceName (${error.message})"
            )
        }
    }
}

fun printColorLegend(log: (String) -> Unit = ::println) {
    log(
        listOf(
            AnsiColor.CYAN.paint("[TRACE:id]"),
            AnsiColor.YELLOW.paint("[FAILURE / HALF-OPEN]"),
            AnsiColor.BG_RED.paint(AnsiColor.BOLD.paint(" OPEN ")),
            AnsiColor.BG_GREEN.paint(AnsiColor.BOLD.paint(" CLOSED "))
        ).joinToString("  ")
    )
}*/
