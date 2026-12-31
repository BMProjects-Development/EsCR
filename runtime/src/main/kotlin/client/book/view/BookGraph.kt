package com.algorithmlx.ecr.client.book.view

import com.algorithmlx.ecr.api.ModId
import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.catalog.ResearchCatalog
import com.algorithmlx.ecr.api.research.catalog.ResolvedBookEntry
import com.algorithmlx.ecr.api.research.content.BookCategory
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookIcon
import com.algorithmlx.ecr.api.research.progress.ClientResearchState
import com.algorithmlx.ecr.client.book.access.BookAccess
import com.algorithmlx.ecr.client.book.config.ResearchBookConfigValues
import com.algorithmlx.ecr.client.book.controller.bookmark.BookBookmarkController
import com.algorithmlx.ecr.client.book.renderer.BookRenderPipelines
import com.algorithmlx.ecr.client.book.renderer.BookThreadRenderer
import com.mojang.blaze3d.platform.cursor.CursorTypes
import kotlin.math.*
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack

class BookGraph(private val screen: Screen, private val bookmarks: BookBookmarkController, private val access: BookAccess) {
    private val width get() = screen.width
    private val height get() = screen.height
    private val tooltip = BookNodeTooltip(access)
    private var selectedCategory: Identifier? = null
    private var panX = 0f
    private var panY = 0f
    private var targetPanX = 0f
    private var targetPanY = 0f
    private var zoom = 1f
    private var targetZoom = 1f
    private var categoryScroll = 0f
    private var targetCategoryScroll = 0f
    private var draggingGraph = false
    private var draggingCategorySlider = false

    fun restore(saved: BookViewState, open: (BookEntry, Int) -> Unit) {
        val categories = categories()
        val savedCategory = saved.category?.takeIf { id -> categories.any { it.id == id && access.isCategoryAvailable(it) } }
        selectedCategory = savedCategory ?: categories.firstOrNull(access::isCategoryAvailable)?.id
        if (savedCategory != null) {
            targetPanX = saved.panX
            targetPanY = saved.panY
            targetZoom = saved.zoom.coerceIn(0.5f, 2f)
            saved.entry?.let { ResearchCatalog.snapshot().entries[it] }
                ?.takeIf(access::isAvailable)
                ?.takeIf { ResearchCatalog.snapshot().layout[it.id]?.category == selectedCategory }
                ?.let { open(it, saved.spread) }
        }
        else
            centerCategory()

        constrainPan()
        panX = targetPanX
        panY = targetPanY
        zoom = targetZoom
    }

    fun viewState(entry: BookEntry?, spread: Int) = BookViewState(selectedCategory, entry?.id, spread, targetPanX, targetPanY, targetZoom)

    fun selectEntry(entry: BookEntry) {
        ResearchCatalog.snapshot().layout[entry.id]?.let { selectedCategory = it.category }
    }

    fun selectCategory(id: Identifier): Boolean {
        val category = ResearchCatalog.snapshot().categories[id] ?: return false
        if (!access.isCategoryAvailable(category)) return false
        selectedCategory = id
        centerCategory()
        constrainPan()
        return true
    }

    fun update(frameDt: Float, visible: Boolean) {
        panX = approach(panX, targetPanX, frameDt, PAN_HALF_LIFE)
        panY = approach(panY, targetPanY, frameDt, PAN_HALF_LIFE)
        zoom = approach(zoom, targetZoom, frameDt, ZOOM_HALF_LIFE)
        categoryScroll = approach(categoryScroll, targetCategoryScroll, frameDt, SCROLL_HALF_LIFE)
        if (visible) constrainPan()
    }

    fun click(mouseX: Int, mouseY: Int, openEntry: (BookEntry) -> Unit): Boolean {
        if (selectCategoryAt(mouseX, mouseY)) return true
        if (hasCategoryOverflow() && mouseY in 14..20) {
            draggingCategorySlider = true
            updateCategorySlider(mouseX)
            return true
        }

        nodeAt(mouseX, mouseY)?.let { node ->
            if (!access.isAvailable(node.entry)) return true
            openEntry(node.entry)
            return true
        }

        if (mouseY >= GRAPH_TOP) {
            draggingGraph = true
            return true
        }
        return false
    }

