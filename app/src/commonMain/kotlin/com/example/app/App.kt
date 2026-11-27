package com.example.app

import androidx.compose.runtime.Composable
import dev.acpdk.core.shell.AppShell

@Composable
public fun App(graph: AppGraph): Unit = AppShell(graph.product, graph.preferences, graph.info, graph.links)
