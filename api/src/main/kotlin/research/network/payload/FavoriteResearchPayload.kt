package com.algorithmlx.ecr.api.research.network.payload

import com.algorithmlx.ecr.api.utils.ecRL
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

data class FavoriteResearchPayload(val research: Identifier, val spread: Int, val color: Int?): CustomPacketPayload {
    override fun type() = TYPE

    companion object {
        @JvmField val TYPE = CustomPacketPayload.Type<FavoriteResearchPayload>("favorite_research".ecRL)
        @JvmField val STREAM_CODEC: StreamCodec<FriendlyByteBuf, FavoriteResearchPayload> = StreamCodec.of(
            { buffer, value ->
                buffer.writeIdentifier(value.research)
                buffer.writeVarInt(value.spread)
                buffer.writeBoolean(value.color != null)
                value.color?.let(buffer::writeInt)
            },
            { buffer -> FavoriteResearchPayload(buffer.readIdentifier(), buffer.readVarInt(), if (buffer.readBoolean()) buffer.readInt() else null) }
        )
    }
}
