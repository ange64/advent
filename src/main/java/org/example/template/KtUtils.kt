package org.example.template

import org.chocosolver.solver.Model
import org.chocosolver.solver.variables.IntVar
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
    val minX = points.minOf { it.x };
    val maxX = points.maxOf { it.x }
    val minY = points.minOf { it.y };
    val maxY = points.maxOf { it.y }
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

// Gradle (Kotlin DSL):
//   implementation("org.choco-solver:choco-solver:<latest 4.10.x>")

fun solveWithChoco(
    a: Array<IntArray>,
    b: IntArray,
    lb: Int = -20_000,
    ub: Int = 20_000,
    timeLimit: String = "300s",
    checkUnique: Boolean = false,
): IntArray? {
    require(a.size == b.size) { "${a.size} rows but ${b.size} right-hand values" }
    val n = a.firstOrNull()?.size ?: return IntArray(0)
    require(a.all { it.size == n }) { "all rows must have $n columns" }

    val model = Model("linear system")
    // true = bounded domain: stores only [min, max], which is what you want for large ranges
    val x: Array<IntVar> = Array(n) { model.intVar("x$it", lb, ub, true) }

    for (r in a.indices) {
        // Only pass the nonzero coefficients: rows are sparse
        val cols = a[r].indices.filter { a[r][it] != 0 }
        if (cols.isEmpty()) {
            if (b[r] != 0) return null      // row says 0 = b[r] with b[r] != 0: contradiction
            continue
        }
        val vars = Array(cols.size) { x[cols[it]] }
        val coeffs = IntArray(cols.size) { a[r][cols[it]] }
        model.scalar(vars, coeffs, "=", b[r]).post()
    }

    val solver = model.solver
    solver.limitTime(timeLimit)

    if (!solver.solve()) {
        check(!solver.isStopCriterionMet) { "time limit reached without an answer" }
        return null
    }
    val solution = IntArray(n) { x[it].value }

    if (checkUnique && solver.solve()) {
        val other = IntArray(n) { x[it].value }
        throw IllegalStateException("system has several solutions, e.g. ${solution.toList()} and ${other.toList()}")
    }
    return solution
}


fun analyze(a: Array<IntArray>, b: IntArray): Analysis {
    val rows = a.size
    require(rows == b.size) { "$rows rows but ${b.size} right-hand values" }
    val n = a.firstOrNull()?.size ?: 0
    require(a.all { it.size == n }) { "all rows must have $n columns" }

    val m = Array(rows) { r -> Array(n + 1) { c -> BigInteger.valueOf((if (c < n) a[r][c] else b[r]).toLong()) } }
    val pivotCols = mutableListOf<Int>()     // pivotCols[i] = column of the pivot in row i
    var pr = 0                               // next pivot row

    for (col in 0..<n) {
        if (pr == rows) break
        val p = (pr..<rows).firstOrNull { m[it][col].signum() != 0 } ?: continue   // no pivot: col is free
        m[pr] = m[p].also { m[p] = m[pr] }
        val pivotRow = m[pr]
        val pivot = pivotRow[col]
        for (r in 0..<rows) {
            if (r == pr) continue
            val row = m[r]
            val f = row[col]
            if (f.signum() == 0) continue
            for (c in 0..n) if (pivotRow[c].signum() != 0 || row[c].signum() != 0) row[c] =
                row[c] * pivot - pivotRow[c] * f
            val g = row.fold(BigInteger.ZERO) { acc, x -> acc.gcd(x) }
            if (g > BigInteger.ONE) for (c in 0..n) row[c] = row[c] / g
        }
        pivotCols += col
        pr++
    }

    // Leftover rows have all-zero coefficients: they must read 0 = 0, otherwise the equations contradict each other
    for (r in pr..<rows) if (m[r][n].signum() != 0)
        throw ArithmeticException("inconsistent system: equations combine into 0 = ${m[r][n]}")

    val pivotSet = pivotCols.toSet()
    val free = (0..<n).filter { it !in pivotSet }
    val determined = mutableMapOf<Int, BigInteger>()
    val dependent = mutableMapOf<Int, Dependency>()

    pivotCols.forEachIndexed { i, col ->
        val row = m[i]
        var pivot = row[col];
        var constant = row[n]
        var coefs = free.filter { row[it].signum() != 0 }.associateWith { row[it] }
        if (pivot.signum() < 0) {
            pivot = pivot.negate(); constant = constant.negate(); coefs = coefs.mapValues { it.value.negate() }
        }
        if (coefs.isEmpty()) {
            val (q, rem) = constant.divideAndRemainder(pivot)
            // if (rem.signum() != 0) throw ArithmeticException("x$col = $constant/$pivot is not an integer")
            determined[col] = q
        } else {
            dependent[col] = Dependency(pivot, constant, coefs)
        }
    }
    return Analysis(determined, free, dependent)
}


