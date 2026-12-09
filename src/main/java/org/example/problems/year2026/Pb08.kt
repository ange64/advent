package org.example.problems.year2026

import org.example.template.Template2
import kotlin.math.sqrt

class Pb08 : Template2<Data, String>(2026, 8, "seed") {
    override fun exec_part_1(data: Data): String {
        val s = simulate(data.seed, data.start - 1, data.len)
        return s
    }

    override fun exec_part_2(data: Data): String {
        val (seed, s, len) = data
        var index = s - 1 + 100000000000000
        var iter = 0
        do {
            val step = charNumToStepNum(1 + index, seed.length)
            val distFromStart = (index + 1) - (step.toLong() * (step - 1) / 2)
            if (distFromStart + len !in 0..step) break
            index = seed.length + step + (step - distFromStart - len)
        } while (iter++ >= 0)
        val result = simulate(seed, index, len)
        return if (iter % 2 == 1) result.reversed() else result
    }

    private fun charNumToStepNum(rank: Long, offset: Int): Int {
        return (sqrt((1 + 8 * (rank - offset)).toDouble()).toInt() + 1) / 2
    }

    private fun simulate(seed: String, start: Long, len: Int): String {
        val builder = StringBuilder(seed)
        var range = 0
        while (builder.length <= start + len + 1) {
            for (n in range * 2 downTo range) {
                builder.append(builder[n])
            }
            range++
        }
        return builder.substring(start.toInt(), (start + len).toInt())
    }


    override fun parseInput(lines: Array<out String>): Data {
        return Data(
            lines[0].substring(lines[0].indexOf(": ") + 2),
            lines[1].substring(lines[1].indexOf(": ") + 2).toLong(),
            lines[2].substring(lines[2].indexOf(": ") + 2).toInt(),
        )

    }


}

data class Data(val seed: String, val start: Long, val len: Int)