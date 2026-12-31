package com.algorithmlx.ecr.api.research.task

import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

interface ResearchTask {
    val type: Identifier

    fun progress(player: ServerPlayer): ResearchTaskProgress

    fun consume(player: ServerPlayer) = Unit
}

interface OwnerAwareResearchTask: ResearchTask {
    fun progress(player: ServerPlayer, owner: Identifier): ResearchTaskProgress
}

fun ResearchTask.progress(player: ServerPlayer, owner: Identifier): ResearchTaskProgress = if (this is OwnerAwareResearchTask) progress(player, owner) else progress(player)
