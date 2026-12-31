package com.algorithmlx.ecr.api.research.catalog

import com.algorithmlx.ecr.api.registries.ECRegistries
import com.algorithmlx.ecr.api.research.access.ResearchRequirement
import com.algorithmlx.ecr.api.research.content.BookCategory
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookEntryAlign
import com.algorithmlx.ecr.api.research.content.BookEntryLink
import com.algorithmlx.ecr.api.research.content.BookPosition
import com.algorithmlx.ecr.api.research.content.element.BookElementSpec
import com.algorithmlx.ecr.api.research.content.element.impl.BookTextVariant
import com.algorithmlx.ecr.api.research.content.element.impl.TextBookElement
import com.algorithmlx.ecr.api.research.content.element.walkElements
import com.algorithmlx.ecr.api.research.task.ResearchTaskDefinition
import com.algorithmlx.ecr.api.research.task.ResearchTaskLevel
import net.minecraft.resources.Identifier

object ResearchLayout {
    private const val NODE_GAP = 14

    fun resolve(categories: Map<Identifier, BookCategory>, entries: Map<Identifier, BookEntry>): LinkedHashMap<Identifier, ResolvedBookEntry> {
        if (entries.isNotEmpty()) require(categories.isNotEmpty()) { "Research entries require at least one category" }
        categories.values.forEach { category ->
            category.dependencies.forEach { require(it in entries) { "Unknown dependency $it in category ${category.id}" } }
            category.bookLevel?.let {
                require(ECRegistries.BOOK_TYPES.containsKey(it)) { "Unknown book level $it in category ${category.id}" }
            }
        }
        entries.values.forEach { entry ->
            entry.category?.let { require(it in categories) { "Unknown category $it in ${entry.id}" } }
            entry.dependencies.forEach { require(it in entries) { "Unknown dependency $it in ${entry.id}" } }
            entry.requirements.forEach { validateRequirement(entry.id, it, entries) }
            validateTextRequirements(entry, entries)
            validateLink(entry, categories, entries)
        }
        validateLinkCycles(entries)
        val result = LinkedHashMap<Identifier, ResolvedBookEntry>()
        val visiting = HashSet<Identifier>()
        entries.keys.forEach { resolveEntry(it, categories, entries, result, visiting) }
        return result
    }

    private fun validateTextRequirements(entry: BookEntry, entries: Map<Identifier, BookEntry>) {
        entry.pages.asSequence().flatMap { it.elements.asSequence() }.flatMap(BookElementSpec::walkElements).mapNotNull { it as? TextBookElement }
            .flatMap { element ->
                sequenceOf(element.requirement) + element.variants.asSequence().map(BookTextVariant::requirement)
            }.filterNotNull()
            .filter { it.researchId(entry.id) in entries }
            .forEach { validateRequirement(entry.id, it, entries) }
    }

    private fun validateLink(entry: BookEntry, categories: Map<Identifier, BookCategory>, entries: Map<Identifier, BookEntry>) {
        val link = entry.link ?: return
        require(entry.pages.isEmpty()) { "Research link ${entry.id} must not contain pages" }
        when (link) {
            is BookEntryLink.Category -> {
                require(link.category in categories) { "Unknown linked category ${link.category} in ${entry.id}" }
            }
            is BookEntryLink.Research -> {
                require(link.research in entries) { "Unknown linked research ${link.research} in ${entry.id}" }
            }
            is BookEntryLink.Page -> {
                val target = entries[link.research]
                    ?: error("Unknown linked research ${link.research} in ${entry.id}")
                require(target.link == null) {
                    "Page link ${entry.id} must point to research content, not another link (${target.id})"
                }
            }
        }
    }

    private fun validateLinkCycles(entries: Map<Identifier, BookEntry>) {
        entries.values.forEach { origin ->
            val visited = LinkedHashSet<Identifier>()
            var current = origin
            while (true) {
                check(visited.add(current.id)) { "Cyclic research link at ${current.id}" }
                val target = when (val link = current.link) {
                    is BookEntryLink.Research -> link.research
                    is BookEntryLink.Page -> link.research
                    else -> break
                }
                current = entries.getValue(target)
            }
        }
    }

