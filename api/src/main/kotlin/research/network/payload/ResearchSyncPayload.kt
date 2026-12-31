package com.algorithmlx.ecr.api.research.network.payload

import com.algorithmlx.ecr.api.research.book.BookBookmark
import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.network.readViewState
import com.algorithmlx.ecr.api.research.network.writeViewState
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import com.algorithmlx.ecr.api.utils.ecRL
import com.algorithmlx.ecr.api.multiblock.MultiblockJsonResources
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier
import net.minecraft.world.item.crafting.Recipe

data class ResearchSyncPayload(
    val catalog: String,
    val multiblockDefinitions: MultiblockJsonResources,
    val unlocked: Set<Identifier>,
    val bookmarks: List<BookBookmark>,
    val taskProgress: Map<Identifier, List<ResearchTaskProgress>>,
    val completedTaskLevels: Map<Identifier, Int>,
    val bookLevel: Identifier?,
    val recipes: Map<Identifier, Recipe<*>>,
    val viewState: BookViewState
): CustomPacketPayload {
    override fun type() = TYPE

    companion object {
        private const val MAX_CATALOG_SIZE = 8 * 1024 * 1024

        @JvmField val TYPE = CustomPacketPayload.Type<ResearchSyncPayload>("research_sync".ecRL)
        @JvmField val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ResearchSyncPayload> = StreamCodec.of(
            { buffer, value ->
                buffer.writeUtf(value.catalog, MAX_CATALOG_SIZE)
                MultiblockJsonResources.STREAM_CODEC.encode(buffer, value.multiblockDefinitions)
                buffer.writeVarInt(value.unlocked.size)
                value.unlocked.forEach(buffer::writeIdentifier)
                buffer.writeVarInt(value.bookmarks.size)
                value.bookmarks.forEach { bookmark ->
                    buffer.writeIdentifier(bookmark.research)
                    buffer.writeVarInt(bookmark.spread)
                    buffer.writeInt(bookmark.color)
                }
                buffer.writeVarInt(value.taskProgress.size)
                value.taskProgress.forEach { (id, progress) ->
                    buffer.writeIdentifier(id)
                    buffer.writeVarInt(progress.size)
                    progress.forEach {
                        buffer.writeVarInt(it.current)
                        buffer.writeVarInt(it.required)
                    }
                }
                buffer.writeVarInt(value.completedTaskLevels.size)
                value.completedTaskLevels.forEach { (id, level) ->
                    buffer.writeIdentifier(id)
                    buffer.writeVarInt(level)
                }
                buffer.writeBoolean(value.bookLevel != null)
                value.bookLevel?.let(buffer::writeIdentifier)
                buffer.writeVarInt(value.recipes.size)
                value.recipes.forEach { (id, recipe) ->
                    buffer.writeIdentifier(id)
                    Recipe.STREAM_CODEC.encode(buffer, recipe)
                }
                buffer.writeViewState(value.viewState)
            },
            { buffer ->
                val catalog = buffer.readUtf(MAX_CATALOG_SIZE)
                val multiblockDefinitions = MultiblockJsonResources.STREAM_CODEC.decode(buffer)
                val unlocked = LinkedHashSet<Identifier>().apply { repeat(buffer.readVarInt()) { add(buffer.readIdentifier()) } }
                val bookmarks = List(buffer.readVarInt()) {
                    BookBookmark(buffer.readIdentifier(), buffer.readVarInt(), buffer.readInt())
                }
                val progress = LinkedHashMap<Identifier, List<ResearchTaskProgress>>().apply {
                    repeat(buffer.readVarInt()) {
                        val id = buffer.readIdentifier()
                        put(id, List(buffer.readVarInt()) { ResearchTaskProgress(buffer.readVarInt(), buffer.readVarInt()) })
                    }
                }
                val completedTaskLevels = LinkedHashMap<Identifier, Int>().apply { repeat(buffer.readVarInt()) { put(buffer.readIdentifier(), buffer.readVarInt()) } }
                val bookLevel = if (buffer.readBoolean()) buffer.readIdentifier() else null
                val recipes = LinkedHashMap<Identifier, Recipe<*>>().apply { repeat(buffer.readVarInt()) { put(buffer.readIdentifier(), Recipe.STREAM_CODEC.decode(buffer)) } }
                ResearchSyncPayload(catalog, multiblockDefinitions, unlocked, bookmarks, progress, completedTaskLevels, bookLevel, recipes, buffer.readViewState())
            }
        )
    }
}
