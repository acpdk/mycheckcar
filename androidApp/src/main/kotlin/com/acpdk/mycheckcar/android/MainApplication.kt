package com.acpdk.mycheckcar.android

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.acpdk.mycheckcar.AppGraph
import com.acpdk.mycheckcar.androidGraph
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.lang.ref.WeakReference

class MainApplication : Application() {
    private var foreground = WeakReference<Activity>(null)

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val graph: AppGraph by lazy { androidGraph(this, { foreground.get() }, AndroidNotifier(this) { foreground.get() }) }

    override fun onCreate() {
        super.onCreate()
        Launchers(this).follow(graph, scope)
        registerActivityLifecycleCallbacks(
            object : ActivityLifecycleCallbacks {
                override fun onActivityResumed(activity: Activity) {
                    foreground = WeakReference(activity)
                }

                override fun onActivityPaused(activity: Activity) {
                    if (foreground.get() === activity) foreground = WeakReference(null)
                }

                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

                override fun onActivityStarted(activity: Activity) = Unit

                override fun onActivityStopped(activity: Activity) = Unit

                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

                override fun onActivityDestroyed(activity: Activity) = Unit
            },
        )
    }
}
