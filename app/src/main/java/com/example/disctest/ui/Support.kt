package com.example.disctest.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.disctest.R

/** Nomor WhatsApp (+62 817301113) dalam format wa.me (tanpa tanda +). */
const val WHATSAPP_NUMBER = "62817301113"

fun openWhatsApp(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP_NUMBER"))
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "WhatsApp atau browser tidak ditemukan", Toast.LENGTH_LONG).show()
    }
}

/** Dua tombol: logo WhatsApp (hubungi) dan cangkir merah (menampilkan QRIS). */
@Composable
fun SupportRow(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var showQris by remember { mutableStateOf(false) }

    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SupportChip(R.drawable.logo_whatsapp, "WhatsApp", Modifier.weight(1f), roundIcon = true) { openWhatsApp(context) }
        SupportChip(R.drawable.ic_cup, "Traktir Kopi", Modifier.weight(1f)) { showQris = true }
    }
    if (showQris) QrisDialog { showQris = false }
}

@Composable
private fun SupportChip(
    icon: Int,
    label: String,
    modifier: Modifier,
    roundIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .clip(shape)
            .background(Palette.Glass)
            .border(BorderStroke(1.dp, Palette.GlassBorder), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (roundIcon) {
            // logo berbentuk kotak (PNG): tampil utuh dengan sudut sedikit membulat
            Image(
                painter = painterResource(icon),
                contentDescription = label,
                modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)),
            )
        } else {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = Color.Unspecified,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(label, color = Palette.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun QrisDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier
                .padding(16.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Traktir Kopi", color = Color(0xFF0F172A), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Text(
                "Scan QRIS dengan aplikasi bank atau e-wallet Anda.",
                color = Color(0xFF64748B), fontSize = 13.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
            )
            Image(
                painter = painterResource(R.drawable.qris),
                contentDescription = "QRIS",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.height(12.dp))
            GradientButton("Tutup", Modifier.fillMaxWidth(), onClick = onDismiss)
        }
    }
}
