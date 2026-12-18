package org.example.utils.primitive

fun Boolean.asBit() = if (this) 1 else 0

infix fun Int.pack4(other: Int) = ((this and 0xF) shl 4) or (other and 0xF)
infix fun Int.pack8(other: Int) = ((this and 0xFF) shl 8) or (other and 0xFF)
infix fun Int.pack16(other: Int) = ((this and 0xFFFF) shl 16) or (other and 0xFFFF)

private const val H8 = 0x80808080.toInt()   // top bit of each byte
private const val L8 = 0x7F7F7F7F           // the other 7 bits of each byte
private const val H16 = 0x80008000.toInt()   // top bit of each 16-bit half
private const val L16 = 0x7FFF7FFF

// lane-wise add, each byte wraps around on its own
infix fun Int.add8bit(other: Int): Int =
    ((this and L8) + (other and L8)) xor ((this xor other) and H8)

// lane-wise subtract
infix fun Int.sub8bit(other: Int): Int =
    ((this or H8) - (other and H8.inv())) xor ((this xor other.inv()) and H8)


// ints


@JvmInline
value class Unpack4U(private val v: Int) {
    operator fun component2(): Int = (v) and 0xF
    operator fun component1(): Int = (v shr 4) and 0xF
    override fun toString() = "(${component1()},${component2()})"
}

@JvmInline
value class Unpack8(private val v: Int) {
    operator fun component4(): Int = v.toByte().toInt()
    operator fun component3(): Int = (v shr 8).toByte().toInt()
    operator fun component2(): Int = (v shr 16).toByte().toInt()
    operator fun component1(): Int = (v shr 24)
    override fun toString() = "(${component1()},${component2()},${component3()},${component4()})"
}

@JvmInline
value class Unpack8U(private val v: Int) {
    operator fun component4(): Int = v and 0xFF
    operator fun component3(): Int = (v shr 8) and 0xFF
    operator fun component2(): Int = (v shr 16) and 0xFF
    operator fun component1(): Int = (v shr 24) and 0xFF
    override fun toString() = "(${component1()},${component2()},${component3()},${component4()})"
}


@JvmInline
value class Unpack8Low(private val v: Int) {
    operator fun component2(): Int = v.toByte().toInt()
    operator fun component1(): Int = (v shr 8).toByte().toInt()
    override fun toString() = "(${component1()},${component2()}})"
}


@JvmInline
value class Unpack8LowU(private val v: Int) {
    operator fun component2(): Int = v and 0xFF
    operator fun component1(): Int = (v shr 8) and 0xFF
    override fun toString() = "(${component1()},${component2()}})"
}


@JvmInline
value class Unpack8HighU(private val v: Int) {
    operator fun component2(): Int = (v shr 16) and 0xFF
    operator fun component1(): Int = (v shr 24) and 0xFF
    override fun toString() = "(${component1()},${component2()}})"
}


@JvmInline
value class Unpack16(private val v: Int) {
    operator fun component2(): Int = v.toShort().toInt()
    operator fun component1(): Int = v shr 16
    override fun toString() = "(${component1()},${component2()})"
}

@JvmInline
value class Unpack16U(private val v: Int) {
    operator fun component2(): Int = v and 0xFFFF
    operator fun component1(): Int = (v shr 16) and 0xFFFF
    override fun toString() = "(${component1()},${component2()})"
}

// longs

@JvmInline
value class UnpackedL8U(private val v: Long) {
    operator fun component1(): Int = v.toInt() and 0xFF                  // lowest byte, 0..255
    operator fun component2(): Int = (v shr 8).toInt() and 0xFF
    operator fun component3(): Int = (v shr 16).toInt() and 0xFF
    operator fun component4(): Int = (v shr 24).toInt() and 0xFF
    operator fun component5(): Int = (v shr 32).toInt() and 0xFF
    operator fun component6(): Int = (v shr 40).toInt() and 0xFF
    operator fun component7(): Int = (v shr 48).toInt() and 0xFF
    operator fun component8(): Int = (v ushr 56).toInt()                 // highest byte
}

fun Long.unpack8U() = UnpackedL8U(this)

@JvmInline
value class UnpackedL16U(private val v: Long) {
    operator fun component1(): Int = v.toInt() and 0xFFFF                // lowest half, 0..65535
    operator fun component2(): Int = (v shr 16).toInt() and 0xFFFF
    operator fun component3(): Int = (v shr 32).toInt() and 0xFFFF
    operator fun component4(): Int = (v ushr 48).toInt()                 // highest half
}

fun Long.unpack16U() = UnpackedL16U(this)

