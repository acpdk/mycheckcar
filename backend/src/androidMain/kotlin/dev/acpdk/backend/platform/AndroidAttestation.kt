package dev.acpdk.backend.platform

import android.content.Context
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.StandardIntegrityManager.PrepareIntegrityTokenRequest
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenProvider
import com.google.android.play.core.integrity.StandardIntegrityManager.StandardIntegrityTokenRequest

public class AndroidAttestation(context: Context, private val cloudProjectNumber: Long) : DeviceAttestation {
    private val manager = IntegrityManagerFactory.createStandard(context.applicationContext)
    private var provider: StandardIntegrityTokenProvider? = null
    override val platform: String = "google"

    override suspend fun prove(challenge: String): String? {
        val ready = provider ?: prepare()?.also { provider = it } ?: return null
        val request = StandardIntegrityTokenRequest.builder().setRequestHash(challenge).build()
        val token = ready.request(request).result()
        if (token == null) provider = null
        return token?.token()
    }

    private suspend fun prepare(): StandardIntegrityTokenProvider? =
        manager.prepareIntegrityToken(PrepareIntegrityTokenRequest.builder().setCloudProjectNumber(cloudProjectNumber).build()).result()
}
