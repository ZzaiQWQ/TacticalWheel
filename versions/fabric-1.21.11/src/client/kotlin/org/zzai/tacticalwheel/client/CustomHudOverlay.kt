package org.zzai.tacticalwheel.client

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
import net.minecraft.client.MinecraftClient
import net.minecraft.client.gui.DrawContext
import net.minecraft.client.render.RenderTickCounter
import net.minecraft.entity.effect.StatusEffects
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Cute FPS-style HUD overlay �?compact status bars with pixel-art icons,
 * compass bar, item display, and experience bar.
 */
class CustomHudOverlay : HudRenderCallback {

    companion object {
        // ── Layout ──────────────────────────────────────────
        private const val MARGIN = 4
        private const val PAD = 3
        private const val BAR_H = 3          // slim bars
        private const val BAR_W = 62         // compact bar width
        private const val ROW_H = 9          // row height (matches fontH)
        private const val ICON_W = 7         // pixel-art icon width

        // ── Panel colors ────────────────────────────────────
        private val PANEL_BG = 0x90181818.toInt()
        private val PANEL_BORDER = 0x30FFFFFF.toInt()

        // ── Health (pink/red cute) ──────────────────────────
        private val HP_FULL = 0xFFFF6B8A.toInt()     // soft pink
        private val HP_MID  = 0xFFFFAA40.toInt()     // warm orange
        private val HP_LOW  = 0xFFFF4455.toInt()     // red
        private val HP_POISON = 0xFF8BC34A.toInt()   // green
        private val HP_WITHER = 0xFF555555.toInt()   // gray
        private val HP_ABSORB = 0xFFFFD700.toInt()   // gold
        private val HP_ICON = 0xFFFF5588.toInt()     // heart color
        private val HP_ICON_DARK = 0xFFCC3366.toInt()

        // ── Hunger (warm orange) ────────────────────────────
        private val HG_FULL = 0xFFFFAA44.toInt()     // orange
        private val HG_LOW  = 0xFF996633.toInt()     // dark brown
        private val HG_EFF  = 0xFF669933.toInt()     // hunger effect
        private val HG_SAT  = 0x40FFD080.toInt()     // saturation overlay
        private val HG_ICON = 0xFFFF9933.toInt()     // drumstick color
        private val HG_ICON_DARK = 0xFFCC7722.toInt()

        // ── Armor (soft blue) ───────────────────────────────
        private val ARM_BAR = 0xFF66BBEE.toInt()     // sky blue
        private val ARM_ICON = 0xFF55AADD.toInt()
        private val ARM_ICON_DARK = 0xFF3388BB.toInt()

        // ── bar bg ──────────────────────────────────────────
        private val BAR_BG = 0xFF222222.toInt()

        // ── Experience ──────────────────────────────────────
        private const val EXP_H = 2
        private val EXP_BG   = 0xFF0A0A0A.toInt()
        private val EXP_FILL = 0xFF88EEBB.toInt()    // mint green
        private val EXP_BORDER = 0x25FFFFFF.toInt()

        // ── Item panel (bottom-right) ───────────────────────
        private const val ITEM_SZ = 18
        private const val ITEM_GAP = 2
        private val ITEM_BG = 0x90222222.toInt()
        private val ITEM_ACCENT_M = 0xFFCCCCCC.toInt()
        private val ITEM_ACCENT_O = 0xFF77AACC.toInt()
        private val DUR_BG = 0xFF1A1A1A.toInt()

        // ── Text ────────────────────────────────────────────
        private val TXT     = 0xFFEEEEEE.toInt()
        private val TXT_DIM = 0xFF777777.toInt()
        private val TXT_LVL = 0xFF88FFAA.toInt()
        private val TXT_ITEM = 0xFFBBBBBB.toInt()
        private val TXT_LABEL = 0xFF666666.toInt()

        // ── Compass bar ─────────────────────────────────────
        private const val CMP_W = 280
        private const val CMP_H = 14
        private const val CMP_Y = 2
        private val CMP_BG = 0x90111111.toInt()
        private val CMP_BORDER = 0x25FFFFFF.toInt()
        private val CMP_TICK = 0x50FFFFFF.toInt()
        private val CMP_TICK_MAJ = 0x99FFFFFF.toInt()
        private val CMP_TXT_DIR = 0xFFFFFFFF.toInt()
        private val CMP_TXT_DEG = 0xFF888888.toInt()
        private val CMP_CENTER = 0xFFFF6644.toInt()

        private val CMP_LABELS = mapOf(
            0f to "\u5357", 45f to "\u897F\u5357", 90f to "\u897F", 135f to "\u897F\u5317",
            180f to "\u5317", 225f to "\u4E1C\u5317", 270f to "\u4E1C", 315f to "\u4E1C\u5357",
        )

        // ── Animation ───────────────────────────────────────
        private var smoothHp = -1f
        private var smoothHg = -1f
        private var smoothAr = -1f
        private const val LERP = 0.15f

        private fun lerp(c: Float, t: Float): Float {
            val d = t - c; return if (abs(d) < 0.05f) t else c + d * LERP
        }
    }

