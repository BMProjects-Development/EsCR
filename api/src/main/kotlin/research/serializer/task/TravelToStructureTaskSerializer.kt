package com.algorithmlx.ecr.api.research.serializer.task

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.research.task.impl.TravelToStructureResearchTask
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.json.*
import net.minecraft.resources.Identifier

private data class TravelToStructureDto(val id: String? = null, val tag: String? = null)

object TravelToStructureTaskSerializer: ResearchTaskSerializer<TravelToStructureResearchTask> {
    override val type: Identifier = ResearchIds.TRAVEL_TO_STRUCTURE

    override fun decode(json: JsonObject): TravelToStructureResearchTask =
        researchJson.decodeFromJsonElement<TravelToStructureDto>(json).let { TravelToStructureResearchTask(it.id?.rl, it.tag?.rl) }

    override fun encode(value: TravelToStructureResearchTask): JsonObject =
        researchJson.encodeToJsonElement(TravelToStructureDto(value.structure?.toString(), value.tag?.toString())).jsonObject
}
