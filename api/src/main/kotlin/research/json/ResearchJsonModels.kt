package com.algorithmlx.ecr.api.research.json

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.access.ResearchAction
import com.algorithmlx.ecr.api.research.access.ResearchLock
import com.algorithmlx.ecr.api.research.access.ResearchTargetType
import com.algorithmlx.ecr.api.research.content.BookFrame
import com.algorithmlx.ecr.api.research.content.BookIcon
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import net.minecraft.resources.Identifier

@Serializable
data class CatalogDto(val categories: Map<String, JsonObject>, val entries: Map<String, JsonObject>)

@Serializable
data class CategoryDto(
    val title: JsonElement,
    val icon: IconDto = IconDto(),
    val order: Int = 0,
    val background: String? = null,
    val dependencies: List<String> = emptyList(),
    @SerialName("book_level") val bookLevel: String? = null,
    val shader: JsonElement? = null,
    @SerialName("thread_color") val threadColor: JsonElement? = null,
    val shadow: Boolean = false
)

@Serializable
data class EntryDto(
    val title: JsonElement,
    val description: JsonElement? = null,
    val category: String? = null,
    val icon: IconDto = IconDto(),
    val frame: JsonElement = JsonPrimitive(true),
    val position: PositionDto? = null,
    val align: Set<String> = emptySet(),
    val dependencies: List<String> = emptyList(),
    val requirements: List<String> = emptyList(),
    val pages: List<PageDto> = emptyList(),
    val tasks: List<JsonObject> = emptyList(),
    @SerialName("task_levels") val taskLevels: List<TaskLevelDto> = emptyList(),
    @SerialName("task_icons") val taskIcons: Map<String, IconDto> = emptyMap(),
    val locks: List<LockDto> = emptyList(),
    val automatic: Boolean? = null,
    @SerialName("hidden_until_available") val hiddenUntilAvailable: Boolean = false,
    val shadow: Boolean = false,
    val link: JsonElement? = null
)

@Serializable
data class IconDto(val item: String? = null, val texture: String? = null) {
    fun toModel() = BookIcon(item?.let(Identifier::parse), texture?.let(Identifier::parse))
}

@Serializable
data class PositionDto(val x: Int = 0, val y: Int = 0)

@Serializable
data class PageDto(val elements: List<JsonObject> = emptyList())

@Serializable
data class TaskLevelDto(val id: String, val tasks: List<JsonObject>)

@Serializable
data class FrameDto(
    val texture: String = ResearchIds.DEFAULT_FRAME.toString(),
    val width: Int = 32,
    val height: Int = 32,
    @SerialName("item_x") val itemX: Int = 8,
    @SerialName("item_y") val itemY: Int = 8,
    @SerialName("item_size") val itemSize: Int = 16
) {
    fun toModel() = BookFrame(Identifier.parse(texture), width, height, itemX, itemY, itemSize)
}

@Serializable
data class LockDto(val type: String, val id: String, val actions: Set<String> = emptySet()) {
    fun toModel() = ResearchLock(
        ResearchTargetType.valueOf(type.uppercase()),
        Identifier.parse(id),
        actions.mapTo(LinkedHashSet()) { ResearchAction.valueOf(it.uppercase()) }.ifEmpty { setOf(ResearchAction.USE, ResearchAction.INTERACT) }
    )
}

@Serializable
data class ShaderDto(val vertex: String? = null, val fragment: String? = null)

fun BookIcon.toDto() = IconDto(item?.toString(), texture?.toString())
fun ResearchLock.toDto() = LockDto(targetType.name.lowercase(), target.toString(), actions.mapTo(LinkedHashSet()) { it.name.lowercase() })
