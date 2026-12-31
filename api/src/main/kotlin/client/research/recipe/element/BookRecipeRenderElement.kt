package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext

sealed interface BookRecipeRenderElement {
    fun render(context: BookElementRenderContext)
}
