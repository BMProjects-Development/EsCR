package com.algorithmlx.ecr.client.book.controller.bookmark

import com.algorithmlx.ecr.api.research.book.BookViewState
import com.algorithmlx.ecr.api.research.content.BookEntry
import com.algorithmlx.ecr.api.research.network.ResearchNetwork
import com.algorithmlx.ecr.api.research.progress.ClientResearchState
import com.mojang.blaze3d.platform.cursor.CursorTypes
import java.awt.Color
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier

class BookmarkColorPicker {
    private val confirmButton = Identifier.withDefaultNamespace("container/beacon/confirm")
    private val cancelButton = Identifier.withDefaultNamespace("container/beacon/cancel")
    private var target: BookBookmarkKey? = null
    private var targetHadBookmark = false
    private var draftColor = 0xFFFFFFFF.toInt()
    private var hue = 0f
    private var saturation = 0f
    private var value = 1f
    private var pickerX = -1
    private var pickerY = -1
    private var pickerDragOffsetX = 0
    private var pickerDragOffsetY = 0
    private var draggingPicker = false
    private var draggingHue = false
    private var draggingSaturation = false
    val isPickerOpen get() = target != null

    fun restore(state: BookViewState, screenWidth: Int, screenHeight: Int) {
        pickerX = state.pickerX.takeIf { it >= 0 } ?: (screenWidth - PICKER_WIDTH - 8)
        pickerY = state.pickerY.takeIf { it >= 0 } ?: 24
        constrain(screenWidth, screenHeight)
    }

    fun activate(entry: BookEntry, spread: Int, editImmediately: Boolean): Boolean {
        if (!ClientResearchState.has(entry.id)) return false
        val bookmark = ClientResearchState.bookmark(entry.id, spread)
        if (bookmark == null && !editImmediately) {
            ResearchNetwork.updateFavorite(entry.id, spread, DEFAULT_COLOR)
            return true
        }
        open(entry, spread)
        return true
    }

    private fun open(entry: BookEntry, spread: Int) {
        target = BookBookmarkKey(entry.id, spread)
        val color = ClientResearchState.bookmark(entry.id, spread)?.color
        targetHadBookmark = color != null
        draftColor = color ?: DEFAULT_COLOR
        if (color == null) {
            hue = 0f
            saturation = 0f
            value = 1f
        } else {
            val hsb = Color.RGBtoHSB((color shr 16) and 0xFF, (color shr 8) and 0xFF, color and 0xFF, null)
            hue = hsb[0]
            saturation = hsb[1]
            value = hsb[2]
        }
    }

    fun close() {
        target = null
        targetHadBookmark = false
        stopDragging()
    }

    fun click(mouseX: Int, mouseY: Int): Boolean {
        if (target == null) return false
        val svX = pickerX + PADDING
        val svY = pickerY + HEADER_HEIGHT + PADDING
        val hueX = svX + SV_SIZE + PADDING
        val buttonsY = svY + HUE_HEIGHT + PADDING
        val cancelX = cancelButtonX(hueX)
        val saveX = confirmButtonX(cancelX)
        when (mouseX) {
            in pickerX until pickerX + PICKER_WIDTH if mouseY in pickerY until pickerY + HEADER_HEIGHT -> {
                pickerDragOffsetX = mouseX - pickerX
                pickerDragOffsetY = mouseY - pickerY
                draggingPicker = true
            }

            in svX until svX + SV_SIZE if mouseY in svY until svY + SV_SIZE -> {
                draggingSaturation = true
                updateSaturation(mouseX - svX, mouseY - svY)
            }

            in hueX until hueX + HUE_WIDTH if mouseY in svY until svY + HUE_HEIGHT -> {
                draggingHue = true
                updateHue(mouseY - svY)
            }

            in saveX until saveX + PICKER_BUTTON_SIZE if mouseY in buttonsY until buttonsY + PICKER_BUTTON_SIZE -> {
                target?.let { ResearchNetwork.updateFavorite(it.research, it.spread, draftColor) }
                close()
            }

            in cancelX until cancelX + PICKER_BUTTON_SIZE if mouseY in buttonsY until buttonsY + PICKER_BUTTON_SIZE -> {
                if (targetHadBookmark) target?.let { ResearchNetwork.updateFavorite(it.research, it.spread, null) }
                close()
            }

            else -> {
                close()
            }
        }
        return true
    }

    fun drag(mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int): Boolean {
        if (target == null) return false
        if (draggingPicker) {
            pickerX = mouseX - pickerDragOffsetX
            pickerY = mouseY - pickerDragOffsetY
            constrain(screenWidth, screenHeight)
            return true
        }
        val svX = pickerX + PADDING
        val svY = pickerY + HEADER_HEIGHT + PADDING
        if (draggingSaturation) updateSaturation(mouseX - svX, mouseY - svY)
        if (draggingHue) updateHue(mouseY - svY)
        return draggingSaturation || draggingHue
    }

    fun stopDragging() {
        draggingPicker = false
        draggingHue = false
        draggingSaturation = false
    }

