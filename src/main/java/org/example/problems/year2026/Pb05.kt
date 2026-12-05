package org.example.problems.year2026

import org.example.template.Template

class Pb05 : Template<Array<String>>(2026, 5, "uwwu") {

    private var maxPress = 3
    private lateinit var ops: Array<String>
    private val dp = mutableMapOf<Int, Int>()

    override fun exec_part_1(data: Array<String>) {
        maxPress = 3
        ops = data
        dp.clear()
        //dp.fill(0)
        explore(0, 0)
        //println(dp.indices.filter { dp[it] > 0 }.sum())
        //printlnq(dp.contentToString())
    }


    private fun explore(press: Int, curr: Int) {
        if (curr >= 10_000 || curr in dp && dp[curr]!! <= press) return
        dp[curr] = press
        if (press == maxPress) return
        for (op in ops) {
            val r = when (op[1]) {
                '*' -> curr * (op[2] - '0')
                '/' -> curr / (op[2] - '0')
                'a' -> curr * 10 + (op[2] - '0')
                'o' -> octal(curr)
                'b' -> curr / 10
                else -> curr.toString().replace(op[1], op[4]).toInt()
            }
            explore(press + 1, r)
        }
    }

    private fun octal(v: Int): Int {
        var r = 0
        var c = v
        var pow = 1
        while (c > 0) {
            val rem = c and 0b111
            c = c shr 3
            r += pow * rem
            pow *= 10
        }
        return r
    }


    override fun exec_part_2(data: Array<String>) {
        maxPress = 1_000_000_000
        ops = data
        dp.clear()
        explore(0,0)
        println(dp)
        println(dp.keys.sum())
    }

    override fun parseInput(lines: Array<out String>?): Array<String> {
        return lines!![0].split(' ')
            .map { if (it.length == 3) "[a${it[1]}]" else it }
            .toTypedArray()
    }
}

