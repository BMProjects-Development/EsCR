package com.algorithmlx.ecr.client.book.controller.bookmark

import com.algorithmlx.ecr.api.research.book.BookBookmark
import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.catalog.ResearchCatalog
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookText
import com.algorithmlx.ecr.api.research.progress.ClientResearchState
import com.algorithmlx.ecr.api.utils.ecRL
import com.algorithmlx.ecr.client.book.layout.BookPageLayout
import com.mojang.blaze3d.platform.cursor.CursorTypes
import kotlin.math.pow
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.util.Mth

class BookBookmarkController {
    private val bookmarkTexture = "textures/gui/book/bookmark.png".ecRL
    private val selectedTexture = "textures/gui/book/bookmark_selected.png".ecRL
    private val picker = BookmarkColorPicker()
    private val progress = mutableMapOf<BookBookmarkKey, Float>()
    private var pageHover = 0f
    private var draggingGlobalSlider = false
    private var globalScroll = 0f
    private var targetGlobalScroll = 0f
    private val globalTooltipCache = mutableMapOf<BookBookmarkKey, List<Component>>()
    val isPickerOpen get() = picker.isPickerOpen

    fun restore(state: BookViewState, screenWidth: Int, screenHeight: Int) = picker.restore(state, screenWidth, screenHeight)

    fun update(dt: Float, screenWidth: Int, screenHeight: Int, mouseX: Int, mouseY: Int) {
        constrainGlobalScroll(screenHeight)
        globalScroll = approach(globalScroll, targetGlobalScroll, dt)
        ClientResearchState.bookmarks().forEachIndexed { index, bookmark ->
            val key = BookBookmarkKey(bookmark.research, bookmark.spread)
            val current = progress[key] ?: 0f
            val x = globalBookmarkX(screenWidth, screenHeight, current)
            val y = globalBookmarkY(index)
            val hovered = mouseX in x..<x + GLOBAL_BOOKMARK_WIDTH && mouseY in y..<y + GLOBAL_BOOKMARK_HEIGHT
            progress[key] = approach(current, if (hovered) 1f else 0f, dt)
        }
    }

    fun renderGlobal(graphics: GuiGraphicsExtractor, screenWidth: Int, mouseX: Int, mouseY: Int) {
        val screenHeight = graphics.guiHeight()
        constrainGlobalScroll(screenHeight)

        val scissorLeft = globalScissorLeft(screenWidth, screenHeight)
        val scissorRight = globalScissorRight(screenWidth, screenHeight)
        graphics.enableScissor(scissorLeft, GLOBAL_BOOKMARK_START_Y, scissorRight, screenHeight)
        ClientResearchState.bookmarks().forEachIndexed { index, bookmark ->
            val key = BookBookmarkKey(bookmark.research, bookmark.spread)
            val current = progress[key] ?: 0f
            val x = globalBookmarkX(screenWidth, screenHeight, current)
            val y = globalBookmarkY(index)
            if (y + GLOBAL_BOOKMARK_HEIGHT < GLOBAL_BOOKMARK_START_Y || y > screenHeight) return@forEachIndexed
            val color = 0xFF000000.toInt() or (bookmark.color and 0xFFFFFF)
            renderGlobalBookmark(graphics, x, y, color)
            if (mouseX in x..<x + GLOBAL_BOOKMARK_WIDTH && mouseY in y..<y + GLOBAL_BOOKMARK_HEIGHT) {
                graphics.requestCursor(CursorTypes.POINTING_HAND)
                graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, globalBookmarkTooltip(bookmark), mouseX, mouseY)
            }
        }
        graphics.disableScissor()

