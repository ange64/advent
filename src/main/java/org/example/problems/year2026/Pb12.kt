package org.example.problems.year2026

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue
import org.example.template.Template2
import org.example.utils.primitive.*

data class Schema(val r: Array<CharArray>, val m: Array<CharArray>)

class Pb12 : Template2<Map<Char, Schema>, Long>(2026, 12, "caca") {

    var size: Int = 0
    val queue = IntArrayFIFOQueue(1000)

    override fun exec_part_1(data: Map<Char, Schema>): Long {
        for (key in data.keys) {
            println(key)
            println(toGraph(data[key]!!.m).contentToString())
        }
        return 0L
    }

    private fun expandMundane(data: Map<Char, Schema>, room: Char): Array<CharArray> {
        val result = Array(size * size) { CharArray(size * size) }
        val r = data[room]!!.r
        for (i in 0..<size) {
            for (j in 0..<size) {
                val c = r[i][j]
                val m = data[c]!!.m
                val l = j * size
                for (k in 0..<size) {
                    System.arraycopy(m[k], 0, result[k + i * size], l, size)
                }
            }
        }
        return result
    }

    /**
     * 0 = dist(l,u)
     * 1 = dist(l,r)
     * 2 = dist(l,d)
     * 3 = dist(u,r)
     * 4 = dist(u,d)
     * 5 = dist(d,r)
     */
    private fun toGraph(grid: Array<CharArray>): IntArray {
        val left = (size / 2) pack4 0
        val down = (size - 1) pack4 (size / 2)
        val right = (size / 2) pack4 (size - 1)
        val top = 0 pack4 (size / 2)
        val rLeft = distToExits(grid, left, top, right, down)
        val rTop = distToExits(grid, top, -1, right, down)
        val rDown = distToExits(grid, down, -1, right, -1)
        return intArrayOf(rLeft[0], rLeft[1], rLeft[2], rTop[1], rLeft[2], rDown[1])
    }

    private fun distToExits(grid: Array<CharArray>, start: Int, e1: Int, e2: Int, e3: Int): IntArray {
        val seen = BooleanArray(256)
        fun addIf(i: Int, j: Int, d: Int) {
            if (grid[i][j] == '#') return
            val temp = i pack4 (j)
            if (!seen[temp]) {
                seen[temp] = true
                queue.enqueue(d pack8 temp)
            }
        }

        val res = IntArray(3)
        queue.clear()
        queue.enqueue(start)
        while (!queue.isEmpty) {
            val (d, curr) = Unpack8LowU(queue.dequeueInt())
            when (curr) {
                e1 -> res[0] = d
                e2 -> res[1] = d
                e3 -> res[2] = d
                else -> {
                    val (i, j) = Unpack4U(curr)
                    if (j > 0) addIf(i, j - 1, d + 1)
                    if (j < size - 1) addIf(i, j + 1, d + 1)
                    if (i > 0) addIf(i - 1, j, d + 1)
                    if (i < size - 1) addIf(i + 1, j, d + 1)
                }
            }
        }
        return res
    }


    override fun exec_part_2(data: Map<Char, Schema>): Long {
        return 0L
    }

    override fun parseInput(lines: Array<String>): Map<Char, Schema> {
        val a = lines.indices.first { lines[it].isNotBlank() && lines[it][0] == '#' }
        val b = lines.indices.first { it > a && lines[it].isBlank() }
        val gridHeight = b - a
        this.size = gridHeight
        var i = 0

        val result = mutableMapOf<Char, Schema>()
        while (true) {
            while (i < lines.size && (lines[i].length < 8 || lines[i][8] != ':')) i++
            if (i == lines.size) break
            val k = lines[i][6]
            i += 2
            val r = Array(gridHeight) { lines[i + it].toCharArray() }
            i += gridHeight + 1
            val m = Array(gridHeight) { lines[i + it].toCharArray() }
            result[k] = Schema(r, m)
        }
        return result
    }
}