    fun renderPicker(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        if (target == null) return
        val svX = pickerX + PADDING
        val svY = pickerY + HEADER_HEIGHT + PADDING
        graphics.fill(pickerX, pickerY, pickerX + PICKER_WIDTH, pickerY + PICKER_HEIGHT, 0xF0141820.toInt())
        graphics.fill(pickerX, pickerY, pickerX + PICKER_WIDTH, pickerY + HEADER_HEIGHT, 0xFF3A4656.toInt())
        val hueColor = 0xFF000000.toInt() or (Color.HSBtoRGB(hue, 1f, 1f) and 0xFFFFFF)
        graphics.fill(svX, svY, svX + SV_SIZE, svY + SV_SIZE, hueColor)
        repeat(SV_SIZE) { x ->
            val alpha = ((1f - x.toFloat() / SV_SIZE) * 255).toInt()
            graphics.fill(svX + x, svY, svX + x + 1, svY + SV_SIZE, (alpha shl 24) or 0xFFFFFF)
        }
        repeat(SV_SIZE) { y ->
            val alpha = (y.toFloat() / SV_SIZE * 255).toInt()
            graphics.fill(svX, svY + y, svX + SV_SIZE, svY + y + 1, alpha shl 24)
        }
        val cursorX = svX + (saturation * SV_SIZE).toInt()
        val cursorY = svY + ((1f - value) * SV_SIZE).toInt()
        graphics.fill(cursorX - 2, cursorY - 2, cursorX + 3, cursorY + 3, 0xFFFFFFFF.toInt())
        graphics.fill(cursorX - 1, cursorY - 1, cursorX + 2, cursorY + 2, 0xFF000000.toInt())
        val hueX = svX + SV_SIZE + PADDING
        repeat(HUE_HEIGHT) { y ->
            val color = 0xFF000000.toInt() or (Color.HSBtoRGB(y.toFloat() / HUE_HEIGHT, 1f, 1f) and 0xFFFFFF)
            graphics.fill(hueX, svY + y, hueX + HUE_WIDTH, svY + y + 1, color)
        }
        val hueY = svY + (hue * HUE_HEIGHT).toInt()
        graphics.fill(hueX - 1, hueY, hueX + HUE_WIDTH + 1, hueY + 1, 0xFFFFFFFF.toInt())
        val buttonsY = svY + HUE_HEIGHT + PADDING
        val cancelX = cancelButtonX(hueX)
        val confirmX = confirmButtonX(cancelX)
        if (isInsidePickerClickable(mouseX, mouseY, svX, svY, hueX, confirmX, cancelX, buttonsY)) graphics.requestCursor(CursorTypes.POINTING_HAND)
        renderButton(graphics, confirmX, buttonsY, true)
        renderButton(graphics, cancelX, buttonsY, false)
    }

    fun appendTo(state: BookViewState): BookViewState = state.copy(pickerX = pickerX, pickerY = pickerY)

    private fun isInsidePickerClickable(mouseX: Int, mouseY: Int, svX: Int, svY: Int, hueX: Int, confirmX: Int, cancelX: Int, buttonsY: Int): Boolean =
        mouseX in pickerX until pickerX + PICKER_WIDTH && mouseY in pickerY until pickerY + HEADER_HEIGHT ||
            mouseX in svX until svX + SV_SIZE && mouseY in svY until svY + SV_SIZE ||
            mouseX in hueX until hueX + HUE_WIDTH && mouseY in svY until svY + HUE_HEIGHT ||
            mouseX in confirmX until confirmX + PICKER_BUTTON_SIZE && mouseY in buttonsY until buttonsY + PICKER_BUTTON_SIZE ||
            mouseX in cancelX until cancelX + PICKER_BUTTON_SIZE && mouseY in buttonsY until buttonsY + PICKER_BUTTON_SIZE

    private fun cancelButtonX(hueX: Int): Int = hueX + (HUE_WIDTH - PICKER_BUTTON_SIZE) / 2

    private fun confirmButtonX(cancelX: Int): Int = cancelX - PICKER_BUTTON_SIZE - PICKER_BUTTON_GAP

    private fun updateSaturation(x: Int, y: Int) {
        saturation = (x.toFloat() / SV_SIZE).coerceIn(0f, 1f)
        value = 1f - (y.toFloat() / SV_SIZE).coerceIn(0f, 1f)
        applyColor()
    }

    private fun updateHue(y: Int) {
        hue = (y.toFloat() / HUE_HEIGHT).coerceIn(0f, 1f)
        applyColor()
    }

    private fun applyColor() {
        draftColor = 0xFF000000.toInt() or (Color.HSBtoRGB(hue, saturation, value) and 0xFFFFFF)
    }

    private fun renderButton(graphics: GuiGraphicsExtractor, x: Int, y: Int, confirm: Boolean) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, if (confirm) confirmButton else cancelButton, x, y, PICKER_BUTTON_SIZE, PICKER_BUTTON_SIZE)
    }

    private fun constrain(screenWidth: Int, screenHeight: Int) {
        pickerX = pickerX.coerceIn(0, (screenWidth - PICKER_WIDTH).coerceAtLeast(0))
        pickerY = pickerY.coerceIn(0, (screenHeight - PICKER_HEIGHT).coerceAtLeast(0))
    }

    companion object {
        private const val PADDING = 4
        private const val HEADER_HEIGHT = 7
        private const val SV_SIZE = 46
        private const val HUE_WIDTH = 10
        private const val HUE_HEIGHT = 46
        private const val PICKER_BUTTON_SIZE = 10
        private const val PICKER_BUTTON_GAP = 2
        private const val COLOR_ROW_WIDTH = SV_SIZE + PADDING + HUE_WIDTH
        private const val PICKER_WIDTH = PADDING * 2 + COLOR_ROW_WIDTH
        private const val PICKER_HEIGHT = HEADER_HEIGHT + PADDING * 2 + HUE_HEIGHT + PADDING + PICKER_BUTTON_SIZE
        private const val DEFAULT_COLOR = 0xFFFFFFFF.toInt()
    }
}

data class BookBookmarkKey(val research: Identifier, val spread: Int)
