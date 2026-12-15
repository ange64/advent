package org.example.problems.year2026

import org.example.template.Template2
import org.example.utils.primitive.minMax

class Pb11 : Template2<Array<Pb11.Op>, Long>(2026, 11, "TEUB") {

    private val sub = { a: Long, b: Long -> b - a }
    private val add = { a: Long, b: Long -> a + b }
    private val gt = { a: Long, b: Long -> a > b }
    private val lt = { a: Long, b: Long -> b > a }
    private val nothing = { _: Long, _: Long -> true }

    data class Op(
        val operand: Long,
        val func: (a: Long, b: Long) -> Long,
        val threshold: Long,
        val cond: ((a: Long, b: Long) -> Boolean)
    )

    override fun exec_part_1(data: Array<Op>): Long {
        val list = mutableListOf<Long>()
        for (i in 400..500) {
            var acc = i.toLong()
            for (op in data) {
                if (op.cond(acc, op.threshold)) acc = op.func(acc, op.operand)
            }
            list.add(acc)
        }
        return 0
    }

    // 1 (-inf, 411], 2 in [412, 460], 1 in [461, +inf)  ->
    //  1 (-inf, 411], 2 in [412, 460], 1 in [461, +inf)
    override fun exec_part_2(data: Array<Op>): Long {
        val rev = data.reversed().toTypedArray()
        val gaps = toGaps(rev)
        var target = 2026L
        var crossings = 1
        for ((i, op) in rev.withIndex()) {
            val g = gaps[i]
            if (g == null) {
                target = if (op.func == add) target - op.operand else op.operand - target
            } else {
                val cross = when (g.type) {
                    ":" -> if (target < g.low || target > g.high) 0 else 1
                    "/" -> if (target in g.low..g.high) 2 else 1
                    "v" -> if (target >= g.high) 2 else if (target < g.low) 0 else 1
                    "^" -> if (target <= g.low) 2 else if (target > g.high) 0 else 1
                    else -> throw IllegalStateException("????")
                }
                println(cross)
            }
        }
        return 0
    }

    data class Range(val start: Long, val end: Long)

    data class Gap(val low: Long, val high: Long, val type: String)

    private fun toGaps(data: Array<Op>): Array<Gap?> {
        val gaps = arrayOfNulls<Gap>(data.size)
        for ((i, op) in data.withIndex()) {
            if (op.cond == nothing) continue
            val (oper, func, thres, cond) = op
            if (func == add) {
                val (min, max) = minMax(thres, thres + oper)
                if (oper > 0 && cond == gt || oper < 0 && cond == lt) {
                    gaps[i] = Gap(min, max, ":")
                } else {
                    gaps[i] = Gap(min, max, "/")
                }
            } else {
                val dir = if (cond == gt) "^" else "v"
                val (min, max) = minMax(thres, oper - thres)
                if (oper > thres * 2) {
                    gaps[i] = Gap(min, max, dir)
                } else {
                    gaps[i] = Gap(min, max, dir)
                }
            }
            println("$i ${gaps[i]}")
        }
        return gaps
    }

    //1538-(x+48\ )\ \cdot\ \left\{x<460\ 1,0\right\}
    override fun parseInput(lines: Array<String>): Array<Op> {
        toEquation(lines)
        val r = Array(lines.size) {
            val split = lines[it].split(" ")
            val acc = if (split[3][0] == '+') add else sub
            val accValue = if (split[2] == "acc") split[4].toLong() else split[2].toLong()
            val cond: (a: Long, b: Long) -> Boolean = when {
                split.size < 6 -> nothing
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
            //prevFunc = func
            println(expr)
        }
    }
}


