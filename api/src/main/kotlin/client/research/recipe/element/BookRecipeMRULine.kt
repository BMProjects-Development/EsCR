package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.drawMRULine
import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import com.algorithmlx.ecr.api.mru.storage.MRUStorage

data class BookRecipeMRULine(val mruStorage: MRUStorage, val x: Int, val y: Int, val width: Int, val height: Int, val color: Int, val hoverColor: Int): BookRecipeRenderElement {
    override fun render(context: BookElementRenderContext) {
        drawMRULine(context.graphics, mruStorage, x, y, context.x, context.y, width, height, context.mouseX, context.mouseY, colorIn = color, colorOut = hoverColor)
    }
}
