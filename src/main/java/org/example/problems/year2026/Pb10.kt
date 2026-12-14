package org.example.problems.year2026

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue
import it.unimi.dsi.fastutil.ints.IntArrayList
import org.example.template.Template2
import org.example.utils.primitive.Unpack16U
import org.example.utils.primitive.Unpack8LowU
import org.example.utils.primitive.arrays.*
import org.example.utils.primitive.pack16
import org.example.utils.primitive.pack8
import java.util.*

class Pb10 : Template2<List<Array<CharArray>>, Long>(2026, 10, "icy") {


    override fun exec_part_1(data: List<Array<CharArray>>): Long {
        var sum = 1L
        data.forEach { sum *= findPath(it) }
        return sum
    }

    private fun findPath(grid: Array<CharArray>): Long {
        var sum = 0L
        val queue = IntArrayFIFOQueue(2000)
        grid.forFilteredCells({ it == '@' }, { i, j, _ ->
            grid[i][j] = 'O'
            queue.clear()
            queue.enqueue(i pack8 j)
            while (!queue.isEmpty) {
                val (cnt, coords) = Unpack16U(queue.dequeueInt())
                val (y, x) = Unpack8LowU(coords)
                if (grid[y][x] == 'S') {
                    sum += cnt
                    break
                }
                grid[y][x] = 'X'
                grid.forNeighbors(y, x) { k, l, c ->
                    if (c in ".S") queue.enqueue((cnt + 1) pack16 (k pack8 l))
                }
            }
        })
        return sum
    }


    override fun exec_part_2(data: List<Array<CharArray>>): Long {
        var sum = 1L
        data.forEach {
            val temp = findBroadcastPath(it)
            println(temp)
            sum *= temp
        }
        return sum
    }

    private fun findBroadcastPath(grid: Array<CharArray>): Int {
        val temp = IntArrayList()
        grid.forCells { i, j, c -> if (c == '@') temp.add(i pack8 j) }
        val startPos = temp.toIntArray()!!
        temp.clear()
        grid.forCells { i, j, c -> if (c == 'S') temp.add(i pack8 j) }
        val shelters = temp.toIntArray()
        val distances = computeAllDistToS(grid)
        val robots = PriorityQueue(1000, compareBy<State> {
            it.nbMoves
        })

        robots.add(State(0, startPos, "none", startPos.sumOf { distances.get8(it) }, 0))
        val seen = mutableMapOf<State, Int>()
        var iter = 0
        while (robots.isNotEmpty()) {
            val first = robots.poll()
            printState(grid, startPos, first, shelters)
            println(iter++)
            val allHome = first.pos.all { grid.get8(it) == 'S' }
            if (allHome) return first.nbMoves
            replaceIfSmaller( computeMove(grid, first, -1, 0, distances), seen, robots)
            replaceIfSmaller( computeMove(grid, first, 0, -1, distances), seen, robots)
            replaceIfSmaller( computeMove(grid, first, 1, 0, distances), seen, robots)
            replaceIfSmaller( computeMove(grid, first, 0, 1, distances), seen, robots)
        }
        return -1
    }

    private fun replaceIfSmaller(
        s: State?, seen: MutableMap<State, Int>, robots: PriorityQueue<State>,
    ) {
        if (s == null) return
        if (s !in seen || seen[s]!! > s.distToS) {
            seen[s] = s.distToS
            robots.add(s)
        }
    }

    private fun computeAllDistToS(grid: Array<CharArray>): Array<IntArray> {
        val r = Array(grid.size) { IntArray(grid[0].size) }
        val queue = IntArrayFIFOQueue(2000)
        grid.forFilteredCells({ it == 'S' }, { i, j, _ ->
            queue.clear()
            queue.enqueue(1 pack16 i pack8 j)
            while (!queue.isEmpty) {
                val (cnt, coords) = Unpack16U(queue.dequeueInt())
                val (y, x) = Unpack8LowU(coords)
                r[y][x] = cnt
                grid.forNeighbors(y, x) { k, l, c ->
                    if (c in ".@" && r[k][l] == 0) queue.enqueue((cnt + 1) pack16 (k pack8 l))
                }
            }
        })
        return r
    }

    private fun computeMove(grid: Array<CharArray>, s: State, di: Int, dj: Int, dist: Array<IntArray>): State? {
        var moved = 0
        val nextPos = s.pos.copyOf()
        for ((idx, r) in s.pos.withIndex()) {
            val (i, j) = Unpack8LowU(r)
            if (grid[i + di][j + dj] == '#') continue
            moved++
            nextPos[idx] = (i + di) pack8 (j + dj)
        }
        val dir = when {
            di == -1 && dj == 0 -> "up"
            di == 0 && dj == -1 -> "left"
            di == 1 && dj == 0 -> "down"
            else -> "right"
        }
        return if (moved == 0) null else State(s.nbMoves + 1, nextPos, dir, nextPos.sumOf { dist.get8(it) }, moved)
    }

    private fun printState(grid: Array<CharArray>, start: IntArray, state: State, shelters: IntArray) {
        for (idx in start.indices) {
            grid.set8(start[idx], 'O')
            grid.set8(state.pos[idx], '@')
        }

        println()
        println("$state totalDist:${state.distToS}")
        for (row in grid) println(row)
        for (idx in start.indices) {
            grid.set8(start[idx], '@')
            grid.set8(state.pos[idx], '.')
            grid.set8(shelters[idx], 'S')
        }
    }

    override fun parseInput(lines: Array<String>): List<Array<CharArray>> {
        return lines.fold(mutableListOf()) { acc: MutableList<MutableList<CharArray>>, s: String ->
            if (acc.isEmpty()) acc.add(mutableListOf(s.toCharArray()))
            else if (s.isBlank()) acc.add(mutableListOf())
            else acc.last().add(s.toCharArray())
            acc
        }.map { it.toTypedArray() }
    }


    data class State(val nbMoves: Int, val pos: IntArray, val dir: String, val distToS: Int, val nbMoved : Int) {

        override fun toString(): String {
            return "moves:$nbMoves,  $${pos.joinToString { "${Unpack8LowU(it)}" }} $dir $distToS"
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is State) return false
            return pos.contentEquals(other.pos)
        }

        override fun hashCode(): Int {
            //var result = nbMoves
            return pos.contentHashCode()
        }

    }


}