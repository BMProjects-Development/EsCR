package com.algorithmlx.ecr.api.research.network

import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.Identifier

fun FriendlyByteBuf.writeTaskProgress(progress: Map<Identifier, List<ResearchTaskProgress>>) {
    writeVarInt(progress.size)
    progress.forEach { (id, tasks) ->
        writeIdentifier(id)
        writeVarInt(tasks.size)
        tasks.forEach {
            writeVarInt(it.current)
            writeVarInt(it.required)
        }
    }
}

fun FriendlyByteBuf.readTaskProgress(): Map<Identifier, List<ResearchTaskProgress>> =
    LinkedHashMap<Identifier, List<ResearchTaskProgress>>().apply {
        repeat(readVarInt()) {
            put(readIdentifier(), List(readVarInt()) { ResearchTaskProgress(readVarInt(), readVarInt()) })
        }
    }

fun FriendlyByteBuf.writeViewState(state: BookViewState) {
    writeBoolean(state.category != null)
    state.category?.let(::writeIdentifier)
    writeBoolean(state.entry != null)
    state.entry?.let(::writeIdentifier)
    writeVarInt(state.spread.coerceAtLeast(0))
    writeFloat(state.panX)
    writeFloat(state.panY)
    writeFloat(state.zoom)
    writeVarInt(state.pickerX + 1)
    writeVarInt(state.pickerY + 1)
}

fun FriendlyByteBuf.readViewState() = BookViewState(
    if (readBoolean()) readIdentifier() else null,
    if (readBoolean()) readIdentifier() else null,
    readVarInt(),
    readFloat(),
    readFloat(),
    readFloat(),
    readVarInt() - 1,
    readVarInt() - 1
)
