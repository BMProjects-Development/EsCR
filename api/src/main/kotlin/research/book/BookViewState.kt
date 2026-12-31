package com.algorithmlx.ecr.api.research.book

import net.minecraft.resources.Identifier

data class BookViewState(val category: Identifier? = null, val entry: Identifier? = null, val spread: Int = 0, val panX: Float = 0F, val panY: Float = 0F, val zoom: Float = 1F, val pickerX: Int = -1, val pickerY: Int = -1)
