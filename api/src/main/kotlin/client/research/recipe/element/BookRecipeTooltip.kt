package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import net.minecraft.network.chat.Component

data class BookRecipeTooltip(val text: Component, val x: Int, val y: Int, val size: Int): BookRecipeRenderElement {
    override fun render(context: BookElementRenderContext): Unit = throw AssertionError("Used default render")
}
