package com.algorithmlx.ecr.api.research.task.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.task.ResearchTask
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

data class ExperienceResearchTask(val amount: Int, val levels: Boolean = false, val consumeExperience: Boolean = false): ResearchTask {
    override val type: Identifier = ResearchIds.EXPERIENCE_TASK

    override fun progress(player: ServerPlayer): ResearchTaskProgress {
        val current = if (levels) player.experienceLevel else player.totalExperience
        return ResearchTaskProgress(current.coerceAtMost(amount), amount)
    }

    override fun consume(player: ServerPlayer) {
        if (!consumeExperience) return
        if (levels) player.giveExperienceLevels(-amount) else player.giveExperiencePoints(-amount)
    }
}
