package org.example.problems.year2026

import org.example.template.Template2

const val T = 0b1000 //top
const val L = 0b0100 //left
const val B = 0b0010 //bottom
const val R = 0b0001 // right

private val COSTS = IntArray(128).apply {
    this['|'.code] = 2
    this['_'.code] = 3
    this['F'.code] = 5
    this['7'.code] = 7
    this['L'.code] = 11
    this['J'.code] = 13
}

private val TO = IntArray(128).apply {
    this['|'.code] = T.or(B)
    this['_'.code] = L.or(R)
    this['F'.code] = L.or(T)
    this['7'.code] = R.or(T)
    this['L'.code] = B.or(L)
    this['J'.code] = B.or(R)
    this['.'.code] = 0b1111

}

private val TRACE = IntArray(128).apply {
    this[T.or(B)] = '|'.code
    this[L.or(R)] = '_'.code
    this[R.or(B)] = 'F'.code
    this[L.or(B)] = '7'.code
    this[T.or(R)] = 'L'.code
    this[T.or(L)] = 'J'.code
    this[0b1111] = '.'.code
    this[0] = '#'.code
}

class Pb09 : Template2<Array<CharArray>, Int>(2026, 9, "grid") {
    override fun exec_part_1(data: Array<CharArray>): Int {
        for (row in data) println(row)
        var loop = true
        while (loop) {
            loop = false
            for (i in 1..<data.lastIndex) {
                for (j in 1..<data[0].lastIndex) {
                    if (data[i][j] != '.') continue
                    val t = data[i - 1][j].code
                    val l = data[i][j - 1].code
                    val b = data[i + 1][j].code
                    val r = data[i][j + 1].code
                    val paths = (TO[t] and T) or (TO[l] and L) or (TO[b] and B) or (TO[r] and R)
                    if (TRACE[paths] == 0) continue // too many degree of freedom
                    loop = true
                    data[i][j] = TRACE[paths].toChar()
                }
            }
            for (row in data) println(row)
        }
        return 0
    }


    override fun exec_part_2(data: Array<CharArray>): Int {
        return 0
    }

    override fun parseInput(lines: Array<String>): Array<CharArray> {
        val topBot = "#".repeat(lines[0].length + 2)
        return (listOf(topBot) + lines.map { "#$it#" } + listOf(topBot)).map { it.toCharArray() }.toTypedArray()
    }

}