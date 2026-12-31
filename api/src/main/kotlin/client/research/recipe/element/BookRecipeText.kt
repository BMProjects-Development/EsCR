package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import net.minecraft.network.chat.Component

data class BookRecipeText(val text: Component, val x: Int, val y: Int, val color: Int, val shadow: Boolean): BookRecipeRenderElement {
    override fun render(context: BookElementRenderContext) {
        context.graphics.text(context.mc.font, this.text, context.x + this.x, context.y + this.y, this.color, this.shadow)
    }
}
