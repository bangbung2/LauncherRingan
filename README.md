# Launcher Ringan v1.0

Launcher Android super ringan (APK ± 186 KB) — tanpa iklan, tanpa internet, tanpa pelacakan.
Dibuat dengan Kotlin + satu-satunya dependensi: `androidx.recyclerview`. Min Android 8.0 (API 26), target Android 14 (API 34).

---

## 1. Fitur (sesuai permintaan)

| Permintaan | Implementasi |
|---|---|
| Launcher ringan, auto susun, **tidak ada halaman kosong** | Layar utama = grid berhalaman. Jumlah halaman dihitung dari jumlah item (`ceil(item / kolom×baris)`), jadi halaman kosong mustahil ada. Kalau aplikasi dihapus/di-uninstall, sisanya otomatis merapat. Jumlah kolom (4–5) dan baris (4–6) menyesuaikan ukuran layar. |
| **Auto kolek aplikasi sejenis** (bisa diaktifkan) | Toggle *Auto kolek aplikasi sejenis* di Pengaturan (bawaan: NYALA). Aplikasi dikelompokkan ke folder otomatis: Keuangan, Sosial & Chat, Belanja, Transportasi, Kesehatan, Produktivitas, Berita & Baca, Streaming & TV, Pendidikan, Game, Foto & Video, Musik & Audio, Utilitas. Sisa aplikasi yang 3+ berbagi kata depan sama (mis. "Google …", "Samsung …") juga dikelompokkan. Kategori hanya jadi folder kalau anggotanya ≥ 2. |
| **Auto susun sesuai abjad** (bisa diaktifkan) | Toggle *Urutkan otomatis sesuai abjad* (bawaan: NYALA) → semua item (aplikasi + folder) diurutkan A–Z memakai aturan bahasa perangkat. Kalau dimatikan: folder di depan (A–Z), lalu aplikasi yang terbaru dipasang lebih dulu. |
| **Search apk** | Kolom cari di bagian atas layar utama: hasil muncul datar (termasuk aplikasi yang tersembunyi di dalam folder), cocok berdasarkan nama aplikasi atau nama paket. Ditambah menu **Pengaturan → Cari file APK**: mencari file `.apk` di folder Download (lewat MediaStore) dan bisa langsung dipasang. |
| **Pilih apk untuk kolek dengan ikon kecil + tandai dulu** | Menu **Pengaturan → Pilih aplikasi untuk koleksi** (atau tahan-lama sebuah aplikasi → *Tambah ke koleksi…*). Semua aplikasi tampil dengan ikon kecil 34dp + centang; ketuk untuk menandai (bisa banyak, ada tombol *Pilih semua / Kosongkan*). Setelah selesai tekan **Tambah ke koleksi** → pilih koleksi yang ada atau **＋ Koleksi baru…**. |
| **Wallpaper tidak berubah** | Layar utama memakai tema transparan (`windowShowWallpaper`) sehingga wallpaper sistem yang ada langsung terlihat dan **tidak pernah disentuh** secara bawaan. Opsi *Ganti wallpaper saat launcher aktif* (bawaan: MATI) + tombol *Pilih gambar* / *Terapkan sekarang* hanya mengganti wallpaper kalau kamu menyalakannya sendiri. |
| Super ringan | 186 KB, 1 file dex (284 KB), 1 library (RecyclerView), tanpa permission INTERNET, tanpa iklan, tanpa SDK pihak ketiga. |

### Fitur pendukung
- **Koleksi manual**: buat, ubah nama, hapus, kelola isi (centang/uncentang), keluarkan aplikasi dari koleksi (tahan-lama di dalam koleksi).
- **Folder preview 2×2** ikon anggota di layar utama; folder kosong memakai ikon folder.
- **Sembunyikan aplikasi**: tahan-lama aplikasi → *Sembunyikan aplikasi*; tampilkan lagi di **Pengaturan → Aplikasi tersembunyi**.
- **Info aplikasi**: tahan-lama → *Info aplikasi*.
- **Onboarding**: saat pertama dibuka, ditawari menjadikan Launcher Ringan sebagai launcher default.
- **Auto-refresh**: daftar aplikasi otomatis dimuat ulang saat ada aplikasi dipasang/dihapus (broadcast receiver).
- **Indikator halaman** (titik) di bawah grid, hanya muncul kalau halaman > 1.
- Tombol Back: bersihkan pencarian → tutup keyboard → kembali ke halaman 1 → tidak keluar dari launcher.

