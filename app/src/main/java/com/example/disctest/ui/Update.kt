package com.example.disctest.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disctest.DiscViewModel
import com.example.disctest.UpdateState
import com.example.disctest.update.Updater

/** Dialog status pembaruan (cek, tersedia, mengunduh, siap dipasang, galat). */
@Composable
fun UpdateDialog(vm: DiscViewModel) {
    if (!vm.updateDialog) return
    val context = LocalContext.current
    val state = vm.updateState
    val current = Updater.currentVersion(context)
    val close = { vm.updateDialog = false }

    AlertDialog(
        onDismissRequest = close,
        containerColor = Color(0xFF151B3D),
        titleContentColor = Palette.TextPrimary,
        textContentColor = Palette.TextSecondary,
        title = {
            Text(
                when (state) {
                    is UpdateState.Available -> "Pembaruan tersedia"
                    is UpdateState.Downloading -> "Mengunduh pembaruan"
                    is UpdateState.Ready -> "Unduhan selesai"
                    is UpdateState.Error -> "Pembaruan gagal"
                    UpdateState.UpToDate -> "Sudah terbaru"
                    else -> "Cek pembaruan"
                },
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column {
                when (state) {
                    UpdateState.Idle, UpdateState.Checking -> Text("Memeriksa versi terbaru di GitHub…")
                    UpdateState.UpToDate -> Text("Aplikasi Anda sudah versi terbaru ($current).")
                    is UpdateState.Available -> {
                        Text("Versi baru ${state.info.version} tersedia. Versi Anda: $current.")
                        if (state.info.notes.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(state.info.notes.trim().take(500), fontSize = 12.sp, color = Palette.TextSecondary)
                        }
                    }
                    is UpdateState.Downloading -> {
                        Text("${(state.progress * 100).toInt()}%")
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { state.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = Palette.Cyan,
                            trackColor = Color(0x22FFFFFF),
                        )
                    }
                    is UpdateState.Ready -> Text(
                        "Tekan Pasang untuk memasang versi ${state.info.version}. " +
                            "Jika diminta, izinkan aplikasi ini memasang aplikasi, lalu tekan Pasang lagi.",
                    )
                    is UpdateState.Error -> Text(state.message)
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateState.Available -> TextButton(onClick = { vm.startDownload(context, state.info) }) {
                    Text("Unduh & Pasang", color = Palette.Cyan, fontWeight = FontWeight.Bold)
                }
                is UpdateState.Ready -> TextButton(onClick = {
                    val ok = Updater.install(context, state.file)
                    if (!ok) Toast.makeText(context, "Izinkan pemasangan, lalu tekan Pasang lagi", Toast.LENGTH_LONG).show()
                }) { Text("Pasang", color = Palette.Cyan, fontWeight = FontWeight.Bold) }
                is UpdateState.Error -> TextButton(onClick = { vm.checkUpdate(context, silent = false) }) {
                    Text("Coba lagi", color = Palette.Cyan, fontWeight = FontWeight.Bold)
                }
                else -> TextButton(onClick = close) { Text("Tutup", color = Palette.Cyan) }
            }
        },
        dismissButton = {
            when (state) {
                is UpdateState.Available, is UpdateState.Ready, is UpdateState.Error ->
                    TextButton(onClick = close) { Text("Nanti", color = Palette.TextSecondary) }
                else -> {}
            }
        },
    )
}
