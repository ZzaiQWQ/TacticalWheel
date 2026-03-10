package org.zzai.tacticalwheel.client

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.render.RenderTickCounter
import org.lwjgl.glfw.GLFW
import kotlin.math.*

class RadialMenuOverlay : HudRenderCallback {

    companion object {
        private const val SEGMENTS = 9
        private const val INNER_R = 38f
        private const val OUTER_R = 95f
        private const val SEG_ANGLE = 360f / SEGMENTS

        private val COLOR_BG       = 0x80342040.toInt()
        private val COLOR_SELECTED = 0xBBE077AA.toInt()
        private val COLOR_BORDER   = 0x55FFCCEE.toInt()
        private val COLOR_TEXT_ON  = 0xFFFFE4F0.toInt()
        private val COLOR_TEXT_OFF = 0xFF997799.toInt()
        private val COLOR_LABEL_BG = 0xAA3D1A33.toInt()
        private val COLOR_MAINHAND = 0xFFFFCC66.toInt()

        private val edgeAngles = FloatArray(SEGMENTS) { i ->
            Math.toRadians((i * SEG_ANGLE - 90f).toDouble()).toFloat()
        }
    }

    override fun onHudRender(context: DrawContext, tickCounter: RenderTickCounter) {
        val menuType = TacticalWheelModClient.currentMenuType
        if (menuType == MenuType.NONE) return

        val client = MinecraftClient.getInstance()
        val window = client.window ?: return
        val scaleFactor = window.scaleFactor

        val cursorX = DoubleArray(1)
        val cursorY = DoubleArray(1)
        GLFW.glfwGetCursorPos(window.handle, cursorX, cursorY)
        val mouseX = (cursorX[0] / scaleFactor).toInt()
        val mouseY = (cursorY[0] / scaleFactor).toInt()

        val sw = client.window.scaledWidth
        val sh = client.window.scaledHeight
        val cx = sw / 2
        val cy = sh / 2

        val dx = (mouseX - cx).toFloat()
        val dy = (mouseY - cy).toFloat()
        val dist = sqrt(dx * dx + dy * dy)

        val selected = if (dist < INNER_R) -1 else {
            var a = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
            a = (a + 450f) % 360f
            (a / SEG_ANGLE).toInt().coerceIn(0, SEGMENTS - 1)
        }
        TacticalWheelModClient.updateSelectedSlot(selected)

        // Dim background
        context.fill(0, 0, sw, sh, 0x60000000)

        for (seg in 0 until SEGMENTS) {
            val color = if (seg == selected) COLOR_SELECTED else COLOR_BG
            val a0 = edgeAngles[seg]
            val a1 = if (seg < SEGMENTS - 1) edgeAngles[seg + 1]
                     else Math.toRadians((SEGMENTS * SEG_ANGLE - 90f).toDouble()).toFloat()
            drawWedgeFast(context, cx, cy, INNER_R, OUTER_R, a0, a1, color)
        }

        drawRing(context, cx, cy, OUTER_R, OUTER_R + 1.5f, COLOR_BORDER)
        drawRing(context, cx, cy, INNER_R - 1.5f, INNER_R, COLOR_BORDER)

        val player = client.player
        val heldSlot = player?.inventory?.selectedSlot ?: -1
        val textRenderer = client.textRenderer

        for (i in 0 until SEGMENTS) {
            val isSel = (i == selected)
            val midA = Math.toRadians((i * SEG_ANGLE - 90f + SEG_ANGLE / 2f).toDouble())
            val lr = ((INNER_R + OUTER_R) / 2f).toDouble()
            val lx = cx + (lr * cos(midA)).toInt()
            val ly = cy + (lr * sin(midA)).toInt()

            if (player != null) {
                val stack = player.inventory.getStack(i)
                if (i == heldSlot) {
                    context.drawCenteredTextWithShadow(textRenderer, "主手", lx, ly - 4, COLOR_MAINHAND)
                } else if (!stack.isEmpty) {
                    context.drawItem(stack, lx - 8, ly - 8)
                    context.drawStackOverlay(textRenderer, stack, lx - 8, ly - 8)
                } else {
                    context.drawCenteredTextWithShadow(textRenderer, "${i + 1}", lx, ly - 4,
                        if (isSel) COLOR_TEXT_ON else COLOR_TEXT_OFF)
                }
            } else {
                context.drawCenteredTextWithShadow(textRenderer, "${i + 1}", lx, ly - 4,
                    if (isSel) COLOR_TEXT_ON else COLOR_TEXT_OFF)
            }
        }

        // Center label changes based on menu type
        if (selected != -1) {
            val itemName = if (player != null) {
                val stack = player.inventory.getStack(selected)
                if (!stack.isEmpty) stack.name.string else "Slot ${selected + 1}"
            } else "Slot ${selected + 1}"
            
            // Show just the item name
            val fullText = itemName
            
            val tw = textRenderer.getWidth(fullText)
            context.fill(cx - tw / 2 - 6, cy - 7, cx + tw / 2 + 6, cy + 7, COLOR_LABEL_BG)
            context.drawCenteredTextWithShadow(textRenderer, fullText, cx, cy - 3, COLOR_TEXT_ON)
        }
    }

