package com.example.disctest

import com.example.disctest.data.DiscData
import com.example.disctest.data.DiscEngine
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

/** Data uji = contoh "John" pada file APLIKASI_SKORING_DISC.xlsx; nilai harapan = hasil hitung Excel. */
class DiscEngineTest {

    private val p = intArrayOf(4, 1, 2, 2, 4, 1, 3, 3, 2, 4, 4, 1, 1, 1, 2, 2, 2, 4, 4, 4, 4, 4, 4, 4).map { it - 1 }.toIntArray()
    private val k = intArrayOf(2, 3, 1, 3, 1, 2, 4, 1, 4, 3, 3, 4, 2, 4, 1, 3, 4, 2, 2, 1, 1, 3, 1, 2).map { it - 1 }.toIntArray()

    @Test
    fun jumlahSoalDanPilihan() {
        assertEquals(24, DiscData.QUESTIONS.size)
        DiscData.QUESTIONS.forEach { assertEquals(4, it.size) }
    }

    @Test
    fun sesuaiHasilExcel() {
        val r = DiscEngine.compute(p, k)
        assertArrayEquals(intArrayOf(2, 1, 1, 13, 7), r.most)      // Result!H10:L10
        assertArrayEquals(intArrayOf(7, 8, 4, 0, 5), r.least)      // Result!H11:L11
        assertArrayEquals(intArrayOf(-5, -7, -3, 13), r.change)    // Result!H12:K12
        assertArrayEquals(doubleArrayOf(-4.0, -4.6, -4.3, 7.0), r.graph1.line, 1e-9)   // BB7:BE7
        assertArrayEquals(doubleArrayOf(-1.3, -4.3, 2.5, 7.5), r.graph2.line, 1e-9)    // BB9:BE9
        assertArrayEquals(doubleArrayOf(-2.5, -4.7, -1.0, 7.3), r.graph3.line, 1e-9)   // BB11:BE11
        assertEquals(1, r.graph1.type.idx)    // CY7  -> C
        assertEquals(16, r.graph2.type.idx)   // CY9  -> S / C-S
        assertEquals(1, r.graph3.type.idx)    // CY11 -> C
        assertEquals('C', r.dominantLetter)
    }
}
