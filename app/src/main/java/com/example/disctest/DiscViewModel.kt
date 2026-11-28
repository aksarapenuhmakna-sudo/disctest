package com.example.disctest

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.disctest.data.DiscEngine
import com.example.disctest.data.DiscResult
import com.example.disctest.data.Participant
import com.example.disctest.update.ReleaseInfo
import com.example.disctest.update.Updater
import com.example.disctest.update.Version
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Screen { HOME, PROFILE, TEST, RESULT }

sealed interface UpdateState {
    object Idle : UpdateState
    object Checking : UpdateState
    object UpToDate : UpdateState
    class Available(val info: ReleaseInfo) : UpdateState
    class Downloading(val progress: Float) : UpdateState
    class Ready(val info: ReleaseInfo, val file: File) : UpdateState
    class Error(val message: String) : UpdateState
}

class DiscViewModel : ViewModel() {

    var screen by mutableStateOf(Screen.HOME)

    // Data diri (sama dengan kolom isian pada lembar DISCTEST)
    var name by mutableStateOf("")
    var age by mutableStateOf("")
    var gender by mutableStateOf("")
    var testDateMillis by mutableLongStateOf(System.currentTimeMillis())

    // Jawaban: indeks pernyataan 0..3 untuk kolom P dan K, -1 = belum dipilih
    val p = mutableStateListOf<Int>().apply { repeat(DiscEngine.QUESTION_COUNT) { add(-1) } }
    val k = mutableStateListOf<Int>().apply { repeat(DiscEngine.QUESTION_COUNT) { add(-1) } }
    var current by mutableIntStateOf(0)

    var result by mutableStateOf<DiscResult?>(null)

    // ---- Pembaruan lewat GitHub Releases
    var updateState by mutableStateOf<UpdateState>(UpdateState.Idle)
    var updateDialog by mutableStateOf(false)
    private var autoChecked = false

    /** Dipanggil sekali saat beranda tampil; diam-diam, dialog hanya muncul bila ada versi baru. */
    fun autoCheckUpdate(context: Context) {
        if (autoChecked) return
        autoChecked = true
        checkUpdate(context, silent = true)
    }

    fun checkUpdate(context: Context, silent: Boolean) {
        val app = context.applicationContext
        if (!silent) updateDialog = true
        updateState = UpdateState.Checking
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { runCatching { Updater.fetchLatest() } }
            r.onSuccess { info ->
                if (info != null && Version.isNewer(info.version, Updater.currentVersion(app))) {
                    updateState = UpdateState.Available(info)
                    updateDialog = true
                } else {
                    updateState = UpdateState.UpToDate
                }
            }.onFailure { e ->
                updateState = UpdateState.Error(
                    if (e is java.io.IOException) "Tidak dapat terhubung ke internet." else (e.message ?: "Terjadi kesalahan."),
                )
            }
        }
    }

    fun startDownload(context: Context, info: ReleaseInfo) {
        val app = context.applicationContext
        updateState = UpdateState.Downloading(0f)
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) {
                runCatching {
                    Updater.download(app, info) { p -> updateState = UpdateState.Downloading(p) }
                }
            }
            r.onSuccess { file ->
                updateState = UpdateState.Ready(info, file)
                Updater.install(app, file)
            }.onFailure { e ->
                updateState = UpdateState.Error(
                    if (e is java.io.IOException) "Unduhan terputus. Periksa koneksi internet." else (e.message ?: "Unduhan gagal."),
                )
            }
        }
    }

    val profileValid: Boolean
        get() = name.isNotBlank() && age.isNotBlank() && gender.isNotBlank()

    fun isAnswered(q: Int) = p[q] >= 0 && k[q] >= 0

    val answeredCount: Int
        get() = (0 until DiscEngine.QUESTION_COUNT).count { isAnswered(it) }

    /** Memilih pernyataan [opt] pada soal [q] sebagai P (paling) atau K (paling tidak). */
    fun pick(q: Int, opt: Int, isMost: Boolean) {
        if (isMost) {
            p[q] = if (p[q] == opt) -1 else opt
            if (p[q] == opt && k[q] == opt) k[q] = -1   // satu pernyataan tidak bisa P sekaligus K
        } else {
            k[q] = if (k[q] == opt) -1 else opt
            if (k[q] == opt && p[q] == opt) p[q] = -1
        }
    }

    fun startTest() {
        current = 0
        screen = Screen.TEST
    }

    fun finish() {
        if (answeredCount < DiscEngine.QUESTION_COUNT) return
        result = DiscEngine.compute(p.toIntArray(), k.toIntArray())
        screen = Screen.RESULT
    }

    fun participant(): Participant = Participant(
        name = name.trim(),
        age = age.trim(),
        gender = gender,
        testDate = formatDate(testDateMillis),
    )

    fun reset() {
        name = ""; age = ""; gender = ""
        testDateMillis = System.currentTimeMillis()
        for (i in p.indices) { p[i] = -1; k[i] = -1 }
        current = 0
        result = null
        screen = Screen.HOME
    }

    companion object {
        fun formatDate(millis: Long): String =
            SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date(millis))
    }
}
