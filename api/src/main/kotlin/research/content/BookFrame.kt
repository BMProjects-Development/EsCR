package com.algorithmlx.ecr.api.research.content

import com.algorithmlx.ecr.api.research.ResearchIds
import net.minecraft.resources.Identifier

data class BookFrame(val texture: Identifier = ResearchIds.DEFAULT_FRAME, val width: Int = 32, val height: Int = 32, val itemX: Int = 8, val itemY: Int = 8, val itemSize: Int = 16) {
    init {
        require(width > 0 && height > 0 && itemSize >= 0)
    }
}