    override fun onHudRender(context: DrawContext, tickCounter: RenderTickCounter) {
        val client = MinecraftClient.getInstance()
        val player = client.player ?: return
        if (client.options.hudHidden) return

        val sw = client.window.scaledWidth
        val sh = client.window.scaledHeight
        val tr = client.textRenderer
        val fh = tr.fontHeight

        // ══════════════════════════════════════════════════�?
        //  COMPASS BAR �?top center
        // ══════════════════════════════════════════════════�?
        run {
            var yaw = player.yaw % 360f
            if (yaw < 0) yaw += 360f

            val cx = sw / 2
            val l = cx - CMP_W / 2; val r = cx + CMP_W / 2
            val t = CMP_Y; val b = CMP_Y + CMP_H

            // fully transparent �?no background

            // center mark
            context.fill(cx - 1, t, cx + 1, t + 2, CMP_CENTER)
            context.fill(cx, b - 2, cx + 1, b, CMP_CENTER)

            val pxDeg = CMP_W.toFloat() / 120f
            context.enableScissor(l, t, r, b)

            val s = (yaw - 70f).toInt()
            val e = (yaw + 70f).toInt()
            for (deg in s..e) {
                var nd = deg % 360; if (nd < 0) nd += 360
                val sx = cx + ((deg.toFloat() - yaw) * pxDeg).toInt()
                if (nd % 5 == 0) {
                    val label = CMP_LABELS[nd.toFloat()]
                    if (label != null) {
                        // Cardinal direction �?text only, no tick
                        val lw = tr.getWidth(label)
                        context.drawTextWithShadow(tr, label, sx - lw / 2, t + 3, CMP_TXT_DIR)
                    } else if (nd % 15 == 0) {
                        // Degree number every 15° �?even spacing with cardinals
                        val dt = "$nd"; val dw = tr.getWidth(dt)
                        context.drawTextWithShadow(tr, dt, sx - dw / 2, t + 3, CMP_TXT_DIR)
                    } else if (nd % 5 == 0) {
                        // Small tick every 5°
                        context.fill(sx, t + 5, sx + 1, b - 5, CMP_TICK)
                    }
                }
            }
            context.disableScissor()

            val yi = yaw.roundToInt() % 360
            val ds = "\u300C $yi \u300D"  // �?297 �?
            val dsw = tr.getWidth(ds)
            context.drawTextWithShadow(tr, ds, cx - dsw / 2, b + 1, CMP_TXT_DIR)
        }

        // ══════════════════════════════════════════════════�?
        //  STATUS BARS �?compact, bottom-left
        // ══════════════════════════════════════════════════�?

        val hp = player.health
        val mhp = player.maxHealth
        val abs = player.absorptionAmount
        val hg = player.hungerManager.foodLevel.toFloat()
        val sat = player.hungerManager.saturationLevel
        val ar = player.armor.toFloat()

        // Panel sizing
        val rows = if (ar > 0) 3 else 2
        val innerH = rows * ROW_H + (rows - 1) * 1  // 1px gap between rows
        // Layout: [icon 7px][gap 2px][number ~20px][gap 2px][bar 62px]
        val innerW = ICON_W + 2 + 28 + 2 + BAR_W
        val pW = PAD * 2 + innerW
        val pH = PAD * 2 + innerH
        val pX = MARGIN
        val pY = sh - MARGIN - pH - EXP_H - 1

        drawRoundedPanel(context, pX, pY, pW, pH)

        var ry = pY + PAD

        // ─── Health row ────────────────────────────────────
        run {
            val hpClr = when {
                player.hasStatusEffect(StatusEffects.POISON) -> HP_POISON
                player.hasStatusEffect(StatusEffects.WITHER) -> HP_WITHER
                hp / mhp < 0.25f -> HP_LOW
                hp / mhp < 0.55f -> HP_MID
                else -> HP_FULL
            }
            val ix = pX + PAD
            drawHeart(context, ix, ry, if (hp / mhp < 0.25f) HP_LOW else HP_ICON, HP_ICON_DARK)

            // Number �?use raw values directly
            val numX = ix + ICON_W + 2
            val totalHp = (hp + abs).roundToInt()
            val totalMaxI = (mhp + abs).roundToInt()
            val ns = "$totalHp"
            val ms = "/$totalMaxI"
            context.drawTextWithShadow(tr, ns, numX, ry, TXT)
            context.drawTextWithShadow(tr, ms, numX + tr.getWidth(ns), ry, TXT_DIM)

            // Bar
            val bx = ix + ICON_W + 2 + 28 + 2
            val by = ry + (fh - BAR_H) / 2
            context.fill(bx, by, bx + BAR_W, by + BAR_H, BAR_BG)
            val totalMax = mhp + abs
            val ratio = ((hp + abs) / totalMax).coerceIn(0f, 1f)
            val fw = (BAR_W * ratio).roundToInt()
            if (fw > 0) context.fill(bx, by, bx + fw, by + BAR_H, hpClr)
            // Absorption is now integrated into bar ratio above
            if (false) { // absorption overlay disabled
                val ar2 = (abs / mhp).coerceIn(0f, 1f)
                val aw = (BAR_W * ar2).roundToInt()
                context.fill(bx, by, bx + aw, by + BAR_H, HP_ABSORB)
            }
            ry += ROW_H + 1
        }

        // ─── Hunger row ────────────────────────────────────
        run {
            val hgClr = when {
                player.hasStatusEffect(StatusEffects.HUNGER) -> HG_EFF
                hg / 20f < 0.25f -> HG_LOW
                else -> HG_FULL
            }
            val ix = pX + PAD
            drawDrumstick(context, ix, ry, HG_ICON, HG_ICON_DARK)

            val numX = ix + ICON_W + 2
            val hi = hg.roundToInt()
            val hs = "$hi"
            context.drawTextWithShadow(tr, hs, numX, ry, TXT)
            context.drawTextWithShadow(tr, "/20", numX + tr.getWidth(hs), ry, TXT_DIM)

            val bx = ix + ICON_W + 2 + 28 + 2
            val by = ry + (fh - BAR_H) / 2
            context.fill(bx, by, bx + BAR_W, by + BAR_H, BAR_BG)
            val ratio = (hg / 20f).coerceIn(0f, 1f)
            val fw = (BAR_W * ratio).roundToInt()
            if (fw > 0) context.fill(bx, by, bx + fw, by + BAR_H, hgClr)
            if (sat > 0f) {
                val sr = (sat / 20f).coerceIn(0f, ratio)
                val sw2 = (BAR_W * sr).roundToInt()
                context.fill(bx, by, bx + sw2, by + BAR_H, HG_SAT)
            }
            ry += ROW_H + 1
        }

        // ─── Armor row (conditional) ───────────────────────
        if (ar > 0) {
            val ix = pX + PAD
            drawShield(context, ix, ry, ARM_ICON, ARM_ICON_DARK)

            val numX = ix + ICON_W + 2
            val ai = ar.roundToInt()
            val as2 = "$ai"
            context.drawTextWithShadow(tr, as2, numX, ry, TXT)
            context.drawTextWithShadow(tr, "/20", numX + tr.getWidth(as2), ry, TXT_DIM)

            val bx = ix + ICON_W + 2 + 28 + 2
            val by = ry + (fh - BAR_H) / 2
            context.fill(bx, by, bx + BAR_W, by + BAR_H, BAR_BG)
            val ratio = (ar / 20f).coerceIn(0f, 1f)
            val fw = (BAR_W * ratio).roundToInt()
            if (fw > 0) context.fill(bx, by, bx + fw, by + BAR_H, ARM_BAR)
        }

        // ══════════════════════════════════════════════════�?
        //  EXPERIENCE BAR �?thin bar at very bottom
        // ══════════════════════════════════════════════════�?

        val expProg = player.experienceProgress
        val level = player.experienceLevel

        val ebW = sw - MARGIN * 2
        val ebX = MARGIN
        val ebY = sh - MARGIN + 1

        context.fill(ebX - 1, ebY - 1, ebX + ebW + 1, ebY + EXP_H + 1, EXP_BORDER)
        context.fill(ebX, ebY, ebX + ebW, ebY + EXP_H, EXP_BG)
        val efW = (ebW * expProg).roundToInt()
        if (efW > 0) context.fill(ebX, ebY, ebX + efW, ebY + EXP_H, EXP_FILL)

        if (level > 0) {
            val lt = "Lv.$level"
            val lw = tr.getWidth(lt)
            context.drawTextWithShadow(tr, lt, sw / 2 - lw / 2, ebY - fh - 1, TXT_LVL)
        }

        // ══════════════════════════════════════════════════�?
        //  MAIN HAND + OFF HAND �?compact bottom-right
        // ══════════════════════════════════════════════════�?

        val mainStack = player.mainHandStack
        val offStack = player.offHandStack
        val hasM = !mainStack.isEmpty
        val hasO = !offStack.isEmpty

        if (hasM || hasO) {
            val slotRows = (if (hasM) 1 else 0) + (if (hasO) 1 else 0)
            val slotH = ITEM_SZ + 2
            val iPanelInnerH = slotRows * slotH + (if (slotRows > 1) ITEM_GAP else 0)
            val iPanelW = ITEM_SZ + PAD * 2 + 55
            val iPanelH = PAD * 2 + iPanelInnerH
            val iPanelX = sw - MARGIN - iPanelW
            val iPanelY = sh - MARGIN - iPanelH - EXP_H - 1

            drawRoundedPanel(context, iPanelX, iPanelY, iPanelW, iPanelH)

            var sy = iPanelY + PAD

            // Main hand
            if (hasM) {
                val sx = iPanelX + PAD
                context.fill(sx, sy, sx + 2, sy + ITEM_SZ, ITEM_ACCENT_M)
                context.fill(sx + 2, sy, sx + 2 + ITEM_SZ, sy + ITEM_SZ, ITEM_BG)
                val iconX = sx + 2 + (ITEM_SZ - 16) / 2
                val iconY = sy + (ITEM_SZ - 16) / 2
                context.drawItem(mainStack, iconX, iconY)
                context.drawStackOverlay(tr, mainStack, iconX, iconY)

                val tx = sx + 2 + ITEM_SZ + 3
                val name = mainStack.name.string
                val maxW = iPanelW - PAD * 2 - ITEM_SZ - 8
                val dn = if (tr.getWidth(name) > maxW) tr.trimToWidth(name, maxW - tr.getWidth("..")) + ".." else name
                context.drawTextWithShadow(tr, dn, tx, sy + 1, TXT_ITEM)
                context.drawTextWithShadow(tr, "\u4E3B\u624B", tx, sy + fh + 1, TXT_LABEL)

                if (mainStack.isDamageable) {
                    val dr = 1f - mainStack.damage.toFloat() / mainStack.maxDamage.toFloat()
                    val dw = ITEM_SZ
                    val dy = sy + ITEM_SZ
                    context.fill(sx + 2, dy, sx + 2 + dw, dy + 2, DUR_BG)
                    val dfw = (dw * dr).roundToInt()
                    val dc = when { dr > 0.6f -> HP_FULL; dr > 0.3f -> HP_MID; else -> HP_LOW }
                    if (dfw > 0) context.fill(sx + 2, dy, sx + 2 + dfw, dy + 2, dc)
                }
                sy += slotH + ITEM_GAP
            }

            // Off hand
            if (hasO) {
                val sx = iPanelX + PAD
                context.fill(sx, sy, sx + 2, sy + ITEM_SZ, ITEM_ACCENT_O)
                context.fill(sx + 2, sy, sx + 2 + ITEM_SZ, sy + ITEM_SZ, ITEM_BG)
                val iconX = sx + 2 + (ITEM_SZ - 16) / 2
                val iconY = sy + (ITEM_SZ - 16) / 2
                context.drawItem(offStack, iconX, iconY)
                context.drawStackOverlay(tr, offStack, iconX, iconY)

                val tx = sx + 2 + ITEM_SZ + 3
                val name = offStack.name.string
                val maxW = iPanelW - PAD * 2 - ITEM_SZ - 8
                val dn = if (tr.getWidth(name) > maxW) tr.trimToWidth(name, maxW - tr.getWidth("..")) + ".." else name
                context.drawTextWithShadow(tr, dn, tx, sy + 1, TXT_ITEM)
                context.drawTextWithShadow(tr, "\u526F\u624B", tx, sy + fh + 1, TXT_LABEL)

                if (offStack.isDamageable) {
                    val dr = 1f - offStack.damage.toFloat() / offStack.maxDamage.toFloat()
                    val dw = ITEM_SZ
                    val dy = sy + ITEM_SZ
                    context.fill(sx + 2, dy, sx + 2 + dw, dy + 2, DUR_BG)
                    val dfw = (dw * dr).roundToInt()
                    val dc = when { dr > 0.6f -> HP_FULL; dr > 0.3f -> HP_MID; else -> HP_LOW }
                    if (dfw > 0) context.fill(sx + 2, dy, sx + 2 + dfw, dy + 2, dc)
                }
            }
        }
    }

