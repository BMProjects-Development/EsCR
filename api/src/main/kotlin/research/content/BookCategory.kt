package com.algorithmlx.ecr.api.research.content

import net.minecraft.resources.Identifier

data class BookCategory(
    val id: Identifier,
    val title: BookText,
    val icon: BookIcon = BookIcon(),
    val order: Int = 0,
    val background: Identifier? = null,
    val dependencies: Set<Identifier> = emptySet(),
    val bookLevel: Identifier? = null,
    val shader: BookShader? = null,
    val threadColor: Int? = null,
    val titleShadow: Boolean = false
)
