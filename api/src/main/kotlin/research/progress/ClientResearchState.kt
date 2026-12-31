package com.algorithmlx.ecr.api.research.progress

import com.algorithmlx.ecr.api.research.access.ResearchRequirement
import com.algorithmlx.ecr.api.research.book.BookBookmark
import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.catalog.ResearchCatalog
import com.algorithmlx.ecr.api.research.content.BookCategory
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.textContent
import com.algorithmlx.ecr.api.research.network.ResearchNetwork
import com.algorithmlx.ecr.api.research.network.payload.ResearchProgressPayload
import com.algorithmlx.ecr.api.research.network.payload.ResearchSyncPayload
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import com.algorithmlx.ecr.api.multiblock.MultiblockJsonSync
import net.minecraft.resources.Identifier
import net.minecraft.world.item.crafting.Recipe

object ClientResearchState {
    @Volatile private var unlockedResearch = emptySet<Identifier>()
    @Volatile private var bookmarks = emptyList<BookBookmark>()
    @Volatile private var progress = emptyMap<Identifier, List<ResearchTaskProgress>>()
    @Volatile private var completedTaskLevels = emptyMap<Identifier, Int>()
    @Volatile private var currentBookLevel: Identifier? = null
    @Volatile private var recipes = emptyMap<Identifier, Recipe<*>>()
    @Volatile private var savedViewState = BookViewState()
    @Volatile private var stateRevision = 0L
    @Volatile private var catalogInitialized = false

    @JvmStatic fun apply(payload: ResearchSyncPayload) {
        val previous = unlockedResearch
        val previousProgress = progress
        val previousEntries = ResearchCatalog.snapshot().entries
        MultiblockJsonSync.apply(payload.multiblockDefinitions)
        ResearchCatalog.importJson(payload.catalog)
        val nextEntries = ResearchCatalog.snapshot().entries
        val nextUnlocked = payload.unlocked.toSet()
        val added = if (catalogInitialized) nextUnlocked - previous else emptySet()
        val updated = if (catalogInitialized)
            nextUnlocked.asSequence().filter(previous::contains)
                .filter { research ->
                    val before = previousEntries[research] ?: return@filter false
                    val after = nextEntries[research] ?: return@filter false
                    before.textContent() != after.textContent()
                }.toList()
        else
            emptyList()
        unlockedResearch = nextUnlocked
        bookmarks = payload.bookmarks.toList()
        progress = payload.taskProgress.toMap()
        completedTaskLevels = payload.completedTaskLevels.toMap()
        currentBookLevel = payload.bookLevel
        recipes = payload.recipes.toMap()
        savedViewState = payload.viewState
        notifyCompletedTasks(previousProgress, progress)
        catalogInitialized = true
        stateRevision++
        added.forEach(ResearchNetwork.researchUnlocked)
        updated.forEach(ResearchNetwork.researchContentUpdated)
    }

    @JvmStatic fun apply(payload: ResearchProgressPayload) {
        val previousProgress = progress
        progress = payload.taskProgress.toMap()
        notifyCompletedTasks(previousProgress, progress)
        stateRevision++
    }

    @JvmStatic fun has(research: Identifier): Boolean = research in unlockedResearch
    @JvmStatic fun unlocked(): Set<Identifier> = unlockedResearch
    @JvmStatic fun bookmarks(): List<BookBookmark> = bookmarks
    @JvmStatic fun bookmark(research: Identifier, spread: Int): BookBookmark? = bookmarks.firstOrNull { it.research == research && it.spread == spread }
    @JvmStatic fun taskProgress(research: Identifier): List<ResearchTaskProgress> = progress[research].orEmpty()
    @JvmStatic fun completedTaskLevels(research: Identifier): Int = completedTaskLevels[research] ?: 0
    @JvmStatic fun taskComplete(research: Identifier, taskId: String): Boolean {
        val entry = ResearchCatalog.snapshot().entries[research] ?: return false
        if (has(research)) return entry.taskLevels.any { level -> level.id == taskId || level.tasks.any { it.id == taskId } }
        entry.taskLevels.forEachIndexed { levelIndex, level -> if (level.id == taskId) return levelIndex < completedTaskLevels(research) }
        var flatIndex = 0
        entry.taskLevels.forEachIndexed { levelIndex, level ->
            level.tasks.forEach { definition ->
                if (definition.id == taskId) {
                    if (levelIndex < completedTaskLevels(research)) return true
                    if (levelIndex > completedTaskLevels(research)) return false
                    return progress[research]?.getOrNull(flatIndex)?.complete == true
                }
                flatIndex++
            }
        }
        return false
    }
    @JvmStatic fun requirementMet(owner: Identifier, requirement: ResearchRequirement): Boolean {
        val research = requirement.researchId(owner)
        return requirement.task?.let { taskComplete(research, it) } ?: has(research)
    }
    @JvmStatic fun bookLevel(): Identifier? = currentBookLevel
    @JvmStatic fun recipe(id: Identifier): Recipe<*>? = recipes[id]
    @JvmStatic fun viewState(): BookViewState = savedViewState
    @JvmStatic fun revision(): Long = stateRevision
    @JvmStatic fun clear() {
        unlockedResearch = emptySet()
        bookmarks = emptyList()
        progress = emptyMap()
        completedTaskLevels = emptyMap()
        currentBookLevel = null
        recipes = emptyMap()
        savedViewState = BookViewState()
        stateRevision = 0L
        catalogInitialized = false
    }
    @JvmStatic fun updateLocalView(state: BookViewState) {
        savedViewState = state
    }
    @JvmStatic fun categoryAvailable(category: BookCategory): Boolean = category.dependencies.all(::has) && ResearchProgress.meetsBookLevel(currentBookLevel, category.bookLevel)

    @JvmStatic fun entryAvailable(entry: BookEntry): Boolean {
        val category = ResearchCatalog.snapshot().layout[entry.id]
            ?.category
            ?.let(ResearchCatalog.snapshot().categories::get)
            ?: return false
        return categoryAvailable(category) && entry.dependencies.all(::has) &&
            entry.requirements.all { requirementMet(entry.id, it) }
    }

    private fun notifyCompletedTasks(previous: Map<Identifier, List<ResearchTaskProgress>>, next: Map<Identifier, List<ResearchTaskProgress>>) {
        if (stateRevision == 0L && previous.isEmpty()) return
        ResearchCatalog.snapshot().entries.values.forEach { entry ->
            val before = previous[entry.id].orEmpty()
            val after = next[entry.id].orEmpty()
            entry.taskDefinitions.forEachIndexed { index, definition ->
                val old = before.getOrNull(index)
                val current = after.getOrNull(index) ?: return@forEachIndexed
                if (old?.complete != true && current.complete) ResearchNetwork.taskCompleted(entry.id, definition)
            }
        }
    }
}
