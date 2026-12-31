package com.algorithmlx.ecr.api.research.serializer.element

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.content.BookText
import com.algorithmlx.ecr.api.research.content.element.impl.BookTextRequirement
import com.algorithmlx.ecr.api.research.content.element.impl.BookTextVariant
import com.algorithmlx.ecr.api.research.content.element.impl.TextBookElement
import com.algorithmlx.ecr.api.research.json.ResearchJson
import com.algorithmlx.ecr.api.research.json.toDto
import com.algorithmlx.ecr.api.research.json.researchJson
import com.algorithmlx.ecr.api.utils.rl
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*

@Serializable
private data class TextElementDto(
    val text: JsonElement,
    val color: Int = 0xFF202020.toInt(),
    val centered: Boolean = false,
    val shadow: Boolean = false,
    val requirement: TextRequirementDto? = null,
    val variants: List<TextVariantDto> = emptyList()
)

@Serializable
private data class TextVariantDto(val text: JsonElement, val requirement: TextRequirementDto? = null)

@Serializable
private data class TextRequirementDto(val task: String? = null, val research: String? = null, val requirement: String? = null)

object TextElementSerializer: BookElementSerializer<TextBookElement> {
    override val type = ResearchIds.TEXT
    override val defaultWidth = 208
    override val defaultHeight = 18

    override fun decode(json: JsonObject): TextBookElement =
        researchJson.decodeFromJsonElement<TextElementDto>(json).let {
            TextBookElement(
                it.text.toBookText(),
                it.color,
                it.centered,
                it.shadow,
                it.requirement?.toModel(),
                it.variants.map { variant -> BookTextVariant(variant.text.toBookText(), variant.requirement?.toModel()) }
            )
        }

    override fun encode(value: TextBookElement): JsonObject =
        researchJson
            .encodeToJsonElement(
                TextElementDto(
                    value.text.toJsonElement(),
                    value.color,
                    value.centered,
                    value.shadow,
                    value.requirement?.toDto(),
                    value.variants.map { TextVariantDto(it.text.toJsonElement(), it.requirement?.toDto()) }
                )
            ).jsonObject
}

fun JsonElement.toBookText(): BookText {
    if (this is JsonPrimitive && isString) return BookText(content, true)
    val objectValue = jsonObject
    objectValue["translate"]?.jsonPrimitive?.content?.let {
        return BookText(it, true)
    }
    objectValue["text"]?.jsonPrimitive?.content?.let {
        return BookText(it, false)
    }
    error("Book text must contain 'translate' or 'text'")
}

fun BookText.toJsonElement(): JsonElement =
    buildJsonObject {
        put(if (translated) "translate" else "text", value)
    }

private fun TextRequirementDto.toModel(): BookTextRequirement {
    requirement?.let { return ResearchJson.parseRequirement(it, null) }
    if (research == null && task?.contains(':') == true) return ResearchJson.parseRequirement(task, null)
    return BookTextRequirement(research?.rl, task)
}

private fun BookTextRequirement.toDto() = TextRequirementDto(task = task, research = research?.toString())
