package com.algorithmlx.ecr.api.client.research.recipe

import net.minecraft.world.item.crafting.Recipe

fun interface BookRecipeRenderer<T : Recipe<*>> {
    fun build(recipe: T, builder: BookRecipeRenderBuilder)

    fun width(recipe: T): Int = 160

    fun height(recipe: T): Int = 96
}
