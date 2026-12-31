package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.GroupBookElement
import com.algorithmlx.ecr.api.research.json.ResearchJson
import com.algorithmlx.ecr.api.research.json.researchJson
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class GroupElementDto(val elements: List<JsonObject> = emptyList())

object GroupElementSerializer: BookElementSerializer<GroupBookElement> {
    override val type = ResearchIds.GROUP
    override val defaultWidth = 225
    override val defaultHeight = 0

    override fun decode(json: JsonObject): GroupBookElement =
        researchJson.decodeFromJsonElement<GroupElementDto>(json).let { dto -> GroupBookElement(dto.elements.map(ResearchJson::decodeElementSpec)) }

    override fun encode(value: GroupBookElement): JsonObject = researchJson.encodeToJsonElement(GroupElementDto(value.elements.map(ResearchJson::encodeElementSpec))).jsonObject
}
