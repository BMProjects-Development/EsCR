package com.algorithmlx.ecr.api.research.content

import com.algorithmlx.ecr.api.research.access.ResearchLock
import com.algorithmlx.ecr.api.research.access.ResearchRequirement
import com.algorithmlx.ecr.api.research.task.ResearchTask
import com.algorithmlx.ecr.api.research.task.ResearchTaskDefinition
import com.algorithmlx.ecr.api.research.task.ResearchTaskLevel
import net.minecraft.resources.Identifier

data class BookEntry(
    val id: Identifier,
    val title: BookText,
    val description: BookText? = null,
    val category: Identifier? = null,
    val icon: BookIcon = BookIcon(),
    val frame: BookFrame? = BookFrame(),
    val position: BookPosition? = null,
    val dependencies: List<Identifier> = emptyList(),
    val requirements: List<ResearchRequirement> = emptyList(),
    val pages: List<BookPage> = emptyList(),
    val taskLevels: List<ResearchTaskLevel> = emptyList(),
    val taskIcons: Map<String, BookIcon> = emptyMap(),
    val locks: List<ResearchLock> = emptyList(),
    val automatic: Boolean = taskLevels.isEmpty(),
    val hiddenUntilAvailable: Boolean = false,
    val titleShadow: Boolean = false,
    val align: Set<BookEntryAlign> = emptySet(),
    val link: BookEntryLink? = null
) {
    val taskDefinitions: List<ResearchTaskDefinition> = taskLevels.flatMap(ResearchTaskLevel::tasks)
    val tasks: List<ResearchTask> = taskDefinitions.map(ResearchTaskDefinition::task)

    init {
        val ids = taskLevels.map(ResearchTaskLevel::id) + taskDefinitions.map(ResearchTaskDefinition::id)
        require(ids.distinct().size == ids.size) { "Task level and task IDs must be unique in $id" }
        require(link == null || pages.isEmpty()) { "Research link $id must not contain pages" }
    }
}
