package com.algorithmlx.ecr.api.research.catalog

import com.algorithmlx.ecr.api.research.content.BookCategory
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookEntryLink
import com.algorithmlx.ecr.api.research.json.ResearchJson
import com.algorithmlx.ecr.api.utils.rl
import net.minecraft.resources.Identifier
import java.util.Collections
import java.util.concurrent.CopyOnWriteArrayList

object ResearchCatalog {
    private val permanentCategories = LinkedHashMap<Identifier, BookCategory>()
    private val permanentEntries = LinkedHashMap<Identifier, BookEntry>()
    private var loadedCategories: Collection<BookCategory> = emptyList()
    private var loadedEntries: Collection<BookEntry> = emptyList()
    private val disabledEntries = LinkedHashSet<Identifier>()
    private val disabledProviders = CopyOnWriteArrayList<() -> Collection<Identifier>>()
    private val reloadListeners = CopyOnWriteArrayList<(ResearchCatalogSnapshot) -> Unit>()

    @Volatile private var current = ResearchCatalogSnapshot(emptyMap(), emptyMap(), emptyMap())

    @JvmStatic
    fun snapshot(): ResearchCatalogSnapshot = current

    @JvmStatic
    @Synchronized
    fun register(category: BookCategory) {
        check(permanentCategories.putIfAbsent(category.id, category) == null) { "Duplicate category: ${category.id}" }
        refresh()
    }

    @JvmStatic
    @Synchronized
    fun register(entry: BookEntry) {
        check(permanentEntries.putIfAbsent(entry.id, entry) == null) { "Duplicate research: ${entry.id}" }
        refresh()
    }

    @JvmStatic
    @Synchronized
    fun disable(research: Identifier) {
        if (disabledEntries.add(research)) refresh()
    }

    @JvmStatic
    fun disable(research: String) {
        disable(research.rl)
    }

    @JvmStatic
    @Synchronized
    fun enable(research: Identifier) {
        if (disabledEntries.remove(research)) refresh()
    }

    @JvmStatic
    fun enable(research: String) {
        enable(research.rl)
    }

    @JvmStatic
    fun isDisabled(research: Identifier): Boolean = research in current.disabledEntries

    @JvmStatic
    fun isDisabled(research: String): Boolean = isDisabled(research.rl)

    @JvmStatic
    @Synchronized
    fun setDisabled(researches: Collection<Identifier>) {
        disabledEntries.clear()
        disabledEntries += researches
        refresh()
    }

    @JvmStatic
    @Synchronized
    fun clearDisabled() {
        if (disabledEntries.isEmpty()) return
        disabledEntries.clear()
        refresh()
    }

    @JvmStatic
    @Synchronized
    fun addDisabledProvider(provider: () -> Collection<Identifier>) {
        disabledProviders += provider
        refresh()
    }

    @JvmStatic
    @Synchronized
    fun refresh() {
        val categoryMap = LinkedHashMap(permanentCategories)
        loadedCategories.forEach { check(categoryMap.put(it.id, it) == null) { "Duplicate category: ${it.id}" } }
        val entryMap = LinkedHashMap(permanentEntries)
        loadedEntries.forEach { check(entryMap.put(it.id, it) == null) { "Duplicate research: ${it.id}" } }
        install(categoryMap, entryMap)
    }

    @JvmStatic
    fun onReload(listener: (ResearchCatalogSnapshot) -> Unit) {
        reloadListeners += listener
    }

    @JvmStatic
    @Synchronized
    fun replace(categories: Collection<BookCategory>, entries: Collection<BookEntry>) {
        loadedCategories = categories.toList()
        loadedEntries = entries.toList()
        refresh()
    }

    private fun install(categoryMap: LinkedHashMap<Identifier, BookCategory>, entryMap: LinkedHashMap<Identifier, BookEntry>) {
        val disabled = disabledResearches()
        val filtered = filterDisabled(categoryMap, entryMap, disabled)
        val layout = ResearchLayout.resolve(filtered.categories, filtered.entries)
        current =
            ResearchCatalogSnapshot(
                Collections.unmodifiableMap(filtered.categories),
                Collections.unmodifiableMap(filtered.entries),
                Collections.unmodifiableMap(layout),
                Collections.unmodifiableSet(filtered.disabled)
            )
        reloadListeners.forEach { it(current) }
    }

    @JvmStatic
    fun exportJson(): String = current.let { ResearchJson.encodeCatalog(it.categories.values, it.entries.values) }

    @JvmStatic
    fun importJson(json: String) {
        val (categories, entries) = ResearchJson.decodeCatalog(json)
        synchronized(this) {
            install(
                LinkedHashMap<Identifier, BookCategory>().apply { categories.forEach { put(it.id, it) } },
                LinkedHashMap<Identifier, BookEntry>().apply { entries.forEach { put(it.id, it) } }
            )
        }
    }

    private fun disabledResearches(): Set<Identifier> =
        buildSet {
            addAll(disabledEntries)
            disabledProviders.forEach { provider -> addAll(provider()) }
        }

    private fun filterDisabled(categories: LinkedHashMap<Identifier, BookCategory>, entries: LinkedHashMap<Identifier, BookEntry>, explicitDisabled: Set<Identifier>): FilteredResearchCatalog {
        val activeCategories = LinkedHashMap(categories)
        val activeEntries = LinkedHashMap(entries)
        val disabled = LinkedHashSet(explicitDisabled)
        val knownCategories = categories.keys.toSet()
        val knownEntries = entries.keys.toSet()
        var changed: Boolean
        do {
            changed = false
            val removedEntries =
                activeEntries.values
                    .filter { entry ->
                        entry.id in disabled ||
                            entry.dependencies.any { it in disabled || (it in knownEntries && it !in activeEntries) } ||
                            entry.requirements.any { requirement ->
                                val target = requirement.researchId(entry.id)
                                target in disabled || (target in knownEntries && target !in activeEntries)
                            } ||
                            entry.category?.let { it in knownCategories && it !in activeCategories } == true ||
                            entry.link.targetsUnavailable(activeCategories.keys, activeEntries.keys, knownCategories, knownEntries)
                    }.mapTo(LinkedHashSet(), BookEntry::id)
            if (removedEntries.isNotEmpty()) {
                activeEntries.keys.removeAll(removedEntries)
                disabled += removedEntries
                changed = true
            }

            val removedCategories =
                activeCategories.values.filter { category -> category.dependencies.any { it in disabled || (it in knownEntries && it !in activeEntries) } }
                    .mapTo(LinkedHashSet(), BookCategory::id)
            if (removedCategories.isNotEmpty()) {
                activeCategories.keys.removeAll(removedCategories)
                changed = true
            }
        } while (changed)
        return FilteredResearchCatalog(activeCategories, activeEntries, disabled)
    }

    private data class FilteredResearchCatalog(val categories: LinkedHashMap<Identifier, BookCategory>, val entries: LinkedHashMap<Identifier, BookEntry>, val disabled: Set<Identifier>)
}

private fun BookEntryLink?.targetsUnavailable(activeCategories: Set<Identifier>, activeEntries: Set<Identifier>, knownCategories: Set<Identifier>, knownEntries: Set<Identifier>): Boolean = when (this) {
    is BookEntryLink.Category -> category in knownCategories && category !in activeCategories
    is BookEntryLink.Research -> research in knownEntries && research !in activeEntries
    is BookEntryLink.Page -> research in knownEntries && research !in activeEntries
    null -> false
}
