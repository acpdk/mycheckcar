package dev.acpdk.backend.i18n

import dev.acpdk.backend.session.Ceremonies
import dev.acpdk.net.Problem

internal fun BackendMessages.describe(problem: Throwable, rejected: String): String =
    when {
        problem !is Problem -> failed(null)
        problem.type == Problem.NETWORK -> offline
        problem.isType("unauthenticated") -> rejected
        problem.isType("rate-limited") -> tooManyAttempts(problem.retryAfterSeconds ?: DEFAULT_RETRY)
        problem.isType("challenge-required") -> challenge
        problem.isType("upgrade-required") -> upgradeNeeded
        problem.type == Ceremonies.PROVIDER_REFUSED -> providerRefused
        problem.isType("conflict") || problem.isType("invalid-request") -> detailed(problem)
        else -> failed(problem.requestId)
    }

private fun BackendMessages.detailed(problem: Problem): String =
    if (problem.detail == UNVERIFIED) notVerified else problem.detail ?: failed(problem.requestId)

private const val DEFAULT_RETRY = 60L
private const val UNVERIFIED = "email address not verified"
