package explore.map

import build.raft.mermaid.layout.DrawLine
import build.raft.mermaid.layout.DrawPolyline
import build.raft.mermaid.layout.DrawRect
import build.raft.mermaid.layout.DrawText
import build.raft.mermaid.layout.LayoutScene
import build.raft.mermaid.layout.ScenePoint
import build.raft.mermaid.layout.TextAnchor
import kotlin.math.roundToInt

class AsciiMermaid(scene: LayoutScene) {
    private val grid = Array(scene.height.row() + 1) {
        CharArray(scene.width.column() + 1) { ' ' }
    }

    init {
        scene.commands.forEach { c ->
            when (c) {
                is DrawLine -> line(c.from, c.to)
                is DrawPolyline -> c.points.zipWithNext().forEach { line(it.first, it.second) }
                else -> Unit
            }
        }
        scene.commands.filterIsInstance<DrawRect>().forEach { drawRect(it) }
        scene.commands.filterIsInstance<DrawText>().forEach { drawText(it) }
    }

    fun render(): String {
        return grid.joinToString("\n") { it.concatToString().trimEnd() }.trimEnd()
    }

    private fun drawRect(c: DrawRect) {
        //Skip label boxes
        if (c.stroke.value == "none" || c.strokeWidth == 0.0) return
        with(c.rect) {
            val tl = ScenePoint(x, y)
            val tr = ScenePoint(x + width, y)
            val bl = ScenePoint(x, y + height)
            val br = ScenePoint(x + width, y + height)
            line(tl, tr)
            line(tl, bl)
            line(tr, br)
            line(bl, br)
            //Make box opaque
            ((y.row() + 1)..<(y + height).row()).forEach { y ->
                ((x.column() + 1)..<(x + width).column()).forEach { x ->
                    grid[y][x] = ' '
                }
            }
        }
    }

    private fun drawText(c: DrawText) {
        val ogX = c.origin.x.column()
        val row = c.origin.y.row()
        val start = when (c.anchor) {
            TextAnchor.START -> ogX
            TextAnchor.MIDDLE -> ogX - c.text.length / 2
            TextAnchor.END -> ogX - c.text.length
        }
        c.text.forEachIndexed { i, ch -> grid[row][start + i] = ch }
    }

    private fun line(start: ScenePoint, end: ScenePoint) {
        val sx = start.x.column()
        val sy = start.y.row()
        val ex = end.x.column()
        val ey = end.y.row()
        val minX = minOf(sx, ex)
        val maxX = maxOf(sx, ex)
        val minY = minOf(sy, ey)
        val maxY = maxOf(sy, ey)
        if (sx != ex) {
            (minX..maxX).forEach { stroke(it, sy, '-') }
        } else {
            (minY..maxY).forEach { stroke(sx, it, '|') }
        }
    }

    private fun stroke(x: Int, y: Int, char: Char) {
        val old = grid[y][x]
        if (old == ' ' || old == char) {
            grid[y][x] = char
        } else {
            grid[y][x] = '+'
        }
    }

    private fun Double.column() = (this / 7).roundToInt()
    private fun Double.row() = (this / 14).roundToInt()
}