package com.algorithmlx.ecr.api.research.network

import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.network.payload.CompleteResearchPayload
import com.algorithmlx.ecr.api.research.network.payload.FavoriteResearchPayload
import com.algorithmlx.ecr.api.research.network.payload.ResearchProgressPayload
import com.algorithmlx.ecr.api.research.network.payload.ResearchSyncPayload
import com.algorithmlx.ecr.api.research.network.payload.UpdateBookViewPayload
import com.algorithmlx.ecr.api.research.task.ResearchTaskDefinition
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import com.algorithmlx.ecr.api.network.Network
import com.algorithmlx.ecr.api.network.sendToServer

object ResearchNetwork {
    @JvmStatic fun sendToPlayer(player: ServerPlayer, payload: ResearchSyncPayload) = Network.sendTo(player, payload)
    @JvmStatic fun sendProgressToPlayer(player: ServerPlayer, payload: ResearchProgressPayload) = Network.sendTo(player, payload)
    @JvmStatic fun completeResearch(research: Identifier) = CompleteResearchPayload(research).sendToServer()
    @JvmStatic fun updateFavorite(research: Identifier, spread: Int, color: Int?) = FavoriteResearchPayload(research, spread, color).sendToServer()
    @JvmStatic fun updateView(state: BookViewState) = runCatching { UpdateBookViewPayload(state).sendToServer() }
    @JvmField var researchUnlocked: (Identifier) -> Unit = {}
    @JvmField var researchContentUpdated: (Identifier) -> Unit = {}
    @JvmField var taskCompleted: (Identifier, ResearchTaskDefinition) -> Unit = { _, _ -> }
}
