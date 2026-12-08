package org.example.template

import java.awt.Color
import java.awt.image.BufferedImage
import java.io.File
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