package com.algorithmlx.ecr.client.book.access

import com.algorithmlx.ecr.api.registries.ECRegistries
import com.algorithmlx.ecr.api.research.book.BookType
import com.algorithmlx.ecr.api.research.catalog.ResearchCatalog
import com.algorithmlx.ecr.api.research.content.BookCategory
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookEntryLink
import com.algorithmlx.ecr.api.research.progress.ClientResearchState
import com.algorithmlx.ecr.api.research.progress.ResearchProgress
import com.algorithmlx.ecr.api.research.task.ResearchTaskDefinition
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import com.algorithmlx.ecr.api.research.task.impl.OpenResearchTask
import net.minecraft.resources.Identifier

class BookAccess(private val bookType: BookType?) {
    fun isAvailable(entry: BookEntry): Boolean = isAvailable(entry, LinkedHashSet())

    private fun isAvailable(entry: BookEntry, visited: MutableSet<Identifier>): Boolean {
        if (!visited.add(entry.id)) return false
        val snapshot = ResearchCatalog.snapshot()
        val category = snapshot.layout[entry.id]?.category?.let(snapshot.categories::get) ?: return false
        val linkAvailable = when (val link = entry.link) {
            is BookEntryLink.Category -> snapshot.categories[link.category]?.let(::isCategoryAvailable) == true
            is BookEntryLink.Research -> snapshot.entries[link.research]?.let { isAvailable(it, visited) } == true
            is BookEntryLink.Page -> snapshot.entries[link.research]?.let { isAvailable(it, visited) } == true
            null -> true
        }

        val requirementsAvailable = entry.requirements.all { ClientResearchState.requirementMet(entry.id, it) }
        return (isCategoryAvailable(category) || entry.dependencies.all(ClientResearchState::has) || requirementsAvailable) && linkAvailable
    }

    fun isCategoryAvailable(category: BookCategory): Boolean =
        category.dependencies.all(ClientResearchState::has) && ResearchProgress.meetsBookLevel(currentBookType(), category.bookLevel)

    private fun currentBookType(): Identifier? = bookType?.let(::bookTypeId) ?: ClientResearchState.bookLevel()

    private fun bookTypeId(type: BookType): Identifier? =
        ECRegistries.BOOK_TYPES.getKey(type) ?: ECRegistries.BOOK_TYPES.entrySet().firstOrNull { it.value == type }?.key?.identifier()

    fun isVisible(entry: BookEntry): Boolean = !entry.hiddenUntilAvailable || isAvailable(entry)

    fun shouldShowCompleteButton(entry: BookEntry): Boolean =
        !entry.automatic && !ClientResearchState.has(entry.id) && isAvailable(entry) && !currentTaskLevelOpenOnly(entry)

    private fun currentTaskLevelOpenOnly(entry: BookEntry): Boolean {
        val levelIndex = ClientResearchState.completedTaskLevels(entry.id)
        val level = entry.taskLevels.getOrNull(levelIndex) ?: return false
        return level.tasks.isNotEmpty() && level.tasks.all { it.task is OpenResearchTask }
    }

    fun tasksComplete(entry: BookEntry): Boolean {
        if (entry.taskLevels.isEmpty()) return true
        val active = activeTaskProgress(entry)
        return active.isNotEmpty() && active.all { it.second.complete }
    }

    fun hasFinalTaskLevel(entry: BookEntry): Boolean = entry.taskLevels.isEmpty() || ClientResearchState.completedTaskLevels(entry.id) >= entry.taskLevels.lastIndex

    fun activeTaskProgress(entry: BookEntry): List<Pair<ResearchTaskDefinition, ResearchTaskProgress>> {
        val levelIndex = ClientResearchState.completedTaskLevels(entry.id)
        val level = entry.taskLevels.getOrNull(levelIndex) ?: return emptyList()
        val offset = entry.taskLevels.take(levelIndex).sumOf { it.tasks.size }
        val progress = ClientResearchState.taskProgress(entry.id)
        return level.tasks.mapIndexedNotNull { index, definition -> progress.getOrNull(offset + index)?.let { definition to it } }
    }
}
