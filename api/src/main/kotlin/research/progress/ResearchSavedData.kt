package com.algorithmlx.ecr.api.research.progress

import com.algorithmlx.ecr.api.utils.ecRL
import com.algorithmlx.ecr.api.research.book.BookBookmark
import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.json.toDto
import com.algorithmlx.ecr.api.research.json.researchJson
import com.mojang.serialization.Codec
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import net.minecraft.resources.Identifier
import net.minecraft.util.datafix.DataFixTypes
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.world.level.saveddata.SavedDataType
import java.util.UUID

class ResearchSavedData private constructor(private val players: MutableMap<UUID, PlayerResearchData>): SavedData() {
    constructor() : this(LinkedHashMap())

    fun player(uuid: UUID): PlayerResearchData = players.getOrPut(uuid, ::PlayerResearchData)

    private fun encode(): String = researchJson.encodeToString(ResearchStoreDto(players.mapKeys { it.key.toString() }.mapValues { it.value.toDto() }))

    companion object {
        private val CODEC: Codec<ResearchSavedData> = Codec.STRING.xmap(::decode, ResearchSavedData::encode)
        @JvmField val TYPE = SavedDataType("research_progress".ecRL, ::ResearchSavedData, CODEC, DataFixTypes.LEVEL)

        private fun decode(json: String): ResearchSavedData {
            if (json.isBlank()) return ResearchSavedData(LinkedHashMap())
            val root = researchJson.parseToJsonElement(json).jsonObject
            val store = if ("players" in root) researchJson.decodeFromJsonElement<ResearchStoreDto>(root)
            else ResearchStoreDto(researchJson.decodeFromJsonElement<Map<String, PlayerResearchDataDto>>(root))
            val players = store.players.mapKeysTo(LinkedHashMap()) { UUID.fromString(it.key) }.mapValuesTo(LinkedHashMap()) { it.value.toModel() }
            return ResearchSavedData(players)
        }
    }
}

@Serializable
private data class ResearchStoreDto(val players: Map<String, PlayerResearchDataDto> = emptyMap())

@Serializable
private data class PlayerResearchDataDto(
    val unlocked: Set<String> = emptySet(),
    val opened: Set<String> = emptySet(),
    val favorites: Map<String, Int> = emptyMap(),
    val bookmarks: List<BookBookmarkDto> = emptyList(),
    val bookLevel: String? = null,
    val viewState: BookViewStateDto = BookViewStateDto(),
    val completedTaskLevels: Map<String, Int> = emptyMap()
)

@Serializable
private data class BookViewStateDto(val category: String? = null, val entry: String? = null, val spread: Int = 0, val panX: Float = 0F, val panY: Float = 0F, val zoom: Float = 1F, val pickerX: Int = -1, val pickerY: Int = -1)

@Serializable
private data class BookBookmarkDto(val research: String, val spread: Int = 0, val color: Int)

private fun PlayerResearchData.toDto() = PlayerResearchDataDto(
    unlocked = unlocked.mapTo(LinkedHashSet(), Identifier::toString),
    opened = opened.mapTo(LinkedHashSet(), Identifier::toString),
    bookmarks = bookmarks.map { BookBookmarkDto(it.research.toString(), it.spread, it.color) },
    bookLevel = bookLevel?.toString(),
    viewState = viewState.toDto(),
    completedTaskLevels = completedTaskLevels.mapKeys { it.key.toString() }
)

private fun PlayerResearchDataDto.toModel() = PlayerResearchData(
    unlocked = unlocked.mapTo(LinkedHashSet(), Identifier::parse),
    opened = opened.mapTo(LinkedHashSet(), Identifier::parse),
    bookmarks = (bookmarks.map { BookBookmark(Identifier.parse(it.research), it.spread.coerceAtLeast(0), it.color) } +
        favorites.map { (research, color) -> BookBookmark(Identifier.parse(research), (color ushr 24) and 0xFF, color) })
        .distinctBy { it.research to it.spread }
        .toMutableList(),
    bookLevel = bookLevel?.let(Identifier::parse),
    viewState = viewState.toModel(),
    completedTaskLevels = completedTaskLevels.mapKeysTo(LinkedHashMap()) { Identifier.parse(it.key) }
)

private fun BookViewState.toDto() = BookViewStateDto(category?.toString(), entry?.toString(), spread, panX, panY, zoom, pickerX, pickerY)
private fun BookViewStateDto.toModel() = BookViewState(
    category?.let(Identifier::parse),
    entry?.let(Identifier::parse),
    spread.coerceAtLeast(0),
    panX.takeIf { it.isFinite() } ?: 0F,
    panY.takeIf { it.isFinite() } ?: 0F,
    zoom.takeIf { it.isFinite() }?.coerceIn(0.5F, 2F) ?: 1F,
    pickerX,
    pickerY
)
