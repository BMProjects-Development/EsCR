package com.algorithmlx.ecr.api.research.content

import net.minecraft.resources.Identifier

sealed interface BookEntryLink {
    data class Category(val category: Identifier): BookEntryLink

    data class Research(val research: Identifier): BookEntryLink

    data class Page(val research: Identifier, val spread: Int): BookEntryLink {
        init {
            require(spread >= 0)
        }
    }
}
