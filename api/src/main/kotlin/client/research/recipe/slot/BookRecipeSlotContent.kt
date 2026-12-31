package com.algorithmlx.ecr.api.client.research.recipe.slot

import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.display.SlotDisplay

sealed interface BookRecipeSlotContent {
    data class Stacks(val stacks: List<ItemStack>): BookRecipeSlotContent

    data class Display(val display: SlotDisplay): BookRecipeSlotContent
}
