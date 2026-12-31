package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.BookElement
import net.minecraft.resources.Identifier

data class MultiblockBookElement(val multiblock: Identifier, val scale: Float = 0.9F, val rotationX: Float = 25F, val rotationY: Float = -30F, val layer: Int = Int.MAX_VALUE): BookElement {
    override val type: Identifier = ResearchIds.MULTIBLOCK
}
