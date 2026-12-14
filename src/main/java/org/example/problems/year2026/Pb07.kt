package org.example.problems.year2026

import org.example.template.*
import org.example.utils.primitive.Point
import org.example.utils.primitive.analyze
import java.util.*

class Pb07 : Template2<MutableMap<String, List<Op>>, Point>(2026, 7, "lava") {


    lateinit var preCompute: MutableMap<String, Point>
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
        preCompute = values
        return values["SHOVEL"] ?: Point(-1, -1)
    }

    lateinit var equations: List<Eq>
    override fun exec_part_2(data: MutableMap<String, List<Op>>): Point {
        val names = equations.flatMap { it.operands() }.distinct()
        val nameIdx = buildMap {
            var i = 0
            names.forEach { put(it, i++) }
        }
        val size = names.size
        val eqIdx = buildMap {
            var i = 0
            equations.forEach { put(it, i++) }
        }
        val vecX = IntArray(size)
        val vecY = IntArray(size)
        val mat = Array(size) { IntArray(size) }
        for (eq in equations) {
            val eqi = eqIdx[eq]!!
            when (eq) {
                is One -> {
                    mat[eqi][nameIdx[eq.a]!!] = 1
                    vecX[eqi] = eq.x
                    vecY[eqi] = eq.y
                }

                is Two -> {
                    mat[eqi][nameIdx[eq.a]!!] = 1
                    mat[eqi][nameIdx[eq.b]!!] = -1
                    vecX[eqi] = eq.x
                    vecY[eqi] = eq.y
                }

                is Three -> {
                    mat[eqi][nameIdx[eq.a]!!] = 2
                    mat[eqi][nameIdx[eq.b]!!] = -1
                    mat[eqi][nameIdx[eq.c]!!] = -1
                }
            }
        }

        val tx = analyze(mat, vecX)
        val ty = analyze(mat, vecY)

        val xsc = tx.determined
        val ysc = ty.determined
        for ((i, k) in xsc) {
            println("${names[i]} (${k.toInt()}, ${ysc[i]!!.toInt()})")
        }

        for (i in tx.free) {
            //println("${names[i]})")
        }

        for (i in tx.dependent) {
            println("${names[i.key]})")
        }
        return Point(-1, -1)
    }

    override fun parseInput(lines: Array<String>): MutableMap<String, List<Op>> {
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
        equations = lines.map { it.split(' ', ',') }.map {
            when (it[it.lastIndex - 1]) {
                "and" -> Three(it[0], it[3], it[5])
                "from" -> Two(it[0], it[5], it[2].toInt(), it[3].toInt())
                else -> One(it[0], it[3].toInt(), it[4].toInt())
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


sealed interface Eq {
    fun operands(): List<String>
}

data class Three(val a: String, val b: String, val c: String) : Eq {
    override fun operands() = listOf(a, b, c)
}

data class Two(val a: String, val b: String, val x: Int, val y: Int) : Eq {
    override fun operands() = listOf(a, b)
}

data class One(val a: String, val x: Int, val y: Int) : Eq {
    override fun operands() = listOf(a)
}