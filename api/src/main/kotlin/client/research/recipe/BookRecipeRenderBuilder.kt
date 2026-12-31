package com.algorithmlx.ecr.api.client.research.recipe

import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import com.algorithmlx.ecr.api.client.research.recipe.element.*
import com.algorithmlx.ecr.api.client.research.recipe.slot.BookRecipeSlotContent
import com.algorithmlx.ecr.api.client.research.recipe.slot.BookRecipeSlotType
import com.algorithmlx.ecr.api.mru.storage.MRUStorage
import com.algorithmlx.ecr.api.multiblock.Multiblock
import com.algorithmlx.ecr.api.multiblock.MultiblockDefinitions
import com.algorithmlx.ecr.api.multiblock.assembled.AssembledMultiblockDefinition
import com.algorithmlx.ecr.api.research.content.BookResearchLink
import kotlin.math.max
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.display.SlotDisplay
import net.minecraft.world.level.ItemLike

class BookRecipeRenderBuilder private constructor(private val renderContext: BookElementRenderContext?, val width: Int, val research: Identifier?) {
    constructor(context: BookElementRenderContext): this(context, context.width, context.research)

    val context: BookElementRenderContext
        get() = renderContext ?: throw IllegalStateException(MEASURE_CONTEXT_ERROR)

    val mc: Minecraft get() = Minecraft.getInstance()
    val elements: List<BookRecipeRenderElement> field = mutableListOf<BookRecipeRenderElement>()
    var contentHeight: Int = 0
        private set

    private fun <T : BookRecipeRenderElement> add(element: T, y: Int, height: Int): T {
        contentHeight = max(contentHeight, y + height)
        elements += element
        return element
    }

    fun slot(stack: ItemStack, slotType: BookRecipeSlotType, x: Int, y: Int): BookRecipeSlot = slot(listOf(stack), slotType, x, y)

    fun slot(item: ItemLike, slotType: BookRecipeSlotType, x: Int, y: Int): BookRecipeSlot = slot(ItemStack(item), slotType, x, y)

    fun slot(stacks: List<ItemStack>, slotType: BookRecipeSlotType, x: Int, y: Int): BookRecipeSlot {
        return add(BookRecipeSlot(BookRecipeSlotContent.Stacks(stacks.filterNot(ItemStack::isEmpty).map(ItemStack::copy)), slotType, x, y), y, SLOT_SIZE)
    }

    fun slot(display: SlotDisplay, slotType: BookRecipeSlotType, x: Int, y: Int): BookRecipeSlot {
        return add(BookRecipeSlot(BookRecipeSlotContent.Display(display), slotType, x, y), y, SLOT_SIZE)
    }

    fun sprite(sprite: Identifier, x: Int, y: Int, width: Int, height: Int): BookRecipeSprite =
        add(BookRecipeSprite(sprite, x, y, width, height), y, height)

    fun item(item: ItemStack, x: Int, y: Int): BookRecipeItemSprite =
        add(BookRecipeItemSprite(item, x, y), y, ITEM_SIZE)

    fun tooltip(text: Component, x: Int, y: Int, size: Int): BookRecipeTooltip =
        add(BookRecipeTooltip(text, x, y, size), y, size)

    fun tooltip(text: String, x: Int, y: Int, size: Int) = tooltip(Component.translatable(text), x, y, size)

    @JvmOverloads
    fun text(text: Component, x: Int, y: Int, color: Int = 0xFF202020.toInt(), shadow: Boolean = false): BookRecipeText =
        add(BookRecipeText(text, x, y, color, shadow), y, mc.font.lineHeight)

    @JvmOverloads
    fun text(text: String, x: Int, y: Int, color: Int = 0xFF202020.toInt(), shadow: Boolean = false): BookRecipeText = text(Component.literal(text), x, y, color, shadow)

    @JvmOverloads
    fun link(text: Component, target: BookResearchLink, x: Int, y: Int, color: Int = 0xFF2F67B1.toInt(), hoverColor: Int = 0xFF1B4F91.toInt(), shadow: Boolean = false): BookRecipeLink =
        add(BookRecipeLink(text, target, x, y, color, hoverColor, shadow), y, mc.font.lineHeight)

    @JvmOverloads
    fun link(text: Component, target: String, x: Int, y: Int, color: Int = 0xFF2F67B1.toInt(), hoverColor: Int = 0xFF1B4F91.toInt(), shadow: Boolean = false): BookRecipeLink =
        link(text, requireNotNull(BookResearchLink.parse(target, research)) { "Invalid research link: $target" }, x, y, color, hoverColor, shadow)

    @JvmOverloads
    fun link(text: String, target: BookResearchLink, x: Int, y: Int, color: Int = 0xFF2F67B1.toInt(), hoverColor: Int = 0xFF1B4F91.toInt(), shadow: Boolean = false): BookRecipeLink =
        link(Component.literal(text), target, x, y, color, hoverColor, shadow)

