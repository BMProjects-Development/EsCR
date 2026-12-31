package com.algorithmlx.ecr.api.research.progress

import com.algorithmlx.ecr.api.research.book.BookBookmark
import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import net.minecraft.resources.Identifier

data class PlayerResearchData(
    val unlocked: MutableSet<Identifier> = LinkedHashSet(),
    val opened: MutableSet<Identifier> = LinkedHashSet(),
    val bookmarks: MutableList<BookBookmark> = mutableListOf(),
    var bookLevel: Identifier? = null,
    var viewState: BookViewState = BookViewState(),
    val completedTaskLevels: MutableMap<Identifier, Int> = LinkedHashMap(),
    var lastSyncedProgress: Map<Identifier, List<ResearchTaskProgress>> = emptyMap()
)
