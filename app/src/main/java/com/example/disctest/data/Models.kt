package com.example.disctest.data

/** Satu syarat pada pola kepribadian (Result!BH:CU). */
class Cond(val left: Int, val op: Int, val right: Int)

class ProfileType(
    val idx: Int,
    val label: String,
    val title: String,
    val traits: List<String>,
    val jobs: String,
    val desc: String,
)

class LetterInfo(
    val name: String,
    val typeTitle: String,
    val typeDesc: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val tendencies: List<String>,
    val environment: List<String>,
    val improvements: List<String>,
)

/** Data diri peserta (kolom isian sama dengan lembar DISCTEST: Nama, Usia, Jenis Kelamin, Tanggal Tes). */
data class Participant(
    val name: String,
    val age: String,
    val gender: String,
    val testDate: String,
)

/** Hasil satu grafik. [counts] = jumlah D,I,S,C,* ; [line] = titik grafik D,I,S,C. */
class GraphResult(
    val counts: IntArray,
    val line: DoubleArray,
    val type: ProfileType,
)

class DiscResult(
    val most: IntArray,     // jumlah P per D,I,S,C,*  (Result!H10:L10)
    val least: IntArray,    // jumlah K per D,I,S,C,*  (Result!H11:L11)
    val change: IntArray,   // P - K per D,I,S,C       (Result!H12:K12)
    val graph1: GraphResult,
    val graph2: GraphResult,
    val graph3: GraphResult,
) {
    /** Huruf dominan = titik tertinggi pada Grafik 3 (petunjuk "pengguna awam" di sheet Result). */
    val dominantLetter: Char
        get() {
            var best = 0
            for (i in 1..3) if (graph3.line[i] > graph3.line[best]) best = i
            return "DISC"[best]
        }
}
