package com.example.app.android

import android.app.Application
import com.example.app.AppGraph
import com.example.app.androidGraph

class NotesApplication : Application() {
    val graph: AppGraph by lazy { androidGraph(this, getString(R.string.backend_origin).ifBlank { null }) }
}
