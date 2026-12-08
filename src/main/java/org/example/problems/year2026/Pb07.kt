package org.example.problems.year2026

import org.example.template.Point
import org.example.template.Template2
import org.example.template.solveExact
import java.util.*

class Pb07 : Template2<MutableMap<String, List<Op>>, Point>(2026, 7, "lava") {

    override fun exec_part_1(data: MutableMap<String, List<Op>>): Point {
        val reverse = data.flatMap { (k, v) -> v.flatMap { listOf(it to k) } }.groupBy({ it.first }, { it.second })
        val values = mutableMapOf<String, Point>()
        val stack = Stack<String>()
        stack.push("SHOVEL")
        while (!stack.isEmpty()) {
            val ops = data[stack.peek()]
            if (ops == null) {
                stack.pop()
                continue
            }
            for (op in ops) {
                for (name in reverse[op]!!) {
                    if (name !in values) {
                        when (op) {
                            is Abs -> values[name] = Point(op.x, op.y)
                            is Bet -> {
                                if (op.first !in values) stack.push(op.first)
                                if (op.second !in values) stack.push(op.second)
                                if (op.first in values && op.second in values) {
                                    val midX = values[op.second]!!.x + values[op.first]!!.x
                                    val midY = values[op.second]!!.y + values[op.first]!!.y
                                    if (midY % 2 == 1 || midX % 2 == 1) println("aaaaaa")
                                    values[name] = Point(midX / 2, midY / 2)
                                }
                            }

                            is Rel -> {
                                if (op.from !in values) {
                                    stack.push(op.from)
                                } else values[name] = Point(values[op.from]!!.x + op.x, values[op.from]!!.y + op.y)
                            }
                        }
                    }

                    if (name in values) {
                        stack.pop()
                    }
                }
            }
        }
        return values["SHOVEL"] ?: Point(-1, -1)
    }

    lateinit var lines: Array<String>
    override fun exec_part_2(data: MutableMap<String, List<Op>>): Point {
        val names = data.flatMap { (k, v) -> listOf(k) + v.flatMap { it.toRegs() } }.distinct()
        val nameIdx = buildMap {
            var i = 0
            names.forEach { put(it, i++) }
        }
        val size = names.size
        val ops = data.flatMap { (k, v) -> v.flatMap { listOf(k to it) } }
        val opIdx = buildMap {
            var i = 0
            ops.forEach { put(it.second, i++) }
        }
        val vecX = IntArray(size)
        val vecY = IntArray(size)
        val mat = Array(size) { IntArray(size) }
        for (pair in ops) {
            val (target, op) = pair
            val tIdx = nameIdx[target]!!
            val opIdx = opIdx[op]!!
            when (op) {
                is Abs -> { // A == Constant
                    vecX[opIdx] = op.x
                    vecY[opIdx] = op.y
                    mat[opIdx][tIdx] = 1
                }

                is Bet -> { // A = (B + C) / 2 ->   2A = B + C -> 2A - B - C == 0
                    val fIdx = nameIdx[op.first]!!
                    val sIdx = nameIdx[op.second]!!
                    mat[opIdx][tIdx] = 2
                    mat[opIdx][fIdx] = -1
                    mat[opIdx][sIdx] = -1
                }

                is Rel -> { // A - B == Constant
                    mat[opIdx][tIdx] = 1
                    mat[opIdx][nameIdx[op.from]!!] = -1
                    vecX[opIdx] = op.x
                    vecY[opIdx] = op.y
                }
            }
        }

        val xs = solveExact(mat, vecX)
        val ys = solveExact(mat, vecY)

        nameIdx.forEach { (t, u) -> println("$t : (${xs[u].toInt()} ,${ys[u].toInt()}) ") }
        println(Point(xs[nameIdx["RQV"] ?: 0].toInt(), ys[nameIdx["RQV"] ?: 0].toInt()))
        println(Point(xs[nameIdx["WS"] ?: 0].toInt(), ys[nameIdx["WS"] ?: 0].toInt()))
        return Point(xs[nameIdx["X"] ?: 0].toInt(), ys[nameIdx["X"] ?: 0].toInt())
    }

    override fun parseInput(lines: Array<String>): MutableMap<String, List<Op>> {
        this.lines = lines
        val temp = lines.map { it.split(' ', ',') }.map {
            when (it[it.lastIndex - 1]) {
                "from" -> listOf(
                    it[0] to Rel(it.last(), it[2].toInt(), it[3].toInt()),
                )

                "and" -> listOf(
                    it[0] to Bet(it[3], it[5])
                )

                else -> listOf(it[0] to Abs(it[3].toInt(), it[4].toInt()))
            }
        }
        return temp.flatten().groupBy({ it.first }, { it.second }).toMutableMap()
    }
}

sealed interface Op {
    fun toRegs(): List<String>
    fun toPairs(t: String): List<Pair<String, String>>
}

data class Rel(val from: String, val x: Int, val y: Int) : Op {
    override fun toRegs(): List<String> = listOf(from)
    override fun toPairs(t: String) = listOf(t to from, from to t)
}

data class Abs(val x: Int, val y: Int) : Op {
    override fun toRegs(): List<String> = listOf()
    override fun toPairs(t: String) = listOf(t to t)
}

data class Bet(val first: String, val second: String) : Op {
    override fun toRegs(): List<String> = listOf(first, second)
    override fun toPairs(t: String) = listOf(t to t, first to t, t to first, second to t, t to second)
}
