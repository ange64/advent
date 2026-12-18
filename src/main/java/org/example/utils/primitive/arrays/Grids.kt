package org.example.utils.primitive.arrays

import org.example.utils.primitive.Unpack16U
import org.example.utils.primitive.Unpack8LowU

inline fun <R> Array<CharArray>.neighbors(i: Int, j: Int, block: (i: Int, j: Int, c: Char) -> R) {
    block(i - 1, j, this[i - 1][j])
    block(i, j - 1, this[i][j - 1])
    block(i + 1, j, this[i + 1][j])
    block(i, j + 1, this[i][j + 1])
}


inline fun <R> Array<IntArray>.neighbors(i: Int, j: Int, block: (i: Int, j: Int, c: Int) -> R) {
    block(i - 1, j, this[i - 1][j])
    block(i, j - 1, this[i][j - 1])
    block(i + 1, j, this[i + 1][j])
    block(i, j + 1, this[i][j + 1])
}


inline fun <R, T> Array<Array<T>>.neighbors(i: Int, j: Int, block: (i: Int, j: Int, c: T) -> R) {
    block(i - 1, j, this[i - 1][j])
    block(i, j - 1, this[i][j - 1])
    block(i + 1, j, this[i + 1][j])
    block(i, j + 1, this[i][j + 1])
}

inline fun <R> Array<IntArray>.forCells(iPad: Int = 0, jPad: Int = 0, block: (i: Int, j: Int, c: Int) -> R) {
    for (n in iPad..<this.size - iPad) {
        for (m in jPad..<this[0].size - jPad) {
            block(n, m, this[n][m])
        }
    }
}


inline fun <R> Array<CharArray>.forCells(iPad: Int = 0, jPad: Int = 0, block: (i: Int, j: Int, c: Char) -> R) {
    for (n in iPad..<this.size - iPad) {
        for (m in jPad..<this[0].size - jPad) {
            block(n, m, this[n][m])
        }
    }
}

inline fun <R, T> Array<Array<T>>.forCells(iPad: Int = 0, jPad: Int = 0, block: (i: Int, j: Int, c: T) -> R) {
    for (n in iPad..<this.size - iPad) {
        for (m in jPad..<this[0].size - jPad) {
            block(n, m, this[n][m])
        }
    }
}


inline fun Array<IntArray>.forFilteredCells(
    predicate: (c: Int) -> Boolean,
    block: (i: Int, j: Int, c: Int) -> Unit
) {
    for (n in this.indices) {
        for (m in this[0].indices) {
            if (predicate(this[n][m])) block(n, m, this[n][m])
        }
    }
}

inline fun Array<CharArray>.forFilteredCells(
    predicate: (c: Char) -> Boolean,
    block: (i: Int, j: Int, c: Char) -> Unit
) {
    for (n in this.indices) {
        for (m in this[0].indices) {
            if (predicate(this[n][m])) block(n, m, this[n][m])
        }
    }
}


inline fun <R, T> Array<Array<T>>.forFilteredCells(
    filter: (i: Int, j: Int, c: T) -> Boolean,
    block: (i: Int, j: Int, c: T) -> R
) {
    for (n in this.indices) {
        for (m in this[0].indices) {
            if (filter(n, m, this[n][m])) block(n, m, this[n][m])
        }
    }
}


inline fun Array<CharArray>.forNeighbors(i: Int, j: Int, block: (i: Int, j: Int, c: Char) -> Unit) {
    block(i - 1, j, this[i - 1, j])
    block(i, j - 1, this[i, j - 1])
    block(i + 1, j, this[i + 1, j])
    block(i, j + 1, this[i, j + 1])
}


fun Array<CharArray>.left(i: Int, j: Int) = this[i][j - 1]
fun Array<CharArray>.right(i: Int, j: Int) = this[i][j + 1]
fun Array<CharArray>.down(i: Int, j: Int) = this[i + 1][j]
fun Array<CharArray>.top(i: Int, j: Int) = this[i - 1][j]

fun Array<IntArray>.left(i: Int, j: Int) = this[i][j - 1]
fun Array<IntArray>.right(i: Int, j: Int) = this[i][j + 1]
fun Array<IntArray>.down(i: Int, j: Int) = this[i + 1][j]
fun Array<IntArray>.top(i: Int, j: Int) = this[i - 1][j]


fun <T> Array<Array<T>>.left(i: Int, j: Int) = this[i][j - 1]
fun <T> Array<Array<T>>.right(i: Int, j: Int) = this[i][j + 1]
fun <T> Array<Array<T>>.down(i: Int, j: Int) = this[i + 1][j]
fun <T> Array<Array<T>>.top(i: Int, j: Int) = this[i - 1][j]


fun Array<CharArray>.get8(ij: Int): Char {
    val (i, j) = Unpack8LowU(ij)
    return this[i][j]
}


fun Array<IntArray>.get8(ij: Int): Int {
    val (i, j) = Unpack8LowU(ij)
    return this[i][j]
}

fun Array<IntArray>.get16(ij: Int): Int {
    val (i, j) = Unpack16U(ij)
    return this[i][j]
}

fun Array<CharArray>.get16(ij: Int): Char {
    val (i, j) = Unpack8LowU(ij)
    return this[i][j]
}


fun Array<CharArray>.set8(ij: Int, v: Char) {
    val (i, j) = Unpack8LowU(ij)
    this[i][j] = v
}


fun Array<IntArray>.set8(ij: Int, v: Int) {
    val (i, j) = Unpack8LowU(ij)
    this[i][j] = v
}


operator fun Array<CharArray>.get(i: Int, j: Int) = this[i][j]
operator fun Array<IntArray>.get(i: Int, j: Int) = this[i][j]
operator fun <T> Array<Array<T>>.get(i: Int, j: Int) = this[i][j]
operator fun Array<CharArray>.set(i: Int, j: Int, v: Char) {
    this[i][j] = v
}

operator fun Array<IntArray>.set(i: Int, j: Int, v: Int) {
    this[i][j] = v
}

operator fun <T> Array<Array<T>>.set(i: Int, j: Int, v: T) {
    this[i][j] = v
}

fun <T> Array<Array<T>>.flatIndex(i: Int, j: Int) = i * this.size + j
fun Array<IntArray>.flatIndex(i: Int, j: Int) = i * this.size + j
fun Array<CharArray>.flatIndex(i: Int, j: Int) = i * this.size + j


fun Array<IntArray>.print(mapper : (v: Int) -> String) {
    for (row in this) {
        println(row.joinToString { mapper(it) })
    }
}

fun Array<CharArray>.print(mapper : (v: Char) -> String) {
    for (row in this) {
        println(row.joinToString { mapper(it) })
    }
}

fun Array<CharArray>.print() {
    for (row in this) {
        println(row)
    }
}