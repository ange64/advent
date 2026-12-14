package org.example.problems.year2026

import org.example.template.Template2
import org.example.utils.primitive.Point
import org.example.utils.primitive.plot

class Pb11 : Template2<Array<Pb11.Op>, Long>(2026, 11, "TEUB") {

    // acc = ( 3937 - ((1538 - x) + 513)) + -359
    // acc = 3937 + x - 1538  -513 + -359
    // y = x + 1527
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
        plot(list.mapIndexed {idx, v -> Point(idx, -v.toInt()).also { println(it) } }, scale = 3f)
        return 0
    }

    override fun exec_part_2(data: Array<Op>): Long {
        return 0
    }
    //1538-(x+48\ )\ \cdot\ \left\{x<460\ 1,0\right\}
    override fun parseInput(lines: Array<String>): Array<Op> {
        toEquation(lines)
        val r = Array(lines.size) {
            val split = lines[it].split(" ")
            val acc = if (split[3][0] == '+') { a: Long, b: Long -> a + b } else { a: Long, b: Long -> b - a }
            val accValue = if (split[2] == "acc") split[4].toLong() else split[2].toLong()
            val cond: (a: Long, b: Long) -> Boolean = when {
                split.size < 6 -> { _, _ -> true }
                split[7] == ">" -> if (split[6] == "acc") { a: Long, b: Long -> a > b } else { a: Long, b: Long -> b > a }
                else -> if (split[6] == "acc") { a: Long, b: Long -> b > a } else { a: Long, b: Long -> a > b }
            }
            val condVal = if (split.size > 5) if (split[6] == "acc") split[8].toLong() else split[6].toLong() else 0
            Op(accValue, acc, condVal, cond)
        }
        return r
    }

    private fun toEquation(lines: Array<String>) {
        var prevFunc = "x"
        for ((i,l) in lines.withIndex()) {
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


