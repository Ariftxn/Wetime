<div align="center">

# ⏱️ Wetime

**Timer Interval SKD / CPNS Berbasis Liquid Glass Aura**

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
| **Liquid Glass Aura UI** | Tema gelap premium dengan aura gradasi **pink ke ungu**, efek frosted glass, specular rim highlight, dan tombol neon. |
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

---

## 📂 Struktur Proyek

```text
Wetime/
├── .github/workflows/android-ci.yml   # Workflow build APK otomatis (+ release on tag)
├── gradle/wrapper/                    # Konfigurasi Gradle 8.9
└── app/src/main/
    ├── AndroidManifest.xml            # Foreground Service mediaPlayback, WakeLock, Vibrate
    ├── res/                           # Adaptive Vector Launcher Icon & monochrome notif icon
    └── java/com/ariftxn/wetime/
        ├── WetimeApp.kt               # Application init & repository bootstrap
        ├── MainActivity.kt            # Edge-to-edge host, permission & keep-screen-on
        ├── data/                      # Models, IconCatalog (24 ikon), JSON Repository
        ├── audio/                     # DefaultToneGenerator, AudioTrimmer, AlarmAudioPlayer
        ├── service/                   # TimerRuntime StateFlow & TimerForegroundService
        └── ui/
            ├── theme/                 # Warna liquid glass, aura ring & komponen glassmorphism
            ├── MainViewModel.kt       # State management Home / Presets / Stats / History
            ├── screens/               # HomeScreen, PresetsScreen, StatsScreen, HistoryScreen
            └── dialogs/               # SetWork, AddTime, AudioTrimmer, Evaluation, Settings, Info, Chain
```

---

## 🚀 Cara Push dari Termux ke GitHub & Download APK

### 1. Ekstrak & masuk ke folder proyek di Termux
```bash
pkg update && pkg install git unzip -y
cd ~
unzip /storage/emulated/0/Download/Wetime.zip -d ~
cd ~/Wetime
```

### 2. Inisialisasi Git & push ke repo `Ariftxn/Wetime`
*(Pastikan repo kosong bernama `Wetime` sudah dibuat di GitHub, atau buat langsung dengan `gh repo create`.)*

```bash
git init -b main
git add .
git commit -m "feat: initial Wetime SKD liquid glass timer app"

# Opsi A: Menggunakan GitHub CLI (jika sudah login gh)
gh repo create Wetime --public --source=. --remote=origin --push

# Opsi B: Push manual ke remote repo
git remote add origin https://github.com/Ariftxn/Wetime.git
git push -u origin main
```

### 3. Download APK dari GitHub Actions
1. Buka repo **GitHub → tab `Actions`** → klik workflow **`Build Wetime APK`** yang sudah hijau ✅.
2. Scroll ke bagian **Artifacts** lalu download **`Wetime-debug-apk`**.
3. Ekstrak file `.zip` tersebut dan install **`Wetime-debug.apk`** di HP Android.
4. *(Opsional)* Buat Release otomatis dengan push tag:
   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

---

## ⚙️ Catatan Izin Android

* **Notifikasi (`POST_NOTIFICATIONS`)**: agar indikator timer berjalan tampil di bilah notifikasi saat layar terkunci.
* **Jalur Audio Alarm**: tetap berbunyi walau volume media HP nol / mode silent (bisa diganti ke jalur Media di **Settings**).
* **Optimasi Baterai**: aktifkan pengecualian baterai melalui tombol di menu **Settings** agar sistem (MIUI/ColorOS/OneUI) tidak mematikan service timer di latar belakang.

---

<div align="center">
Dibuat untuk latihan SKD yang terukur dan fokus • <b>Wetime</b> by <a href="https://github.com/Ariftxn">Ariftxn</a>
</div>
