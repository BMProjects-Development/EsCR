package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.BlockBookElement
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class BlockElementDto(val block: String)

object BlockElementSerializer: BookElementSerializer<BlockBookElement> {
    override val type = ResearchIds.BLOCK
    override val defaultWidth = 18
    override val defaultHeight = 18

    override fun decode(json: JsonObject): BlockBookElement = BlockBookElement(researchJson.decodeFromJsonElement<BlockElementDto>(json).block.rl)

    override fun encode(value: BlockBookElement): JsonObject = researchJson.encodeToJsonElement(BlockElementDto(value.block.toString())).jsonObject
}
