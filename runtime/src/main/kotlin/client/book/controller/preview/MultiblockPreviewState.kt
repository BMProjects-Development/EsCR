package com.algorithmlx.ecr.client.book.controller.preview

import com.algorithmlx.ecr.api.client.render.MultiblockPreviewTransform
import com.algorithmlx.ecr.api.multiblock.Multiblock
import com.algorithmlx.ecr.api.multiblock.assembled.AssembledMultiblockDefinition
import com.algorithmlx.ecr.api.research.content.element.impl.AssembledMultiblockBookElement
import com.algorithmlx.ecr.api.research.content.element.impl.MultiblockBookElement
import net.minecraft.client.gui.navigation.ScreenRectangle

data class PreviewRect(val x: Int, val y: Int, val width: Int, val height: Int) {
    fun contains(mouseX: Int, mouseY: Int, padding: Int = 0): Boolean =
        mouseX >= x - padding && mouseX < x + width + padding &&
            mouseY >= y - padding && mouseY < y + height + padding

    fun isInside(scissor: ScreenRectangle): Boolean =
        width > 0 && height > 0 &&
            x >= scissor.left() &&
            y >= scissor.top() &&
            x + width <= scissor.right() &&
            y + height <= scissor.bottom()

    companion object {
        val EMPTY = PreviewRect(0, 0, 0, 0)
    }
}

enum class PreviewDragMode { ROTATE, PAN }

class MultiblockPreviewState(var scale: Float, var rotationX: Float, var rotationY: Float, var offsetX: Float, var offsetY: Float, var layer: Int, var layered: Boolean, var assembled: Boolean = false) {
    var previewBounds = PreviewRect.EMPTY
    var leftButton = PreviewRect.EMPTY
    var modeButton = PreviewRect.EMPTY
    var rightButton = PreviewRect.EMPTY
    var worldButton = PreviewRect.EMPTY
    var assemblyButton = PreviewRect.EMPTY
    var dragMode = PreviewDragMode.ROTATE
    var maxLayer = 0
    var lastSeenFrame = -1L
    var hasAssemblyToggle = false
    var canAssemble = false
    var worldMultiblock: Multiblock? = null

    fun clearBounds() {
        previewBounds = PreviewRect.EMPTY
        leftButton = PreviewRect.EMPTY
        modeButton = PreviewRect.EMPTY
        rightButton = PreviewRect.EMPTY
        worldButton = PreviewRect.EMPTY
        assemblyButton = PreviewRect.EMPTY
    }

    fun transform(): MultiblockPreviewTransform =
        MultiblockPreviewTransform(
            scale = scale,
            rotationX = rotationX,
            rotationY = rotationY,
            offsetX = offsetX,
            offsetY = offsetY,
            layer = if (!assembled && layered) layer else Int.MAX_VALUE,
            singleLayer = !assembled && layered
        )

    companion object {
        const val MIN_SCALE = 0.25f
        const val MAX_SCALE = 3.0f
        const val MIN_VERTICAL_ROTATION = -89f
        const val MAX_VERTICAL_ROTATION = 89f

        fun from(element: MultiblockBookElement, multiblock: Multiblock): MultiblockPreviewState {
            val layered = element.layer != Int.MAX_VALUE
            return MultiblockPreviewState(
                scale = element.scale.coerceIn(MIN_SCALE, MAX_SCALE),
                rotationX = element.rotationX,
                rotationY = element.rotationY.coerceIn(MIN_VERTICAL_ROTATION, MAX_VERTICAL_ROTATION),
                offsetX = 0f,
                offsetY = 0f,
                layer = if (layered) element.layer.coerceIn(0, multiblock.ySize - 1) else 0,
                layered = layered
            )
        }

        fun from(element: AssembledMultiblockBookElement, multiblock: AssembledMultiblockDefinition): MultiblockPreviewState {
            val layered = element.layer != Int.MAX_VALUE
            return MultiblockPreviewState(
                scale = element.scale.coerceIn(MIN_SCALE, MAX_SCALE),
                rotationX = element.rotationX,
                rotationY = element.rotationY.coerceIn(MIN_VERTICAL_ROTATION, MAX_VERTICAL_ROTATION),
                offsetX = 0f,
                offsetY = 0f,
                layer = if (layered) element.layer.coerceIn(0, multiblock.ySize - 1) else 0,
                layered = layered,
                assembled = element.assembled && multiblock.formedModel != null
            )
        }
    }
}
