package dev.acpdk.backend.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dev.acpdk.backend.R

public class PushService : FirebaseMessagingService() {
    override fun onRegistered(installationId: String) {
        AndroidPush.tokens.tryEmit(installationId)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val kind = message.data[KIND] ?: return
        Notifications.show(this, kind, getString(R.string.app_links_host))
    }

    private companion object {
        const val KIND = "kind"
    }
}
