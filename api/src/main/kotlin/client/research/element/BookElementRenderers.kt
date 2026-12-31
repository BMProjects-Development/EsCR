package com.algorithmlx.ecr.api.client.research.element

import com.algorithmlx.ecr.api.research.content.element.BookElement
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.resources.Identifier

object BookElementRenderers {
    private val renderers = ConcurrentHashMap<Identifier, BookElementRenderer<out BookElement>>()

    @JvmStatic
    fun <T : BookElement> register(type: Identifier, renderer: BookElementRenderer<T>) {
        check(renderers.putIfAbsent(type, renderer) == null) { "Duplicate book element renderer: $type" }
    }

    @JvmStatic
    @Suppress("UNCHECKED_CAST")
    fun render(type: Identifier, context: BookElementRenderContext, element: BookElement): Boolean {
        val renderer = renderers[type] as? BookElementRenderer<BookElement> ?: return false
        renderer.render(context, element)
        return true
    }
}
