package com.algorithmlx.ecr.api.research.serializer.task

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.research.task.impl.OpenResearchTask
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import net.minecraft.resources.Identifier

@Serializable
private data class OpenTaskDto(val research: String? = null)

object OpenTaskSerializer: ResearchTaskSerializer<OpenResearchTask> {
    override val type = ResearchIds.OPEN_TASK

    override fun decode(json: JsonObject): OpenResearchTask = OpenResearchTask(researchJson.decodeFromJsonElement<OpenTaskDto>(json).research?.let(Identifier::parse))

    override fun encode(value: OpenResearchTask): JsonObject = researchJson.encodeToJsonElement(OpenTaskDto(value.research?.toString())).jsonObject
}
