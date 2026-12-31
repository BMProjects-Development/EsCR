package com.algorithmlx.ecr.api.research.task.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.task.ResearchTask
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

data class TravelToDimensionResearchTask(val dimension: Identifier): ResearchTask {
    override val type: Identifier = ResearchIds.TRAVEL_TO_DIMENSION

    override fun progress(player: ServerPlayer): ResearchTaskProgress {
        val isInDimension = player.level().dimension().identifier() == dimension
        return ResearchTaskProgress(if (isInDimension) 1 else 0, 1)
    }
}
