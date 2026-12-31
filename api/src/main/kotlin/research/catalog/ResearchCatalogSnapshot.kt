package com.algorithmlx.ecr.api.research.catalog

import com.algorithmlx.ecr.api.research.content.BookCategory
import com.algorithmlx.ecr.api.research.content.BookEntry
import net.minecraft.resources.Identifier

data class ResearchCatalogSnapshot(val categories: Map<Identifier, BookCategory>, val entries: Map<Identifier, BookEntry>, val layout: Map<Identifier, ResolvedBookEntry>, val disabledEntries: Set<Identifier> = emptySet()) {
    fun entriesIn(category: Identifier): List<ResolvedBookEntry> = layout.values.filter { it.category == category }
}
