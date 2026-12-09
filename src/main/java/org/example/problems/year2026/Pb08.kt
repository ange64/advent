package org.example.problems.year2026

import org.example.template.Template2
import java.util.*
import kotlin.collections.ArrayDeque
import kotlin.math.max

class Pb08 : Template2<Data, String>(2026, 8, "seed") {
    override fun exec_part_1(data: Data): String {
        println(data)
        val sb = StringBuilder(data.seed)
        val stack = Stack<Char>()
        var iter = 0
        while (sb.length < 2000) {
            //println(sb.toString().substring(sb.length - data.seed.length))
            for (i in iter..iter * 2) {
                stack.add(sb[i])
            }
            while (stack.isNotEmpty()) {
                sb.append(stack.pop())
            }
            iter++
        }
        return sb.toString().substring(data.start - 1, data.start + data.len - 1)
    }

    override fun exec_part_2(data: Data): String {
        println(data)
        val sb = StringBuilder(data.seed)
        val stack = Stack<Char>()
        var iter = 0
        while (sb.length <= 20_000_000) {
            //println(sb.toString().substring(sb.length - data.seed.length))
            for (i in iter..iter * 2) {
                stack.add(sb[i])
            }
            while (stack.isNotEmpty()) {
                sb.append(stack.pop())
            }
            stack.clear()
            iter++
        }

        val histo = mutableMapOf<String, Int>()
        for (i in 0..sb.length - data.len) {
            val sub = sb.substring(i, i + data.len)
            if (sub !in histo) histo[sub] = 1 else histo[sub] = histo[sub]!! + 1

        }
        return sb.toString().substring(data.start - 1, data.start + data.len - 1)
    }

    override fun parseInput(lines: Array<out String>): Data {
        return Data(
            lines[0].substring(lines[0].indexOf(": ") + 2),
            lines[1].substring(lines[1].indexOf(": ") + 2).toInt(),
            lines[2].substring(lines[2].indexOf(": ") + 2).toInt(),
        )
    }

}

data class Data(val seed: String, val start: Int, val len: Int)