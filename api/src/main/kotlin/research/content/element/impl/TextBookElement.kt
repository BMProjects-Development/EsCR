package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.access.ResearchRequirement
import com.algorithmlx.ecr.api.research.content.BookText
import com.algorithmlx.ecr.api.research.content.element.BookElement
import net.minecraft.resources.Identifier

data class TextBookElement(
    val text: BookText,
    val color: Int = 0xFF202020.toInt(),
    val centered: Boolean = false,
    val shadow: Boolean = false,
    val requirement: BookTextRequirement? = null,
    val variants: List<BookTextVariant> = emptyList()
): BookElement {
    override val type: Identifier = ResearchIds.TEXT
}

data class BookTextVariant(val text: BookText, val requirement: BookTextRequirement? = null)

typealias BookTextRequirement = ResearchRequirement
