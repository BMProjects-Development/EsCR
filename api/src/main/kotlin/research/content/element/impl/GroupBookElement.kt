package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.BookElement
import com.algorithmlx.ecr.api.research.content.element.BookElementSpec
import net.minecraft.resources.Identifier

data class GroupBookElement(val elements: List<BookElementSpec>): BookElement {
    override val type: Identifier = ResearchIds.GROUP
}
