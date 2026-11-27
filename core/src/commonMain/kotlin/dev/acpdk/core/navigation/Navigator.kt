package dev.acpdk.core.navigation

public interface Navigator {
    public fun open(route: Route)

    public fun switchTo(route: Route)

    public fun back()
}
