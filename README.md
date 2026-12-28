# Launcher Ringan v1.8

Launcher Android super ringan (APK ± 200 KB) — tanpa iklan, tanpa internet, tanpa pelacakan.
Dibuat dengan Kotlin + satu-satunya dependensi: `androidx.recyclerview`. Min Android 8.0 (API 26), target Android 14 (API 34).

---

## Perubahan v1.8

- **Layar Uninstall lebih jelas**: di atas daftar tertulis jumlah aplikasi terpasang (mis. *58 aplikasi terpasang*), dan tombolnya mengikuti jumlah yang ditandai — *Uninstall (3)*. Baris **Pengaturan → Uninstall aplikasi** juga menampilkan jumlah aplikasi terpasang.
- **Bersih-bersih otomatis setelah uninstall**: setiap aplikasi yang berhasil dihapus langsung dibuang dari data launcher — keanggotaan koleksi manual, daftar *Aplikasi tersembunyi*, *Pengecualian auto kolek*, anggota tambahan folder otomatis, dan slot dock yang berisi aplikasi itu (slotnya kembali jadi ＋). Jadi tidak ada entri hantu yang menumpuk di penyimpanan.
- Versi naik ke **1.8 (versionCode 9)**, 25 unit test tetap lulus.

## Perubahan v1.7

- **Pencarian di dalam koleksi.** Di setiap koleksi (koleksi manual maupun folder otomatis) sekarang ada kolom *Cari di koleksi…* tepat di bawah judul. Mengetik langsung menyaring isi folder saat itu juga; cocok berdasarkan **nama aplikasi** atau **nama paket** (tidak peka huruf besar/kecil). Subjudul menampilkan jumlah yang cocok (mis. *12 aplikasi · 3 cocok*), dan tombol Back pertama-tama membersihkan pencarian dulu sebelum menutup folder.
- **Uninstall aplikasi — satu atau pilih banyak.**
  - **Satu aplikasi**: tahan-lama aplikasi di layar utama atau di dalam koleksi → **Uninstall aplikasi** → konfirmasi → dialog uninstall bawaan sistem.
  - **Banyak sekaligus**: **Pengaturan → Uninstall aplikasi**, atau di dalam koleksi **⋮ → Uninstall aplikasi…** (daftarnya dibatasi ke aplikasi di koleksi itu). Tandai ikon yang mau dihapus (ada *Cari aplikasi…* dan *Pilih semua*), tekan **Uninstall**. Sistem akan meminta konfirmasi untuk tiap aplikasi satu per satu; yang kamu batalkan tetap terpasang. Setelah selesai muncul ringkasan, mis. *5 aplikasi di-uninstall, 1 dibatalkan/gagal*.
  - Aplikasi yang di-uninstall otomatis hilang dari daftar, dan layar utama ikut diperbarui.
- Versi naik ke **1.7 (versionCode 8)**, 25 unit test (2 test baru untuk pencarian di koleksi).

## Perubahan v1.6

- **Titik halaman sekarang bisa diketuk untuk lompat langsung ke halaman itu.** Area sentuhnya diperbesar (± 32dp tiap titik, dengan efek tekan), sedangkan titiknya sendiri tetap kecil (7dp) dan titik halaman aktif melebar jadi pil supaya jelas posisi kita. Kalau halamannya banyak, lebar titik otomatis mengecil agar semuanya tetap muat satu baris. Pindah ke halaman sebelah = geser halus; lompat jauh = langsung pindah.
- **5 aplikasi utama (dock) tidak lagi terlihat sebagai kotak terpisah.** Latar kotak gelap + jarak sampingnya dihapus, jadi ikonnya tampil langsung di atas wallpaper dengan ukuran ikon, jarak, dan label yang sama persis seperti sel di grid — menyatu dengan halaman seperti halaman tanpa koleksi.
- Versi naik ke **1.6 (versionCode 7)**, 23 unit test tetap lulus.

## Perubahan v1.5