    @JvmOverloads
    fun link(text: String, target: String, x: Int, y: Int, color: Int = 0xFF2F67B1.toInt(), hoverColor: Int = 0xFF1B4F91.toInt(), shadow: Boolean = false): BookRecipeLink =
        link(Component.literal(text), target, x, y, color, hoverColor, shadow)

    fun multiblock(multiblock: Identifier, width: Int, height: Int): BookRecipeMultiblock = multiblock(multiblock, 0, 0, width, height)

    fun multiblock(multiblock: String, width: Int, height: Int): BookRecipeMultiblock = multiblock(Identifier.parse(multiblock), width, height)

    fun multiblock(multiblock: Multiblock, width: Int, height: Int): BookRecipeMultiblock = multiblock(multiblock.id(), width, height)

    @JvmOverloads
    fun multiblock(multiblock: Identifier, x: Int, y: Int, width: Int, height: Int, scale: Float = 0.9F, rotationX: Float = 25F, rotationY: Float = -30F, layer: Int = Int.MAX_VALUE): BookRecipeMultiblock =
        add(BookRecipeMultiblock(multiblock, x, y, width, height, scale, rotationX, rotationY, layer), y, height)

    @JvmOverloads
    fun multiblock(multiblock: String, x: Int, y: Int, width: Int, height: Int, scale: Float = 0.9F, rotationX: Float = 25F, rotationY: Float = -30F, layer: Int = Int.MAX_VALUE): BookRecipeMultiblock =
        multiblock(Identifier.parse(multiblock), x, y, width, height, scale, rotationX, rotationY, layer)

    @JvmOverloads
    fun multiblock(multiblock: Multiblock, x: Int, y: Int, width: Int, height: Int, scale: Float = 0.9F, rotationX: Float = 25F, rotationY: Float = -30F, layer: Int = Int.MAX_VALUE): BookRecipeMultiblock =
        multiblock(multiblock.id(), x, y, width, height, scale, rotationX, rotationY, layer)

    fun assembledMultiblock(multiblock: Identifier, width: Int, height: Int): BookRecipeAssembledMultiblock = assembledMultiblock(multiblock, 0, 0, width, height)

    fun assembledMultiblock(multiblock: String, width: Int, height: Int): BookRecipeAssembledMultiblock = assembledMultiblock(Identifier.parse(multiblock), width, height)

    fun assembledMultiblock(multiblock: AssembledMultiblockDefinition, width: Int, height: Int): BookRecipeAssembledMultiblock = assembledMultiblock(multiblock.id, width, height)

    @JvmOverloads
    fun assembledMultiblock(multiblock: Identifier, x: Int, y: Int, width: Int, height: Int, assembled: Boolean = false,
                            scale: Float = 0.9F, rotationX: Float = 25F, rotationY: Float = -30F, layer: Int = Int.MAX_VALUE): BookRecipeAssembledMultiblock =
        add(BookRecipeAssembledMultiblock(multiblock, x, y, width, height, assembled, scale, rotationX, rotationY, layer), y, height)

    @JvmOverloads
    fun assembledMultiblock(multiblock: String, x: Int, y: Int, width: Int, height: Int, assembled: Boolean = false,
                            scale: Float = 0.9F, rotationX: Float = 25F, rotationY: Float = -30F, layer: Int = Int.MAX_VALUE): BookRecipeAssembledMultiblock =
        assembledMultiblock(Identifier.parse(multiblock), x, y, width, height, assembled, scale, rotationX, rotationY, layer)

    @JvmOverloads
    fun assembledMultiblock(multiblock: AssembledMultiblockDefinition, x: Int, y: Int, width: Int, height: Int, assembled: Boolean = false,
                            scale: Float = 0.9F, rotationX: Float = 25F, rotationY: Float = -30F, layer: Int = Int.MAX_VALUE): BookRecipeAssembledMultiblock =
        assembledMultiblock(multiblock.id, x, y, width, height, assembled, scale, rotationX, rotationY, layer)

    @JvmOverloads
    fun mruLine(mruStorage: MRUStorage, x: Int, y: Int, width: Int, height: Int, color: Int = 0x8B00FF, hoverColor: Int = 0x32127A): BookRecipeMRULine = BookRecipeMRULine(mruStorage, x, y, width, height, color, hoverColor)

    private fun Multiblock.id(): Identifier = requireNotNull(MultiblockDefinitions.id(this)) { "Multiblock is not registered" }

    companion object {
        private const val SLOT_SIZE = 32
        private const val ITEM_SIZE = 16
        private const val MEASURE_CONTEXT_ERROR = "Render context is not available while measuring a recipe"

        fun measure(width: Int, research: Identifier?): BookRecipeRenderBuilder = BookRecipeRenderBuilder(null, width, research)

        fun isMeasureContextError(error: IllegalStateException): Boolean = error.message == MEASURE_CONTEXT_ERROR
    }
}
