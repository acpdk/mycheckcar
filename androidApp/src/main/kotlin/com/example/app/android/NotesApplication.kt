package com.example.app.android

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.app.AndroidSettings
import com.example.app.AppGraph
import com.example.app.androidGraph
import java.lang.ref.WeakReference

class NotesApplication : Application() {
    private var foreground = WeakReference<Activity>(null)

    val graph: AppGraph by lazy {
        val settings =
            AndroidSettings(
                getString(R.string.backend_origin),
                getString(R.string.app_links_host),
                getString(R.string.google_cloud_project_number),
                getString(R.string.firebase_application_id),
                getString(R.string.firebase_api_key),
                getString(R.string.firebase_project_id),
            )
        androidGraph(this, settings) { foreground.get() }
    }

    override fun onCreate() {
        super.onCreate()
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
