package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier

data class BookRecipeSprite(val sprite: Identifier, val x: Int, val y: Int, val width: Int, val height: Int): BookRecipeRenderElement {
    override fun render(context: BookElementRenderContext) {
        context.graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.sprite, context.x + this.x, context.y + this.y, this.width, this.height)
    }
}
