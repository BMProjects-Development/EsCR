package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.ItemBookElement
import com.algorithmlx.ecr.api.research.json.toDto
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class ItemElementDto(val item: String, val count: Int = 1, val tooltip: Boolean = false)

object ItemElementSerializer: BookElementSerializer<ItemBookElement> {
    override val type = ResearchIds.ITEM
    override val defaultWidth = 18
    override val defaultHeight = 18

    override fun decode(json: JsonObject): ItemBookElement = researchJson.decodeFromJsonElement<ItemElementDto>(json).toElement()

    override fun encode(value: ItemBookElement): JsonObject = researchJson.encodeToJsonElement(value.toDto()).jsonObject
}

private fun ItemElementDto.toElement() = ItemBookElement(item.rl, count, tooltip)

private fun ItemBookElement.toDto() = ItemElementDto(item.toString(), count, tooltip)
