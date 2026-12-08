package org.example.template

import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
import java.math.BigInteger
import javax.imageio.ImageIO
import javax.swing.ImageIcon
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JScrollPane

data class Point(val x: Int, val y: Int)

fun plot(
    points: Collection<Point>,
    scale: Float = 1.0f,                       // pixels per grid cell
    file: String? = "plot.png",           // null = don't save
    show: Boolean = true,                 // open a window
    color: (Point) -> Color = { Color.WHITE },
) {
    val s = scale.coerceIn(0.1f, 5f)
    val minX = points.minOf { it.x }; val maxX = points.maxOf { it.x }
    val minY = points.minOf { it.y }; val maxY = points.maxOf { it.y }
    val w = ((maxX - minX + 1) * s).toInt()
    val h = ((maxY - minY + 1) * s).toInt()
    println("$w  $h")
    val img = BufferedImage(w, h, BufferedImage.TYPE_INT_RGB) // black background
    val g = img.createGraphics()
    for (p in points) {
        g.color = color(p)
        g.fillRect(((p.x - minX) * s).toInt(), ((p.y - minY) * s).toInt(), 1, 1)
    }
    g.dispose()

    file?.let { ImageIO.write(img, "png", File(it)) }
    if (show) JFrame("plot").apply {
        add(JScrollPane(JLabel(ImageIcon(img))))   // scrollable if bigger than screen
        defaultCloseOperation = JFrame.DISPOSE_ON_CLOSE
        pack(); setLocationRelativeTo(null); isVisible = true
    }
}

fun solveExact(a: Array<IntArray>, b: IntArray): LongArray {
    val n = b.size
    require(a.size == n && a.all { it.size == n }) { "matrix must be ${n}x$n to match the vector" }

    // Augmented matrix [a | b] in BigInteger, so nothing can overflow
    val m = Array(n) { r -> Array(n + 1) { c -> BigInteger.valueOf((if (c < n) a[r][c] else b[r]).toLong()) } }

    for (col in 0..<n) {
        // Pick any row with a nonzero entry in this column as pivot (exact arithmetic: no need for the largest)
        val p = (col..<n).firstOrNull { m[it][col].signum() != 0 }
            ?: continue // empty column, ignore
        m[col] = m[p].also { m[p] = m[col] }

        val pivotRow = m[col]
        val pivot = pivotRow[col]
        for (r in 0..<n) {
            if (r == col) continue
            val f = m[r][col]
            if (f.signum() == 0) continue
            // row_r = row_r * pivot - pivotRow * f  → entry in this column becomes 0, everything stays integer
            val row = m[r]
            for (c in 0..n) row[c] = row[c] * pivot - pivotRow[c] * f
            // Divide the row by the gcd of its entries to keep the numbers small
            val g = row.fold(BigInteger.ZERO) { acc, x -> acc.gcd(x) }
            if (g > BigInteger.ONE) for (c in 0..n) row[c] = row[c] / g
        }
    }

    // Now the matrix is diagonal: m[i][i] * x_i = m[i][n]
    return LongArray(n) { i ->
        if (m[i][i] == BigInteger.ZERO) {
            0L
        } else {
            val (q, rem) = m[i][n].divideAndRemainder(m[i][i])
            //if (rem.signum() != 0) throw ArithmeticException("x$i = ${m[i][n]}/${m[i][i]} is not an integer")
            q.longValueExact()
        }
    }
}