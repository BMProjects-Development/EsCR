package com.algorithmlx.ecr.api.research.content

import net.minecraft.resources.Identifier

data class BookIcon(val item: Identifier? = null, val texture: Identifier? = null) {
    init {
        require(item == null || texture == null)
    }
}
