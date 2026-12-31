package com.algorithmlx.ecr.api.research.serializer.task

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.research.task.impl.ItemResearchTask
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class ItemTaskDto(val item: String, val count: Int = 1, val consume: Boolean = false, val components: JsonObject = JsonObject(emptyMap()))

object ItemTaskSerializer: ResearchTaskSerializer<ItemResearchTask> {
    override val type = ResearchIds.ITEM_TASK

    override fun decode(json: JsonObject): ItemResearchTask =
        researchJson.decodeFromJsonElement<ItemTaskDto>(json).let { ItemResearchTask(it.item, it.count.coerceAtLeast(1), it.consume, it.components) }

    override fun encode(value: ItemResearchTask): JsonObject =
        researchJson.encodeToJsonElement(ItemTaskDto(value.item, value.count, value.consumeItems, value.components)).jsonObject
}