    private fun drawWedgeFast(
        ctx: DrawContext, cx: Int, cy: Int,
        rIn: Float, rOut: Float,
        aStart: Float, aEnd: Float, color: Int
    ) {
        val rOut2 = rOut * rOut; val rIn2 = rIn * rIn; val ri = rOut.toInt()
        val cos0 = cos(aStart); val sin0 = sin(aStart)
        val cos1 = cos(aEnd);   val sin1 = sin(aEnd)

        for (py in -ri..ri) {
            val py2 = py.toFloat() * py.toFloat()
            if (py2 > rOut2) continue
            val xOuter = sqrt(rOut2 - py2)
            val xInner = if (py2 < rIn2) sqrt(rIn2 - py2) else 0f

            var xLeft = -xOuter; var xRight = xOuter

            if (abs(sin0) > 0.001f) {
                val xE = (cos0 * py) / sin0
                if (sin0 > 0) xRight = minOf(xRight, xE) else xLeft = maxOf(xLeft, xE)
            } else { if (cos0 * py < 0) continue }

            if (abs(sin1) > 0.001f) {
                val xE = (cos1 * py) / sin1
                if (sin1 > 0) xLeft = maxOf(xLeft, xE) else xRight = minOf(xRight, xE)
            } else { if (cos1 * py > 0) continue }

            if (xLeft > xRight) continue

            if (xInner > 0.5f) {
                val l1 = xLeft; val r1 = minOf(xRight, -xInner)
                if (r1 > l1) ctx.fill(cx + l1.toInt(), cy + py, cx + r1.toInt() + 1, cy + py + 1, color)
                val l2 = maxOf(xLeft, xInner); val r2 = xRight
                if (r2 > l2) ctx.fill(cx + l2.toInt(), cy + py, cx + r2.toInt() + 1, cy + py + 1, color)
            } else {
                ctx.fill(cx + xLeft.toInt(), cy + py, cx + xRight.toInt() + 1, cy + py + 1, color)
            }
        }
    }

    private fun drawRing(ctx: DrawContext, cx: Int, cy: Int, rIn: Float, rOut: Float, color: Int) {
        val rOut2 = rOut * rOut; val rIn2 = rIn * rIn; val ri = rOut.toInt()
        for (py in -ri..ri) {
            val py2 = py.toFloat() * py.toFloat()
            if (py2 > rOut2) continue
            val xO = sqrt(rOut2 - py2).toInt()
            val xI = if (py2 < rIn2) sqrt(rIn2 - py2).toInt() else 0
            if (xI < xO) {
                ctx.fill(cx - xO, cy + py, cx - xI, cy + py + 1, color)
                ctx.fill(cx + xI, cy + py, cx + xO, cy + py + 1, color)
            }
        }
    }
}
