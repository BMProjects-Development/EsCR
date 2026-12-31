package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.impl.CraftingBookElement
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class CraftingElementDto(val recipe: String)

object CraftingElementSerializer: BookElementSerializer<CraftingBookElement> {
    override val type = ResearchIds.RECIPE
    override val defaultWidth = 160
    override val defaultHeight = 96

    override fun decode(json: JsonObject): CraftingBookElement = CraftingBookElement(researchJson.decodeFromJsonElement<CraftingElementDto>(json).recipe.rl)

    override fun encode(value: CraftingBookElement): JsonObject = researchJson.encodeToJsonElement(CraftingElementDto(value.recipe.toString())).jsonObject
}
