package dev.acpdk.core

import dev.acpdk.kit.DkBrand

public class Product(
    public val brand: DkBrand,
    public val features: List<Feature>,
    public val legal: Legal,
    public val licences: List<Licence> = emptyList(),
) {
    init {
        require(features.any { it.views.isNotEmpty() }) { "A product needs at least one feature with a view" }
    }

    public val views: List<View> get() = features.flatMap { it.views }
}
