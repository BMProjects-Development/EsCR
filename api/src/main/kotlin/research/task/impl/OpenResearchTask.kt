package com.algorithmlx.ecr.api.research.task.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.progress.ResearchProgress
import com.algorithmlx.ecr.api.research.task.OwnerAwareResearchTask
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

data class OpenResearchTask(val research: Identifier? = null): OwnerAwareResearchTask {
    override val type: Identifier = ResearchIds.OPEN_TASK

    override fun progress(player: ServerPlayer): ResearchTaskProgress = ResearchTaskProgress(0, 1)

    override fun progress(player: ServerPlayer, owner: Identifier): ResearchTaskProgress {
        val target = research ?: owner
        val data = ResearchProgress.data(player)
        return ResearchTaskProgress(if (target in data.opened || target in data.unlocked) 1 else 0, 1)
    }
}