    // ════════════════════════════════════════════════════�?
    //  PIXEL-ART ICONS (7x7 each, drawn with fill calls)
    // ════════════════════════════════════════════════════�?

    /** Draw a cute 7x7 pixel-art heart */
    private fun drawHeart(ctx: DrawContext, x: Int, y: Int, c: Int, d: Int) {
        //  .##.##.     row 0
        //  #######     row 1
        //  #######     row 2
        //  .#####.     row 3
        //  ..###..     row 4
        //  ...#...     row 5
        ctx.fill(x + 1, y, x + 3, y + 1, c)       // top-left bump
        ctx.fill(x + 4, y, x + 6, y + 1, c)       // top-right bump
        ctx.fill(x, y + 1, x + 7, y + 2, c)       // full row
        ctx.fill(x, y + 2, x + 7, y + 3, d)       // full row (darker)
        ctx.fill(x + 1, y + 3, x + 6, y + 4, d)   // narrower
        ctx.fill(x + 2, y + 4, x + 5, y + 5, d)   // narrower
        ctx.fill(x + 3, y + 5, x + 4, y + 6, d)   // point
    }

    /** Draw a cute 7x7 pixel-art drumstick (food) */
    private fun drawDrumstick(ctx: DrawContext, x: Int, y: Int, c: Int, d: Int) {
        //  ..###..     row 0  (meat top)
        //  .#####.     row 1
        //  .#####.     row 2
        //  ..###..     row 3  (meat bottom)
        //  ...#...     row 4  (bone)
        //  ..#.#..     row 5  (bone end)
        ctx.fill(x + 2, y, x + 5, y + 1, c)       // meat top
        ctx.fill(x + 1, y + 1, x + 6, y + 2, c)   // meat wide
        ctx.fill(x + 1, y + 2, x + 6, y + 3, d)   // meat wide darker
        ctx.fill(x + 2, y + 3, x + 5, y + 4, d)   // meat bottom
        ctx.fill(x + 3, y + 4, x + 4, y + 5, 0xFFDDCCBB.toInt()) // bone
        ctx.fill(x + 2, y + 5, x + 3, y + 6, 0xFFDDCCBB.toInt()) // bone L
        ctx.fill(x + 4, y + 5, x + 5, y + 6, 0xFFDDCCBB.toInt()) // bone R
    }

