package org.zzai.tacticalwheel.core

/**
 * HUD 面板颜色和布局常量 — 所有版本共享
 */
object HudConstants {
    // ── Layout ──
    const val MARGIN = 4
    const val PAD = 3
    const val BAR_H = 3
    const val BAR_W = 62
    const val ROW_H = 9
    const val ICON_W = 7

    // ── Panel ──
    val PANEL_BG = 0x90181818.toInt()
    val PANEL_BORDER = 0x30FFFFFF.toInt()

    // ── Health ──
    val HP_FULL = 0xFFFF6B8A.toInt()
    val HP_MID  = 0xFFFFAA40.toInt()
    val HP_LOW  = 0xFFFF4455.toInt()
    val HP_POISON = 0xFF8BC34A.toInt()
    val HP_WITHER = 0xFF555555.toInt()
    val HP_ABSORB = 0xFFFFD700.toInt()
    val HP_ICON = 0xFFFF5588.toInt()
    val HP_ICON_DARK = 0xFFCC3366.toInt()

    // ── Hunger ──
    val HG_FULL = 0xFFFFAA44.toInt()
    val HG_LOW  = 0xFF996633.toInt()
    val HG_EFF  = 0xFF669933.toInt()
    val HG_SAT  = 0x40FFD080.toInt()
    val HG_ICON = 0xFFFF9933.toInt()
    val HG_ICON_DARK = 0xFFCC7722.toInt()

    // ── Armor ──
    val ARM_BAR = 0xFF66BBEE.toInt()
    val ARM_ICON = 0xFF55AADD.toInt()
    val ARM_ICON_DARK = 0xFF3388BB.toInt()

    // ── Bar Background ──
    val BAR_BG = 0xFF222222.toInt()

    // ── Experience ──
    const val EXP_H = 2
    val EXP_BG   = 0xFF0A0A0A.toInt()
    val EXP_FILL = 0xFF88EEBB.toInt()
    val EXP_BORDER = 0x25FFFFFF.toInt()

    // ── Item Panel ──
    const val ITEM_SZ = 18
    const val ITEM_GAP = 2
    val ITEM_BG = 0x90222222.toInt()
    val ITEM_ACCENT_M = 0xFFCCCCCC.toInt()
    val ITEM_ACCENT_O = 0xFF77AACC.toInt()
    val DUR_BG = 0xFF1A1A1A.toInt()

    // ── Text ──
    val TXT     = 0xFFEEEEEE.toInt()
    val TXT_DIM = 0xFF777777.toInt()
    val TXT_LVL = 0xFF88FFAA.toInt()
    val TXT_ITEM = 0xFFBBBBBB.toInt()
    val TXT_LABEL = 0xFF666666.toInt()

    // ── Compass ──
    const val CMP_W = 280
    const val CMP_H = 14
    const val CMP_Y = 2
    val CMP_BG = 0x90111111.toInt()
    val CMP_BORDER = 0x25FFFFFF.toInt()
    val CMP_TICK = 0x50FFFFFF.toInt()
    val CMP_TICK_MAJ = 0x99FFFFFF.toInt()
    val CMP_TXT_DIR = 0xFFFFFFFF.toInt()
    val CMP_TXT_DEG = 0xFF888888.toInt()
    val CMP_CENTER = 0xFFFF6644.toInt()
}

/**
 * 轮盘菜单颜色 — 所有版本共享
 */
object RadialConstants {
    // ── Radial Menu (hotbar wheel) ──
    const val SEGMENTS = 9
    const val INNER_R = 38f
    const val OUTER_R = 95f
    const val SEG_ANGLE = 360f / SEGMENTS

    val COLOR_BG       = 0x80342040.toInt()
    val COLOR_SELECTED = 0xBBE077AA.toInt()
    val COLOR_BORDER   = 0x55FFCCEE.toInt()
    val COLOR_TEXT_ON  = 0xFFFFE4F0.toInt()
    val COLOR_TEXT_OFF = 0xFF997799.toInt()
    val COLOR_LABEL_BG = 0xAA3D1A33.toInt()
    val COLOR_MAINHAND = 0xFFFFCC66.toInt()
}

/**
 * 食物轮盘颜色 — 所有版本共享
 */
object FoodWheelConstants {
    const val INNER_R = 38f
    const val OUTER_R = 95f

    val COLOR_BG       = 0x80201A10.toInt()
    val COLOR_SELECTED = 0xBBD09040.toInt()
    val COLOR_BORDER   = 0x55FFDD88.toInt()
    val COLOR_TEXT_ON  = 0xFFFFF0D0.toInt()
    val COLOR_TEXT_OFF = 0xFF998866.toInt()
    val COLOR_LABEL_BG = 0xAA2A1A08.toInt()
    val COLOR_EMPTY    = 0xFF666655.toInt()
}
