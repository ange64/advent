package org.example.problems.year2026

import it.unimi.dsi.fastutil.ints.IntArrayList
import org.example.template.Template2
import org.example.utils.primitive.Point
import org.example.utils.primitive.plot

class Pb11 : Template2<Array<Pb11.Op>, Long>(2026, 11, "TEUB") {

    private val sub = { a: Long, b: Long -> b - a }
    private val add = { a: Long, b: Long -> a + b }
    private val gt = { a: Long, b: Long -> a > b }
    private val lt = { a: Long, b: Long -> b > a }

    data class Op(
        val addVal: Long,
        val add: (a: Long, b: Long) -> Long,
        val condVal: Long,
        val cond: ((a: Long, b: Long) -> Boolean)
    )

    override fun exec_part_1(data: Array<Op>): Long {
        val list = mutableListOf<Long>()
        for (i in 400..500) {
            var acc = i.toLong()
            for (op in data) {
                if (op.cond(acc, op.condVal)) acc = op.add(acc, op.addVal)
            }
            list.add(acc)
        }
        // plot(list.mapIndexed {idx, v -> Point(idx, -v.toInt()).also { println(it) } }, scale = 3f)
        return 0
    }

    override fun exec_part_2(data: Array<Op>): Long {
        val transitions = IntArrayList(100)

        for (op in data) {
            for (i in transitions.indices) {

            }
        }
        return 0
    }

    //1538-(x+48\ )\ \cdot\ \left\{x<460\ 1,0\right\}
    override fun parseInput(lines: Array<String>): Array<Op> {
        toEquation(lines)
        val r = Array(lines.size) {
            val split = lines[it].split(" ")
            val acc = if (split[3][0] == '+') add else sub
            val accValue = if (split[2] == "acc") split[4].toLong() else split[2].toLong()
            val cond: (a: Long, b: Long) -> Boolean = when {
                split.size < 6 -> { _, _ -> true }
                split[7] == ">" -> if (split[6] == "acc") gt else lt
                else -> if (split[6] == "acc") lt else gt
            }
            val condVal = if (split.size > 5) if (split[6] == "acc") split[8].toLong() else split[6].toLong() else 0
            Op(accValue, acc, condVal, cond)
        }

        return r

    }


    private fun toEquation(lines: Array<String>) {
        var prevFunc = "x"
        for ((i, l) in lines.withIndex()) {
            val func = "f_{$i}(x)"
            var expr = "$func = "
            val split = l.drop(6).replace("acc", prevFunc).split(" if ")
            if (split.size > 1) {
                // expr += "${split[0]} \\cdot \\left\\{${split[1]}:1,0\\right\\}"
                expr += "\\left\\{${split[1]}:${split[0]},$prevFunc\\right\\}"
            } else {
                expr += split[0]
            }
            prevFunc = func
            println(expr)
        }
    }
}


