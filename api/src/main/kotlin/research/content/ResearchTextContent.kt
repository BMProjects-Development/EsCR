package com.algorithmlx.ecr.api.research.content

import com.algorithmlx.ecr.api.research.content.element.BookElementSpec
import com.algorithmlx.ecr.api.research.content.element.impl.GroupBookElement
import com.algorithmlx.ecr.api.research.content.element.impl.TextBookElement

data class ResearchTextContent(
    val title: BookText,
    val description: BookText?,
    val taskTitles: List<BookText?>,
    val pages: List<List<BookText>>
)

fun BookEntry.textContent(): ResearchTextContent = ResearchTextContent(
    title,
    description,
    taskDefinitions.map { definition -> definition.title },
    pages.map { page -> page.elements.flatMap(BookElementSpec::texts) }
)

private fun BookElementSpec.texts(): List<BookText> = when (val element = content) {
    is TextBookElement -> buildList {
        add(element.text)
        element.variants.mapTo(this) { variant -> variant.text }
    }
    is GroupBookElement -> element.elements.flatMap(BookElementSpec::texts)
    else -> emptyList()
}
