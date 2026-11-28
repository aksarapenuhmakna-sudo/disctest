package com.example.disctest.update

/** Perbandingan nomor versi sederhana: "v1.2.3" atau "1.2" (bagian non-angka diabaikan). Murni Kotlin agar mudah diuji. */
object Version {
    private fun parts(v: String): List<Int> =
        v.trim().removePrefix("v").removePrefix("V")
            .split('.', '-', '+')
            .mapNotNull { it.takeWhile { c -> c.isDigit() }.toIntOrNull() }

    /** true bila [remote] lebih baru daripada [local]. */
    fun isNewer(remote: String, local: String): Boolean {
        val a = parts(remote)
        val b = parts(local)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
