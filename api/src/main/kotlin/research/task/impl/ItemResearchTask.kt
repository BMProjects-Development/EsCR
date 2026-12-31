package com.algorithmlx.ecr.api.research.task.impl

import com.algorithmlx.ecr.api.research.ResearchIds
import com.algorithmlx.ecr.api.research.task.ResearchTask
import com.algorithmlx.ecr.api.research.task.ResearchTaskProgress
import com.algorithmlx.ecr.api.utils.StackHelper
import com.mojang.brigadier.StringReader
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import net.minecraft.commands.arguments.item.ItemParser
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack

data class ItemResearchTask(val item: String, val count: Int, val consumeItems: Boolean = false, val components: JsonObject = JsonObject(emptyMap())): ResearchTask {
    override val type: Identifier = ResearchIds.ITEM_TASK

    override fun progress(player: ServerPlayer): ResearchTaskProgress {
        val required = createStack(player, 1)

        val current = player.inventoryItems().filter { StackHelper.areStacksEqual(it, required) }.sumOf(ItemStack::getCount)
        return ResearchTaskProgress(current.coerceAtMost(count), count)
    }

    override fun consume(player: ServerPlayer) {
        if (!consumeItems) return
        var remaining = count
        val required = createStack(player, 1)
        for (slot in 0 until player.inventory.containerSize) {
            val stack = player.inventory.getItem(slot)
            if (!StackHelper.areStacksEqual(stack, required)) continue
            val removed = remaining.coerceAtMost(stack.count)
            stack.shrink(removed)
            remaining -= removed
            if (remaining == 0) break
        }
    }

    fun createStack(player: ServerPlayer, stackCount: Int = count): ItemStack = createStack(player.registryAccess(), stackCount)

    fun createStack(provider: HolderLookup.Provider, stackCount: Int = count): ItemStack {
        val amount = stackCount.coerceAtLeast(1)
        val stack = ItemParser(provider).parse(StringReader(item)).createItemStack(amount)
        if (components.isEmpty()) return stack

        val itemId = BuiltInRegistries.ITEM.getKey(stack.item)
        val componentStack = ItemParser(provider).parse(StringReader(componentItemDefinition(itemId.toString()))).createItemStack(amount)
        stack.applyComponentsAndValidate(componentStack.componentsPatch)
        return stack
    }

    private fun componentItemDefinition(itemId: String): String =
        buildString {
            append(itemId)
            append('[')
            components.entries.forEachIndexed { index, (component, value) ->
                if (index > 0) append(',')
                if (value is JsonNull) {
                    append('!')
                    append(component)
                } else {
                    append(component)
                    append('=')
                    append(value)
                }
            }
            append(']')
        }
}

private fun ServerPlayer.inventoryItems(): Sequence<ItemStack> =
    sequence {
        for (slot in 0 until inventory.containerSize) yield(inventory.getItem(slot))
    }
