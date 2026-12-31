package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import net.minecraft.world.item.ItemStack

data class BookRecipeItemSprite(val item: ItemStack, val x: Int, val y: Int): BookRecipeRenderElement {
    override fun render(context: BookElementRenderContext) {
        context.graphics.item(item, context.x + this.x, context.y + this.y)
        if (item.count > 1) context.graphics.itemDecorations(context.mc.font, this.item, context.x + this.x, context.y + this.y)
    }
}
