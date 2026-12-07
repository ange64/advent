package org.example.problems.year2016

import org.example.template.Template
import org.example.template.Utils
import org.example.template.primitive.StringUtils
import org.example.template.primitive.arrays.GridUtils

class Pb22 : Template<Array<Pb22.Entry>>(2016, 22, "Grid computing") {
    override fun exec_part_1(data: Array<Entry>) {
        var count = 0;

        for (i in data.indices) {

            for (j in data.indices) {
                if (i == j) continue
                val a = data[i]
                val b = data[j]
                if (a.u != 0 && a.u <= b.a) count++
            }
        }

        println(count)
    }

    override fun exec_part_2(data: Array<Entry>) {
        val grid = Array(25) { IntArray(37)}
        var minSize = 10000
        for (d in data) {
            if (d.s < minSize)  minSize = d.s
            grid[d.y][d.x] = (d.u shl 16) or d.s
        }
        println("minSize $minSize")
        for (d in data) {
            if (d.u == 0) println(d)
            if (d.u > minSize) println(d)
        }

        Utils.print2dArray(grid, " ", 4) {
            "${it shr 16}"
        }
        println(62 + (35 * 5) + 1)
    }

    override fun parseInput(lines: Array<out String>): Array<Entry> {
        val result = Array((lines.size - 2).coerceAtLeast(0)) { Entry.DEFAULT }
        val nums = IntArray(6);
        var i = 0;
        for (l in lines) {
            if (!l.startsWith("/")) continue
            StringUtils.extractInts(l, nums)
            val entry = Entry(nums[0], nums[1], nums[2], nums[3], nums[4], nums[5])
            //println(entry)
            result[i++] = entry
        }
        return result
    }

    data class Entry(val x: Int, val y: Int, val s: Int, val u: Int, val a: Int, val p: Int) {
        companion object {
            val DEFAULT = Entry(0, 0, 0, 0, 0, 0);
        }
    }
}