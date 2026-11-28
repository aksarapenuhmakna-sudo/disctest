package com.example.disctest.ui

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.disctest.DiscViewModel
import com.example.disctest.R
import com.example.disctest.Screen
import com.example.disctest.data.DiscData
import com.example.disctest.data.DiscEngine
import com.example.disctest.update.Updater
import java.util.Calendar

// ---------------------------------------------------------------- BERANDA

@Composable
fun HomeScreen(vm: DiscViewModel) {
    val homeContext = LocalContext.current
    LaunchedEffect(Unit) { vm.autoCheckUpdate(homeContext) }
    UpdateDialog(vm)
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        // Logo sejajar dengan judul; judul otomatis memenuhi lebar sisa ruang
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.logo_disc),
                contentDescription = "Logo DISC",
                modifier = Modifier.size(92.dp),
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                FitText(
                    text = "Tes Kepribadian",
                    color = Palette.TextPrimary,
                    maxSize = 40.sp,
                    weight = FontWeight.ExtraBold,
                )
                FitText(
                    text = "D.I.S.C",
                    color = Palette.Cyan,
                    maxSize = 60.sp,
                    weight = FontWeight.Black,
                    letterSpacing = 5.sp,
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(Palette.Glass)
                .border(BorderStroke(1.dp, Palette.GlassBorder), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text("SELF INVENTORY PERSONALITY TEST", color = Palette.Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "DiSC memetakan gaya perilaku Anda dalam empat dimensi berdasarkan teori psikolog William Moulton Marston. Hasilnya membantu memahami gaya komunikasi, cara menghadapi tantangan, serta dinamika tim.",
            color = Palette.TextSecondary, fontSize = 15.sp, lineHeight = 22.sp,
        )
        Spacer(Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DimCard('D', "Dominance", "Tegas, cepat, berorientasi hasil", Modifier.weight(1f))
            DimCard('I', "Influence", "Antusias, komunikatif, persuasif", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DimCard('S', "Steadiness", "Sabar, setia, suka harmoni", Modifier.weight(1f))
            DimCard('C', "Compliance", "Teliti, analitis, taat aturan", Modifier.weight(1f))
        }

        Spacer(Modifier.height(22.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Fact("24", "soal")
                Fact("±10", "menit")
                Fact("Offline", "tanpa internet")
                Fact("PDF", "hasil unduh")
            }
        }
        Spacer(Modifier.height(24.dp))
        GradientButton("Mulai Tes", Modifier.fillMaxWidth()) { vm.screen = Screen.PROFILE }
        Spacer(Modifier.height(14.dp))
        SupportRow()
        Spacer(Modifier.height(14.dp))
        Text(
            "Versi ${Updater.currentVersion(homeContext)}  •  Cek pembaruan",
            color = Palette.Cyan, fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { vm.checkUpdate(homeContext, silent = false) }
                .padding(vertical = 8.dp),
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun DimCard(letter: Char, name: String, tagline: String, modifier: Modifier) {
    val c = Palette.dim(letter)
    GlassCard(modifier) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(c.copy(alpha = 0.22f)).border(BorderStroke(1.5.dp, c), CircleShape),
            contentAlignment = Alignment.Center,
        ) { Text(letter.toString(), color = c, fontWeight = FontWeight.Black, fontSize = 22.sp) }
        Spacer(Modifier.height(10.dp))
        Text(name, color = Palette.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.height(2.dp))
        Text(tagline, color = Palette.TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
    }
}

@Composable
private fun Fact(big: String, small: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(big, color = Palette.Cyan, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(small, color = Palette.TextSecondary, fontSize = 11.sp)
    }
}

// ---------------------------------------------------------------- DATA DIRI

@Composable
fun ProfileScreen(vm: DiscViewModel) {
    BackHandler { vm.screen = Screen.HOME }
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Data Diri", color = Palette.TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Isi data berikut sebelum mulai mengerjakan.", color = Palette.TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))

        GlassCard(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = vm.name,
                onValueChange = { vm.name = it.take(60) },
                label = { Text("Nama") },
                singleLine = true,
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = vm.age,
                onValueChange = { vm.age = it.filter { ch -> ch.isDigit() }.take(3) },
                label = { Text("Usia") },
                suffix = { Text("tahun", color = Palette.TextSecondary) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            Text("Jenis Kelamin", color = Palette.TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GenderChip("Laki-laki", vm.gender == "Laki-laki", Modifier.weight(1f)) { vm.gender = "Laki-laki" }
                GenderChip("Perempuan", vm.gender == "Perempuan", Modifier.weight(1f)) { vm.gender = "Perempuan" }
            }
            Spacer(Modifier.height(16.dp))
            Text("Tanggal Tes", color = Palette.TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            val shape = RoundedCornerShape(14.dp)
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .border(BorderStroke(1.dp, Palette.GlassBorder), shape)
                    .clickable {
                        val cal = Calendar.getInstance().apply { timeInMillis = vm.testDateMillis }
                        DatePickerDialog(
                            context,
                            { _, y, m, d ->
                                val c = Calendar.getInstance()
                                c.set(y, m, d, 12, 0, 0)
                                vm.testDateMillis = c.timeInMillis
                            },
                            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(DiscViewModel.formatDate(vm.testDateMillis), color = Palette.TextPrimary, fontSize = 16.sp)
            }
        }

        Spacer(Modifier.height(18.dp))
        GlassCard(Modifier.fillMaxWidth()) {
            Text("Petunjuk Pengerjaan", color = Palette.Cyan, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "Pada tiap nomor terdapat 4 (empat) pernyataan. Anda harus:",
                color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 21.sp,
            )
            Spacer(Modifier.height(8.dp))
            InstructionRow("P", Palette.Cyan, "Pilih P pada pernyataan yang PALING menggambarkan diri Anda.")
            Spacer(Modifier.height(8.dp))
            InstructionRow("K", Palette.Violet, "Pilih K pada pernyataan yang PALING TIDAK menggambarkan diri Anda.")
            Spacer(Modifier.height(8.dp))
            Text(
                "PERHATIKAN: setiap nomor hanya boleh ada 1 (satu) pilihan P dan 1 (satu) pilihan K.",
                color = Palette.TextSecondary, fontSize = 13.sp, lineHeight = 19.sp,
            )
        }

        Spacer(Modifier.height(22.dp))
        GradientButton("Mulai Mengerjakan", Modifier.fillMaxWidth(), enabled = vm.profileValid) { vm.startTest() }
        if (!vm.profileValid) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Lengkapi nama, usia, dan jenis kelamin untuk melanjutkan.",
                color = Palette.TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Palette.TextPrimary,
    unfocusedTextColor = Palette.TextPrimary,
    focusedBorderColor = Palette.Cyan,
    unfocusedBorderColor = Palette.GlassBorder,
    focusedLabelColor = Palette.Cyan,
    unfocusedLabelColor = Palette.TextSecondary,
    cursorColor = Palette.Cyan,
)

@Composable
private fun GenderChip(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .clip(shape)
            .background(if (selected) Palette.Cyan.copy(alpha = 0.2f) else Color.Transparent)
            .border(BorderStroke(1.5.dp, if (selected) Palette.Cyan else Palette.GlassBorder), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (selected) Palette.Cyan else Palette.TextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun InstructionRow(tag: String, color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center,
        ) { Text(tag, color = Palette.OnAccent, fontWeight = FontWeight.Black, fontSize = 14.sp) }
        Spacer(Modifier.width(10.dp))
        Text(text, color = Palette.TextPrimary, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.weight(1f))
    }
}

// ---------------------------------------------------------------- TES

@Composable
fun TestScreen(vm: DiscViewModel) {
    val q = vm.current
    val total = DiscEngine.QUESTION_COUNT
    BackHandler {
        if (vm.current > 0) vm.current-- else vm.screen = Screen.PROFILE
    }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Text("Soal ${q + 1}", color = Palette.TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text(" / $total", color = Palette.TextSecondary, fontSize = 16.sp, modifier = Modifier.padding(bottom = 4.dp))
            Spacer(Modifier.weight(1f))
            Text("${vm.answeredCount} terjawab", color = Palette.Cyan, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (q + 1) / total.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
            color = Palette.Cyan,
            trackColor = Color(0x22FFFFFF),
        )
        Spacer(Modifier.height(14.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LegendPill("P", "PALING menggambarkan diri", Palette.Cyan, Modifier.weight(1f))
            LegendPill("K", "PALING TIDAK menggambarkan", Palette.Violet, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))

        AnimatedContent(
            targetState = q,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally { it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith (slideOutHorizontally { it / 4 } + fadeOut())
                }
            },
            label = "soal",
        ) { idx ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DiscData.QUESTIONS[idx].forEachIndexed { i, text ->
                    OptionRow(
                        text = text,
                        selectedP = vm.p[idx] == i,
                        selectedK = vm.k[idx] == i,
                        onP = { vm.pick(idx, i, true) },
                        onK = { vm.pick(idx, i, false) },
                    )
                }
                if (!vm.isAnswered(idx)) {
                    Text(
                        "Pilih tepat 1 P dan 1 K pada nomor ini.",
                        color = Palette.TextSecondary, fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlineButton(
                "Sebelumnya",
                Modifier.weight(1f),
            ) { if (vm.current > 0) vm.current-- else vm.screen = Screen.PROFILE }
            val last = q == total - 1
            GradientButton(
                text = if (last) "Lihat Hasil" else "Selanjutnya",
                modifier = Modifier.weight(1f),
                enabled = vm.isAnswered(q) && (!last || vm.answeredCount == total),
            ) { if (last) vm.finish() else vm.current++ }
        }
    }
}

@Composable
private fun LegendPill(tag: String, text: String, color: Color, modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier
            .clip(shape)
            .background(color.copy(alpha = 0.12f))
            .border(BorderStroke(1.dp, color.copy(alpha = 0.5f)), shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
            Text(tag, color = Palette.OnAccent, fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Text(text, color = Palette.TextPrimary, fontSize = 11.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun OptionRow(
    text: String,
    selectedP: Boolean,
    selectedK: Boolean,
    onP: () -> Unit,
    onK: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val accent = when {
        selectedP -> Palette.Cyan
        selectedK -> Palette.Violet
        else -> null
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accent?.copy(alpha = 0.12f) ?: Palette.Glass)
            .border(BorderStroke(1.2.dp, accent?.copy(alpha = 0.7f) ?: Palette.GlassBorder), shape)
            .padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = Palette.TextPrimary, fontSize = 16.sp, lineHeight = 22.sp, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(10.dp))
        ChoiceBubble("P", selectedP, Palette.Cyan, onP)
        Spacer(Modifier.width(8.dp))
        ChoiceBubble("K", selectedK, Palette.Violet, onK)
    }
}

@Composable
private fun ChoiceBubble(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(if (selected) color else Color(0x14FFFFFF))
            .border(BorderStroke(1.5.dp, if (selected) color else Color(0x40FFFFFF)), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) Palette.OnAccent else Palette.TextSecondary,
            fontWeight = FontWeight.Black,
            fontSize = 17.sp,
        )
    }
}

/** Teks satu baris yang ukuran hurufnya diperbesar/diperkecil otomatis agar pas memenuhi lebar yang tersedia. */
@Composable
private fun FitText(
    text: String,
    color: Color,
    maxSize: TextUnit,
    weight: FontWeight,
    letterSpacing: TextUnit = TextUnit.Unspecified,
) {
    var size by remember(text) { mutableStateOf(maxSize) }
    var ready by remember(text) { mutableStateOf(false) }
    Text(
        text = text,
        color = color,
        fontSize = size,
        fontWeight = weight,
        letterSpacing = letterSpacing,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.drawWithContent { if (ready) drawContent() },
        onTextLayout = { result ->
            if (result.didOverflowWidth && size.value > 10f) {
                size = (size.value * 0.94f).sp
            } else {
                ready = true
            }
        },
    )
}
