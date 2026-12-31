package com.algorithmlx.ecr.api.research.serializer.task

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.research.task.impl.TravelToDimensionResearchTask
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import net.minecraft.resources.Identifier

@Serializable
private data class TravelToDimensionDto(val dimension: String)

object TravelToDimensionTaskSerializer: ResearchTaskSerializer<TravelToDimensionResearchTask> {
    override val type: Identifier = ResearchIds.TRAVEL_TO_DIMENSION

    override fun decode(json: JsonObject): TravelToDimensionResearchTask =
        TravelToDimensionResearchTask(researchJson.decodeFromJsonElement<TravelToDimensionDto>(json).dimension.rl)

    override fun encode(value: TravelToDimensionResearchTask): JsonObject = researchJson.encodeToJsonElement(TravelToDimensionDto(value.dimension.toString())).jsonObject
}
