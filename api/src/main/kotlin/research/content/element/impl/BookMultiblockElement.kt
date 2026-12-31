package com.algorithmlx.ecr.api.research.content.element.impl

import com.algorithmlx.ecr.api.multiblock.Multiblock
import com.algorithmlx.ecr.api.multiblock.MultiblockDataReloadListener
import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.element.BookElement
import com.google.gson.JsonParser
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import net.minecraft.resources.Identifier

data class BookMultiblockElement(val pattern: List<List<String>>, val key: JsonObject, val scale: Float = 0.9F, val rotationX: Float = 25F, val rotationY: Float = -30F, val layer: Int = Int.MAX_VALUE): BookElement {
    override val type: Identifier = ResearchIds.BOOK_MULTIBLOCK

    val multiblock: Multiblock =
        MultiblockDataReloadListener().decodeMultiblock(
            JsonParser.parseString(
                buildJsonObject {
                    put("pattern", JsonArray(pattern.map { rows -> JsonArray(rows.map(::JsonPrimitive)) }))
                    put("keys", key)
                }.toString()
            ).asJsonObject
        )
}
