package com.algorithmlx.ecr.api.client.research.recipe

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.resources.Identifier
import net.minecraft.world.item.crafting.Recipe
import net.minecraft.world.item.crafting.RecipeType

object BookRecipeRenderers {
    private val recipeRenderers = ConcurrentHashMap<Identifier, BookRecipeRenderer<out Recipe<*>>>()
    private val typeRenderers = ConcurrentHashMap<RecipeType<*>, BookRecipeRenderer<out Recipe<*>>>()

    @JvmStatic
    fun <T : Recipe<*>> register(recipe: Identifier, renderer: BookRecipeRenderer<T>) {
        check(recipeRenderers.putIfAbsent(recipe, renderer) == null) { "Duplicate recipe renderer: $recipe" }
    }

    @JvmStatic
    fun <T : Recipe<*>> register(type: RecipeType<T>, renderer: BookRecipeRenderer<T>) {
        check(typeRenderers.putIfAbsent(type, renderer) == null) { "Duplicate recipe type renderer: $type" }
    }

    @Suppress("UNCHECKED_CAST")
    private fun renderer(recipeId: Identifier, recipe: Recipe<*>) = (
        recipeRenderers[recipeId]
            ?: typeRenderers[recipe.type]
    ) as? BookRecipeRenderer<Recipe<*>>

    fun build(recipeId: Identifier, recipe: Recipe<*>, context: BookElementRenderContext): BookRecipeRenderBuilder? {
        val renderer = renderer(recipeId, recipe) ?: return null
        return BookRecipeRenderBuilder(context).also { renderer.build(recipe, it) }
    }

    fun measureHeight(recipeId: Identifier, recipe: Recipe<*>, width: Int, research: Identifier?): Int? {
        val renderer = renderer(recipeId, recipe) ?: return null
        return try {
            BookRecipeRenderBuilder.measure(width, research).also { renderer.build(recipe, it) }.contentHeight
        } catch (error: IllegalStateException) {
            if (BookRecipeRenderBuilder.isMeasureContextError(error)) null else throw error
        }
    }

    fun width(recipeId: Identifier, recipe: Recipe<*>): Int? = renderer(recipeId, recipe)?.width(recipe)

    fun height(recipeId: Identifier, recipe: Recipe<*>): Int? = renderer(recipeId, recipe)?.height(recipe)

    @JvmStatic
    fun hasRenderer(recipeId: Identifier, recipe: Recipe<*>): Boolean = recipeRenderers.containsKey(recipeId) || typeRenderers.containsKey(recipe.type)
}
