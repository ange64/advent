package org.example.problems.year2026

import it.unimi.dsi.fastutil.ints.Int2CharOpenHashMap
import org.example.template.Template2
import org.example.template.asBit

const val T = 0b1000 //top
const val L = 0b0100 //left
const val B = 0b0010 //bottom
const val R = 0b0001 // right

const val CON_TOP   = 0b001101
const val CON_LEFT  = 0b100110
const val CON_BOT   = 0b110001
const val CON_RIGHT = 0b011010

const val BLOCK_TOP = CON_TOP.inv() and 0b11111111
const val BLOCK_LEFT = CON_LEFT.inv() and 0b11111111
const val BLOCK_BOT = CON_BOT.inv() and 0b11111111
const val BLOCK_RIGHT = CON_RIGHT.inv() and 0b11111111

private val TRACES = listOf('|', '-', 'J', 'L', 'F', '7', '#', '.')

private val CON_TO_TRACES = Array(64) { i ->
    val arr = CharArray(i.countOneBits())
    var shift = -1
    var idx = 0
    while (++shift < 6) {
        if (i.and(1 shl shift) != 0) arr[idx++] = TRACES[shift]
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

private val DIR_TO_TRACE = CharArray(128).apply {
    this[T.or(B)] = '|'
    this[L.or(R)] = '-'
    this[R.or(B)] = 'F'
    this[L.or(B)] = '7'
    this[T.or(R)] = 'L'
    this[T.or(L)] = 'J'
}


private val TSHIFT = IntArray(128).apply {
    TRACES.forEachIndexed { i, c -> this[c.code] = i * 4 }
}

private val NEIGBORS_TO_TRACES = Int2CharOpenHashMap(2048)

private val NEIGHBOR_TO_TRACE = Int2CharOpenHashMap(2048).apply {
    this.defaultReturnValue(' ')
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
                    val letterSum = br + tr + lr + rr // reachable letters
                    val letterMask = T.and(-tr) or L.and(-lr) or B.and(-br) or R.and(-rr)
                    val dotMask = T.and(-dotT) or L.and(-dotL) or B.and(-dotB) or R.and(-dotR)
                    if (letterSum > 2) continue
                    val key = computeKey(t, l, b, r)
                    val open = CON_TOP.or(tr - 1) and CON_LEFT.or(lr - 1) and CON_BOT.or(br - 1) and CON_RIGHT.or(rr - 1)
                    val blocked = BLOCK_TOP
                    if (dotSum > 2 || letterSum + dotSum < 2 || (letterSum == 1 && dotSum > 1)) continue
                    val v = when (letterSum) {
                        2 -> DIR_TO_TRACE[letterMask] // 2 letters
                        1 -> DIR_TO_TRACE[dotMask or letterMask] // 1 dot 1 letter
                        else -> DIR_TO_TRACE[dotMask] // 2 dots
                    }
                    this.put(key, v)
                }
            }
        }
    }
    println(this.size)
}

fun computeKey(u: Char, l: Char, d: Char, r: Char): Int {
    val top = T shl TSHIFT[u.code]
    val left = L shl TSHIFT[l.code]
    val bot = B shl TSHIFT[d.code]
    val right = R shl TSHIFT[r.code]
    return top or left or bot or right
}

class Pb09 : Template2<Array<CharArray>, Long>(2026, 9, "grid") {

    override fun exec_part_1(data: Array<CharArray>): Long {
        var loop = true
        while (loop) {
            loop = false
            for (i in 1..<data.lastIndex) {
                for (j in 1..<data[0].lastIndex) {
                    if (data[i][j] != '.') continue
                    val key = computeKey(data[i - 1][j], data[i][j - 1], data[i + 1][j], data[i][j + 1])
                    if (!NEIGHBOR_TO_TRACE.containsKey(key)) continue
                    val trace = NEIGHBOR_TO_TRACE[key]
                    loop = true
                    data[i][j] = trace
                }
            }
        }

        var cost = 0L
        for (i in 1..<data.lastIndex) {
            for (j in 1..<data[0].lastIndex) {
                cost += (1 + (i - 1) + 1000 * (j - 1)) * COSTS[data[i][j].code].toLong()
            }
        }
        return cost
    }

    override fun exec_part_2(data: Array<CharArray>): Long {
        exec_part_1(data)
        for (row in data) println(row)
        for (i in 1..<data.lastIndex) {
            for (j in 1..<data[0].lastIndex) {
                if (data[i][j] != '.') continue
                val up = if (data[i - 1][j] in "F|7") -1 else 0
                val left = if (data[i][j - 1] in "F-L") -1 else 0
                val bot = if (data[i + 1][j] in "J|L") -1 else 0
                val right = if (data[i][j + 1] in "7-J") -1 else 0
                val reachable = CON_TOP.and(up) or CON_LEFT.and(left) or CON_BOT.and(bot) or CON_RIGHT.and(right)
                val blocked = BLOCK_TOP.or(up) and BLOCK_LEFT.or(left) and BLOCK_BOT.or(bot) and BLOCK_RIGHT.or(right)
                println("$i,$j")
                println(CON_TO_TRACES[reachable and blocked].joinToString())
            }
        }
        return 0
    }

    override fun parseInput(lines: Array<String>): Array<CharArray> {
        val topBot = "#".repeat(lines[0].length + 2)
        return (listOf(topBot) + lines.map { "#$it#" } + listOf(topBot)).map { it.toCharArray() }.toTypedArray()
    }
}