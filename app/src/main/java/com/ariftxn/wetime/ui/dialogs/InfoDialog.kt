package com.ariftxn.wetime.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ariftxn.wetime.ui.theme.HeaderAppBadge
import com.ariftxn.wetime.ui.theme.LiquidGlassCard
import com.ariftxn.wetime.ui.theme.WetimeColors

@Composable
fun InfoDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            cornerRadius = 26.dp,
            padding = PaddingValues(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeaderAppBadge()
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Wetime", color = WetimeColors.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text("v1.0.0 • SKD Liquid Glass Timer", color = WetimeColors.TextSecondary, fontSize = 11.5.sp)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = WetimeColors.TextSecondary)
                    }
                }

                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("Cara Kerja Timer", color = WetimeColors.PinkBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("1. Tekan Mulai → aba-aba 3 • 2 • 1.", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                    Text("2. Saat detik mencapai 0, alarm menyala sesuai durasi (default 1 dtk, bisa diatur di Settings).", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                    Text("3. Setelah alarm selesai, waktu otomatis reset ke detik awal sampai repetisi habis.", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                    Text("4. Tekan Stop kapan saja untuk menghentikan timer dan melihat Evaluasi SKD.", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                }

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Struktur & Pembagian SKD", color = WetimeColors.CyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("• Total: 110 soal • 100 menit (~54 dtk/soal)", color = WetimeColors.TextPrimary, fontSize = 12.sp)
                    Text("• TWK (30 soal): simulasi ±15–20 menit", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                    Text("• TIU (35 soal): simulasi ±45–50 menit", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                    Text("• TKP (45 soal): simulasi ±30–35 menit", color = WetimeColors.TextSecondary, fontSize = 12.sp)
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    "Repo: github.com/Ariftxn/Wetime",
                    color = WetimeColors.TextMuted,
                    fontSize = 11.5.sp
                )

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(WetimeColors.PinkGlow, WetimeColors.PurpleAura)))
                ) {
                    Text("Mengerti", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
