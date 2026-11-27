package dev.acpdk.backend.i18n

import dev.acpdk.net.Problem

internal fun BackendMessages.describe(problem: Throwable, rejected: String): String =
    when {
        problem !is Problem -> failed(null)
        problem.type == Problem.NETWORK -> offline
        problem.isType("unauthenticated") -> rejected
        problem.isType("rate-limited") -> tooManyAttempts(problem.retryAfterSeconds ?: DEFAULT_RETRY)
        problem.isType("challenge-required") -> challenge
        problem.isType("conflict") -> notVerified
        else -> failed(problem.requestId)
    }

private const val DEFAULT_RETRY = 60L
