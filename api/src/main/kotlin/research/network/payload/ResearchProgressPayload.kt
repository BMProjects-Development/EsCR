package com.algorithmlx.ecr.api.research.network.payload

import com.algorithmlx.ecr.api.research.network.readTaskProgress
import com.algorithmlx.ecr.api.research.network.writeTaskProgress
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import com.algorithmlx.ecr.api.utils.ecRL
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class ResearchProgressPayload(val taskProgress: Map<Identifier, List<ResearchTaskProgress>>): CustomPacketPayload {
    override fun type() = TYPE

    companion object {
        @JvmField val TYPE = CustomPacketPayload.Type<ResearchProgressPayload>("research_progress".ecRL)
        @JvmField val STREAM_CODEC: StreamCodec<FriendlyByteBuf, ResearchProgressPayload> = StreamCodec.of(
            { buffer, value -> buffer.writeTaskProgress(value.taskProgress) },
            { buffer -> ResearchProgressPayload(buffer.readTaskProgress()) }
        )
    }
}
