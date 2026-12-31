package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import com.algorithmlx.ecr.api.research.content.BookResearchLink
import net.minecraft.network.chat.Component

data class BookRecipeLink(val text: Component, val target: BookResearchLink, val x: Int, val y: Int, val color: Int, val hoverColor: Int, val shadow: Boolean): BookRecipeRenderElement {
    override fun render(context: BookElementRenderContext) {
        val font = context.mc.font
        val color = this.color
        context.graphics.text(font, this.text, context.x + this.x, context.y + this.y, color, this.shadow)
        val underlineY = context.y + this.y + font.lineHeight - 1
        context.graphics.fill(context.x + this.x, underlineY, context.x + this.x + font.width(this.text), underlineY + 1, color)
    }
}
