package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.VerticalSpaceBookElement
import kotlinx.serialization.json.*

object VerticalSpaceElementSerializer: BookElementSerializer<VerticalSpaceBookElement> {
    override val type = ResearchIds.VERTICAL_SPACE
    override val defaultWidth = 8
    override val defaultHeight = 0

    override fun decode(json: JsonObject) = VerticalSpaceBookElement

    override fun encode(value: VerticalSpaceBookElement) = JsonObject(emptyMap())
}