    private fun validateRequirement(owner: Identifier, requirement: ResearchRequirement, entries: Map<Identifier, BookEntry>) {
        val targetId = requirement.researchId(owner)
        val target = entries[targetId] ?: error("Unknown research $targetId in $owner")
        requirement.task?.let { taskId ->
            val ids = target.taskLevels.map(ResearchTaskLevel::id) + target.taskDefinitions.map(ResearchTaskDefinition::id)
            require(taskId in ids) { "Unknown task ID $taskId in $targetId, referenced by $owner" }
        }
    }

    private fun resolveEntry(id: Identifier, categories: Map<Identifier, BookCategory>, entries: Map<Identifier, BookEntry>, result: LinkedHashMap<Identifier, ResolvedBookEntry>, visiting: MutableSet<Identifier>): ResolvedBookEntry {
        result[id]?.let { return it }
        check(visiting.add(id)) { "Cyclic research dependency at $id" }
        val entry = entries.getValue(id)
        val dependencies = entry.dependencies.map { resolveEntry(it, categories, entries, result, visiting) }
        val category =
            entry.category ?: dependencies.lastOrNull()?.category
                ?: categories.values.minWith(compareBy<BookCategory> { it.order }.thenBy { it.id.toString() }).id
        val parent = dependencies.lastOrNull()
        val desired =
            entry.position
                ?: parent?.let { alignedPosition(entry, it) }
                ?: parent
                    ?.takeIf { entry.category == null }
                    ?.let { BookPosition(it.position.x, it.position.y + nodeHeight(it.entry) + NODE_GAP) }
        val position = findFree(category, desired, entry, result.values)
        val resolved = ResolvedBookEntry(entry, category, position)
        result[id] = resolved
        visiting.remove(id)
        return resolved
    }

    private fun alignedPosition(entry: BookEntry, parent: ResolvedBookEntry): BookPosition? {
        val align = entry.align
        if (align.isEmpty()) return null
        if (BookEntryAlign.UP in align && BookEntryAlign.DOWN in align) return null
        if (BookEntryAlign.LEFT in align && BookEntryAlign.RIGHT in align) return null

        var x = parent.position.x
        var y = parent.position.y
        when {
            BookEntryAlign.LEFT in align -> x -= nodeWidth(entry) + NODE_GAP
            BookEntryAlign.RIGHT in align -> x += nodeWidth(parent.entry) + NODE_GAP
        }
        when {
            BookEntryAlign.UP in align -> y -= nodeHeight(entry) + NODE_GAP
            BookEntryAlign.DOWN in align -> y += nodeHeight(parent.entry) + NODE_GAP
        }
        return BookPosition(x, y)
    }

    private fun findFree(category: Identifier, desired: BookPosition?, entry: BookEntry, existing: Collection<ResolvedBookEntry>): BookPosition {
        val occupied = existing.filter { it.category == category }
        if (desired != null && occupied.none { overlaps(desired, entry, it.position, it.entry) }) return desired
        var y = 48
        while (y < 4096) {
            var x = 32
            while (x < 1024) {
                val candidate = BookPosition(x, y)
                if (occupied.none { overlaps(candidate, entry, it.position, it.entry) }) return candidate
                x += 48
            }
            y += 48
        }
        error("Unable to place research ${entry.id}")
    }

    private fun overlaps(a: BookPosition, aEntry: BookEntry, b: BookPosition, bEntry: BookEntry): Boolean {
        val padding = NODE_GAP
        return a.x < b.x + nodeWidth(bEntry) + padding &&
            a.x + nodeWidth(aEntry) + padding > b.x &&
            a.y < b.y + nodeHeight(bEntry) + padding &&
            a.y + nodeHeight(aEntry) + padding > b.y
    }

    private fun nodeWidth(entry: BookEntry) = entry.frame?.width ?: 18

    private fun nodeHeight(entry: BookEntry) = entry.frame?.height ?: 18
}
