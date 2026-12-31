package com.algorithmlx.ecr.api.research.network.payload

import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.network.readViewState
import com.algorithmlx.ecr.api.research.network.writeViewState
import com.algorithmlx.ecr.api.utils.ecRL
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

data class UpdateBookViewPayload(val state: BookViewState): CustomPacketPayload {
    override fun type() = TYPE

    companion object {
        @JvmField val TYPE = CustomPacketPayload.Type<UpdateBookViewPayload>("update_book_view".ecRL)
        @JvmField val STREAM_CODEC: StreamCodec<FriendlyByteBuf, UpdateBookViewPayload> = StreamCodec.of(
            { buffer, value -> buffer.writeViewState(value.state) },
            { buffer -> UpdateBookViewPayload(buffer.readViewState()) }
        )
    }
}