- **5 aplikasi utama di bagian bawah layar awal (dock), dan tiap slot bisa diatur.** Di bawah titik halaman sekarang ada satu baris berisi 5 slot. Ketuk slot yang masih kosong (ikon ＋) untuk memilih isinya.
- **Isi slot bebas: aplikasi atau koleksi.** Di layar pemilih ada 3 kelompok: *Koleksi* (koleksi manual), *Folder otomatis (auto kolek)*, dan *Aplikasi*; semuanya urut A–Z dan ada kolom *Cari aplikasi…* untuk menyaring. Ketuk salah satu → slot langsung terisi.
  - Pilih **aplikasi** → ketuk = buka aplikasi.
  - Pilih **koleksi / folder otomatis** → slot menampilkan pratinjau ikon anggota seperti folder di grid; ketuk = buka foldernya.
- **Atur ulang / kosongkan**: tahan-lama slot (atau tahan-lama ikon ＋) → *Pilih aplikasi atau koleksi…* / *Kosongkan slot*. Slot kosong tetap tampil sebagai ＋ supaya gampang diisi lagi.
- Dock ikut menyesuaikan saat pencarian dipakai: isi slot tidak berubah (tetap diambil dari daftar lengkap), dan aplikasi yang sedang disembunyikan tidak bisa dipakai di dock (kalau disembunyikan setelah dipilih, slotnya jadi kosong).
- Dock memakai tema gelap transparan sama seperti grid; tinggi 74dp, 5 slot sama lebar, ikon + label 1 baris. Semua pilihan disimpan di perangkat (`dock` di SharedPreferences), jadi bertahan setelah launcher ditutup.
- Versi naik ke **1.5 (versionCode 6)**, 23 unit test (5 test baru untuk penyimpanan dock: baca kosong, bolak-balik simpan-baca, tepat 5 slot walau kurang/lebih, prefix tanpa isi dianggap kosong).

## Perubahan v1.4

- **Koleksi selalu di halaman awal.** Saat *Urutkan otomatis sesuai abjad* NYALA, folder/koleksi (manual maupun folder otomatis) diletakkan paling depan — urut A–Z — baru setelah itu aplikasi lepas urut A–Z. Jadi koleksi tidak lagi tercampur di halaman belakang.
- Konsekuensinya urutan saat abjad nyala = sama seperti saat abjad mati, hanya saja aplikasi lepasnya urut A–Z (bukan waktu pasang).
- Versi naik ke **1.4 (versionCode 5)**, 18 unit test (14 GridBuilder + 4 PickerFilter).

## Perubahan v1.3

- **Folder otomatis sekarang bisa ditambahi aplikasi pilihan sendiri.** Buka folder otomatis → **⋮ → Tambah aplikasi** → tandai aplikasi (ada kolom cari) → **Tambah ke folder**. Aplikasi yang sudah ada di folder itu tidak ditampilkan lagi di daftar, sama seperti koleksi manual.
- Anggota tambahan disimpan per folder otomatis (mis. folder *Sosial & Chat*, atau folder kata seperti *Google*) dan tetap ada setelah launcher ditutup. Aplikasi yang ditambahkan ke sebuah folder otomatis otomatis keluar dari folder otomatis asalnya, jadi tidak muncul dua kali; kalau aplikasi itu ada di koleksi manual, koleksi manual tetap yang dipakai.
- Menu ⋮ folder otomatis sekarang: **Tambah aplikasi** / **Keluarkan semua dari folder ini** / **Matikan auto kolek**.
- *Keluarkan dari folder otomatis* dan *Pindahkan ke koleksi lain…* juga membersihkan anggota tambahan itu.
- Versi naik ke **1.3 (versionCode 4)**, 17 unit test (13 GridBuilder + 4 PickerFilter).

## Perubahan v1.2

- **Folder auto kolek sekarang bisa dikelola.** Di dalam folder otomatis, tahan-lama sebuah aplikasi:
  - *Keluarkan dari folder otomatis* → aplikasi itu jadi aplikasi biasa di layar utama (tidak ikut auto kolek lagi).
  - *Pindahkan ke koleksi lain…* → pindahkan ke koleksi manual yang sudah ada atau buat koleksi baru.
- **Menu ⋮ di folder otomatis**: *Keluarkan semua dari folder ini* (folder otomatis dibubarkan, semua anggotanya jadi aplikasi biasa) dan *Matikan auto kolek*.
- **Pengaturan → Pengecualian auto kolek**: lihat daftar aplikasi yang dikeluarkan dari folder otomatis, hapus centang untuk mengembalikannya ke folder otomatis.
- Daftar aplikasi yang dikecualikan disimpan di perangkat (`auto_excluded`), jadi tetap berlaku setelah launcher ditutup.

