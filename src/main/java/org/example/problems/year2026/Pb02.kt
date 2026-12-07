package org.example.problems.year2026

import org.example.template.Template

class Pb02 : Template<String>(2026, 2, "Fulminating") {
    override fun exec_part_1(data: String?) {
        var r = data!!.map { "oygbvr".indexOf(it) }.fold(0) { acc, i -> acc + 1 + (i - (acc % 6) + 6) % 6 }
        println(r)
    }

    override fun exec_part_2(data: String?) {
        println(data!!.map { "oygbvr".indexOf(it) }.sortedBy { 6 - it }.fold(0) { acc, i -> acc + 1 + (i - (acc % 6) + 6) % 6})

    }

    override fun parseInput(lines: Array<out String>?): String {
        return lines?.get(0)!!
    }
}