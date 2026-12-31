package com.algorithmlx.ecr.api.client.research.recipe.element

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import com.algorithmlx.ecr.api.client.research.recipe.slot.BookRecipeSlotContent
import com.algorithmlx.ecr.api.client.research.recipe.slot.BookRecipeSlotType
import net.minecraft.network.chat.Component

class BookRecipeSlot(val content: BookRecipeSlotContent, val slotType: BookRecipeSlotType, val x: Int, val y: Int): BookRecipeRenderElement {
    private val tooltipAdditions = mutableListOf<Component>()
    val additions: List<Component> get() = tooltipAdditions

    fun withAddition(addition: Component): BookRecipeSlot =
        apply {
            tooltipAdditions += addition
        }

    fun withAddition(addition: String): BookRecipeSlot = withAddition(Component.translatable(addition))

    override fun render(context: BookElementRenderContext): Unit = throw AssertionError("Used default render")
}