    fun drag(mouseX: Int, dragX: Double, dragY: Double): Boolean {
        if (draggingCategorySlider) {
            updateCategorySlider(mouseX)
            return true
        }
        if (draggingGraph) {
            val dx = (dragX / zoom).toFloat()
            val dy = (dragY / zoom).toFloat()
            targetPanX += dx
            targetPanY += dy
            return true
        }
        return false
    }

    fun stopDragging() {
        draggingGraph = false
        draggingCategorySlider = false
    }

    fun scroll(mouseX: Double, mouseY: Double, scrollY: Double, shift: Boolean): Boolean {
        if (shift && hasCategoryOverflow()) {
            targetCategoryScroll = (targetCategoryScroll - scrollY.toFloat() * 24f).coerceIn(0f, maxCategoryScroll())
            return true
        }

        val oldTargetZoom = targetZoom
        targetZoom = (targetZoom + scrollY.toFloat() * ResearchBookConfigValues.zoomStep()).coerceIn(0.5f, 2f)
        val graphX = mouseX.toFloat() - width / 2f
        val graphY = mouseY.toFloat() - GRAPH_TOP

        if (oldTargetZoom != targetZoom) {
            targetPanX -= graphX * (1f / oldTargetZoom - 1f / targetZoom)
            targetPanY -= graphY * (1f / oldTargetZoom - 1f / targetZoom)
        }
        return true
    }

    private fun approach(current: Float, target: Float, dt: Float, halfLife: Float): Float {
        if (halfLife <= 0f || dt <= 0f) return target
        val decay = 0.5f.pow(dt / halfLife)
        val result = target + (current - target) * decay
        return if (abs(result - target) < 0.01f) target else result
    }

    private fun renderSpace(graphics: GuiGraphicsExtractor) {
        graphics.fill(BookRenderPipelines.forCategory(selectedCategory()), 0, 0, width, height, ResearchBookConfigValues.spaceColor(panX, panY, zoom))
    }

    fun render(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        renderSpace(graphics)
        renderCategories(graphics, mouseX, mouseY)
        graphics.enableScissor(0, GRAPH_TOP, width, height)
        val nodes = visibleNodes()
        val visibleById = nodes.associateBy { it.entry.id }
        nodes.forEach { node ->
            node.entry.dependencies.forEach { dependencyId ->
                val dependency = visibleById[dependencyId]
                if (dependency != null && dependency.category == node.category) renderThread(graphics, dependency, node)
            }
        }
        nodes.forEach { renderNode(graphics, it) }
        graphics.disableScissor()
        nodes.firstOrNull { isInsideNode(it, mouseX, mouseY) }?.let { node ->
            if (access.isAvailable(node.entry)) graphics.requestCursor(CursorTypes.POINTING_HAND)
            tooltip.render(graphics, node.entry, mouseX, mouseY)
        }
        bookmarks.renderGlobal(graphics, width, mouseX, mouseY)
    }

    private fun renderCategories(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        categories().forEachIndexed { index, category ->
            val x = (index * TAB_WIDTH - categoryScroll).toInt()
            if (x + TAB_WIDTH < 0 || x > width) return@forEachIndexed
            val selected = category.id == selectedCategory
            val available = access.isCategoryAvailable(category)

            val bgColor = if (selected) 0x40FFFFFF else 0x00000000
            if (bgColor != 0) graphics.fill(x, 0, x + TAB_WIDTH, CATEGORY_HEIGHT, bgColor)

            renderIcon(graphics, category.icon, x + 4, 3, 10)
            if (!available) graphics.fill(x, 0, x + TAB_WIDTH, CATEGORY_HEIGHT, 0xA0000000.toInt())

            if (mouseX in x until x + TAB_WIDTH && mouseY in 0..CATEGORY_HEIGHT) {
                if (available) graphics.requestCursor(CursorTypes.POINTING_HAND)
                val lines = listOf(category.title.component(category.titleShadow), categoryProgress(category))
                graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, lines, mouseX, mouseY.coerceAtLeast(CATEGORY_HEIGHT + 4))
            }
        }

