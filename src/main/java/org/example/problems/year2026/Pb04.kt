package org.example.problems.year2026

import org.example.template.Template
import kotlin.math.max
import kotlin.math.min

class Pb04 : Template<Array<String>>(2026, 4, " Foggy Forest") {

    override fun exec_part_1(data: Array<String>?) {
        var score = 0
        for (str in data!!) {
            var mod = 1
            var i = 0
            while (i < str.length && mod <= str.length) {
                if (str[i] == '?') { i++; continue }
                var j = i + mod;
                while (j < str.length && (str[j] == str[i] || str[j] == '?')) j += mod
                if (j >= str.length) { i++; continue }
                mod++
                i = 0
            }
            score += mod
        }
        println(score)
    }


    override fun exec_part_2(data: Array<String>?) {
        var s = data!!.fold("") {acc: String, s: String ->  acc + s}
        println(s)
        exec_part_1(arrayOf(s))
    }

    override fun parseInput(lines: Array<out String>?): Array<String> {
        return lines!!.map { it }.toTypedArray()
    }


}