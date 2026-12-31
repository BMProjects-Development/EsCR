package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.content.element.BookElement
import kotlinx.serialization.json.JsonObject
import net.minecraft.resources.Identifier

interface BookElementSerializer<T : BookElement> {
    val type: Identifier
    val defaultWidth: Int
    val defaultHeight: Int

    fun decode(json: JsonObject): T

    fun encode(value: T): JsonObject
}