class Analysis(
    val determined: Map<Int, BigInteger>,
    val free: List<Int>,
    val dependent: Map<Int, Dependency>,
)

class Dependency(val pivot: BigInteger, val constant: BigInteger, val freeCoefs: Map<Int, BigInteger>) {
    override fun toString(): String {
        val terms = freeCoefs.entries.joinToString("") { (f, c) ->
            val k = c.negate()   // x = (constant - c*x_f) / pivot
            if (k.signum() >= 0) " + $k*x$f" else " - ${k.negate()}*x$f"
        }
        return if (pivot == BigInteger.ONE) "$constant$terms" else "($constant$terms) / $pivot"
    }
}

fun Boolean.asBit() = if (this) 1 else 0

infix fun Int.pack8(other: Int) = ((this and 0xFF) shl 8) or (other and 0xFF)
infix fun Int.pack16(other: Int) = ((this and 0xFFFF) shl 16) or (other and 0xFFFF)

private const val H8 = 0x80808080.toInt()   // top bit of each byte
private const val L8 = 0x7F7F7F7F           // the other 7 bits of each byte
private const val H16 = 0x80008000.toInt()   // top bit of each 16-bit half
private const val L16 = 0x7FFF7FFF

// lane-wise add, each byte wraps around on its own
infix fun Int.add8bit(other: Int): Int =
    ((this and L8) + (other and L8)) xor ((this xor other) and H8)

// lane-wise subtract
infix fun Int.sub8bit(other: Int): Int =
    ((this or H8) - (other and H8.inv())) xor ((this xor other.inv()) and H8)


infix fun Int.add16bit(other: Int): Int =
    ((this and L8) + (other and L8)) xor ((this xor other) and H8)

infix fun Int.sub16bit(other: Int): Int =
    ((this or H8) - (other and H8.inv())) xor ((this xor other.inv()) and H8)


@JvmInline
value class Unpack8(private val v: Int) {
    operator fun component4(): Int = v.toByte().toInt()
    operator fun component3(): Int = (v shr 8).toByte().toInt()
    operator fun component2(): Int = (v shr 16).toByte().toInt()
    operator fun component1(): Int = (v shr 24)
    override fun toString() = "(${component1()},${component2()},${component3()},${component4()})"
}

@JvmInline
value class Unpack8U(private val v: Int) {
    operator fun component4(): Int = v and 0xFF
    operator fun component3(): Int = (v shr 8) and 0xFF
    operator fun component2(): Int = (v shr 16) and 0xFF
    operator fun component1(): Int = (v shr 24) and 0xFF
    override fun toString() = "(${component1()},${component2()},${component3()},${component4()})"
}


@JvmInline
value class Unpack8Low(private val v: Int) {
    operator fun component2(): Int = v.toByte().toInt()
    operator fun component1(): Int = (v shr 8).toByte().toInt()
    override fun toString() = "(${component1()},${component2()}})"
}


@JvmInline
value class Unpack8LowU(private val v: Int) {
    operator fun component2(): Int = v and 0xFF
    operator fun component1(): Int = (v shr 8) and 0xFF
    override fun toString() = "(${component1()},${component2()}})"
}


@JvmInline
value class Unpack8HighU(private val v: Int) {
    operator fun component2(): Int = (v shr 16) and 0xFF
    operator fun component1(): Int = (v shr 24) and 0xFF
    override fun toString() = "(${component1()},${component2()}})"
}


@JvmInline
value class Unpack16(private val v: Int) {
    operator fun component2(): Int = v.toShort().toInt()
    operator fun component1(): Int = v shr 16
    override fun toString() = "(${component1()},${component2()})"
}

@JvmInline
value class Unpack16U(private val v: Int) {
    operator fun component2(): Int = v and 0xFFFF
    operator fun component1(): Int = (v shr 16) and 0xFFFF
    override fun toString() = "(${component1()},${component2()})"
}




