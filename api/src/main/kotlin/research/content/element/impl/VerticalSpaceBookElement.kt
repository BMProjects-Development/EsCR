package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.BookElement
import net.minecraft.resources.Identifier

data object VerticalSpaceBookElement: BookElement {
    override val type: Identifier = ResearchIds.VERTICAL_SPACE
}
