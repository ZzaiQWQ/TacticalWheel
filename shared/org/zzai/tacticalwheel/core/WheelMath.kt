package org.zzai.tacticalwheel.core

import kotlin.math.*

/**
 * 轮盘角度计算工具 — 纯数学，不依赖任何 Minecraft API
 */
object WheelMath {

    /**
     * 根据鼠标位置计算选中的扇区索引
     * @param dx 鼠标相对中心的 X 偏移
     * @param dy 鼠标相对中心的 Y 偏移
     * @param innerR 内圈半径
     * @param segments 扇区数量
     * @return 选中的扇区索引，如果在内圈则返回 -1
     */
    fun getSelectedSegment(dx: Float, dy: Float, innerR: Float, segments: Int): Int {
        val dist = sqrt(dx * dx + dy * dy)
        if (dist < innerR) return -1
        val segAngle = 360f / segments
        var a = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
        a = (a + 450f) % 360f
        return (a / segAngle).toInt().coerceIn(0, segments - 1)
    }

    /**
     * 计算扇区边缘角度数组（弧度）
     */
    fun computeEdgeAngles(segments: Int): FloatArray {
        val segAngle = 360f / segments
        return FloatArray(segments) { i ->
            Math.toRadians((i * segAngle - 90f).toDouble()).toFloat()
        }
    }

    /**
     * 计算扇区中心角度（弧度）
     */
    fun midAngle(segIndex: Int, segments: Int): Double {
        val segAngle = 360f / segments
        return Math.toRadians((segIndex * segAngle - 90f + segAngle / 2f).toDouble())
    }

    /**
     * 计算标签在轮盘上的坐标
     */
    fun labelPosition(cx: Int, cy: Int, segIndex: Int, segments: Int, innerR: Float, outerR: Float): Pair<Int, Int> {
        val midA = midAngle(segIndex, segments)
        val lr = ((innerR + outerR) / 2f).toDouble()
        val lx = cx + (lr * cos(midA)).toInt()
        val ly = cy + (lr * sin(midA)).toInt()
        return lx to ly
    }

    /**
     * 平滑插值
     */
    fun lerp(current: Float, target: Float, factor: Float = 0.15f): Float {
        val d = target - current
        return if (abs(d) < 0.05f) target else current + d * factor
    }
}
