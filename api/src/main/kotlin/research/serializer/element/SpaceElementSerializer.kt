package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.SpaceBookElement
import kotlinx.serialization.json.*

object SpaceElementSerializer: BookElementSerializer<SpaceBookElement> {
    override val type = ResearchIds.SPACE
    override val defaultWidth = 0
    override val defaultHeight = 8

    override fun decode(json: JsonObject) = SpaceBookElement

    override fun encode(value: SpaceBookElement) = JsonObject(emptyMap())
}
