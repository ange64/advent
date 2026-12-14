package org.example.problems.year2026

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue
import org.example.template.*
import org.example.utils.primitive.*
import org.example.utils.primitive.arrays.*
import java.util.*

const val UP = 0b001101
const val LEFT = 0b100110
const val DOWN = 0b110001
const val RIGHT = 0b011010

private val TRACES = listOf('|', '-', 'J', 'L', 'F', '7', '#', '.')

private val CON_TO_TRACES = Array(64) { i ->
    val arr = CharArray(i.countOneBits())
    var index = -1
    var idx = 0
    while (++index < 6) {
        if (i.and(1 shl index) != 0) arr[idx++] = TRACES[index]
    }
    arr
}

private val COSTS = IntArray(128).apply {
    this['|'.code] = 2
    this['-'.code] = 3
    this['F'.code] = 5
    this['7'.code] = 7
    this['L'.code] = 11
    this['J'.code] = 13
}

private val TSHIFT = IntArray(128).apply {
    TRACES.forEachIndexed { i, c -> this[c.code] = i * 4 }
}

private val NEIGHBORS_TO_TRACES = Int2ObjectOpenHashMap<CharArray>(3000).apply {
    this.defaultReturnValue(null)
    for (t in TRACES) {
        val tr = (t in "F|7").asBit()
        val dotT = (t == '.').asBit()
        for (l in TRACES) {
            val lr = (l in "F-L").asBit()
            val dotL = (l == '.').asBit()
            for (b in TRACES) {
                val br = (b in "J|L").asBit()
                val dotB = (b == '.').asBit()
                if ((br + tr + lr > 2) || (dotB + dotL + dotT > 2)) continue
                for (r in TRACES) {
                    val rr = (r in "7-J").asBit()
                    val dotR = (r == '.').asBit()
                    val dotSum = dotB + dotL + dotT + dotR
                    val letterSum = br + tr + lr + rr // reachable cells
                    if (letterSum > 2) continue // invalid, too many constraints
                    val key = computeKey(t, l, b, r)
                    val letterMask = UP.or(tr - 1) and
                            LEFT.or(lr - 1) and
                            DOWN.or(br - 1) and
                            RIGHT.or(rr - 1)
                    val blockMask = ((UP and tr - 1 and dotT - 1) or
                            (LEFT and lr - 1 and dotL - 1) or
                            (DOWN and br - 1 and dotB - 1) or
                            (RIGHT and rr - 1 and dotR - 1)).inv()
                    if (letterSum == 2 || (letterSum == 1 && dotSum == 3)) {
                        this.put(key, CON_TO_TRACES[letterMask])
                    } else if (letterSum == 1) {
                        this.put(key, CON_TO_TRACES[letterMask and blockMask])
                    }
                    if (dotSum > 2 || letterSum + dotSum < 2 || (letterSum == 1 && dotSum > 1)) continue
                    val dotMask = UP.or(dotT - 1) and
                            LEFT.or(dotL - 1) and
                            DOWN.or(dotB - 1) and
                            RIGHT.or(dotR - 1)
                    val v = when (letterSum) {
                        2 -> CON_TO_TRACES[letterMask] // 2 letters
                        1 -> CON_TO_TRACES[dotMask and letterMask] // 1 dot 1 letter
                        else -> CON_TO_TRACES[dotMask]// 2 dots
                    }
                    this.put(key, v)
                }
            }
        }
    }
    println(this.size)
}

private val TRACE_TO_NEIGHBOR = IntArray(128).apply {
    this['|'.code] = (-1 pack8 0) pack16 (1 pack8 0)
    this['-'.code] = (0 pack8 -1) pack16 (0 pack8 1)
    this['F'.code] = (1 pack8 0) pack16 (0 pack8 1)
    this['7'.code] = (1 pack8 0) pack16 (0 pack8 -1)
    this['L'.code] = (-1 pack8 0) pack16 (0 pack8 1)
    this['J'.code] = (-1 pack8 0) pack16 (0 pack8 -1)
}


fun computeKey(u: Char, l: Char, d: Char, r: Char): Int {
    val top = 0b1000 shl TSHIFT[u.code]
    val left = 0b0100 shl TSHIFT[l.code]
    val bot = 0b0010 shl TSHIFT[d.code]
    val right = 0b0001 shl TSHIFT[r.code]
    return top or left or bot or right
}