    /** Draw a cute 7x7 pixel-art chestplate (armor) */
    private fun drawShield(ctx: DrawContext, x: Int, y: Int, c: Int, d: Int) {
        //  ##...##     row 0  (shoulder straps)
        //  #######     row 1  (shoulders)
        //  .#####.     row 2  (chest)
        //  .#####.     row 3  (chest)
        //  ..###..     row 4  (waist)
        //  ..###..     row 5  (bottom)
        ctx.fill(x, y, x + 2, y + 1, c)            // left strap
        ctx.fill(x + 5, y, x + 7, y + 1, c)        // right strap
        ctx.fill(x, y + 1, x + 7, y + 2, c)        // shoulders
        ctx.fill(x + 1, y + 2, x + 6, y + 3, c)    // chest
        ctx.fill(x + 1, y + 3, x + 6, y + 4, d)    // chest darker
        ctx.fill(x + 2, y + 4, x + 5, y + 5, d)    // waist
        ctx.fill(x + 2, y + 5, x + 5, y + 6, d)    // bottom
    }

    /** Rounded-corner panel with 2px radius */
    private fun drawRoundedPanel(ctx: DrawContext, x: Int, y: Int, w: Int, h: Int) {
        val r = 2 // corner radius
        // Fill main body (excluding corners)
        ctx.fill(x + r, y, x + w - r, y + h, PANEL_BG)      // center strip
        ctx.fill(x, y + r, x + r, y + h - r, PANEL_BG)      // left strip
        ctx.fill(x + w - r, y + r, x + w, y + h - r, PANEL_BG) // right strip
        // Corner fills (1px inset for rounded look)
        ctx.fill(x + 1, y + 1, x + r, y + r, PANEL_BG)      // top-left
        ctx.fill(x + w - r, y + 1, x + w - 1, y + r, PANEL_BG) // top-right
        ctx.fill(x + 1, y + h - r, x + r, y + h - 1, PANEL_BG) // bottom-left
        ctx.fill(x + w - r, y + h - r, x + w - 1, y + h - 1, PANEL_BG) // bottom-right

        // Border edges (skipping corners for rounded effect)
        ctx.fill(x + r, y, x + w - r, y + 1, PANEL_BORDER)          // top
        ctx.fill(x + r, y + h - 1, x + w - r, y + h, PANEL_BORDER)  // bottom
        ctx.fill(x, y + r, x + 1, y + h - r, PANEL_BORDER)          // left
        ctx.fill(x + w - 1, y + r, x + w, y + h - r, PANEL_BORDER)  // right
        // Corner curves (single pixels)
        ctx.fill(x + 1, y + 1, x + 2, y + 2, PANEL_BORDER)          // TL
        ctx.fill(x + w - 2, y + 1, x + w - 1, y + 2, PANEL_BORDER)  // TR
        ctx.fill(x + 1, y + h - 2, x + 2, y + h - 1, PANEL_BORDER)  // BL
        ctx.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, PANEL_BORDER) // BR
    }
}
