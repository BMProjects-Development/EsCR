package com.algorithmlx.ecr.client.screen

import com.algorithmlx.ecr.api.ModId
import com.algorithmlx.ecr.api.research.book.BookType
import com.algorithmlx.ecr.api.research.catalog.ResearchCatalog
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.content.BookEntryLink
import com.algorithmlx.ecr.api.research.content.BookResearchLink
import com.algorithmlx.ecr.api.research.network.ResearchNetwork
import com.algorithmlx.ecr.api.research.progress.ClientResearchState
import com.algorithmlx.ecr.client.book.access.BookAccess
import com.algorithmlx.ecr.client.book.controller.bookmark.BookBookmarkController
import com.algorithmlx.ecr.client.book.controller.preview.MultiblockBookPreviewController
import com.algorithmlx.ecr.client.book.renderer.BookRecipeElementRenderer
import com.algorithmlx.ecr.client.book.view.BookGraph
import com.algorithmlx.ecr.client.book.view.BookPages
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

class ResearchBookScreen(bookType: BookType? = null): Screen(Component.translatable("screen.$ModId.research_book")) {
    private val bookmarks = BookBookmarkController()
    private val access = BookAccess(bookType)
    private val graph = BookGraph(this, bookmarks, access)
    private val pages = BookPages(this, bookmarks, access)
    private val reading get() = pages.selectedEntry != null
    private var lastFrameNanos = -1L

    override fun init() {
        super.init()
        MultiblockBookPreviewController.clear()
        val saved = ClientResearchState.viewState()
        bookmarks.restore(saved, width, height)
        graph.restore(saved) { entry, spread -> openEntry(entry, spread) }
    }

    override fun tick() {
        super.tick()
        pages.tick()
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        val frameDt = frameDelta()
        graph.update(frameDt, !reading)
        bookmarks.update(frameDt, width, height, mouseX, mouseY)
        if (reading) pages.render(graphics, mouseX, mouseY, partialTick, frameDt)
        else graph.render(graphics, mouseX, mouseY)
        bookmarks.renderPicker(graphics, mouseX, mouseY)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        val button = event.button()
        if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT && button != InputConstants.MOUSE_BUTTON_MIDDLE) return super.mouseClicked(event, doubleClick)
        val mouseX = event.x().toInt()
        val mouseY = event.y().toInt()

        if (button == InputConstants.MOUSE_BUTTON_LEFT && bookmarks.click(mouseX, mouseY)) return true
        if (reading)
            return MultiblockBookPreviewController.mouseClicked(mouseX, mouseY, button, isShiftDown(), ::onClose) ||
                pages.click(mouseX, mouseY, button, ::openLink)
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick)
        if (bookmarks.clickGlobalSlider(mouseX, mouseY, width, height)) return true
        bookmarks.selectGlobal(mouseX, mouseY, width, height)?.let { bookmark ->
            ResearchCatalog.snapshot().entries[bookmark.research]?.let { openEntry(it, bookmark.spread) }
            return true
        }
        return graph.click(mouseX, mouseY) { openEntry(it) } || super.mouseClicked(event, doubleClick)
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && event.button() != InputConstants.MOUSE_BUTTON_RIGHT)
            return super.mouseDragged(event, dragX, dragY)

        if (reading && MultiblockBookPreviewController.mouseDragged(dragX, dragY, isShiftDown())) return true
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseDragged(event, dragX, dragY)
        if (bookmarks.drag(event.x().toInt(), event.y().toInt(), width, height)) return true
        if (!reading && graph.drag(event.x().toInt(), dragX, dragY)) return true
        return super.mouseDragged(event, dragX, dragY)
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        val previewReleased = MultiblockBookPreviewController.mouseReleased(event.button())
        graph.stopDragging()
        bookmarks.stopDragging()
        return previewReleased || super.mouseReleased(event)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        if (reading) return MultiblockBookPreviewController.mouseScrolled(mouseX.toInt(), mouseY.toInt(), scrollY)
        if (bookmarks.scrollGlobal(mouseX.toInt(), mouseY.toInt(), scrollY, width, height)) return true
        return graph.scroll(mouseX, mouseY, scrollY, isShiftDown())
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (reading && event.key() == InputConstants.KEY_R && BookRecipeElementRenderer.openHoveredRecipe()) return true
        if (event.key() == InputConstants.KEY_ESCAPE) {
            if (bookmarks.isPickerOpen) {
                bookmarks.close()
                return true
            }
            if (reading) {
                pages.close()
                return true
            }
        }
        return super.keyPressed(event)
    }

    override fun isPauseScreen(): Boolean = false

    override fun removed() {
        saveViewState()
        MultiblockBookPreviewController.clear()
        super.removed()
    }

    private fun isShiftDown(): Boolean = InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT)

    private fun frameDelta(): Float {
        val now = System.nanoTime()
        val delta = if (lastFrameNanos < 0) 0f else ((now - lastFrameNanos) / 1000000000f).coerceIn(0f, 0.1f)
        lastFrameNanos = now
        return delta
    }

    private fun openLink(link: BookResearchLink): Boolean = openTarget(link.research, link.spread, LinkedHashSet())

    private fun openTarget(id: Identifier, spread: Int, visited: MutableSet<Identifier>): Boolean {
        val target = ResearchCatalog.snapshot().entries[id] ?: return false
        return access.isAvailable(target) && openEntry(target, spread, visited)
    }

    private fun openEntry(entry: BookEntry, page: Int = 0, visited: MutableSet<Identifier> = LinkedHashSet()): Boolean {
        if (!visited.add(entry.id)) return false
        when (val link = entry.link) {
            is BookEntryLink.Category -> {
                if (!graph.selectCategory(link.category)) return false
                pages.close()
            }
            is BookEntryLink.Research -> return openTarget(link.research, 0, visited)
            is BookEntryLink.Page -> return openTarget(link.research, link.spread, visited)
            null -> {
                graph.selectEntry(entry)
                pages.open(entry, page)
            }
        }
        saveViewState()
        return true
    }

    private fun saveViewState() {
        val state = bookmarks.appendTo(graph.viewState(pages.selectedEntry, pages.spreadIndex))
        ClientResearchState.updateLocalView(state)
        ResearchNetwork.updateView(state)
    }
}
