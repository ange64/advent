package org.example.problems.year2026

import org.example.template.Template2

class Pb11 : Template2<Array<Pb11.Op>, Long>(2026, 11, "TEUB") {

    data class Op(
        val addVal: Long,
        val add: (a: Long, b: Long) -> Long,
        val condVal: Long,
        val cond: ((a: Long, b: Long) -> Boolean)
    )

    override fun exec_part_1(data: Array<Op>): Long {
        var acc: Long = 2026
        for (op in data) {
            if (op.cond(acc, op.condVal)) acc = op.add(acc, op.addVal)
            println(acc)
        }
        return acc
    }

    override fun exec_part_2(data: Array<Op>): Long {
        //TODO("Not yet implemented")
        return 0
    }

    override fun parseInput(lines: Array<String>): Array<Op> {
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
}


