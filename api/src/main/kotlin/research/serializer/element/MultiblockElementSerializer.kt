package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.MultiblockBookElement
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class MultiblockElementDto(val multiblock: String, val scale: Float = 0.9f, @SerialName("rotation_x") val rotationX: Float = 25f, @SerialName("rotation_y") val rotationY: Float = -30f, val layer: Int = Int.MAX_VALUE)

object MultiblockElementSerializer: BookElementSerializer<MultiblockBookElement> {
    override val type = ResearchIds.MULTIBLOCK
    override val defaultWidth = 150
    override val defaultHeight = 150

    override fun decode(json: JsonObject): MultiblockBookElement =
        researchJson.decodeFromJsonElement<MultiblockElementDto>(json).let { MultiblockBookElement(it.multiblock.rl, it.scale, it.rotationX, it.rotationY, it.layer) }

    override fun encode(value: MultiblockBookElement): JsonObject =
        researchJson.encodeToJsonElement(MultiblockElementDto(value.multiblock.toString(), value.scale, value.rotationX, value.rotationY, value.layer)).jsonObject
}
