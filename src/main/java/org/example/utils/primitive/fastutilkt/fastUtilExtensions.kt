package org.example.utils.primitive.fastutilkt

import it.unimi.dsi.fastutil.ints.IntArrayList
import it.unimi.dsi.fastutil.ints.IntList

inline fun IntList.forEachInt(action: (Int) -> Unit) {
    for (i in 0 until size) action(getInt(i))
}

inline fun IntList.forEachIndexedInt(action: (index: Int, value: Int) -> Unit) {
    for (i in 0 until size) action(i, getInt(i))
}


inline fun IntArrayList.forEachInt(action: (Int) -> Unit) {
    val e = this.elements()
    for (i in 0 until size) action(e[i])
}

inline fun IntArrayList.forEachIndexedInt(action: (index: Int, value: Int) -> Unit) {
    val e = this.elements()
    for (i in 0 until size) action(i, e[i])
}




