package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.BookElement
import net.minecraft.resources.Identifier

data class BlockBookElement(val block: Identifier): BookElement {
    override val type: Identifier = ResearchIds.BLOCK
}