## Perubahan v1.1

- **Tambah aplikasi khusus lewat menu ⋮**: satu-satunya jalan untuk menambah aplikasi ke koleksi adalah **buka foldernya → ⋮ → Tambah aplikasi**. Semua pintu masuk lain yang terlihat di layar dihapus: baris *Pilih aplikasi untuk koleksi* di Pengaturan, *Tambah ke koleksi…* di tahan-lama aplikasi, dan *Tambah aplikasi* di tahan-lama folder layar utama. (Membuat koleksi baru tetap dari **Pengaturan → Kelola koleksi → ＋ Buat koleksi baru…**.)
- **Anggota lama tidak muncul lagi**: saat menambah aplikasi ke koleksi yang sudah ada, aplikasi yang sudah jadi anggota koleksi itu tidak ditampilkan di daftar pemilih (tidak bisa ditandai dua kali). Anggota lama tetap tersimpan dan tetap dihitung di koleksi.
- **Pencarian di layar pemilih**: kolom *Cari aplikasi…* di atas daftar; pencarian tidak peka huruf besar/kecil dan bekerja bersama aturan sembunyikan di atas. Tombol *Pilih semua / Kosongkan* hanya berlaku untuk aplikasi yang sedang tampil (hasil pencarian).
- Pesan kosong yang jelas: "Semua aplikasi sudah ada di koleksi ini." atau "Tidak ada aplikasi yang cocok dengan …".
- Versi naik ke **1.1 (versionCode 2)**, 10 unit test (6 lama + 4 baru untuk aturan daftar pemilih).
- (v1.2: 13 unit test — 3 test baru untuk pengecualian auto kolek.)

## 1. Fitur (sesuai permintaan)

