package com.example.disctest.pdf

/** Teks yang dipakai bersama oleh layar hasil dan laporan PDF (bersumber dari sheet Result). */
object ReportText {
    val GRAPH_TITLES = listOf(
        "Kepribadian yang biasa ditunjukkan",
        "Kepribadian ketika di bawah tekanan",
        "Kepribadian asli yang tersembunyi",
    )

    const val DOMINANT_HINT =
        "Tipe dominan ditentukan dari titik tertinggi pada Grafik 3 (D, I, S atau C), " +
            "sesuai petunjuk pengguna awam pada file skoring."

    const val NOTE_NATURAL =
        "Adalah kepribadian asli seseorang sesuai jati dirinya. Kepribadian ini juga yang biasanya muncul ketika " +
            "stres atau di bawah tekanan. Berperilaku sesuai kepribadian ini bisa membuat lebih rileks dan bisa " +
            "memunculkan potensi maksimal."

    const val NOTE_ADAPTIVE =
        "Adalah kepribadian yang diperlihatkan ketika merasa diamati atau ketika Anda merasa perlu bersikap tertentu " +
            "sesuai kondisi. Kepribadian ini tidak alami. Seseorang yang terus-menerus menunjukkan kepribadian ini " +
            "dalam waktu lama cenderung gampang stres dan tidak bekerja maksimal."

    const val DISCLAIMER =
        "Hasil ini merupakan gambaran gaya perilaku berdasarkan jawaban Anda, bukan diagnosis psikologis. " +
            "Untuk keperluan seleksi atau penempatan kerja, interpretasi sebaiknya dilakukan oleh psikolog atau praktisi yang kompeten."
}
