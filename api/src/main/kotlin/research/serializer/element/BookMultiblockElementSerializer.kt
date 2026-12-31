package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.BookMultiblockElement
import com.algorithmlx.ecr.api.research.json.researchJson
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class BookMultiblockElementDto(
    val pattern: List<List<String>>,
    val key: JsonObject? = null,
    val keys: JsonObject? = null,
    val scale: Float = 0.9f,
    @SerialName("rotation_x") val rotationX: Float = 25f,
    @SerialName("rotation_y") val rotationY: Float = -30f,
    val layer: Int = Int.MAX_VALUE
)

object BookMultiblockElementSerializer: BookElementSerializer<BookMultiblockElement> {
    override val type = ResearchIds.BOOK_MULTIBLOCK
    override val defaultWidth = 150
    override val defaultHeight = 150

    override fun decode(json: JsonObject): BookMultiblockElement =
        researchJson.decodeFromJsonElement<BookMultiblockElementDto>(json).let {
            BookMultiblockElement(it.pattern, it.key ?: it.keys ?: error("book_multiblock requires key"), it.scale, it.rotationX, it.rotationY, it.layer)
        }

    override fun encode(value: BookMultiblockElement): JsonObject =
        researchJson
            .encodeToJsonElement(
                BookMultiblockElementDto(value.pattern, value.key, scale = value.scale, rotationX = value.rotationX, rotationY = value.rotationY, layer = value.layer)
            ).jsonObject
}