---

## 2. Cara pasang

1. Salin `LauncherRingan-v1.0.apk` ke HP.
2. Buka file APK → izinkan "Instal aplikasi dari sumber ini" untuk aplikasi File Manager / browser yang kamu pakai.
3. Setelah terpasang, buka **Launcher Ringan** dari daftar aplikasi.
4. Saat muncul dialog *Aktifkan Launcher Ringan?* → **Atur sekarang** → pilih **Launcher Ringan** sebagai aplikasi Home.
   (Bisa juga lewat **Pengaturan → Jadikan launcher default**, atau Setelan Android → Aplikasi → Aplikasi default → Aplikasi Home.)
5. Tekan tombol Home. Selesai.

> Kembali ke launcher lama kapan saja: Setelan Android → Aplikasi → Aplikasi default → Aplikasi Home → pilih launcher lama.

---

## 3. Cara pakai singkat

- **Buka aplikasi**: ketuk ikon. **Buka koleksi**: ketuk folder. **Menu aplikasi/folder**: tahan-lama.
- **Cari**: ketuk kolom "Cari aplikasi…" di atas, ketik nama. Hasil langsung tersaring (termasuk isi folder). Kosongkan untuk kembali.
- **Pindah halaman**: geser kiri/kanan; titik di bawah menunjukkan posisi.
- **Membuat koleksi**: Pengaturan → *Pilih aplikasi untuk koleksi* → tandai ikon kecil → *Tambah ke koleksi* → *＋ Koleksi baru…* → beri nama.
- **Mengedit koleksi**: buka foldernya → tombol *＋ Tambah aplikasi* atau menu ⋮ → *Kelola isi koleksi* (anggota lama sudah tercentang) → *Simpan*.
- **Wallpaper**: Pengaturan → bagian WALLPAPER → *Pilih gambar* → nyalakan *Ganti wallpaper saat launcher aktif* (atau tekan *Terapkan sekarang*).

### Arti toggle di Pengaturan

| Toggle | Bawaan | Efek |
|---|---|---|
| Auto kolek aplikasi sejenis | NYALA | Mengelompokkan aplikasi sejenis ke folder otomatis. Mati = semua aplikasi tampil lepas (koleksi manual tetap tampil). |
| Urutkan otomatis sesuai abjad | NYALA | A–Z untuk semua item. Mati = folder di depan, lalu aplikasi terbaru dipasang lebih dulu. |
| Ganti wallpaper saat launcher aktif | MATI | Mati = wallpaper sistem tidak pernah disentuh. Nyalakan + pilih gambar = wallpaper diganti (hanya wallpaper utama, lock screen tidak diubah). |

---

## 4. Izin & privasi

- **Tidak ada** izin `INTERNET` → aplikasi ini secara teknis tidak bisa mengirim data ke mana pun.
- `SET_WALLPAPER` — hanya terpakai kalau opsi ganti wallpaper dinyalakan.
- `REQUEST_INSTALL_PACKAGES` — hanya untuk memasang file `.apk` dari fitur *Cari file APK* (sistem tetap meminta izin "Instal aplikasi tidak dikenal" saat pertama dipakai).
- Daftar aplikasi dibaca lewat `<queries>` (intent MAIN/LAUNCHER), bukan `QUERY_ALL_PACKAGES`.
- Semua data (koleksi, aplikasi tersembunyi, pengaturan, URI wallpaper) disimpan lokal di perangkat (SharedPreferences). `allowBackup=false`.

---

## 5. Struktur proyek