        if (hasGlobalOverflow(screenHeight)) renderGlobalSlider(graphics, screenWidth, screenHeight, mouseX, mouseY)
    }

    fun selectGlobal(mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int): BookBookmark? {
        ClientResearchState.bookmarks().forEachIndexed { index, bookmark ->
            val key = BookBookmarkKey(bookmark.research, bookmark.spread)
            val x = globalBookmarkX(screenWidth, screenHeight, progress[key] ?: 0f)
            val y = globalBookmarkY(index)
            if (mouseX in x..<x + GLOBAL_BOOKMARK_WIDTH && mouseY in y..<y + GLOBAL_BOOKMARK_HEIGHT) return bookmark
        }
        return null
    }

    fun clickGlobalSlider(mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int): Boolean {
        if (!hasGlobalOverflow(screenHeight)) return false
        val sliderX = globalSliderX(screenWidth)
        if (mouseX !in sliderX - GLOBAL_SLIDER_CLICK_PADDING..sliderX + GLOBAL_SLIDER_WIDTH + GLOBAL_SLIDER_CLICK_PADDING) return false
        if (mouseY !in GLOBAL_BOOKMARK_START_Y..screenHeight - GLOBAL_BOOKMARK_END_PADDING) return false
        draggingGlobalSlider = true
        updateGlobalSlider(mouseY, screenHeight)
        return true
    }

    fun scrollGlobal(mouseX: Int, mouseY: Int, scrollY: Double, screenWidth: Int, screenHeight: Int): Boolean {
        if (!hasGlobalOverflow(screenHeight)) return false
        if (mouseX !in globalInteractionLeft(screenWidth, screenHeight)..globalInteractionRight(screenWidth, screenHeight)) return false
        if (mouseY !in GLOBAL_BOOKMARK_START_Y..screenHeight - GLOBAL_BOOKMARK_END_PADDING) return false
        targetGlobalScroll = (targetGlobalScroll - scrollY.toFloat() * GLOBAL_SCROLL_STEP).coerceIn(0f, maxGlobalScroll(screenHeight))
        return true
    }

    fun renderPage(graphics: GuiGraphicsExtractor, entry: BookEntry, spread: Int, hovered: Boolean, dt: Float) {
        if (!ClientResearchState.has(entry.id)) return
        pageHover = approach(pageHover, if (hovered) 1f else 0f, dt)
        val bookmark = ClientResearchState.bookmark(entry.id, spread)
        val color = bookmark?.let { 0xFF000000.toInt() or (it.color and 0xFFFFFF) }
        val offset = Mth.lerp(pageHover, -6f, 18f).toInt()
        graphics.blit(
            RenderPipelines.GUI_TEXTURED,
            if (bookmark == null) bookmarkTexture else selectedTexture,
            BOOKMARK_X + offset,
            BOOKMARK_Y,
            0f,
            0f,
            48,
            16,
            48,
            16,
            color ?: 0xFFFFFFFF.toInt()
        )
    }

    fun activate(entry: BookEntry, spread: Int, editImmediately: Boolean) = picker.activate(entry, spread, editImmediately)

    fun close() {
        draggingGlobalSlider = false
        picker.close()
    }

    fun click(mouseX: Int, mouseY: Int) = picker.click(mouseX, mouseY)

    fun drag(mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int): Boolean {
        if (draggingGlobalSlider) {
            updateGlobalSlider(mouseY, screenHeight)
            return true
        }
        return picker.drag(mouseX, mouseY, screenWidth, screenHeight)
    }

    fun stopDragging() {
        draggingGlobalSlider = false
        picker.stopDragging()
    }

    fun renderPicker(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) = picker.renderPicker(graphics, mouseX, mouseY)

    fun appendTo(state: BookViewState) = picker.appendTo(state)

    fun graphSafeLeft(screenHeight: Int): Float =
        if (hasGlobalBookmarks() &&
            globalBookmarksOnLeft)
            globalSafeWidth(screenHeight).toFloat()
        else
            0f

    fun graphSafeRight(screenHeight: Int): Float =
        if (hasGlobalBookmarks() &&
            !globalBookmarksOnLeft)
            globalSafeWidth(screenHeight).toFloat()
        else
            0f

    private fun renderGlobalSlider(graphics: GuiGraphicsExtractor, screenWidth: Int, screenHeight: Int, mouseX: Int, mouseY: Int) {
        val trackHeight = globalBookmarkViewportHeight(screenHeight)
        val contentHeight = globalBookmarksHeight()
        val thumbHeight = (trackHeight * (trackHeight.toFloat() / contentHeight)).toInt().coerceAtLeast(GLOBAL_SLIDER_MIN_THUMB).coerceAtMost(trackHeight)
        val maxScroll = maxGlobalScroll(screenHeight)
        val thumbY =
            if (maxScroll <=
                0f)
                GLOBAL_BOOKMARK_START_Y
            else
                GLOBAL_BOOKMARK_START_Y + ((trackHeight - thumbHeight) * (globalScroll / maxScroll)).toInt()
        val sliderX = globalSliderX(screenWidth)
        if (mouseX in sliderX - GLOBAL_SLIDER_CLICK_PADDING..sliderX + GLOBAL_SLIDER_WIDTH + GLOBAL_SLIDER_CLICK_PADDING &&
            mouseY in GLOBAL_BOOKMARK_START_Y..screenHeight - GLOBAL_BOOKMARK_END_PADDING)
            graphics.requestCursor(CursorTypes.POINTING_HAND)
        graphics.fill(sliderX, GLOBAL_BOOKMARK_START_Y, sliderX + GLOBAL_SLIDER_WIDTH, GLOBAL_BOOKMARK_START_Y + trackHeight, 0x80101820.toInt())
        graphics.fill(sliderX, thumbY, sliderX + GLOBAL_SLIDER_WIDTH, thumbY + thumbHeight, 0xFFD0D8E8.toInt())
    }

    private fun updateGlobalSlider(mouseY: Int, screenHeight: Int) {
        if (!hasGlobalOverflow(screenHeight)) return
        val trackHeight = globalBookmarkViewportHeight(screenHeight)
        val contentHeight = globalBookmarksHeight()
        val thumbHeight = (trackHeight * (trackHeight.toFloat() / contentHeight)).toInt().coerceAtLeast(GLOBAL_SLIDER_MIN_THUMB).coerceAtMost(trackHeight)
        val ratio = ((mouseY - GLOBAL_BOOKMARK_START_Y - thumbHeight / 2f) / (trackHeight - thumbHeight).coerceAtLeast(1)).coerceIn(0f, 1f)
        targetGlobalScroll = ratio * maxGlobalScroll(screenHeight)
    }

    private fun globalBookmarkX(screenWidth: Int, screenHeight: Int, progress: Float): Int {
        val fullX = globalBookmarkFullX(screenWidth, screenHeight)
        return if (globalBookmarksOnLeft)
            Mth.lerp(progress, (fullX - GLOBAL_BOOKMARK_HIDDEN_WIDTH).toFloat(), fullX.toFloat()).toInt()
        else
            Mth.lerp(progress, (fullX + GLOBAL_BOOKMARK_HIDDEN_WIDTH).toFloat(), fullX.toFloat()).toInt()
    }

    private fun globalBookmarkFullX(screenWidth: Int, screenHeight: Int): Int {
        if (!hasGlobalOverflow(screenHeight)) return if (globalBookmarksOnLeft) 0 else screenWidth - GLOBAL_BOOKMARK_WIDTH
        return if (globalBookmarksOnLeft) GLOBAL_SLIDER_WIDTH + GLOBAL_BOOKMARK_SLIDER_GAP
        else screenWidth - GLOBAL_SLIDER_WIDTH - GLOBAL_BOOKMARK_SLIDER_GAP - GLOBAL_BOOKMARK_WIDTH
    }

    private fun globalBookmarkY(index: Int): Int = GLOBAL_BOOKMARK_START_Y + index * GLOBAL_BOOKMARK_STEP - globalScroll.toInt()

    private fun globalSliderX(screenWidth: Int): Int = if (globalBookmarksOnLeft) 0 else screenWidth - GLOBAL_SLIDER_WIDTH

    private fun globalScissorLeft(screenWidth: Int, screenHeight: Int): Int = if (globalBookmarksOnLeft) globalBookmarkFullX(screenWidth, screenHeight).coerceAtLeast(0) else 0

    private fun globalScissorRight(screenWidth: Int, screenHeight: Int): Int = if (globalBookmarksOnLeft) screenWidth else globalBookmarkFullX(screenWidth, screenHeight) + GLOBAL_BOOKMARK_WIDTH

    private fun globalInteractionLeft(screenWidth: Int, screenHeight: Int): Int = if (globalBookmarksOnLeft) 0 else globalBookmarkFullX(screenWidth, screenHeight)

    private fun globalInteractionRight(screenWidth: Int, screenHeight: Int): Int = if (globalBookmarksOnLeft) globalBookmarkFullX(screenWidth, screenHeight) + GLOBAL_BOOKMARK_WIDTH else screenWidth

    private fun renderGlobalBookmark(graphics: GuiGraphicsExtractor, x: Int, y: Int, color: Int) {
        if (globalBookmarksOnLeft) {
            graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                selectedTexture,
                x,
                y,
                0f,
                0f,
                GLOBAL_BOOKMARK_WIDTH,
                GLOBAL_BOOKMARK_HEIGHT,
                GLOBAL_BOOKMARK_WIDTH,
                GLOBAL_BOOKMARK_HEIGHT,
                color
            )
            return
        }

        repeat(GLOBAL_BOOKMARK_WIDTH) { column ->
            graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                selectedTexture,
                x + column,
                y,
                (GLOBAL_BOOKMARK_WIDTH - column - 1).toFloat(),
                0f,
                1,
                GLOBAL_BOOKMARK_HEIGHT,
                GLOBAL_BOOKMARK_WIDTH,
                GLOBAL_BOOKMARK_HEIGHT,
                color
            )
        }
    }

    private fun globalSafeWidth(screenHeight: Int): Int = GLOBAL_BOOKMARK_WIDTH + if (hasGlobalOverflow(screenHeight)) GLOBAL_SLIDER_WIDTH + GLOBAL_BOOKMARK_SLIDER_GAP else 0

    private fun hasGlobalBookmarks(): Boolean = ClientResearchState.bookmarks().isNotEmpty()

    private fun hasGlobalOverflow(screenHeight: Int): Boolean = maxGlobalScroll(screenHeight) > 0f

    private fun maxGlobalScroll(screenHeight: Int): Float = (globalBookmarksHeight() - globalBookmarkViewportHeight(screenHeight)).coerceAtLeast(0).toFloat()

    private fun globalBookmarksHeight(): Int = ClientResearchState.bookmarks().size * GLOBAL_BOOKMARK_STEP

    private fun globalBookmarkViewportHeight(screenHeight: Int): Int = (screenHeight - GLOBAL_BOOKMARK_START_Y - GLOBAL_BOOKMARK_END_PADDING).coerceAtLeast(1)

    private fun constrainGlobalScroll(screenHeight: Int) {
        val maxScroll = maxGlobalScroll(screenHeight)
        targetGlobalScroll = targetGlobalScroll.coerceIn(0f, maxScroll)
        globalScroll = globalScroll.coerceIn(0f, maxScroll)
    }

    private fun approach(current: Float, target: Float, dt: Float): Float {
        if (dt <= 0f) return target
        return target + (current - target) * 0.5f.pow(dt / 0.08f)
    }

    private fun globalBookmarkTooltip(bookmark: BookBookmark): List<Component> {
        val key = BookBookmarkKey(bookmark.research, bookmark.spread)
        return globalTooltipCache.getOrPut(key) {
            val entry = ResearchCatalog.snapshot().entries[bookmark.research]
            val title =
                entry?.title?.component()
                    ?: Component.literal(bookmark.research.toString())
            val spreadCount = entry?.let { BookPageLayout.paginate(it).size } ?: (bookmark.spread + 1)
            listOf(title, pageTooltip(bookmark.spread, spreadCount))
        }
    }

    private fun pageTooltip(spread: Int, spreadCount: Int): Component =
        Component.literal("Page ${spread + 1}/${spreadCount.coerceAtLeast(1)}").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)

    private fun BookText.component(): Component = if (translated) Component.translatable(value) else Component.literal(value)

    companion object {
        const val BOOKMARK_X = 484
        const val BOOKMARK_Y = 16
        private const val CATEGORY_HEIGHT = 16
        private const val GLOBAL_BOOKMARK_WIDTH = 48
        private const val GLOBAL_BOOKMARK_HEIGHT = 16
        private const val GLOBAL_BOOKMARK_VISIBLE_WIDTH = 16
        private const val GLOBAL_BOOKMARK_HIDDEN_WIDTH = GLOBAL_BOOKMARK_WIDTH - GLOBAL_BOOKMARK_VISIBLE_WIDTH
        private const val GLOBAL_BOOKMARK_STEP = 20
        private const val GLOBAL_BOOKMARK_START_Y = CATEGORY_HEIGHT + 4
        private const val GLOBAL_BOOKMARK_END_PADDING = 4
        private const val GLOBAL_BOOKMARK_SLIDER_GAP = 2
        private const val GLOBAL_SCROLL_STEP = 40f
        private const val GLOBAL_SLIDER_WIDTH = 2
        private const val GLOBAL_SLIDER_MIN_THUMB = 24
        private const val GLOBAL_SLIDER_CLICK_PADDING = 3

        @JvmField
        var globalBookmarksOnLeft = false
    }
}
