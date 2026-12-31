package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.BookElement
import net.minecraft.resources.Identifier

data class ItemBookElement(val item: Identifier, var count: Int = 1, val tooltip: Boolean = false): BookElement {
    override val type: Identifier = ResearchIds.ITEM

    init {
        count = count.coerceAtLeast(1)
    }
}
