package org.example.problems.year2026

import org.example.template.Template2
import kotlin.math.sqrt

class Pb06 : Template2<Array<String>, Int>(2026, 6, "aaa") {

    override fun exec_part_1(data: Array<String>): Int {
        val graph = data.map { it.split('-', ',').map { it.toInt() } }
            .flatMap { r -> r.drop(1).flatMap { v -> listOf(r[0] to v, v to r[0]) } }
            .groupBy({ it.first }, { it.second })
        var curr = graph.keys.first { graph[it]!!.size == 2 } // corner
        var lastChildren = listOf<Int>()
        val distToCenter = sqrt(graph.size.toDouble()).toInt() / 2
        for (i in 0 until distToCenter) {
            val children = graph[curr]!!.filter { it !in lastChildren }
            lastChildren = children
            curr = graph[children[0]]!!.first { it != curr && it in graph[children[1]]!! }
        }
        return curr
    }


    private val one = listOf(47, 30)
    private val two = listOf(29, 59)
    private val three = listOf(56, 36)

    override fun exec_part_2(data: Array<String>): Int {
        val graph = data.map { it.split('-', ',').map { it.toInt() } }
            .flatMap { r -> r.drop(1).flatMap { v -> listOf(r[0] to v, v to r[0]) } }
            .groupBy({ it.first }, { it.second })
        val cx = IntArray(2027) { -1 }
        val cy = IntArray(2027) { -1 }
        val sLen = sqrt(graph.size.toDouble()).toInt()
        val start = graph.keys.first { graph[it]!!.size == 2 } // corner
        var currY = start
        var currX = start
        val grid = Array(sLen) { IntArray(sLen) }
        grid[0][0] = start
        cx[start] = 0
        cy[start] = 0
        for (i in 0..<sLen - 1) {
            val nextY = graph[currY]!!.first { cy[it] == -1 && graph[it]!!.size < 4 }
            cy[nextY] = cy[currY] + 1
            cx[nextY] = 0
            val nextX = graph[currX]!!.first { cx[it] == -1 && graph[it]!!.size < 4 }
            cx[nextX] = cx[currX] + 1
            cy[nextX] = 0
            currY = nextY
            currX = nextX
            grid[cy[nextY]][0] = nextY
            grid[0][cx[nextX]] = nextX
        }

        for (y in 1..<sLen) {
            for (x in 1..<sLen) {
                val top = grid[y - 1][x]
                val left = grid[y][x - 1]
                val diag = grid[y - 1][x - 1]
                grid[y][x] = graph[top]!!.first { it in graph[left]!! && it != diag }
                cx[grid[y][x]] = x
                cy[grid[y][x]] = y
            }
        }

        val dx = cx[2] - cx[1]
        val dy = cy[2] - cy[1]
        val dy21 = two[0] - one[0]
        val dx21 = two[1] - one[1]
        //check rotations
        val rotatedAcc = -dy21 == dx && dx21 == dy
        val rotatedCC = dy21 == dx && -dx21 == dy
        val rotated180 = dy21 == -dy && dx21 == -dx
        //check flips
        if (dx21 == dx) {
            if (dy21 == dy) {
                println("nothing")
            } else {
                println("y flipped")
            }
        } else {
            if (dy21 == dy) {
                println("x flipped")
            } else {
                println("both flipped")
                val dy = one[0] - cx[1]
                val dx = one[1] - cy[1]
                val x1 = cy[1] + dx
                val y1 = cx[1] + dy
                val x2 = cy[2] + dx
                val y2 = cx[2] + dy
                val x3 = cy[3] + dx
                val y3 = cx[3] + dy
                println("$y1, $x1")
                println("$y2, $x2")
                println("$y3, $x3")
                val rx = cy[2026] + dx
                val ry = cx[2026] + dy
                println("$ry, $rx")
            }
        }

        for (row in grid) {
            println(row.contentToString())
        }
        return 0
    }

    private fun Int.unPack() {
        println("${this shr 16} ${this and 0xFFFF}")
    }

    override fun parseInput(lines: Array<String>): Array<String> {
        return lines
    }
}