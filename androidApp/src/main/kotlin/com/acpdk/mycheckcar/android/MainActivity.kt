package com.acpdk.mycheckcar.android

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.acpdk.mycheckcar.App

class MainActivity : ComponentActivity() {
    private val graph get() = (application as MainApplication).graph

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) open(intent)
        setContent { App(graph) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        open(intent)
    }

    private fun open(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) intent.dataString?.let(graph::openLink)
    }
}
