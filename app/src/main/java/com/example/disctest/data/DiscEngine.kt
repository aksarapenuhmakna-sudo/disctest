package com.example.disctest.data

/**
 * Mesin skoring DISC. Murni Kotlin (tanpa dependensi Android) dan merupakan terjemahan
 * langsung dari rumus pada file APLIKASI_SKORING_DISC.xlsx:
 *
 *  1. Sheet Input     : posisi pernyataan yang dipilih (P / K) -> huruf D, I, S, C atau bintang
 *  2. Result!H10:L12  : jumlah tiap huruf; Grafik 3 = P - K
 *  3. Sheet3          : VLOOKUP pendekatan (nilai terbesar <= kunci) -> titik grafik
 *  4. Result!BH:CU    : 40 pola, pola pertama yang cocok (MATCH) -> Def (deskripsi)
 */
object DiscEngine {

    const val QUESTION_COUNT = 24

    /** [p] dan [k]: indeks pilihan 0..3 untuk tiap soal (wajib terisi semua). */
    fun compute(p: IntArray, k: IntArray): DiscResult {
        require(p.size == QUESTION_COUNT && k.size == QUESTION_COUNT) { "Harus 24 jawaban" }
        val most = IntArray(5)
        val least = IntArray(5)
        for (q in 0 until QUESTION_COUNT) {
            most[symbolIndex(DiscData.P_MAP[q][p[q]])]++
            least[symbolIndex(DiscData.K_MAP[q][k[q]])]++
        }
        val change = IntArray(4) { most[it] - least[it] }

        val line1 = DoubleArray(4) { lookup(DiscData.T1_KEYS, DiscData.T1, most[it].toDouble(), it) }
        val line2 = DoubleArray(4) { lookup(DiscData.T1_KEYS, DiscData.T2, least[it].toDouble(), it) }
        val line3 = DoubleArray(4) { lookup(DiscData.T3_KEYS, DiscData.T3, change[it].toDouble(), it) }

        return DiscResult(
            most, least, change,
            GraphResult(most, line1, typeFor(line1)),
            GraphResult(least, line2, typeFor(line2)),
            GraphResult(IntArray(5) { if (it < 4) change[it] else 0 }, line3, typeFor(line3)),
        )
    }

    private fun symbolIndex(c: Char): Int = when (c) {
        'D' -> 0; 'I' -> 1; 'S' -> 2; 'C' -> 3; else -> 4
    }

    /** Setara VLOOKUP(x, tabel, kolom) dengan range_lookup=TRUE. Di luar rentang -> baris pertama/terakhir. */
    internal fun lookup(keys: DoubleArray, rows: Array<DoubleArray>, x: Double, col: Int): Double {
        var idx = 0
        for (i in keys.indices) if (keys[i] <= x) idx = i
        return rows[idx][col]
    }

    private fun compare(l: Double, op: Int, r: Double): Boolean = when (op) {
        0 -> l <= r
        1 -> l >= r
        2 -> l > r
        else -> l < r
    }

    /**
     * Setara MATCH(1, BH:CW, 0). Rumus Excel berantai "A>=B>=C" dievaluasi Excel sebagai
     * (A>=B)>=C yang selalu TRUE, sehingga hanya perbandingan pertama yang berlaku;
     * data pola sudah dibuat dengan perilaku ini.
     */
    internal fun typeFor(line: DoubleArray): ProfileType {
        for ((i, conds) in DiscData.PATTERNS.withIndex()) {
            if (conds.all { c -> compare(line[c.left], c.op, if (c.right < 0) 0.0 else line[c.right]) }) {
                return DiscData.TYPES[i]
            }
        }
        // Excel akan menghasilkan #N/A bila semua titik <= 0; aplikasi memakai tipe tunggal
        // dari titik tertinggi agar hasil tetap tampil.
        var best = 0
        for (i in 1..3) if (line[i] > line[best]) best = i
        val fallbackIdx = intArrayOf(2, 24, 15, 1)[best] // D, I, S, C (nomor tipe pada sheet Def)
        return DiscData.TYPES.first { it.idx == fallbackIdx }
    }
}
