package com.algorithmlx.ecr.api.research.serializer.task

import com.algorithmlx.ecr.api.research.task.ResearchTask
import kotlinx.serialization.json.JsonObject
import net.minecraft.resources.Identifier

interface ResearchTaskSerializer<T : ResearchTask> {
    val type: Identifier

    fun decode(json: JsonObject): T

    fun encode(value: T): JsonObject
}