| Permintaan | Implementasi |
|---|---|
| Launcher ringan, auto susun, **tidak ada halaman kosong** | Layar utama = grid berhalaman. Jumlah halaman dihitung dari jumlah item (`ceil(item / kolom×baris)`), jadi halaman kosong mustahil ada. Kalau aplikasi dihapus/di-uninstall, sisanya otomatis merapat. Jumlah kolom (4–5) dan baris (4–6) menyesuaikan ukuran layar. |
| **Auto kolek aplikasi sejenis** (bisa diaktifkan) | Toggle *Auto kolek aplikasi sejenis* di Pengaturan (bawaan: NYALA). Folder otomatis bisa dikelola: menu ⋮ → **Tambah aplikasi** (pilih aplikasi + cari) / *Keluarkan semua dari folder ini* / *Matikan auto kolek*; tahan-lama aplikasi → *Keluarkan dari folder otomatis* / *Pindahkan ke koleksi lain…*; daftar pengecualian ada di Pengaturan → *Pengecualian auto kolek*. Aplikasi dikelompokkan ke folder otomatis: Keuangan, Sosial & Chat, Belanja, Transportasi, Kesehatan, Produktivitas, Berita & Baca, Streaming & TV, Pendidikan, Game, Foto & Video, Musik & Audio, Utilitas. Sisa aplikasi yang 3+ berbagi kata depan sama (mis. "Google …", "Samsung …") juga dikelompokkan. Kategori hanya jadi folder kalau anggotanya ≥ 2. |
| **Auto susun sesuai abjad** (bisa diaktifkan) | Toggle *Urutkan otomatis sesuai abjad* (bawaan: NYALA) → **folder/koleksi selalu di depan (halaman awal), urut A–Z**, lalu aplikasi lepas urut A–Z memakai aturan bahasa perangkat. Kalau dimatikan: folder di depan (A–Z), lalu aplikasi yang terbaru dipasang lebih dulu. |
| **5 aplikasi utama di bawah, bisa diatur (bisa aplikasi / koleksi)** | Baris **dock 5 slot** di bawah grid (setelah titik halaman), tanpa kotak latar dan selebar penuh sehingga menyatu dengan grid. Ketuk slot kosong (＋) → pilih dari daftar *Koleksi* / *Folder otomatis* / *Aplikasi* (urut A–Z, ada kolom cari). Slot berisi aplikasi → ketuk untuk buka aplikasinya; berisi koleksi → tampil pratinjau ikon anggota dan ketuk untuk membuka foldernya. Tahan-lama slot → *Pilih aplikasi atau koleksi…* / *Kosongkan slot*. Pilihan tersimpan di perangkat. |
| **Search apk** | Kolom cari di bagian atas layar utama: hasil muncul datar (termasuk aplikasi yang tersembunyi di dalam folder), cocok berdasarkan nama aplikasi atau nama paket. Ditambah menu **Pengaturan → Cari file APK**: mencari file `.apk` di folder Download (lewat MediaStore) dan bisa langsung dipasang. |
| **Pilih apk untuk kolek dengan ikon kecil + tandai dulu** | Dibuka dari **folder koleksi → ⋮ → Tambah aplikasi**, atau saat membuat koleksi baru (**Pengaturan → Kelola koleksi → ＋ Buat koleksi baru…**). Semua aplikasi tampil dengan ikon kecil 34dp + centang; ketuk untuk menandai (bisa banyak, ada tombol *Pilih semua / Kosongkan*). Setelah selesai tekan **Simpan** (koleksi lama) / **Tambah ke koleksi** (koleksi baru). Ada **kolom pencarian** di atas daftar. Saat menambah ke koleksi yang sudah ada, **aplikasi yang sudah jadi anggota tidak muncul lagi** di daftar. |
| **Wallpaper tidak berubah** | Layar utama memakai tema transparan (`windowShowWallpaper`) sehingga wallpaper sistem yang ada langsung terlihat dan **tidak pernah disentuh** secara bawaan. Opsi *Ganti wallpaper saat launcher aktif* (bawaan: MATI) + tombol *Pilih gambar* / *Terapkan sekarang* hanya mengganti wallpaper kalau kamu menyalakannya sendiri. |
| **Pencarian di dalam koleksi** | Kolom *Cari di koleksi…* di setiap koleksi (manual & folder otomatis) — cocok nama aplikasi atau nama paket, tidak peka huruf besar/kecil; subjudul menampilkan jumlah yang cocok. |
| **Uninstall aplikasi (1 atau pilih banyak)** | Tahan-lama aplikasi → *Uninstall aplikasi* (satu aplikasi). Untuk banyak sekaligus: **Pengaturan → Uninstall aplikasi** atau di koleksi **⋮ → Uninstall aplikasi…** → tandai (ada cari & *Pilih semua*) → **Uninstall**; sistem minta konfirmasi tiap aplikasi, sisanya tetap terpasang, lalu muncul ringkasan hasil. |
| Super ringan | ± 200 KB, 1 file dex, 1 library (RecyclerView), tanpa permission INTERNET, tanpa iklan, tanpa SDK pihak ketiga. |

### Fitur pendukung
- **Dock bawah**: 5 aplikasi utama, tiap slot bisa aplikasi atau koleksi (lihat bagian Cara pakai).
- **Koleksi manual**: buat, ubah nama, hapus lewat menu ⋮ di dalam koleksi; tambah aplikasi lewat **⋮ → Tambah aplikasi** (aplikasi yang sudah jadi anggota disembunyikan, ada kolom cari); keluarkan aplikasi dari koleksi dengan tahan-lama di dalam koleksi.
- **Folder preview 2×2** ikon anggota di layar utama; folder kosong memakai ikon folder.
- **Sembunyikan aplikasi**: tahan-lama aplikasi → *Sembunyikan aplikasi*; tampilkan lagi di **Pengaturan → Aplikasi tersembunyi**.
- **Info aplikasi**: tahan-lama → *Info aplikasi*.
- **Onboarding**: saat pertama dibuka, ditawari menjadikan Launcher Ringan sebagai launcher default.
- **Auto-refresh**: daftar aplikasi otomatis dimuat ulang saat ada aplikasi dipasang/dihapus (broadcast receiver).
- **Indikator halaman** (titik) di bawah grid, hanya muncul kalau halaman > 1 — bisa diketuk untuk lompat ke halaman tujuan (area sentuh ± 32dp, titik aktif melebar jadi pil).
- Tombol Back: bersihkan pencarian → tutup keyboard → kembali ke halaman 1 → tidak keluar dari launcher.

---

## 2. Cara pasang

