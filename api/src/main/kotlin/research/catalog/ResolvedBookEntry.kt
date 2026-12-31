package com.algorithmlx.ecr.api.research.catalog

import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookPosition
import net.minecraft.resources.Identifier

data class ResolvedBookEntry(val entry: BookEntry, val category: Identifier, val position: BookPosition)
