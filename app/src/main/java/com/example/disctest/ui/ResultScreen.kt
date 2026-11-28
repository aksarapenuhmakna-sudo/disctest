package com.example.disctest.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disctest.DiscViewModel
import com.example.disctest.data.DiscData
import com.example.disctest.data.DiscResult
import com.example.disctest.data.GraphResult
import com.example.disctest.pdf.PdfExporter
import com.example.disctest.pdf.ReportText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ResultScreen(vm: DiscViewModel) {
    val result = vm.result ?: return
    val participant = vm.participant()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var savedUri by remember { mutableStateOf<Uri?>(null) }

    BackHandler { vm.reset() }

    fun savePdf(then: (Uri) -> Unit) {
        if (busy) return
        scope.launch {
            busy = true
            val uri = withContext(Dispatchers.IO) {
                runCatching { PdfExporter.saveToDownloads(context, participant, result) }.getOrNull()
            }
            busy = false
            if (uri == null) {
                Toast.makeText(context, "Gagal menyimpan PDF", Toast.LENGTH_LONG).show()
            } else {
                savedUri = uri
                then(uri)
            }
        }
    }

    val dominant = result.dominantLetter
    val dominantColor = Palette.dim(dominant)
    val letter = DiscData.LETTERS.getValue(dominant)

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Text("HASIL TES D.I.S.C", color = Palette.Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
        Text(participant.name, color = Palette.TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 34.sp)
        Text(
            "${participant.age} tahun  •  ${participant.gender}  •  ${participant.testDate}",
            color = Palette.TextSecondary, fontSize = 14.sp,
        )

        // ---- ringkasan tipe dominan
        GlassCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(76.dp).clip(CircleShape).background(dominantColor.copy(alpha = 0.2f))
                        .border(BorderStroke(2.dp, dominantColor), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text(dominant.toString(), color = dominantColor, fontSize = 40.sp, fontWeight = FontWeight.Black) }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Tipe dominan", color = Palette.TextSecondary, fontSize = 12.sp)
                    Text(letter.name, color = Palette.TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "Pola: ${result.graph3.type.label.trim()} • ${result.graph3.type.title}",
                        color = dominantColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(ReportText.DOMINANT_HINT, color = Palette.TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
        }

        // ---- tiga grafik
        SectionTitle("Grafik Kepribadian")
        GraphCard(1, ReportText.GRAPH_TITLES[0], result.graph1)
        GraphCard(2, ReportText.GRAPH_TITLES[1], result.graph2)
        GraphCard(3, ReportText.GRAPH_TITLES[2], result.graph3)

        // ---- rekap skor
        SectionTitle("Rekap Skor")
        GlassCard(Modifier.fillMaxWidth()) { ScoreTable(result) }

        // ---- catatan
        SectionTitle("Catatan")
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Kepribadian Alami", color = Palette.Cyan, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(ReportText.NOTE_NATURAL, color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(14.dp))
            Text("Kepribadian Adaptif", color = Palette.Violet, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(ReportText.NOTE_ADAPTIVE, color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 21.sp)
        }

        // ---- deskripsi & profesi (Grafik 3, sesuai sheet Result)
        SectionTitle("Deskripsi Kepribadian")
        GlassCard(Modifier.fillMaxWidth()) {
            Text(result.graph3.type.desc, color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 22.sp)
        }
        SectionTitle("Profesi yang Cocok")
        GlassCard(Modifier.fillMaxWidth()) {
            Text(result.graph3.type.jobs, color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 22.sp)
        }

        // ---- detail huruf dominan
        SectionTitle("Profil ${letter.name} (${dominant})")
        GlassCard(Modifier.fillMaxWidth()) {
            Text(letter.typeDesc, color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 22.sp)
        }
        BulletCard("Kelebihan", letter.strengths, Palette.Emerald)
        BulletCard("Kekurangan", letter.weaknesses, Palette.Violet)
        BulletCard("Kecenderungan yang Anda miliki", letter.tendencies, Palette.Cyan)
        BulletCard("Lingkungan / Posisi yang Cocok", letter.environment, Palette.Indigo)
        BulletCard("Perbaikan & Pengembangan", letter.improvements, Palette.Cyan)

        // ---- aksi
        Spacer(Modifier.height(4.dp))
        GradientButton(
            if (busy) "Menyimpan…" else "Unduh Hasil (PDF)",
            Modifier.fillMaxWidth(),
            enabled = !busy,
        ) {
            savePdf { uri ->
                Toast.makeText(context, "PDF tersimpan di folder Download", Toast.LENGTH_LONG).show()
                savedUri = uri
            }
        }
        if (savedUri != null) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("✓ PDF tersimpan di folder Download", color = Palette.Emerald, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlineButton("Buka PDF", Modifier.weight(1f)) { savedUri?.let { PdfExporter.open(context, it) } }
                    OutlineButton("Bagikan", Modifier.weight(1f)) { savedUri?.let { PdfExporter.share(context, it) } }
                }
            }
        } else {
            OutlineButton("Bagikan PDF", Modifier.fillMaxWidth()) {
                savePdf { uri -> PdfExporter.share(context, uri) }
            }
        }
        OutlineButton("Ulangi Tes", Modifier.fillMaxWidth()) { vm.reset() }
        SupportRow()
        Text(
            ReportText.DISCLAIMER,
            color = Palette.TextSecondary, fontSize = 11.sp, lineHeight = 16.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun GraphCard(no: Int, title: String, g: GraphResult) {
    GlassCard(Modifier.fillMaxWidth()) {
        Text("GRAFIK $no", color = Palette.Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(title, color = Palette.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LineChart(g.line, Modifier.fillMaxWidth().height(210.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            "${g.type.label.trim()}  •  ${g.type.title}",
            color = Palette.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            g.type.traits.joinToString("  •  "),
            color = Palette.TextSecondary, fontSize = 12.sp, lineHeight = 18.sp,
        )
    }
}

@Composable
private fun ScoreTable(r: DiscResult) {
    val cols = listOf("", "P", "K", "P − K")
    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        cols.forEachIndexed { i, c ->
            Text(
                c, color = Palette.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                textAlign = if (i == 0) TextAlign.Start else TextAlign.Center,
                modifier = Modifier.weight(if (i == 0) 1.4f else 1f),
            )
        }
    }
    val letters = "DISC"
    for (i in 0..3) {
        val c = Palette.dim(letters[i])
        Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1.4f), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(c))
                Spacer(Modifier.width(8.dp))
                Text(letters[i].toString(), color = c, fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
            TableCell(r.most[i].toString(), Modifier.weight(1f))
            TableCell(r.least[i].toString(), Modifier.weight(1f))
            TableCell((if (r.change[i] > 0) "+" else "") + r.change[i], Modifier.weight(1f), bold = true)
        }
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("*", color = Palette.TextSecondary, fontSize = 16.sp, modifier = Modifier.weight(1.4f))
        TableCell(r.most[4].toString(), Modifier.weight(1f))
        TableCell(r.least[4].toString(), Modifier.weight(1f))
        TableCell("", Modifier.weight(1f))
    }
}

@Composable
private fun TableCell(text: String, modifier: Modifier, bold: Boolean = false) {
    Text(
        text, color = Palette.TextPrimary, fontSize = 15.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        textAlign = TextAlign.Center, modifier = modifier,
    )
}

@Composable
private fun BulletCard(title: String, items: List<String>, color: Color) {
    if (items.isEmpty()) return
    GlassCard(Modifier.fillMaxWidth()) {
        Text(title, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(8.dp))
        items.forEach {
            Row(Modifier.padding(vertical = 3.dp)) {
                Box(Modifier.padding(top = 8.dp).size(6.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(10.dp))
                Text(it, color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}