        if (hasCategoryOverflow()) {
            val trackWidth = width.coerceAtLeast(1)
            val thumbWidth = (trackWidth * (trackWidth.toFloat() / (categories().size * TAB_WIDTH))).toInt().coerceAtLeast(24)
            val thumbX = ((trackWidth - thumbWidth) * (categoryScroll / maxCategoryScroll())).toInt()
            if (mouseY in 14..20) graphics.requestCursor(CursorTypes.POINTING_HAND)
            graphics.fill(0, 16, trackWidth, 18, 0x80101820.toInt())
            graphics.fill(thumbX, 16, thumbX + thumbWidth, 18, 0xFFD0D8E8.toInt())
        }
    }

    private fun renderThread(graphics: GuiGraphicsExtractor, from: ResolvedBookEntry, to: ResolvedBookEntry) {
        val color = ResearchCatalog.snapshot().categories[to.category]?.threadColor
        BookThreadRenderer.render(graphics, nodeCenter(from), nodeCenter(to), ClientResearchState.has(to.entry.id), color)
    }

    private fun renderNode(graphics: GuiGraphicsExtractor, node: ResolvedBookEntry) {
        val available = access.isAvailable(node.entry)

        val point = nodePoint(node)
        val frame = node.entry.frame

        graphics.pose().pushMatrix()
        graphics.pose().translate(point.first, point.second)
        graphics.pose().scale(zoom, zoom)

        if (frame != null) graphics.blit(RenderPipelines.GUI_TEXTURED, frame.texture, 0, 0, 0f, 0f, frame.width, frame.height, frame.width, frame.height)

        val iconX = frame?.itemX ?: 0
        val iconY = frame?.itemY ?: 0
        renderIcon(graphics, node.entry.icon, iconX, iconY, frame?.itemSize ?: 16)
        if (available && !ClientResearchState.has(node.entry.id)) renderAvailablePulse(graphics, node.entry)

        if (!available || !ClientResearchState.has(node.entry.id)) graphics.fill(0, 0, nodeWidth(node.entry), nodeHeight(node.entry), 0x78000000)

        graphics.pose().popMatrix()
    }

    private fun renderAvailablePulse(graphics: GuiGraphicsExtractor, entry: BookEntry) {
        val blinkSeconds = ResearchBookConfigValues.availableBlinkSeconds()
        val cycle = ((System.nanoTime() / 1000000000.0) % blinkSeconds) / blinkSeconds
        val alpha = (36 + (sin(cycle * Math.PI * 2.0 - Math.PI / 2.0) * 0.5 + 0.5) * 112).roundToInt()
        val color = (alpha.coerceIn(0, 255) shl 24) or 0xDCEBFF
        graphics.outline(-2, -2, nodeWidth(entry) + 4, nodeHeight(entry) + 4, color)
        graphics.outline(-1, -1, nodeWidth(entry) + 2, nodeHeight(entry) + 2, color)
    }

    private fun renderIcon(graphics: GuiGraphicsExtractor, icon: BookIcon, x: Int, y: Int, size: Int = 16) {
        icon.item?.let { id ->
            BuiltInRegistries.ITEM.getOptional(id).ifPresent {
                graphics.pose().pushMatrix()
                graphics.pose().translate(x.toFloat(), y.toFloat())
                val itemScale = size / 16f
                graphics.pose().scale(itemScale, itemScale)
                graphics.item(ItemStack(it), 0, 0)
                graphics.pose().popMatrix()
            }
        }
        icon.texture?.let { graphics.blit(RenderPipelines.GUI_TEXTURED, it, x, y, 0f, 0f, size, size, 16, 16) }
    }

    private fun selectCategoryAt(mouseX: Int, mouseY: Int): Boolean {
        if (mouseY !in 0..16) return false
        categories().forEachIndexed { index, category ->
            val x = (index * TAB_WIDTH - categoryScroll).toInt()
            if (mouseX in x until x + TAB_WIDTH) {
                selectCategory(category.id)
                return true
            }
        }
        return false
    }

    private fun nodeAt(mouseX: Int, mouseY: Int): ResolvedBookEntry? = visibleNodes().lastOrNull { isInsideNode(it, mouseX, mouseY) }

    private fun isInsideNode(node: ResolvedBookEntry, mouseX: Int, mouseY: Int): Boolean {
        val point = nodePoint(node)
        val w = nodeWidth(node.entry) * zoom
        val h = nodeHeight(node.entry) * zoom
        return mouseX >= point.first && mouseX < point.first + w && mouseY >= point.second && mouseY < point.second + h
    }

    private fun nodePoint(node: ResolvedBookEntry): Pair<Float, Float> = width / 2f + (node.position.x + panX) * zoom to GRAPH_TOP + (node.position.y + panY) * zoom

    private fun nodeCenter(node: ResolvedBookEntry): Pair<Int, Int> {
        val point = nodePoint(node)
        return (point.first + nodeWidth(node.entry) * zoom / 2f).toInt() to (point.second + nodeHeight(node.entry) * zoom / 2f).toInt()
    }

    private fun visibleNodes(): List<ResolvedBookEntry> = selectedCategory?.let(ResearchCatalog.snapshot()::entriesIn).orEmpty().filter { access.isVisible(it.entry) }

    private fun centerCategory() {
        val first = visibleNodes().minWithOrNull(compareBy<ResolvedBookEntry> { it.position.y }.thenBy { it.position.x }) ?: return
        targetPanX = -first.position.x.toFloat() - nodeWidth(first.entry) / 2f
        targetPanY = -first.position.y.toFloat() + 48f
    }

    private fun categories(): List<BookCategory> = ResearchCatalog.snapshot().categories.values.sortedWith(compareBy<BookCategory> { it.order }.thenBy { it.id.toString() })

    private fun categoryProgress(category: BookCategory): Component {
        val entries = ResearchCatalog.snapshot().entriesIn(category.id).map(ResolvedBookEntry::entry).filter { it.link == null }
        val researched = entries.count { ClientResearchState.has(it.id) }
        val percent = if (entries.isEmpty()) 0 else (researched * 100.0 / entries.size).roundToInt()
        return Component.translatable("screen.$ModId.research_book.category.progress", percent).withStyle(ChatFormatting.GRAY)
    }

    private fun hasCategoryOverflow(): Boolean = categories().size * TAB_WIDTH > width

    private fun maxCategoryScroll(): Float = (categories().size * TAB_WIDTH - width).coerceAtLeast(0).toFloat()

    private fun updateCategorySlider(mouseX: Int) {
        if (!hasCategoryOverflow()) return
        val thumbWidth = (width * (width.toFloat() / (categories().size * TAB_WIDTH))).toInt().coerceAtLeast(24)
        val ratio = ((mouseX - thumbWidth / 2f) / (width - thumbWidth).coerceAtLeast(1)).coerceIn(0f, 1f)
        targetCategoryScroll = ratio * maxCategoryScroll()
    }

    private fun nodeWidth(entry: BookEntry) = entry.frame?.width ?: 18

    private fun nodeHeight(entry: BookEntry) = entry.frame?.height ?: 18

    private fun selectedCategory(): BookCategory? = selectedCategory?.let(ResearchCatalog.snapshot().categories::get)

    private fun constrainPan() {
        val nodes = visibleNodes()
        if (nodes.isEmpty()) return
        val safeZoom = targetZoom.coerceIn(0.5f, 2f)
        val minX = nodes.minOf { it.position.x.toFloat() }
        val maxX = nodes.maxOf { it.position.x + nodeWidth(it.entry).toFloat() }
        val minY = nodes.minOf { it.position.y.toFloat() }
        val maxY = nodes.maxOf { it.position.y + nodeHeight(it.entry).toFloat() }
        val safeLeft = SAFE_MARGIN + bookmarks.graphSafeLeft(height)
        val safeRight = SAFE_MARGIN + bookmarks.graphSafeRight(height)
        val minPanX = (safeLeft - width / 2f) / safeZoom - maxX
        val maxPanX = (width - safeRight - width / 2f) / safeZoom - minX
        val minPanY = SAFE_MARGIN / safeZoom - maxY
        val maxPanY = (height - SAFE_MARGIN - GRAPH_TOP) / safeZoom - minY
        targetPanX = targetPanX.coerceIn(minPanX, maxPanX)
        targetPanY = targetPanY.coerceIn(minPanY, maxPanY)
    }

    companion object {
        private const val CATEGORY_HEIGHT = 16
        private const val GRAPH_TOP = 18
        private const val TAB_WIDTH = 18
        private const val PAN_HALF_LIFE = 0.06f
        private const val ZOOM_HALF_LIFE = 0.12f
        private const val SCROLL_HALF_LIFE = 0.12f
        private const val SAFE_MARGIN = 28f
    }
}