1. Salin `LauncherRingan-v1.8.apk` ke HP.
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
- **Pindah halaman**: geser kiri/kanan, atau **ketuk titik halaman** di bawah grid untuk lompat langsung ke halaman itu; titik yang melebar menunjukkan posisi sekarang.
- **Mengisi 5 aplikasi utama (dock bawah)**: ketuk slot kosong bertanda ＋ di baris paling bawah → pilih *Koleksi* / *Folder otomatis* / *Aplikasi* (bisa dicari dulu) → slot langsung terisi. Ganti isi: tahan-lama slotnya → *Pilih aplikasi atau koleksi…*. Kosongkan: tahan-lama slot → *Kosongkan slot*.
- **Cari di dalam koleksi**: buka folder → ketuk kolom *Cari di koleksi…* → ketik nama aplikasi / nama paket. Tombol Back membersihkan pencarian dulu.
- **Uninstall aplikasi**: tahan-lama aplikasi → *Uninstall aplikasi* (satu). Untuk banyak: Pengaturan → *Uninstall aplikasi* (atau di koleksi: ⋮ → *Uninstall aplikasi…*) → tandai → *Uninstall* → konfirmasi tiap aplikasi di dialog sistem.
- **Membuat koleksi**: Pengaturan → *Kelola koleksi* → *＋ Buat koleksi baru…* → tandai ikon kecil → *Tambah ke koleksi* → beri nama.
- **Menambah / mengedit koleksi**: buka foldernya → menu **⋮ → Tambah aplikasi** → ketuk ikon yang mau ditambahkan (bisa dicari lewat kolom *Cari aplikasi…*; anggota lama tidak ditampilkan lagi) → **Simpan**.
- **Menambah aplikasi ke folder otomatis**: buka folder otomatis → menu **⋮ → Tambah aplikasi** → tandai → **Tambah ke folder**. Tahan-lama aplikasi di folder otomatis untuk *Keluarkan dari folder otomatis* / *Pindahkan ke koleksi lain…*; menu ⋮ juga punya *Keluarkan semua dari folder ini* dan *Matikan auto kolek*.
- **Wallpaper**: Pengaturan → bagian WALLPAPER → *Pilih gambar* → nyalakan *Ganti wallpaper saat launcher aktif* (atau tekan *Terapkan sekarang*).

### Arti toggle di Pengaturan

| Toggle | Bawaan | Efek |
|---|---|---|
| Auto kolek aplikasi sejenis | NYALA | Mengelompokkan aplikasi sejenis ke folder otomatis. Mati = semua aplikasi tampil lepas (koleksi manual tetap tampil). |
| Urutkan otomatis sesuai abjad | NYALA | Folder/koleksi di depan (A–Z, tetap di halaman awal), lalu aplikasi lepas A–Z. Mati = folder di depan, lalu aplikasi terbaru dipasang lebih dulu. |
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
        │   ├── MainActivity.kt         # layar utama: pager grid, search, dots, dock 5 slot, menu tahan-lama
        │   ├── DockStore.kt            # simpan 5 slot dock (app:/folder:)
        │   ├── DockPickActivity.kt      # pemilih isi slot: koleksi / folder otomatis / aplikasi + cari
        │   ├── CellBinder.kt           # binder ikon sel (dipakai grid dan dock)
        │   ├── PageAdapter.kt          # 1 item RecyclerView = 1 halaman penuh (tanpa halaman kosong)
        │   ├── GridBuilder.kt          # aturan susun: folder manual + auto kolek + urutan
        │   ├── AutoCollect.kt          # kamus kategori + pengelompokan kata depan
        │   ├── CollectionStore.kt      # simpan koleksi (JSON di SharedPreferences)
        │   ├── AppEntry.kt / AppLoader # daftar aplikasi dari PackageManager
        │   ├── IconLoader.kt           # muat ikon di latar belakang + LruCache
        │   ├── CollectionActivity.kt   # isi folder koleksi
        │   ├── AppGridAdapter.kt
        │   ├── PickerActivity.kt       # pilih banyak aplikasi (ikon kecil + cari) → koleksi / tambah ke folder / **uninstall** (1 atau banyak)
        │   ├── PickerFilter.kt        # aturan sembunyikan anggota lama + saring pencarian
        │   ├── AutoExtraStore.kt       # anggota tambahan pilihan pengguna untuk folder otomatis
        │   ├── PickerAdapter.kt
        │   ├── SettingsActivity.kt     # semua toggle + kelola koleksi + tersembunyi
        │   ├── WallpaperHelper.kt      # hanya jalan kalau diizinkan pengguna
        │   ├── ApkFinderActivity.kt    # cari file .apk di Download + pasang
        │   ├── ApkAdapter.kt
        │   ├── Ui.kt                   # helper dialog / toast / buka aplikasi / uninstall / minta launcher default
        │   ├── AppCleanup.kt           # bersihkan data sisa setelah aplikasi di-uninstall
        │   └── Prefs.kt
        ├── main/res/                   # layout, drawable vektor, styles, ikon adaptif
        └── test/java/.../GridBuilderTest.kt     # 13 unit test logika auto kolek, urutan, search, hidden, pengecualian, anggota tambahan
        └── test/java/.../PickerFilterTest.kt  # 6 unit test aturan daftar pemilih + pencarian dalam koleksi
        └── test/java/.../DockStoreTest.kt     # 5 unit test penyimpanan dock
