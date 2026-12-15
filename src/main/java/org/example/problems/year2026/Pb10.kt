package org.example.problems.year2026

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue
import it.unimi.dsi.fastutil.ints.IntArrayList
import org.example.template.Template2
import org.example.utils.primitive.Unpack16U
import org.example.utils.primitive.Unpack8LowU
import org.example.template.scapping.utils.primitive.arrays.*
import org.example.utils.primitive.arrays.*
import org.example.utils.primitive.pack16
import org.example.utils.primitive.pack8
import java.util.*
import kotlin.math.max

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
            it.distToS + it.nbMoves
        })

        robots.add(State(0, startPos, startPos.maxOf { distances.get8(it) }))
        val seen = mutableMapOf<State, Int>()
        var maxQ = 0
        while (robots.isNotEmpty()) {
            val first = robots.poll()
            //seen[first] = first.nbMoves
            maxQ = max(maxQ, robots.size)
            val allHome = first.distToS == 0
            if (allHome) return first.nbMoves
            computeMove(grid, first, -1, 0, distances, seen)?.let { seen[it] = it.nbMoves; robots.add(it) }
            computeMove(grid, first, 0, -1, distances, seen)?.let { seen[it] = it.nbMoves; robots.add(it) }
            computeMove(grid, first, 1, 0, distances, seen)?.let { seen[it] = it.nbMoves; robots.add(it) }
            computeMove(grid, first, 0, 1, distances, seen)?.let { seen[it] = it.nbMoves; robots.add(it) }
        }
        return -1
    }

    private fun computeAllDistToS(grid: Array<CharArray>): Array<IntArray> {
        val r = Array(grid.size) { IntArray(grid[0].size) { -1 } }
        val queue = IntArrayFIFOQueue(2000)
        grid.forFilteredCells({ it == 'S' }, { i, j, _ ->
            queue.clear()
            queue.enqueue(i pack8 j)
            while (!queue.isEmpty) {
                val (cnt, coords) = Unpack16U(queue.dequeueInt())
                val (y, x) = Unpack8LowU(coords)
                r[y][x] = cnt
                grid.forNeighbors(y, x) { k, l, c ->
                    if (c in ".@" && r[k][l] == -1) queue.enqueue((cnt + 1) pack16 (k pack8 l))
                }
            }
        })
        return r
    }

    private fun computeMove(
        grid: Array<CharArray>,
        s: State,
        di: Int,
        dj: Int,
        dist: Array<IntArray>,
        seen: MutableMap<State, Int>
    ): State? {
        var moved = 0
        val nextPos = s.pos.copyOf()
        for ((idx, r) in s.pos.withIndex()) {
            val (i, j) = Unpack8LowU(r)
            if (grid[i + di][j + dj] == '#') continue
            moved++
            nextPos[idx] = (i + di) pack8 (j + dj)
        }

        val distToS = nextPos.maxOf { dist.get8(it) }
        val newS = State(s.nbMoves + 1, nextPos, distToS)
        // prune if no robot moved or if dist to S is growing
        return if (moved == 0 || (newS in seen && seen[newS]!! <= newS.nbMoves)) null else newS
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


    data class State(val nbMoves: Int, val pos: IntArray, val distToS: Int) {

        override fun toString(): String {
            return "moves:$nbMoves, $${pos.joinToString { "${Unpack8LowU(it)}" }} $distToS"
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