class Pb09 : Template2<Array<CharArray>, Long>(2026, 9, "grid") {

    private val queue = IntArrayFIFOQueue(100)

    private data class Dint(val a: Int, val b: Int)
    private data class Result(val value: Int, val changed: Boolean)

    override fun exec_part_1(data: Array<CharArray>): Long {
        do {
            var anySolvable = false
            data.forCells(1, 1) { i, j, _ -> anySolvable = anySolvable or resolveIfUnique(data, i, j) }
        } while (anySolvable)
        return cost(data)
    }

    override fun exec_part_2(data: Array<CharArray>): Long {
        val seen = BitSet(data.size * 256)
        do {
            do {
                var anySolvable = false
                data.forCells(1, 1) { i, j, _ -> anySolvable = anySolvable or resolveIfUnique(data, i, j) }
            } while (anySolvable)
            seen.clear()
            var dots = 0
            data.forCells(1, 1) { i, j, c ->
                if (c !in ".#" && !seen[i pack8 j]) {
                    var (e1, e2) = Unpack16U(findEdges(data, i, j, seen))
                    e1 = walkAndExpand(data, e1, e2)
                    e2 = walkAndExpand(data, e2, e1)
                    e1 = walkAndExpand(data, e1, e2)
                    e2 = walkAndExpand(data, e2, e1)
                    if (data.get8(e1) == '.') dots++
                    if (data.get8(e2) == '.') dots++
                }
            }
        } while (dots != 0)
        return cost(data)
    }

    private fun cost(data: Array<CharArray>): Long {
        var cost = 0L
        for (i in 1..<data.lastIndex) {
            for (j in 1..<data[0].lastIndex) {
                cost += (1 + (i - 1) + 1000 * (j - 1)) * COSTS[data[i][j].code].toLong()
            }
        }
        return cost
    }


    private fun findEdges(data: Array<CharArray>, i: Int, j: Int, seen: BitSet): Int {
        queue.clear()
        queue.enqueue(i pack8 j)
        seen.set(i pack8 j)
        var end1 = 0
        var end2 = 0
        while (!queue.isEmpty) {
            val elem = queue.dequeueInt()
            val (k, l) = Unpack8LowU(elem)
            if (data[k][l] == '.') {
                if (end1 == 0) end1 = elem else end2 = elem
            } else {
                val (n1, n2) = neighborsOfTrace(data[k][l], k, l)
                if (!seen[n1]) queue.enqueue(n1).also { seen.set(n1) }
                if (!seen[n2]) queue.enqueue(n2).also { seen.set(n2) }
            }
        }
        return end1 pack16 end2
    }

    private fun resolveIfUnique(data: Array<CharArray>, i: Int, j: Int): Boolean {
        if (data[i][j] != '.') return false
        val key = computeKey(data.top(i, j), data.left(i, j), data.down(i, j), data.right(i, j))
        val candidates = NEIGHBORS_TO_TRACES[key]
        if (candidates == null || candidates.size != 1) return false// undecided
        data[i][j] = candidates[0]
        return true
    }

    private fun walkAndExpand(data: Array<CharArray>, e1: Int, e2: Int): Int {
        val (i2, j2) = Unpack8LowU(e2)
        val temp = data[i2][j2]
        data[i2][j2] = '#' // consider the other path end as a wall
        var curr = e1
        while (data.get8(e1) == '.') {
            val (i, j) = Unpack8LowU(curr)
            if (!resolveIfUnique(data, i, j)) break
            val (c1, c2) = neighborsOfTrace(data[i][j], i, j)
            curr = if (data.get8(c1) == '.') c1 else c2
        }
        data[i2][j2] = temp
        return curr
    }


    private fun neighborsOfTrace(char: Char, i: Int, j: Int): Dint {
        val (i1, j1, i2, j2) = Unpack8(TRACE_TO_NEIGHBOR[char.code])
        return Dint((i1 + i) pack8 (j1 + j), (i2 + i) pack8 (j2 + j))
    }

    override fun parseInput(lines: Array<String>): Array<CharArray> {
        val topBot = "#".repeat(lines[0].length + 2)
        return (listOf(topBot) + lines.map { "#$it#" } + listOf(topBot)).map { it.toCharArray() }.toTypedArray()
    }
}