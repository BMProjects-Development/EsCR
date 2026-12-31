package com.algorithmlx.ecr.client.book.view

import com.algorithmlx.ecr.api.ModId
import com.algorithmlx.ecr.api.client.research.element.BookElementRenderContext
import com.algorithmlx.ecr.api.client.research.element.BookElementRenderers
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookResearchLink
import com.algorithmlx.ecr.api.research.network.ResearchNetwork
import com.algorithmlx.ecr.api.research.progress.ClientResearchState
import com.algorithmlx.ecr.api.utils.ecRL
import com.algorithmlx.ecr.client.book.access.BookAccess
import com.algorithmlx.ecr.client.book.controller.BookResearchLinkController
import com.algorithmlx.ecr.client.book.controller.bookmark.BookBookmarkController
import com.algorithmlx.ecr.client.book.controller.preview.MultiblockBookPreviewController
import com.algorithmlx.ecr.client.book.layout.BookPageLayout
import com.algorithmlx.ecr.client.book.layout.BookSpread
import com.algorithmlx.ecr.client.book.renderer.BookRecipeElementRenderer
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.cursor.CursorTypes
import kotlin.math.*
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component

class BookPages(private val screen: Screen, private val bookmarks: BookBookmarkController, private val access: BookAccess) {
    private val width get() = screen.width
    private val height get() = screen.height
    private val bookTexture = "textures/gui/book/book.png".ecRL
    private val arrowLeft = "textures/gui/book/arrow_left.png".ecRL
    private val arrowLeftSelected = "textures/gui/book/arrow_left_selected.png".ecRL
    private val arrowRight = "textures/gui/book/arrow_right.png".ecRL
    private val arrowRightSelected = "textures/gui/book/arrow_right_selected.png".ecRL
    var selectedEntry: BookEntry? = null
        private set
    var spreadIndex = 0
        private set
    private var spreads = listOf(BookSpread(emptyList()))
    private var contentRevision = -1L

    fun open(entry: BookEntry, page: Int) {
        selectedEntry = entry
        spreads = BookPageLayout.paginate(entry)
        spreadIndex = page.coerceIn(0, spreads.lastIndex)
        contentRevision = ClientResearchState.revision()
        bookmarks.close()
    }

    fun close() {
        selectedEntry = null
        spreads = listOf(BookSpread(emptyList()))
        spreadIndex = 0
        bookmarks.close()
    }

    fun tick() {
        val revision = ClientResearchState.revision()
        val entry = selectedEntry
        if (entry != null && revision != contentRevision) {
            spreads = BookPageLayout.paginate(entry)
            spreadIndex = spreadIndex.coerceIn(0, spreads.lastIndex)
            contentRevision = revision
        }
    }

    fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float, frameDt: Float) {
        val entry = selectedEntry ?: return
        val transform = bookTransform()
        val localMouseX = ((mouseX - transform.x) / transform.scale).toInt()
        val localMouseY = ((mouseY - transform.y) / transform.scale).toInt()

        graphics.pose().pushMatrix()
        graphics.pose().translate(transform.x.toFloat(), transform.y.toFloat())
        graphics.pose().scale(transform.scale, transform.scale)

        val bookmarkHovered = overBookmark(localMouseX, localMouseY)
        bookmarks.renderPage(graphics, entry, spreadIndex, bookmarkHovered, frameDt)
        if (bookmarkHovered && ClientResearchState.has(entry.id)) graphics.requestCursor(CursorTypes.POINTING_HAND)

        graphics.blit(RenderPipelines.GUI_TEXTURED, bookTexture, 0, 0, 0f, 0f, BOOK_WIDTH, BOOK_HEIGHT, BOOK_WIDTH, BOOK_HEIGHT)

        renderPageArrows(graphics, localMouseX, localMouseY)

        graphics.enableScissor(0, 0, BOOK_WIDTH, BOOK_HEIGHT)

        BookRecipeElementRenderer.clearHoveredViewerStack()
        BookResearchLinkController.beginFrame()
        MultiblockBookPreviewController.beginFrame()
        spreads[spreadIndex].elements.forEachIndexed { placementIndex, placement ->
            val scale = transform.scale

            val absX = transform.x + (placement.x * scale).roundToInt()
            val absY = transform.y + (placement.y * scale).roundToInt()

            val absRight = transform.x + ((placement.x + placement.width) * scale).roundToInt()
            val absBottom = transform.y + ((placement.y + placement.height) * scale).roundToInt()

            val absW = (absRight - absX).coerceAtLeast(1)
            val absH = (absBottom - absY).coerceAtLeast(1)

            val pageScissor = pageScissor(transform, placement.x)

            val context = BookElementRenderContext(
                graphics, placement.x, placement.y, placement.width, placement.height, localMouseX, localMouseY, partialTick,
                absX, absY, absW, absH, transform.scale, placement.textLines, "${entry.id}|$spreadIndex|$placementIndex",
                entry.id, placement.textLineStart, placement.textLineCount, pageScissor
            )
            BookElementRenderers.render(placement.element.content.type, context, placement.element.content)
        }
        graphics.disableScissor()

        val font = Minecraft.getInstance().font
        val title = entry.title.component(entry.titleShadow)
        graphics.text(font, title, TITLE_X, TITLE_Y, 0xFF263746.toInt(), entry.titleShadow)
        renderCompleteButton(graphics, entry, localMouseX, localMouseY)

        graphics.pose().popMatrix()
        renderTaskLevels(graphics, entry)
        if (bookmarkHovered && ClientResearchState.has(entry.id)) renderBookmarkTooltip(graphics, entry, spreadIndex, spreads.size, mouseX, mouseY)
    }

    private fun renderBookmarkTooltip(graphics: GuiGraphicsExtractor, entry: BookEntry, spread: Int, spreadCount: Int, mouseX: Int, mouseY: Int) {
        val font = Minecraft.getInstance().font
        val title = entry.title.component(entry.titleShadow)

        val page = Component.translatable("screen.$ModId.research_book.page", spread + 1, spreadCount.coerceAtLeast(1)).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        graphics.setComponentTooltipForNextFrame(font, listOf(title, page), mouseX, mouseY)
    }

    private fun bookTransform(): BookTransform {
        val finalScale = min((width - 40f) / BOOK_WIDTH, (height - 40f) / BOOK_HEIGHT).coerceAtMost(1f)
        return BookTransform(((width - BOOK_WIDTH * finalScale) / 2f).toInt(), ((height - BOOK_HEIGHT * finalScale) / 2f).toInt(), finalScale)
    }

    private fun pageScissor(transform: BookTransform, elementX: Int): ScreenRectangle {
        val pageX = if (elementX < BOOK_WIDTH / 2) FIRST_PAGE_X else SECOND_PAGE_X

        val scale = transform.scale

        val left = transform.x + (pageX * scale).roundToInt()
        val top = transform.y + (PAGE_TOP * scale).roundToInt()

        val right = transform.x + ((pageX + PAGE_WIDTH) * scale).roundToInt()
        val bottom = transform.y + ((PAGE_TOP + PAGE_HEIGHT) * scale).roundToInt()

        return ScreenRectangle(left, top, (right - left).coerceAtLeast(1), (bottom - top).coerceAtLeast(1))
    }

    private fun overBookmark(x: Int, y: Int) = x in 496..<550 && y in BOOKMARK_Y until BOOKMARK_Y + 16

    private fun overCompleteButton(x: Int, y: Int) = x in COMPLETE_BUTTON_X until COMPLETE_BUTTON_X + COMPLETE_BUTTON_WIDTH && y in COMPLETE_BUTTON_Y until COMPLETE_BUTTON_Y + COMPLETE_BUTTON_HEIGHT

    private fun overArrow(x: Int, y: Int, arrowX: Int) = x in arrowX until arrowX + 27 && y in ARROW_Y until ARROW_Y + 23

    private fun renderPageArrows(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        if (spreadIndex > 0) {
            val leftHovered = overArrow(mouseX, mouseY, LEFT_ARROW_X)
            if (leftHovered) graphics.requestCursor(CursorTypes.POINTING_HAND)
            graphics.blit(RenderPipelines.GUI_TEXTURED, if (leftHovered) arrowLeftSelected else arrowLeft, LEFT_ARROW_X, ARROW_Y, 0f, 0f, 27, 23, 27, 23)
        }
        if (spreadIndex < spreads.lastIndex) {
            val rightHovered = overArrow(mouseX, mouseY, RIGHT_ARROW_X)
            if (rightHovered) graphics.requestCursor(CursorTypes.POINTING_HAND)
            graphics.blit(RenderPipelines.GUI_TEXTURED, if (rightHovered) arrowRightSelected else arrowRight, RIGHT_ARROW_X, ARROW_Y, 0f, 0f, 27, 23, 27, 23)
        }
    }

    fun click(mouseX: Int, mouseY: Int, button: Int, openLink: (BookResearchLink) -> Boolean): Boolean {
        val entry = selectedEntry ?: return false
        val transform = bookTransform()
        val x = ((mouseX - transform.x) / transform.scale).toInt()
        val y = ((mouseY - transform.y) / transform.scale).toInt()

        val left = button == InputConstants.MOUSE_BUTTON_LEFT
        if (left && BookResearchLinkController.hovered()?.let(openLink) == true) return true
        when {
            left && overCompleteButton(x, y) && access.shouldShowCompleteButton(entry) -> {
                if (access.tasksComplete(entry)) ResearchNetwork.completeResearch(entry.id)
            }
            overBookmark(x, y) -> bookmarks.activate(entry, spreadIndex, button == InputConstants.MOUSE_BUTTON_MIDDLE)
            left && spreadIndex > 0 && overArrow(x, y, LEFT_ARROW_X) -> spreadIndex--
            left && spreadIndex < spreads.lastIndex && overArrow(x, y, RIGHT_ARROW_X) -> spreadIndex++
        }
        return true
    }

    private fun renderCompleteButton(graphics: GuiGraphicsExtractor, entry: BookEntry, mouseX: Int, mouseY: Int) {
        if (!access.shouldShowCompleteButton(entry)) return
        val enabled = access.tasksComplete(entry)
        val hovered = enabled && overCompleteButton(mouseX, mouseY)
        val background = when {
            !enabled -> 0xFF343840.toInt()
            hovered -> 0xFF55789A.toInt()
            else -> 0xFF3F607E.toInt()
        }
        if (hovered) graphics.requestCursor(CursorTypes.POINTING_HAND)
        val border = if (enabled) 0xFFB7D3EA.toInt() else 0xFF686D76.toInt()
        val textColor = if (enabled) 0xFFFFFFFF.toInt() else 0xFF9A9DA3.toInt()
        graphics.fill(COMPLETE_BUTTON_X, COMPLETE_BUTTON_Y, COMPLETE_BUTTON_X + COMPLETE_BUTTON_WIDTH, COMPLETE_BUTTON_Y + COMPLETE_BUTTON_HEIGHT, background)
        graphics.outline(COMPLETE_BUTTON_X, COMPLETE_BUTTON_Y, COMPLETE_BUTTON_WIDTH, COMPLETE_BUTTON_HEIGHT, border)
        val font = Minecraft.getInstance().font
        val labelKey = if (access.hasFinalTaskLevel(entry)) "complete_research" else "complete_task"
        val label = Component.translatable("screen.$ModId.$labelKey")
        val textX = COMPLETE_BUTTON_X + (COMPLETE_BUTTON_WIDTH - font.width(label)) / 2
        val textY = COMPLETE_BUTTON_Y + (COMPLETE_BUTTON_HEIGHT - font.lineHeight) / 2
        graphics.text(font, label, textX, textY, textColor, false)
    }

    private fun renderTaskLevels(graphics: GuiGraphicsExtractor, entry: BookEntry) {
        if (entry.taskLevels.size <= 1) return
        val completed = if (ClientResearchState.has(entry.id)) entry.taskLevels.size
        else ClientResearchState.completedTaskLevels(entry.id)

        entry.taskLevels.indices.forEach { index ->
            val x = width - 8 - (entry.taskLevels.size - index) * TASK_LEVEL_STEP
            val color = when {
                index < completed -> 0xFF344252.toInt()
                index == completed -> 0xFFFFFFFF.toInt()
                else -> 0xFF87909B.toInt()
            }
            graphics.fill(x, 8, x + TASK_LEVEL_SIZE, 8 + TASK_LEVEL_SIZE, color)
            graphics.outline(x, 8, TASK_LEVEL_SIZE, TASK_LEVEL_SIZE, 0xFF202832.toInt())
        }
    }

    private data class BookTransform(val x: Int, val y: Int, val scale: Float)

    companion object {
        private const val BOOK_WIDTH = 512
        private const val BOOK_HEIGHT = 256
        private const val FIRST_PAGE_X = 16
        private const val SECOND_PAGE_X = 271
        private const val PAGE_TOP = 26
        private const val PAGE_WIDTH = 225
        private const val PAGE_HEIGHT = 204
        private const val TITLE_X = FIRST_PAGE_X
        private const val TITLE_Y = 13
        private const val BOOKMARK_Y = BookBookmarkController.BOOKMARK_Y
        private const val LEFT_ARROW_X = 4
        private const val RIGHT_ARROW_X = 481
        private const val ARROW_Y = 240
        private const val COMPLETE_BUTTON_WIDTH = 140
        private const val COMPLETE_BUTTON_HEIGHT = 18
        private const val COMPLETE_BUTTON_X = (BOOK_WIDTH - COMPLETE_BUTTON_WIDTH) / 2
        private const val COMPLETE_BUTTON_Y = BOOK_HEIGHT + 2
        private const val TASK_LEVEL_SIZE = 5
        private const val TASK_LEVEL_GAP = 2
        private const val TASK_LEVEL_STEP = TASK_LEVEL_SIZE + TASK_LEVEL_GAP
    }
}