```

## 6. Build ulang

Prasyarat: JDK 17, Android SDK Platform 34 + Build-Tools 34.0.0.

```bash
./gradlew assembleRelease        # hasil: app/build/outputs/apk/release/app-release.apk
./gradlew testReleaseUnitTest    # 25 unit test
```

Atau buka folder `LauncherRingan` di Android Studio (Ladybug / Giraffe+ dengan JDK 17) lalu *Build → Generate Signed App Bundle / APK*.

Catatan kunci: APK ini ditandatangani dengan keystore pribadi `keystore/launcher-ringan.jks` (alias & password: `launcherringan`). Simpan file itu kalau ingin update APK dengan tanda tangan yang sama (agar bisa menimpa instalasi lama). Untuk Play Store, ganti dengan kunci rilis milikmu sendiri.

## 7. Hasil verifikasi

- APK release v1.8: **204.928 byte (± 200 KB)**, ditandatangani, zipaligned, R8 + shrink resources aktif.
- Izin di APK: hanya `SET_WALLPAPER`, `REQUEST_INSTALL_PACKAGES` (tidak ada INTERNET).
- `aapt2 dump badging`: package `com.ringan.launcher`, versionCode 9, versionName 1.8, minSdk 26, targetSdk 34, label *Launcher Ringan*, komponen `launcher` terdaftar.
- 6 activity ada di `classes.dex`: MainActivity, CollectionActivity, PickerActivity, SettingsActivity, ApkFinderActivity, DockPickActivity. Resource dock (`id/dock`, `layout/activity_dock_pick`, `layout/item_dock_pick`, `drawable/ic_add`) ada di APK — kotak latar `bg_dock` sudah dihapus.
- Unit test: 25/25 lulus (14 test GridBuilder, 6 test PickerFilter, 5 test DockStore).

## 8. Batasan yang perlu diketahui

- **Auto kolek berbasis aturan** (kamus kata kunci nama aplikasi/paket + kata depan sama), bukan AI. Aplikasi dengan nama yang tidak umum bisa masuk folder yang kurang tepat — buat koleksi manual untuk merapikannya (koleksi manual selalu menang atas auto kolek).
- **Pencarian file APK** hanya memindai file yang terindeks MediaStore (umumnya folder Download). File di folder lain / kartu SD yang tidak terindeks tidak muncul.
- **Ganti wallpaper** hanya mengganti wallpaper utama (FLAG_SYSTEM), bukan lock screen.
- Tampilan memakai tema gelap; ikon & label di layar utama berwarna putih dengan bayangan agar terbaca di wallpaper terang maupun gelap.
- **Dock bawah** berisi maksimal 5 slot (tidak bisa digeser atau ditukar posisinya; atur ulang tiap slot lewat tahan-lama). Isi dock mengikuti aplikasi/koleksi yang ada di layar utama — kalau aplikasi dihapus atau disembunyikan, slot itu kembali kosong (＋).
- **Uninstall** memakai layar uninstall bawaan sistem, jadi tiap aplikasi tetap minta konfirmasi sendiri (Android tidak mengizinkan launcher menghapus diam-diam). Aplikasi sistem bawaan pabrik bisa ditolak/dibatalkan oleh sistem.
- Tidak ada drag-and-drop untuk mengubah urutan manual (urutan diatur oleh toggle abjad / waktu pasang).