package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import net.minecraft.resources.Identifier

data class BookRecipeAssembledMultiblock(
    val multiblock: Identifier,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val assembled: Boolean,
    val scale: Float,
    val rotationX: Float,
    val rotationY: Float,
    val layer: Int
): BookRecipeRenderElement {
    init {
        require(width > 0 && height > 0)
    }

    override fun render(context: BookElementRenderContext): Unit = throw AssertionError("Used default render")
}
