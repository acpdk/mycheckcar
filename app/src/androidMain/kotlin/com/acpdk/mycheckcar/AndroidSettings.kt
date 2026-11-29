package com.acpdk.mycheckcar

import dev.acpdk.backend.push.Firebase

public class AndroidSettings(
    public val backendOrigin: String,
    public val linksHost: String,
    public val cloudProjectNumber: String,
    public val firebaseApplicationId: String,
    public val firebaseApiKey: String,
    public val firebaseProjectId: String,
) {
    internal val project: Long? = cloudProjectNumber.toLongOrNull()
    internal val firebase: Firebase? =
        Firebase(firebaseApplicationId, firebaseApiKey, firebaseProjectId, cloudProjectNumber)
            .takeIf { project != null && listOf(firebaseApplicationId, firebaseApiKey, firebaseProjectId).none(String::isBlank) }
}
