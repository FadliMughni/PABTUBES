package com.example.sikobar.data

/**
 * Data contoh agar setiap layar bisa langsung dicoba tanpa backend.
 * Ringkasannya sama dengan desain Figma: 128 produk, 7 stok menipis,
 * 2 stok habis, nilai stok ±Rp12,4 jt, dan 34 transaksi kasir hari ini (86 pcs).
 */
object SampleData {

    val owner = User("Sari Wulandari", "sari@tokobusari.id", UserRole.OWNER)
    val cashier = User("Rina Anggraini", "rina.kasir@tokobusari.id", UserRole.CASHIER)

    val store = StoreInfo(
        name = "Toko Kelontong Bu Sari",
        address = "Jl. Melati No. 12, Bandung"
    )

    val categories = listOf(
        Category(1, "Sembako"),
        Category(2, "Minuman"),
        Category(3, "Makanan Ringan"),
        Category(4, "Makanan Instan"),
        Category(5, "Bumbu Dapur"),
        Category(6, "Kebersihan"),
        Category(7, "Perlengkapan Bayi"),
    )

    val products = listOf(
        Product(1, "Beras Ramos Setra 5 kg", "Sembako", "BR-001", 63000, 68000, 24, 5, "sak", "UD Padi Makmur"),
        Product(2, "Minyak Goreng Bimoli 2 L", "Sembako", "MG-002", 34000, 38500, 4, 10, "botol", "CV Sumber Rejeki"),
        Product(3, "Indomie Goreng 85 g", "Makanan Instan", "IM-010", 2800, 3500, 120, 40, "pcs", "PT Indomarco"),
        Product(4, "Gula Pasir Gulaku 1 kg", "Sembako", "GL-004", 15000, 17000, 0, 10, "pcs", "CV Sumber Rejeki"),
        Product(5, "Aqua Botol 600 ml", "Minuman", "AQ-021", 3000, 4000, 48, 24, "botol", "PT Tirta Investama"),
        Product(6, "Sabun Lifebuoy 75 g", "Kebersihan", "SB-030", 3600, 4500, 30, 10, "pcs", "PT Unilever"),
        Product(7, "Kopi Kapal Api Sachet", "Minuman", "KP-015", 1100, 1500, 60, 20, "pcs", "UD Sinar Jaya"),
        Product(8, "Kecap Bango Manis 520 ml", "Bumbu Dapur", "KC-007", 21000, 24500, 9, 6, "botol", "PT Unilever"),
        Product(9, "Beras Pandan Wangi 5 kg", "Sembako", "SM-001", 55800, 68000, 11, 2, "sak", "CV Sumber Rejeki"),
        Product(10, "Beras Rojolele 2,5 kg", "Sembako", "SM-002", 29500, 36000, 3, 2, "sak", "CV Sumber Rejeki"),
        Product(11, "Minyak Goreng Sania 1 L", "Sembako", "SM-003", 15600, 19000, 10, 8, "botol", "CV Sumber Rejeki"),
        Product(12, "Minyak Goreng Tropical 2 L", "Sembako", "SM-004", 30300, 37000, 11, 2, "botol", "CV Sumber Rejeki"),
        Product(13, "Minyak Goreng Filma 1 L", "Sembako", "SM-005", 16400, 20000, 10, 2, "botol", "CV Sumber Rejeki"),
        Product(14, "Gula Pasir Rose Brand 1 kg", "Sembako", "SM-006", 14400, 17500, 13, 3, "pcs", "CV Sumber Rejeki"),
        Product(15, "Gula Merah Aren 500 g", "Sembako", "SM-007", 11500, 14000, 4, 3, "pcs", "CV Sumber Rejeki"),
        Product(16, "Telur Ayam 1 kg", "Sembako", "SM-008", 23000, 28000, 3, 2, "kg", "CV Sumber Rejeki"),
        Product(17, "Tepung Terigu Segitiga Biru 1 kg", "Sembako", "SM-009", 11100, 13500, 11, 10, "pcs", "CV Sumber Rejeki"),
        Product(18, "Tepung Beras Rose Brand 500 g", "Sembako", "SM-010", 6600, 8000, 11, 10, "pcs", "CV Sumber Rejeki"),
        Product(19, "Tepung Tapioka 500 g", "Sembako", "SM-011", 5700, 7000, 7, 4, "pcs", "CV Sumber Rejeki"),
        Product(20, "Garam Refina 250 g", "Sembako", "SM-012", 3300, 4000, 13, 6, "pcs", "CV Sumber Rejeki"),
        Product(21, "Susu Kental Manis Frisian Flag 370 g", "Sembako", "SM-013", 10200, 12500, 15, 10, "pcs", "CV Sumber Rejeki"),
        Product(22, "Susu Kental Manis Indomilk 370 g", "Sembako", "SM-014", 9800, 12000, 5, 4, "pcs", "CV Sumber Rejeki"),
        Product(23, "Mentega Blue Band 200 g", "Sembako", "SM-015", 9000, 11000, 19, 10, "pcs", "CV Sumber Rejeki"),
        Product(24, "Kacang Hijau 500 g", "Sembako", "SM-016", 10700, 13000, 17, 10, "pcs", "CV Sumber Rejeki"),
        Product(25, "Kacang Tanah 500 g", "Sembako", "SM-017", 13100, 16000, 9, 4, "pcs", "CV Sumber Rejeki"),
        Product(26, "Bihun Jagung 175 g", "Sembako", "SM-018", 5300, 6500, 9, 6, "pcs", "CV Sumber Rejeki"),
        Product(27, "Mie Telur Cap 3 Ayam 200 g", "Sembako", "SM-019", 6200, 7500, 13, 10, "pcs", "CV Sumber Rejeki"),
        Product(28, "Teh Celup Sariwangi 25s", "Sembako", "SM-020", 5700, 7000, 7, 6, "pcs", "CV Sumber Rejeki"),
        Product(29, "Teh Tubruk Cap Botol 40 g", "Sembako", "SM-021", 3700, 4500, 17, 10, "pcs", "CV Sumber Rejeki"),
        Product(30, "Le Minerale 600 ml", "Minuman", "MN-001", 2900, 3500, 11, 10, "botol", "PT Tirta Investama"),
        Product(31, "Le Minerale 1,5 L", "Minuman", "MN-002", 5300, 6500, 11, 10, "botol", "PT Tirta Investama"),
        Product(32, "Aqua Galon Isi Ulang 19 L", "Minuman", "MN-003", 16400, 20000, 12, 2, "pcs", "PT Tirta Investama"),
        Product(33, "Teh Pucuk Harum 350 ml", "Minuman", "MN-004", 3300, 4000, 1, 3, "botol", "PT Tirta Investama"),
        Product(34, "Teh Botol Sosro 450 ml", "Minuman", "MN-005", 4100, 5000, 11, 5, "botol", "PT Tirta Investama"),
        Product(35, "Fruit Tea Apel 500 ml", "Minuman", "MN-006", 4500, 5500, 13, 3, "botol", "PT Tirta Investama"),
        Product(36, "Pocari Sweat 500 ml", "Minuman", "MN-007", 6200, 7500, 16, 8, "botol", "PT Tirta Investama"),
        Product(37, "Floridina Jeruk 360 ml", "Minuman", "MN-008", 2900, 3500, 4, 3, "botol", "PT Tirta Investama"),
        Product(38, "Good Day Cappuccino Sachet", "Minuman", "MN-009", 1400, 1700, 6, 5, "pcs", "PT Tirta Investama"),
        Product(39, "Nescafe Classic Sachet", "Minuman", "MN-010", 1200, 1500, 14, 8, "pcs", "PT Tirta Investama"),
        Product(40, "ABC Susu Kopi Sachet", "Minuman", "MN-011", 1200, 1500, 18, 8, "pcs", "PT Tirta Investama"),
        Product(41, "Ultra Milk Coklat 250 ml", "Minuman", "MN-012", 5300, 6500, 10, 8, "pcs", "PT Tirta Investama"),
        Product(42, "Bear Brand 189 ml", "Minuman", "MN-013", 8600, 10500, 11, 5, "pcs", "PT Tirta Investama"),
        Product(43, "Coca-Cola 390 ml", "Minuman", "MN-014", 4900, 6000, 10, 8, "botol", "PT Tirta Investama"),
        Product(44, "Sprite 390 ml", "Minuman", "MN-015", 4900, 6000, 9, 8, "botol", "PT Tirta Investama"),
        Product(45, "Kratingdaeng 150 ml", "Minuman", "MN-016", 5700, 7000, 4, 3, "botol", "PT Tirta Investama"),
        Product(46, "Chitato Sapi Panggang 68 g", "Makanan Ringan", "MR-001", 9400, 11500, 12, 8, "pcs", "UD Sinar Jaya"),
        Product(47, "Chitato Keju 68 g", "Makanan Ringan", "MR-002", 9400, 11500, 16, 8, "pcs", "UD Sinar Jaya"),
        Product(48, "Qtela Singkong Balado 60 g", "Makanan Ringan", "MR-003", 6600, 8000, 9, 8, "pcs", "UD Sinar Jaya"),
        Product(49, "Taro Net Seaweed 65 g", "Makanan Ringan", "MR-004", 7000, 8500, 18, 8, "pcs", "UD Sinar Jaya"),
        Product(50, "Lays Rumput Laut 68 g", "Makanan Ringan", "MR-005", 9000, 11000, 4, 3, "pcs", "UD Sinar Jaya"),
        Product(51, "Potabee BBQ 68 g", "Makanan Ringan", "MR-006", 8600, 10500, 16, 8, "pcs", "UD Sinar Jaya"),
        Product(52, "Kusuka Keripik Singkong 180 g", "Makanan Ringan", "MR-007", 10700, 13000, 14, 8, "pcs", "UD Sinar Jaya"),
        Product(53, "Oreo Vanilla 133 g", "Makanan Ringan", "MR-008", 7800, 9500, 3, 5, "pcs", "UD Sinar Jaya"),
        Product(54, "Roma Kelapa 300 g", "Makanan Ringan", "MR-009", 9000, 11000, 13, 3, "pcs", "UD Sinar Jaya"),
        Product(55, "Roma Malkist Crackers 135 g", "Makanan Ringan", "MR-010", 6200, 7500, 6, 5, "pcs", "UD Sinar Jaya"),
        Product(56, "Biskuat Coklat 134 g", "Makanan Ringan", "MR-011", 6600, 8000, 18, 8, "pcs", "UD Sinar Jaya"),
        Product(57, "Khong Guan Kaleng Mini", "Makanan Ringan", "MR-012", 20500, 25000, 3, 2, "pcs", "UD Sinar Jaya"),
        Product(58, "Beng-Beng 20 g", "Makanan Ringan", "MR-013", 2000, 2500, 15, 10, "pcs", "UD Sinar Jaya"),
        Product(59, "SilverQueen Mede 58 g", "Makanan Ringan", "MR-014", 12700, 15500, 0, 6, "pcs", "UD Sinar Jaya"),
        Product(60, "Chocolatos Wafer 16 g", "Makanan Ringan", "MR-015", 800, 1000, 18, 8, "pcs", "UD Sinar Jaya"),
        Product(61, "Tango Wafer Coklat 130 g", "Makanan Ringan", "MR-016", 7400, 9000, 6, 5, "pcs", "UD Sinar Jaya"),
        Product(62, "Nabati Keju 50 g", "Makanan Ringan", "MR-017", 2000, 2500, 11, 5, "pcs", "UD Sinar Jaya"),
        Product(63, "Richeese Ahh 18 g", "Makanan Ringan", "MR-018", 800, 1000, 13, 5, "pcs", "UD Sinar Jaya"),
        Product(64, "Sukro Kacang Original 100 g", "Makanan Ringan", "MR-019", 4900, 6000, 10, 8, "pcs", "UD Sinar Jaya"),
        Product(65, "Garuda Kacang Kulit 100 g", "Makanan Ringan", "MR-020", 7400, 9000, 13, 5, "pcs", "UD Sinar Jaya"),
        Product(66, "Twistko Jagung Bakar 70 g", "Makanan Ringan", "MR-021", 4900, 6000, 5, 3, "pcs", "UD Sinar Jaya"),
        Product(67, "Cheetos Jagung Bakar 68 g", "Makanan Ringan", "MR-022", 8200, 10000, 15, 5, "pcs", "UD Sinar Jaya"),
        Product(68, "Pilus Garuda 95 g", "Makanan Ringan", "MR-023", 5300, 6500, 18, 8, "pcs", "UD Sinar Jaya"),
        Product(69, "Momogi Jagung 8 g", "Makanan Ringan", "MR-024", 400, 500, 15, 5, "pcs", "UD Sinar Jaya"),
        Product(70, "Kacang Atom Garuda 100 g", "Makanan Ringan", "MR-025", 7000, 8500, 9, 3, "pcs", "UD Sinar Jaya"),
        Product(71, "Astor Coklat 150 g", "Makanan Ringan", "MR-026", 13100, 16000, 13, 3, "pcs", "UD Sinar Jaya"),
        Product(72, "Good Time Cookies 72 g", "Makanan Ringan", "MR-027", 7000, 8500, 12, 8, "pcs", "UD Sinar Jaya"),
        Product(73, "Slai O'lai Strawberry 240 g", "Makanan Ringan", "MR-028", 11500, 14000, 13, 3, "pcs", "UD Sinar Jaya"),
        Product(74, "Malkist Abon 105 g", "Makanan Ringan", "MR-029", 7000, 8500, 6, 5, "pcs", "UD Sinar Jaya"),
        Product(75, "Permen Kopiko 150 g", "Makanan Ringan", "MR-030", 7000, 8500, 6, 5, "pcs", "UD Sinar Jaya"),
        Product(76, "Permen Relaxa 125 g", "Makanan Ringan", "MR-031", 4900, 6000, 12, 8, "pcs", "UD Sinar Jaya"),
        Product(77, "Mentos Mint Roll", "Makanan Ringan", "MR-032", 2500, 3000, 9, 5, "pcs", "UD Sinar Jaya"),
        Product(78, "Indomie Soto 70 g", "Makanan Instan", "MI-001", 2700, 3300, 9, 3, "pcs", "PT Indomarco"),
        Product(79, "Indomie Kari Ayam 72 g", "Makanan Instan", "MI-002", 2800, 3400, 9, 5, "pcs", "PT Indomarco"),
        Product(80, "Indomie Ayam Bawang 69 g", "Makanan Instan", "MI-003", 2700, 3300, 7, 5, "pcs", "PT Indomarco"),
        Product(81, "Mie Sedaap Goreng 90 g", "Makanan Instan", "MI-004", 2800, 3400, 4, 3, "pcs", "PT Indomarco"),
        Product(82, "Mie Sedaap Soto 75 g", "Makanan Instan", "MI-005", 2700, 3300, 6, 5, "pcs", "PT Indomarco"),
        Product(83, "Sarimi Isi 2 Ayam Kecap 126 g", "Makanan Instan", "MI-006", 3700, 4500, 11, 5, "pcs", "PT Indomarco"),
        Product(84, "Supermi Ayam Bawang 70 g", "Makanan Instan", "MI-007", 2500, 3000, 6, 5, "pcs", "PT Indomarco"),
        Product(85, "Pop Mie Ayam 75 g", "Makanan Instan", "MI-008", 4900, 6000, 16, 8, "pcs", "PT Indomarco"),
        Product(86, "Bubur Instan Sun 120 g", "Makanan Instan", "MI-009", 7800, 9500, 6, 5, "pcs", "PT Indomarco"),
        Product(87, "Sarden ABC Tomat 155 g", "Makanan Instan", "MI-010", 9000, 11000, 15, 5, "pcs", "PT Indomarco"),
        Product(88, "Kornet Pronas 198 g", "Makanan Instan", "MI-011", 18000, 22000, 9, 2, "pcs", "PT Indomarco"),
        Product(89, "Nugget Fiesta 500 g", "Makanan Instan", "MI-012", 34400, 42000, 1, 2, "pcs", "PT Indomarco"),
        Product(90, "Sosis So Nice 20 g", "Makanan Instan", "MI-013", 1600, 2000, 16, 8, "pcs", "PT Indomarco"),
        Product(91, "Energen Coklat Sachet", "Makanan Instan", "MI-014", 1600, 2000, 11, 3, "pcs", "PT Indomarco"),
        Product(92, "Masako Ayam 100 g", "Bumbu Dapur", "BD-001", 4900, 6000, 9, 3, "pcs", "PT Unilever"),
        Product(93, "Royco Sapi 100 g", "Bumbu Dapur", "BD-002", 4900, 6000, 18, 8, "pcs", "PT Unilever"),
        Product(94, "Saus Sambal ABC 335 ml", "Bumbu Dapur", "BD-003", 10700, 13000, 4, 8, "botol", "PT Unilever"),
        Product(95, "Saus Tomat Del Monte 340 ml", "Bumbu Dapur", "BD-004", 10200, 12500, 9, 8, "botol", "PT Unilever"),
        Product(96, "Kecap ABC Manis 275 ml", "Bumbu Dapur", "BD-005", 9000, 11000, 9, 5, "botol", "PT Unilever"),
        Product(97, "Bumbu Racik Indofood Nasi Goreng", "Bumbu Dapur", "BD-006", 2000, 2500, 7, 5, "pcs", "PT Unilever"),
        Product(98, "Sajiku Tepung Bumbu 80 g", "Bumbu Dapur", "BD-007", 3300, 4000, 4, 3, "pcs", "PT Unilever"),
        Product(99, "Ladaku Merica Bubuk 4 g", "Bumbu Dapur", "BD-008", 800, 1000, 11, 5, "pcs", "PT Unilever"),
        Product(100, "Desaku Kunyit Bubuk 8 g", "Bumbu Dapur", "BD-009", 1200, 1500, 9, 3, "pcs", "PT Unilever"),
        Product(101, "Terasi Udang ABC", "Bumbu Dapur", "BD-010", 2500, 3000, 7, 5, "pcs", "PT Unilever"),
        Product(102, "Santan Kara 65 ml", "Bumbu Dapur", "BD-011", 3300, 4000, 9, 8, "pcs", "PT Unilever"),
        Product(103, "Sabun Lux Soft Touch 85 g", "Kebersihan", "KB-001", 3700, 4500, 13, 3, "pcs", "PT Unilever"),
        Product(104, "Sabun Giv Putih 76 g", "Kebersihan", "KB-002", 2500, 3000, 7, 5, "pcs", "PT Unilever"),
        Product(105, "Shampoo Sunsilk Sachet", "Kebersihan", "KB-003", 800, 1000, 6, 5, "pcs", "PT Unilever"),
        Product(106, "Shampoo Pantene 70 ml", "Kebersihan", "KB-004", 11500, 14000, 9, 3, "botol", "PT Unilever"),
        Product(107, "Pasta Gigi Pepsodent 190 g", "Kebersihan", "KB-005", 11100, 13500, 6, 5, "pcs", "PT Unilever"),
        Product(108, "Sikat Gigi Formula", "Kebersihan", "KB-006", 4900, 6000, 9, 8, "pcs", "PT Unilever"),
        Product(109, "Rinso Anti Noda 770 g", "Kebersihan", "KB-007", 19700, 24000, 11, 2, "pcs", "PT Unilever"),
        Product(110, "So Klin Pewangi 800 ml", "Kebersihan", "KB-008", 11500, 14000, 19, 10, "pcs", "PT Unilever"),
        Product(111, "Sunlight Jeruk Nipis 755 ml", "Kebersihan", "KB-009", 13900, 17000, 2, 6, "pcs", "PT Unilever"),
        Product(112, "Wipol Karbol Cemara 780 ml", "Kebersihan", "KB-010", 13100, 16000, 11, 6, "botol", "PT Unilever"),
        Product(113, "Baygon Semprot 600 ml", "Kebersihan", "KB-011", 31200, 38000, 8, 2, "botol", "PT Unilever"),
        Product(114, "Tisu Paseo 250 sheet", "Kebersihan", "KB-012", 12300, 15000, 4, 3, "pcs", "PT Unilever"),
        Product(115, "Molto Pewangi Sachet", "Kebersihan", "KB-013", 800, 1000, 4, 3, "pcs", "PT Unilever"),
        Product(116, "Popok Mamy Poko M 20", "Perlengkapan Bayi", "PB-001", 39400, 48000, 1, 2, "pcs", "CV Ananda Sehat"),
        Product(117, "Popok Sweety Silver L 18", "Perlengkapan Bayi", "PB-002", 42600, 52000, 6, 2, "pcs", "CV Ananda Sehat"),
        Product(118, "Bedak My Baby 100 g", "Perlengkapan Bayi", "PB-003", 9000, 11000, 9, 3, "pcs", "CV Ananda Sehat"),
        Product(119, "Minyak Telon My Baby 60 ml", "Perlengkapan Bayi", "PB-004", 15600, 19000, 9, 8, "botol", "CV Ananda Sehat"),
        Product(120, "Sabun Zwitsal Baby 100 g", "Perlengkapan Bayi", "PB-005", 7000, 8500, 12, 8, "pcs", "CV Ananda Sehat"),
        Product(121, "Shampoo Zwitsal 100 ml", "Perlengkapan Bayi", "PB-006", 11900, 14500, 9, 3, "botol", "CV Ananda Sehat"),
        Product(122, "Tisu Basah Mitu 50 s", "Perlengkapan Bayi", "PB-007", 9800, 12000, 13, 3, "pcs", "CV Ananda Sehat"),
        Product(123, "Susu SGM Eksplor 400 g", "Perlengkapan Bayi", "PB-008", 39400, 48000, 9, 2, "pcs", "CV Ananda Sehat"),
        Product(124, "Bubur SUN Bayi 120 g", "Perlengkapan Bayi", "PB-009", 8600, 10500, 5, 4, "pcs", "CV Ananda Sehat"),
        Product(125, "Cotton Bud Johnson", "Perlengkapan Bayi", "PB-010", 7400, 9000, 11, 4, "pcs", "CV Ananda Sehat"),
        Product(126, "Minyak Kayu Putih Cap Lang 60 ml", "Perlengkapan Bayi", "PB-011", 18900, 23000, 6, 2, "botol", "CV Ananda Sehat"),
        Product(127, "Biskuit Milna 130 g", "Perlengkapan Bayi", "PB-012", 12300, 15000, 14, 5, "pcs", "CV Ananda Sehat"),
        Product(128, "Promina Puffs 15 g", "Perlengkapan Bayi", "PB-013", 7800, 9500, 14, 5, "pcs", "CV Ananda Sehat"),
    )

