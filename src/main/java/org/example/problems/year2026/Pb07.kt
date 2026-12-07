package org.example.problems.year2026

import org.example.template.Template2
import java.util.Stack
import kotlin.io.path.fileVisitor

class Pb07 : Template2<MutableMap<String, Op>, Point>(2026, 7, "lava") {
    override fun exec_part_1(data: MutableMap<String, Op>): Point {
        val reverse = data.map { it.value to it.key }.toMap()
        val values = mutableMapOf<String, Point>()
        val stack = Stack<String>()
        stack.push("SHOVEL")
        while (!stack.isEmpty()) {
            val op = data[stack.peek()]!!
            val name = reverse[op]!!
            when (op) {
                is Abs -> values[name] = Point(op.x, op.y)
                is Bet -> {
                    if (op.first !in values) stack.push(op.first)
                    if (op.second !in values) stack.push(op.second)
                    if (op.first in values && op.second in values) {
                        val midX = values[op.second]!!.x + values[op.first]!!.x
                        val midY = values[op.second]!!.y + values[op.first]!!.y
                        values[name] = Point(midX / 2, midY / 2)
                    }
                }

                is Rel -> {
                    if (op.from !in values) stack.push(op.from)
                    else values[name] = Point(values[op.from]!!.x + op.x, values[op.from]!!.y + op.y)
                }

                is Ext -> {
                    println("aaa")
                }
            }
            if (name in values) stack.pop()
        }
        return values["SHOVEL"]!!
    }

    val sentinel = Point(-1, -1)
    override fun exec_part_2(data: MutableMap<String, Op>): Point {
        val newEntries = mutableListOf<Pair<String, Op>>()
        for ((n, d) in data) {
            if (d is Bet) {
                if (d.second !in data) newEntries.add(d.second to Ext(n, d.first))
                if (d.first !in data) newEntries.add(d.first to Ext(n, d.second))
            } else if (d is Rel && d.from !in data) {
                newEntries.add(d.from to Rel(d.from, -d.x, -d.y))
            }
        }
        data.putAll(newEntries)
        val reverse = data.map { it.value to it.key }.groupBy( { it.first }, {it.second}).toMap()
        while (true) {

            break
        }
        val values = mutableMapOf<String, Point>()
        var left = data.size
        while (true) {
            var loop = true
            for ((k, v) in data) {
                if (k in values) continue
                when (v) {
                    is Abs -> {
                        values[k] = Point(v.x, v.y)
                        loop = false
                    }
                    is Bet -> {
                        if (v.first !in values || v.second !in values) continue
                        val midX = (values[v.second]!!.x + values[v.first]!!.x) / 2
                        val midY = (values[v.second]!!.y + values[v.first]!!.y) / 2
                        values[k] = Point(midX, midY)
                        loop = false
                    }

                    is Ext -> {
                        if (v.mid !in values || v.other !in values) continue
                        val midX = 2 * values[v.mid]!!.x - values[v.other]!!.x
                        val midY = 2 * values[v.mid]!!.y - values[v.other]!!.y
                        values[k] = Point(midX, midY)
                        loop = false
                    }

                    is Rel -> {
                        if (v.from !in values) continue
                        values[k] = Point(values[v.from]!!.x + v.x, values[v.from]!!.y + v.y)
                        loop = false
                    }
                }
            }
            if (loop) break
        }

        return values["X"] ?: Point(-1, -1)
    }

    override fun parseInput(lines: Array<out String>): MutableMap<String, Op> {
        return lines.map { it.split(' ', ',') }.map {
            it[0] to when (it[it.lastIndex - 1]) {
                "from" -> Rel(it.last(), it[2].toInt(), it[3].toInt())
                "and" -> Bet(it[3], it.last())
                else -> Abs(it[3].toInt(), it[4].toInt())
            }
        }.toMap().toMutableMap()
    }
}

sealed interface Op

data class Rel(val from: String, val x: Int, val y: Int) : Op
data class Abs(val x: Int, val y: Int) : Op
data class Bet(val first: String, val second: String) : Op
data class Ext(val mid: String, val other: String) : Op

data class Point(val x: Int, val y: Int)