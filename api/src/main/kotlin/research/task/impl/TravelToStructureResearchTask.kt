package com.algorithmlx.ecr.api.research.task.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.task.ResearchTask
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.TagKey

data class TravelToStructureResearchTask(val structure: Identifier?, val tag: Identifier?): ResearchTask {
    init {
        require((structure == null) xor (tag == null)) {
            "Structure id or Structure tag is required."
        }
    }

    override val type: Identifier = ResearchIds.TRAVEL_TO_STRUCTURE

    override fun progress(player: ServerPlayer): ResearchTaskProgress {
        val level = player.level()
        val pos = player.blockPosition()
        val manager = level.structureManager()

        val isInStructure =
            when {
                structure != null -> {
                    val structureKey = ResourceKey.create(Registries.STRUCTURE, structure)
                    manager.getStructureWithPieceAt(pos) { it.`is`(structureKey) }.isValid
                }

                tag != null -> {
                    val tagKey = TagKey.create(Registries.STRUCTURE, tag)
                    manager.getStructureWithPieceAt(pos, tagKey).isValid
                }

                else -> false
            }

        return ResearchTaskProgress(if (isInStructure) 1 else 0, 1)
    }
}
