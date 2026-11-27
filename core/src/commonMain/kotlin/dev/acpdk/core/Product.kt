package dev.acpdk.core

import dev.acpdk.kit.DkApp

public class Product(
    public val brand: DkApp,
    public val features: List<Feature>,
) {
    init {
        require(features.any { it.views.isNotEmpty() }) { "A product needs at least one feature with a view" }
    }

    public val views: List<View> get() = features.flatMap { it.views }
}
