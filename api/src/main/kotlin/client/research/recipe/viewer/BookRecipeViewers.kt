package com.algorithmlx.ecr.api.client.research.recipe.viewer

import java.util.concurrent.CopyOnWriteArrayList
import net.minecraft.world.item.ItemStack

object BookRecipeViewers {
    private val viewers = CopyOnWriteArrayList<BookRecipeViewer>()

    @JvmStatic
    fun register(viewer: BookRecipeViewer) {
        viewers += viewer
    }

    @JvmStatic
    fun openRecipes(stack: ItemStack): Boolean {
        if (stack.isEmpty) return false
        return viewers.any { viewer -> runCatching { viewer.openRecipes(stack) }.getOrDefault(false) }
    }
}