```
LauncherRingan/
├── settings.gradle.kts / build.gradle.kts / gradle.properties
├── keystore/launcher-ringan.jks        # kunci self-signed untuk sideload (password: launcherringan)
└── app/
    ├── build.gradle.kts                # minSdk 26, targetSdk 34, R8 + shrinkResources
    ├── proguard-rules.pro
    └── src/
        ├── main/AndroidManifest.xml
        ├── main/java/com/ringan/launcher/
        │   ├── MainActivity.kt         # layar utama: pager grid, search, dots, menu tahan-lama
        │   ├── PageAdapter.kt          # 1 item RecyclerView = 1 halaman penuh (tanpa halaman kosong)
        │   ├── GridBuilder.kt          # aturan susun: folder manual + auto kolek + urutan
        │   ├── AutoCollect.kt          # kamus kategori + pengelompokan kata depan
        │   ├── CollectionStore.kt      # simpan koleksi (JSON di SharedPreferences)
        │   ├── AppEntry.kt / AppLoader # daftar aplikasi dari PackageManager
        │   ├── IconLoader.kt           # muat ikon di latar belakang + LruCache
        │   ├── CollectionActivity.kt   # isi folder koleksi
        │   ├── AppGridAdapter.kt
        │   ├── PickerActivity.kt       # pilih banyak aplikasi (ikon kecil) → koleksi
        │   ├── PickerAdapter.kt
        │   ├── SettingsActivity.kt     # semua toggle + kelola koleksi + tersembunyi
        │   ├── WallpaperHelper.kt      # hanya jalan kalau diizinkan pengguna
        │   ├── ApkFinderActivity.kt    # cari file .apk di Download + pasang
        │   ├── ApkAdapter.kt
        │   ├── Ui.kt                   # helper dialog / toast / buka aplikasi / minta launcher default
        │   └── Prefs.kt
        ├── main/res/                   # layout, drawable vektor, styles, ikon adaptif
        └── test/java/.../GridBuilderTest.kt   # 6 unit test logika auto kolek, urutan, search, hidden
```

## 6. Build ulang

Prasyarat: JDK 17, Android SDK Platform 34 + Build-Tools 34.0.0.

```bash
./gradlew assembleRelease        # hasil: app/build/outputs/apk/release/app-release.apk
./gradlew testReleaseUnitTest    # 6 unit test
```

Atau buka folder `LauncherRingan` di Android Studio (Ladybug / Giraffe+ dengan JDK 17) lalu *Build → Generate Signed App Bundle / APK*.

Catatan kunci: APK ini ditandatangani dengan keystore pribadi `keystore/launcher-ringan.jks` (alias & password: `launcherringan`). Simpan file itu kalau ingin update APK dengan tanda tangan yang sama (agar bisa menimpa instalasi lama). Untuk Play Store, ganti dengan kunci rilis milikmu sendiri.

## 7. Hasil verifikasi

- APK release: **186.060 byte (± 182 KB)**, ditandatangani, zipaligned, R8 + shrink resources aktif.
- Izin di APK: hanya `SET_WALLPAPER`, `REQUEST_INSTALL_PACKAGES` (tidak ada INTERNET).
- `aapt2 dump badging`: package `com.ringan.launcher`, minSdk 26, targetSdk 34, label *Launcher Ringan*, komponen `launcher` terdaftar.
- 5 activity ada di `classes.dex`: MainActivity, CollectionActivity, PickerActivity, SettingsActivity, ApkFinderActivity.
- Unit test: 6/6 lulus (kategori auto kolek, folder tanpa duplikasi, tidak ada halaman kosong, urutan saat abjad mati, aplikasi tersembunyi, search datar termasuk isi folder, koleksi manual menang atas auto kolek).

## 8. Batasan yang perlu diketahui

- **Auto kolek berbasis aturan** (kamus kata kunci nama aplikasi/paket + kata depan sama), bukan AI. Aplikasi dengan nama yang tidak umum bisa masuk folder yang kurang tepat — buat koleksi manual untuk merapikannya (koleksi manual selalu menang atas auto kolek).
- **Pencarian file APK** hanya memindai file yang terindeks MediaStore (umumnya folder Download). File di folder lain / kartu SD yang tidak terindeks tidak muncul.
- **Ganti wallpaper** hanya mengganti wallpaper utama (FLAG_SYSTEM), bukan lock screen.
- Tampilan memakai tema gelap; ikon & label di layar utama berwarna putih dengan bayangan agar terbaca di wallpaper terang maupun gelap.
- Tidak ada drag-and-drop untuk mengubah urutan manual (urutan diatur oleh toggle abjad / waktu pasang).
