package com.algorithmlx.ecr.api.research.serializer.task

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.research.task.impl.CraftingResearchTask
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class CraftingTaskDto(val recipe: String)

object CraftingTaskSerializer: ResearchTaskSerializer<CraftingResearchTask> {
    override val type = ResearchIds.RECIPE_TASK

    override fun decode(json: JsonObject): CraftingResearchTask = CraftingResearchTask(researchJson.decodeFromJsonElement<CraftingTaskDto>(json).recipe.rl)

    override fun encode(value: CraftingResearchTask): JsonObject = researchJson.encodeToJsonElement(CraftingTaskDto(value.recipe.toString())).jsonObject
}
