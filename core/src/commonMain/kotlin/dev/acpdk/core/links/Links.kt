package dev.acpdk.core.links

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

public class Links {
    private val pending = Channel<Link>(capacity = CAPACITY)
    public val incoming: Flow<Link> = pending.receiveAsFlow()

    public fun open(uri: String): Boolean = Link.parse(uri)?.let { pending.trySend(it).isSuccess } ?: false

    private companion object {
        const val CAPACITY = 8
    }
}
