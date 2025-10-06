package nu.keb.core

import nu.keb.core.elements.KElement
import org.w3c.dom.CanvasRenderingContext2D

internal var renderingContext: CanvasRenderingContext2D? = null

internal val dirtyKElements = ArrayList<KElement>()