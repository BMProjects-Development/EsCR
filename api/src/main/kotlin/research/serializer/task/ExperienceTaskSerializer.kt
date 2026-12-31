package com.algorithmlx.ecr.api.research.serializer.task

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.research.task.impl.ExperienceResearchTask
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class ExperienceTaskDto(val amount: Int = 1, val levels: Boolean = false, val consume: Boolean = false)

object ExperienceTaskSerializer: ResearchTaskSerializer<ExperienceResearchTask> {
    override val type = ResearchIds.EXPERIENCE_TASK

    override fun decode(json: JsonObject): ExperienceResearchTask =
        researchJson.decodeFromJsonElement<ExperienceTaskDto>(json).let { ExperienceResearchTask(it.amount.coerceAtLeast(1), it.levels, it.consume) }

    override fun encode(value: ExperienceResearchTask): JsonObject =
        researchJson.encodeToJsonElement(ExperienceTaskDto(value.amount, value.levels, value.consumeExperience)).jsonObject
}
