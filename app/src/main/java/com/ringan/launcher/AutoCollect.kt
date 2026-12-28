package com.ringan.launcher

/**
 * Aturan "auto kolek aplikasi sejenis".
 * 1) Cocokkan kata kunci di nama aplikasi / nama paket ke kategori.
 * 2) Sisa aplikasi yang tidak cocok dikelompokkan kalau 3+ aplikasi berbagi kata pertama yang sama.
 */
object AutoCollect {

    private val STOP_WORDS = setOf(
        "the", "a", "an", "and", "my", "of", "for", "to", "in", "on", "pro", "free",
        "super", "app", "apps", "mobile", "indonesia", "indonesian", "lite", "plus",
        "new", "go", "max", "mini", "id", "by", "with"
    )

    // Urutan penting: kategori yang lebih spesifik dicek lebih dulu.
    private val RULES: List<Pair<String, List<String>>> = listOf(
        "Musik & Audio" to listOf(
            "music", "musik", "spotify", "audio", "podcast", "radio", "joox", "sound",
            "recorder", "mp3", "musicolet", "wavelet", "jetaudio", "pulsar", "equalizer"
        ),
        "Foto & Video" to listOf(
            "kamera", "camera", "galeri", "gallery", "foto", "photo", "photos", "video",
            "capcut", "snapseed", "lightroom", "pixellab", "canva", "selfie", "beauty",
            "scanner", "camscanner", "picsart", "inshot", "vn", "alight motion", "canva"
        ),
        "Keuangan" to listOf(
            "bank", "banking", "wallet", "dompet", "pay", "paypal", "gopay", "ovo", "dana",
            "shopeepay", "bca", "mybca", "bri", "brimo", "bni", "mandiri", "livin", "jago",
            "seabank", "invest", "saham", "stock", "crypto", "binance", "tokocrypto", "pajak",
            "asuransi", "kredit", "pinjol", "finance", "fintech", "money", "uang"
        ),
        "Sosial & Chat" to listOf(
            "whatsapp", "telegram", "instagram", "facebook", "messenger", "tiktok", "twitter",
            "threads", "line", "discord", "signal", "chat", "sosial", "social", "community",
            "forum", "reddit", "snapchat", "pinterest", "linkedin", "tinder", "badoo"
        ),
        "Belanja" to listOf(
            "shop", "shopee", "tokopedia", "lazada", "blibli", "bukalapak", "olx", "amazon",
            "aliexpress", "marketplace", "jual", "beli", "toko"
        ),
        "Transportasi" to listOf(
            "gojek", "grab", "maxim", "travel", "maps", "map", "navigasi", "tiket",
            "traveloka", "uber", "kereta", "bus", "flight", "pesawat", "parkir", "gps"
        ),
        "Kesehatan" to listOf(
            "health", "sehat", "fitness", "step", "strava", "halodoc", "alodokter", "sleep",
            "kalori", "dokter", "obat", "apotek", "workout", "gym", "diet"
        ),
        "Produktivitas" to listOf(
            "docs", "sheet", "slides", "word", "excel", "notes", "catatan", "calendar",
            "kalender", "drive", "mail", "email", "gmail", "keep", "notion", "todo", "tugas",
            "reminder", "pengingat", "office", "pdf", "translate"
        ),
        "Berita & Baca" to listOf(
            "news", "berita", "kompas", "detik", "medium", "reader", "book", "ebook", "novel",
            "wattpad", "manga", "comic", "baca", "liputan", "cnn", "bbc"
        ),
        "Streaming & TV" to listOf(
            "youtube", "netflix", "vidio", "wetv", "iqiyi", "viu", "disney", "prime video",
            "hbo", "mola", "tv", "stream", "drama", "film"
        ),
        "Pendidikan" to listOf(
            "belajar", "sekolah", "school", "ruangguru", "zenius", "quiz", "duolingo", "kamus",
            "dictionary", "kursus", "edukasi", "kampus", "kuliah", "ujian"
        ),
        "Game" to listOf(
            "game", "games", "garena", "pubg", "roblox", "minecraft", "clash", "mobile legends",
            "free fire", "among us", "genshin", "honor of kings", "call of duty", "cod",
            "stumble", "ludo", "chess", "catur", "solitaire", "puzzle", "billiard", "8 ball"
        ),
        "Utilitas" to listOf(
            "file", "files", "manager", "calculator", "kalkulator", "flashlight", "senter",
            "clock", "jam", "alarm", "weather", "cuaca", "settings", "pengaturan", "compass",
            "qr", "barcode", "vpn", "cleaner", "antivirus", "backup", "transfer", "share",
            "shareit", "bluetooth", "wifi", "speedtest", "battery", "baterai"
        )
    )

    /** Cocokkan kata kunci sebagai kata utuh (atau awalan/akhiran untuk kata panjang). */
    private fun labelHas(label: String, k: String): Boolean {
        if (k.contains(' ')) return label.contains(k)
        if (label == k) return true
        var idx = label.indexOf(k)
        while (idx >= 0) {
            val before = if (idx == 0) ' ' else label[idx - 1]
            val after = if (idx + k.length >= label.length) ' ' else label[idx + k.length]
            if (!before.isLetterOrDigit() && !after.isLetterOrDigit()) return true
            idx = label.indexOf(k, idx + 1)
        }
        if (k.length >= 4 && (label.startsWith(k) || label.endsWith(k))) return true
        return false
    }

    fun categoryOf(app: AppEntry): String? {
        val label = app.labelLower
        val segments = app.pkg.lowercase().split('.')
        for ((cat, keys) in RULES) {
            for (k in keys) {
                if (labelHas(label, k)) return cat
                for (seg in segments) {
                    if (seg == k) return cat
                    if (k.length >= 4 && seg.startsWith(k)) return cat
                    if (k.length >= 5 && seg.contains(k)) return cat
                }
            }
        }
        return null
    }

    /** Kata pertama nama aplikasi untuk pengelompokan cadangan (mis. "Google ..."). */
    fun firstWord(label: String): String? {
        val w = label.trim().split(Regex("\\s+")).firstOrNull()
            ?.lowercase()
            ?.replace(Regex("[^a-z0-9]"), "") ?: return null
        if (w.length < 3 || w in STOP_WORDS || w.all { it.isDigit() }) return null
        return w
    }
}
