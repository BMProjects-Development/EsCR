package com.algorithmlx.ecr.api.client.research.element

import com.algorithmlx.ecr.api.research.content.element.BookElement

fun interface BookElementRenderer<T : BookElement> {
    fun render(context: BookElementRenderContext, element: T)
}
