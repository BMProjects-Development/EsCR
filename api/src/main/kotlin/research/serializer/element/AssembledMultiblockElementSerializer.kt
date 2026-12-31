package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.AssembledMultiblockBookElement
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class AssembledMultiblockElementDto(
    val multiblock: String,
    val assembled: Boolean = false,
    val scale: Float = 0.9f,
    @SerialName("rotation_x") val rotationX: Float = 25f,
    @SerialName("rotation_y") val rotationY: Float = -30f,
    val layer: Int = Int.MAX_VALUE
)

object AssembledMultiblockElementSerializer: BookElementSerializer<AssembledMultiblockBookElement> {
    override val type = ResearchIds.ASSEMBLED_MULTIBLOCK
    override val defaultWidth = 150
    override val defaultHeight = 150

    override fun decode(json: JsonObject): AssembledMultiblockBookElement =
        researchJson.decodeFromJsonElement<AssembledMultiblockElementDto>(json).let {
            AssembledMultiblockBookElement(it.multiblock.rl, it.assembled, it.scale, it.rotationX, it.rotationY, it.layer)
        }

    override fun encode(value: AssembledMultiblockBookElement): JsonObject =
        researchJson
            .encodeToJsonElement(AssembledMultiblockElementDto(value.multiblock.toString(), value.assembled, value.scale, value.rotationX, value.rotationY, value.layer)).jsonObject
}
