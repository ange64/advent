package org.example.problems.year2026

import org.example.template.Template
import kotlin.math.max
import kotlin.math.min

class Pb03 : Template<Array<CharArray>>(2026, 3, " Foggy Forest") {
    override fun exec_part_1(data: Array<CharArray>?) {
        val l = data!!.size
        var count = 0
        for (i in 0 until l - 1) {
            for (j in 0 until l - 1) {
                if (data[i][j] != '#') continue
                var k = 1
                while (k + i < l && k + j < l) {
                    if (data[i + k][j + k] == '#' && data[i][j + k] == '#' && data[i + k][j] == '#') count++
                    k++
                }
            }
        }
        println(count)
    }

    override fun exec_part_2(data: Array<CharArray>?) {
        val l = data!!.size
        var count = 0
        for (i in 0 until l - 1) {
            for (j in 0 until l - 1) {
                if (data[i][j] != '#') continue
                for (w in 1 until min(l - j, l - i)) {
                    for (h in 0..min(j, l - w - i - 1)) {
                        if (data[i + h][j + w] != '#') continue
                        if (data[i + h + w][j + w - h] != '#') continue
                        if (data[i + w][j - h] != '#') continue
                        count++
                    }
                }
            }
        }
        println(count)
    }

    override fun parseInput(lines: Array<out String>?): Array<CharArray> {
        return lines!!.map { it.toCharArray() }.toTypedArray()
    }

}