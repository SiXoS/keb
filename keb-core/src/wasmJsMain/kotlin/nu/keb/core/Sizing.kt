package nu.keb.core

import nu.keb.core.elements.KElement

sealed interface Sizing {
    val collapsed: KElement?
    val collapseOrder: Int
}

data class ContentWrap(
    override val collapsed: KElement? = null,
    override val collapseOrder: Int = 100,
): Sizing

data class SizeBase(
    val preferred: Int,
    val minSize: Int = 0,
    override val collapsed: KElement? = null,
    override val collapseOrder: Int = 100
): Sizing

data class SizeFill(
    val weight: Double = 1.0,
    val minSize: Double = 0.0,
    val maxSize: Double? = null,
    override val collapsed: KElement? = null,
    override val collapseOrder: Int = 100
): Sizing