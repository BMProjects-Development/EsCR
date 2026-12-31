package com.algorithmlx.ecr.api.research.content.element

import com.algorithmlx.ecr.api.research.content.element.impl.GroupBookElement

fun BookElementSpec.walkElements(): Sequence<BookElement> = sequence {
    yield(content)
    if (content is GroupBookElement) content.elements.forEach { child -> yieldAll(child.walkElements()) }
}
