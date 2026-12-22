<div align="center">

# ⏱️ Wetime

**Timer Interval SKD / CPNS**

[![Android CI](https://img.shields.io/badge/Build-GitHub%20Actions-7C3AED?style=for-the-badge&logo=githubactions&logoColor=white)](../../actions)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-C64BFF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-FF4FA3?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026--35)-22C55E?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)

*Atur waktu, lakukan lebih fokus. Dirancang khusus untuk latihan ritme pengerjaan soal SKD (TWK • TIU • TKP).*

</div>

---

## ✨ Fitur Utama

| Fitur | Deskripsi |
| :--- | :--- |
| **Liquid Glass UI** | Tema gelap premium dengan aura gradasi **pink ke ungu**, efek frosted glass, specular rim highlight, dan tombol neon. |
| **Repeating Interval Engine** | Habis di detik `0` → alarm menyala sesuai durasi (default `1` detik, adjustable) → reset otomatis ke detik awal sampai seluruh repetisi selesai. |
| **Aba-aba `3 • 2 • 1`** | Hitung mundur persiapan sebelum soal #1 dimulai, lengkap dengan animasi & beep opsional. |
| **Kontrol Bersih (`Mulai` & `Stop`)** | Fokus ujian murni: klik **Mulai** untuk jalan, klik **Stop** untuk berhenti dan langsung memicu **Evaluasi SKD**. |
| **Mode Fleksibel SKD** | Pilih **Single** (TWK / TIU / TKP), **Double** (mis. TWK + TIU), **Complete** (TWK + TIU + TKP = 110 soal), atau **Custom Chain**. |
| **Upload Audio + Built-in Trimmer** | Upload MP3/WAV/OGG/M4A dari HP, disalin otomatis ke penyimpanan internal aplikasi, lalu **potong (trim)** dengan waveform agar pas dengan durasi alarm. |
| **Jalur Alarm & Foreground Service** | Akurat dengan `elapsedRealtime()` + `WakeLock`, tetap jalan saat layar mati/terkunci, dan tetap berbunyi lewat jalur **Alarm** walau HP mode silent. |
| **Custom Ikon Bawaan App** | Koleksi 24 ikon tematik SKD & warna aksen gradasi untuk setiap Set Work / Alarm. |
| **Statistik & Riwayat Otomatis** | Mencatat total soal selesai, sisa waktu, rata-rata detik/soal vs standar SKD (~54 dtk/soal), breakdown per subtes, grafik Canvas neon, dan riwayat filterable. |

---

## 🎯 Referensi Struktur SKD & Preset Bawaan

Standar ujian SKD: **110 soal** dalam **100 menit** (rata-rata ideal **±54 detik/soal**).

| Subtes | Jumlah Soal | Preset Bawaan Wetime | Contoh Alokasi Simulasi |
| :--- | :---: | :---: | :---: |
| **TWK** | 30 soal | `30 dtk + alarm 1 dtk × 30` | ±15–20 menit |
| **TIU** | 35 soal | `45 dtk + alarm 1 dtk × 35` | ±45–50 menit |
| **TKP** | 45 soal | `35 dtk + alarm 1 dtk × 45` | ±30–35 menit |
| **Simulasi 100m** | 110 soal | TWK `35×30` + TIU `80×35` + TKP `44×45` | ±98 menit + alarm |

*(Semua preset dapat diubah, ditambah blok waktu baru lewat **Tambah Waktu**, atau dibuatkan preset bernama baru lewat **Set Work**.)*