    fun activities(now: Long = System.currentTimeMillis()): List<StockActivity> {
        val minute = 60_000L
        val day = 24 * 60 * minute
        val list = mutableListOf(
            // Tiga aktivitas terakhir seperti di frame "Dashboard Kasir"
            StockActivity(1, 3, "Indomie Goreng 85 g", StockType.OUT, 5, now - 20 * minute, "Rina"),
            StockActivity(2, 5, "Aqua Botol 600 ml", StockType.OUT, 12, now - 42 * minute, "Rina"),
            StockActivity(3, 7, "Kopi Kapal Api Sachet", StockType.OUT, 10, now - 57 * minute, "Rina"),
        )
        // 31 penjualan kecil lain hari ini, total 59 pcs -> 34 transaksi / 86 pcs.
        val todayItems = listOf(3, 7, 5, 9, 14, 21, 30, 44, 52, 60, 71, 88)
        for (i in 0 until 31) {
            val qty = if (i < 28) 2 else 1 // 28 x 2 + 3 x 1 = 59 pcs
            val id = todayItems[i % todayItems.size]
            val name = products.first { it.id == id }.name
            // Tersebar di jam-jam sebelumnya, tetap di hari yang sama.
            val ts = (now - 60 * minute - (i + 1) * 3 * minute)
            list.add(StockActivity(4 + i, id, name, StockType.OUT, qty, ts, "Rina"))
        }
        list.add(StockActivity(40, 2, "Minyak Goreng Bimoli 2 L", StockType.OUT, 12, now - 2 * day, "Rina"))
        list.add(StockActivity(41, 2, "Minyak Goreng Bimoli 2 L", StockType.IN, 24, now - 9 * day, "Sari", "Kiriman dari agen"))
        list.add(StockActivity(42, 1, "Beras Ramos Setra 5 kg", StockType.IN, 20, now - 6 * day, "Sari"))
        return list
    }
}
