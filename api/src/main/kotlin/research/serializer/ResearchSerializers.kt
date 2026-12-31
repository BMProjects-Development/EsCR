package com.algorithmlx.ecr.api.research.serializer

import com.algorithmlx.ecr.api.registries.ECRegistries
import com.algorithmlx.ecr.api.research.content.element.BookElement
import com.algorithmlx.ecr.api.research.content.element.impl.*
import com.algorithmlx.ecr.api.research.serializer.element.*
import com.algorithmlx.ecr.api.research.serializer.task.*
import com.algorithmlx.ecr.api.research.task.ResearchTask
import com.algorithmlx.ecr.api.research.task.impl.*
import kotlinx.serialization.json.JsonObject
import net.minecraft.resources.Identifier

object ResearchSerializers {
    @JvmField val SPACE_ELEMENT: BookElementSerializer<SpaceBookElement> = SpaceElementSerializer

    @JvmField val VERTICAL_SPACE_ELEMENT: BookElementSerializer<VerticalSpaceBookElement> = VerticalSpaceElementSerializer

    @JvmField val TEXT_ELEMENT: BookElementSerializer<TextBookElement> = TextElementSerializer

    @JvmField val ITEM_ELEMENT: BookElementSerializer<ItemBookElement> = ItemElementSerializer

    @JvmField val BLOCK_ELEMENT: BookElementSerializer<BlockBookElement> = BlockElementSerializer

    @JvmField val GROUP_ELEMENT: BookElementSerializer<GroupBookElement> = GroupElementSerializer

    @JvmField val MULTIBLOCK_ELEMENT: BookElementSerializer<MultiblockBookElement> = MultiblockElementSerializer

    @JvmField val BOOK_MULTIBLOCK_ELEMENT: BookElementSerializer<BookMultiblockElement> = BookMultiblockElementSerializer

    @JvmField val ASSEMBLED_MULTIBLOCK_ELEMENT: BookElementSerializer<AssembledMultiblockBookElement> = AssembledMultiblockElementSerializer

    @JvmField val CRAFTING_ELEMENT: BookElementSerializer<CraftingBookElement> = CraftingElementSerializer

    @JvmField val ITEM_TASK: ResearchTaskSerializer<ItemResearchTask> = ItemTaskSerializer

    @JvmField val EXPERIENCE_TASK: ResearchTaskSerializer<ExperienceResearchTask> = ExperienceTaskSerializer

    @JvmField val CRAFTING_TASK: ResearchTaskSerializer<CraftingResearchTask> = CraftingTaskSerializer

    @JvmField val OPEN_TASK: ResearchTaskSerializer<OpenResearchTask> = OpenTaskSerializer

    @JvmField val TRAVEL_TO_DIMENSION: ResearchTaskSerializer<TravelToDimensionResearchTask> = TravelToDimensionTaskSerializer

    @JvmField val TRAVEL_TO_STRUCTURE: ResearchTaskSerializer<TravelToStructureResearchTask> = TravelToStructureTaskSerializer

    @Suppress("UNCHECKED_CAST")
    fun decodeElement(type: Identifier, json: JsonObject): BookElement =
        (elementSerializer(type) as? BookElementSerializer<BookElement>)?.decode(json)
            ?: error("Unknown book element type: $type")

    @Suppress("UNCHECKED_CAST")
    fun encodeElement(value: BookElement): JsonObject =
        (elementSerializer(value.type) as? BookElementSerializer<BookElement>)?.encode(value)
            ?: error("Unknown book element type: ${value.type}")

    @Suppress("UNCHECKED_CAST")
    fun decodeTask(type: Identifier, json: JsonObject): ResearchTask =
        (taskSerializer(type) as? ResearchTaskSerializer<ResearchTask>)?.decode(json)
            ?: error("Unknown research task type: $type")

    @Suppress("UNCHECKED_CAST")
    fun encodeTask(value: ResearchTask): JsonObject =
        (taskSerializer(value.type) as? ResearchTaskSerializer<ResearchTask>)?.encode(value)
            ?: error("Unknown research task type: ${value.type}")

    fun elementSerializer(type: Identifier): BookElementSerializer<*>? = ECRegistries.BOOK_ELEMENT_SERIALIZER.getOptional(type).orElse(null)

    fun taskSerializer(type: Identifier): ResearchTaskSerializer<*>? = ECRegistries.RESEARCH_TASK_SERIALIZER.getOptional(type).orElse(null)
}
