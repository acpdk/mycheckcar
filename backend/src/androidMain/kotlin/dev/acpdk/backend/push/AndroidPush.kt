package dev.acpdk.backend.push

import android.Manifest
import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import dev.acpdk.backend.platform.result
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

public class Firebase(
    public val applicationId: String,
    public val apiKey: String,
    public val projectId: String,
    public val senderId: String,
)

public class AndroidPush(context: Context, firebase: Firebase, private val activity: () -> Activity?) : PushPlatform {
    private val app = context.applicationContext
    private val messaging: FirebaseMessaging
    override val platform: String = "fcm"
    override val sandbox: Boolean = false
    override val refreshed: Flow<String> = tokens.asSharedFlow()

    init {
        val options =
            FirebaseOptions
                .Builder()
                .setApplicationId(firebase.applicationId)
                .setApiKey(firebase.apiKey)
                .setProjectId(firebase.projectId)
                .setGcmSenderId(firebase.senderId)
                .build()
        val instance = FirebaseApp.getApps(app).firstOrNull() ?: FirebaseApp.initializeApp(app, options)
        messaging = instance.get(FirebaseMessaging::class.java)
        Notifications.channel(app)
    }

    override suspend fun allowed(): Boolean = NotificationManagerCompat.from(app).areNotificationsEnabled()

    override suspend fun ask(): Boolean {
        val host = activity() as? ComponentActivity
        if (allowed() || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || host == null) return allowed()
        val answer = CompletableDeferred<Boolean>()
        val launcher = host.activityResultRegistry.register(PERMISSION_KEY, RequestPermission()) { answer.complete(it) }
        return try {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            answer.await()
        } finally {
            launcher.unregister()
        }
    }

    override suspend fun token(): String? {
        messaging.register().result()
        return withTimeoutOrNull(WAIT) { tokens.first() }
    }

    internal companion object {
        private const val PERMISSION_KEY = "push.permission"
        private const val WAIT = 10_000L
        val tokens = MutableSharedFlow<String>(replay = 1)
    }
}
