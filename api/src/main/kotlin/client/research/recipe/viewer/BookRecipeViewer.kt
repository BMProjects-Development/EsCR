package com.algorithmlx.ecr.api.client.research.recipe.viewer

import net.minecraft.world.item.ItemStack

fun interface BookRecipeViewer {
    fun openRecipes(stack: ItemStack): Boolean
}
