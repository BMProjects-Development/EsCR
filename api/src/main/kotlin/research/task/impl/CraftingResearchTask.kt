package com.algorithmlx.ecr.api.research.task.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.task.ResearchTask
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer

data class CraftingResearchTask(val recipe: Identifier): ResearchTask {
    override val type: Identifier = ResearchIds.RECIPE_TASK

    override fun progress(player: ServerPlayer): ResearchTaskProgress {
        val key = ResourceKey.create(Registries.RECIPE, recipe)
        return ResearchTaskProgress(if (player.recipeBook.contains(key)) 1 else 0, 1)
    }
}
