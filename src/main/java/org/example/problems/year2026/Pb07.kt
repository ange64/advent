package org.example.problems.year2026

import org.example.template.Point
import org.example.template.Template2
import org.example.template.plot
import java.util.*

class Pb07 : Template2<MutableMap<String, List<Op>>, Point>(2026, 7, "lava") {

    override fun exec_part_1(data: MutableMap<String, List<Op>>): Point {
        var temp = data.keys.associateWith { data[it]!!.filter { it !is Ext } }
        val reverse = temp.flatMap { (k, v) -> v.flatMap { listOf(it to k) } }.groupBy({ it.first }, { it.second })
        val values = mutableMapOf<String, Point>()
        val stack = Stack<String>()
        stack.push("SHOVEL")
        while (!stack.isEmpty()) {
            val ops = temp[stack.peek()]!!
            for (op in ops) {
                for (name in reverse[op]!!) {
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
                            if (op.from !in values) {
                                stack.push(op.from)
                            } else values[name] = Point(values[op.from]!!.x + op.x, values[op.from]!!.y + op.y)
                        }

                        else -> println("a")
                    }
                    if (name in values) {
                        stack.pop()
                    }
                }
            }

        }
        return values["SHOVEL"]!!
    }

    val sentinel = Point(-1, -1)
    override fun exec_part_2(data: MutableMap<String, List<Op>>): Point {
        val reverse = data.flatMap { (k, v) -> v.flatMap { listOf(it to k) } }.groupBy({ it.first }, { it.second })
        val paths = mutableListOf<List<String>>()
        val seen2 = mutableSetOf<String>()
        while (true) {
            val path = mutableListOf<String>()
            val start = data.keys.firstOrNull { it !in seen2 }
            if (start == null) break
            val stack = Stack<String>()
            stack.add(start)
            while (stack.isNotEmpty()) {
                val top = stack.pop()
                path.add(top)
                seen2.add(top)
                val children = data[top]!!.mapNotNull { reverse[it] }.flatten().filter { it !in seen2 }
                seen2.addAll(children)
                stack.addAll(children)
            }
            paths.add(path)
        }
        val collapsed = paths.map { it to it.flatMap { data[it]!! }.distinct() }
        val vals = mutableMapOf<String, Point>()
        var lop = true
        while (lop) {
            lop = false
            for (entry in collapsed) {
                if (entry.first.all { it in vals }) continue
                for (op in entry.second) {
                    var p: Point? = null
                    when (op) {
                        is Abs -> p = Point(op.x, op.y)
                        is Bet -> if (op.first in vals && op.second in vals) {
                            val midX = (vals[op.second]!!.x + vals[op.first]!!.x) / 2
                            val midY = (vals[op.second]!!.y + vals[op.first]!!.y) / 2
                            p = Point(midX, midY)
                        }

                        is Ext -> Unit
                        is Rel -> if (op.from in vals) {
                            p = Point(vals[op.from]!!.x + op.x, vals[op.from]!!.y + op.y)
                        }
                    }
                    if (p != null) {
                        lop = true
                        entry.first.forEach { vals[it] = p }
                    }
                }
            }
        }


        val yToX = vals.values.distinct().groupBy( { it.y }, { Point(it.x, it.y) }).filter { it.value.size >= 2 }
        val xToY = vals.values.distinct().groupBy( { it.x}, { Point(it.x, it.y) }).filter { it.value.size >= 2 }
        if (vals.size > 100) {
            plot(yToX.values.flatten() + xToY.values.flatten(), scale =  0.5f)
        }
        return vals["X"] ?: Point(-1, -1)
    }

    override fun parseInput(lines: Array<out String>): MutableMap<String, List<Op>> {
        println(lines.size)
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

sealed interface Op

data class Rel(val from: String, val x: Int, val y: Int) : Op
data class Abs(val x: Int, val y: Int) : Op
data class Bet(val first: String, val second: String) : Op
data class Ext(val mid: String, val other: String) : Op
