package com.algorithmlx.ecr.api.research.network.payload

import com.algorithmlx.ecr.api.utils.ecRL
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class CompleteResearchPayload(val research: Identifier): CustomPacketPayload {
    override fun type() = TYPE

    companion object {
        @JvmField val TYPE = CustomPacketPayload.Type<CompleteResearchPayload>("complete_research".ecRL)
        @JvmField val STREAM_CODEC: StreamCodec<FriendlyByteBuf, CompleteResearchPayload> = StreamCodec.of(
            { buffer, value -> buffer.writeIdentifier(value.research) },
            { buffer -> CompleteResearchPayload(buffer.readIdentifier()) }
        )
    }
}
