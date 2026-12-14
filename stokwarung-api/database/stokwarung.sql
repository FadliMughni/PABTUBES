-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: stokwarung
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `stokwarung`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `stokwarung` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `stokwarung`;

--
-- Table structure for table `kategori`
--

DROP TABLE IF EXISTS `kategori`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `kategori` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `toko_id` bigint(20) unsigned NOT NULL,
  `nama` varchar(50) NOT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `kategori_toko_id_nama_unique` (`toko_id`,`nama`),
  CONSTRAINT `kategori_toko_id_foreign` FOREIGN KEY (`toko_id`) REFERENCES `toko` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kategori`
--

LOCK TABLES `kategori` WRITE;
/*!40000 ALTER TABLE `kategori` DISABLE KEYS */;
INSERT INTO `kategori` VALUES (1,1,'Sembako','2026-12-14 11:23:48','2026-12-14 11:23:48'),(2,1,'Makanan Instan','2026-12-14 11:23:48','2026-12-14 11:23:48'),(3,1,'Minuman','2026-12-14 11:23:48','2026-12-14 11:23:48'),(4,1,'Kebersihan','2026-12-14 11:23:48','2026-12-14 11:23:48'),(5,1,'Bumbu Dapur','2026-12-14 11:23:48','2026-12-14 11:23:48'),(6,1,'Makanan Ringan','2026-12-14 11:23:48','2026-12-14 11:23:48'),(7,1,'Perlengkapan Bayi','2026-12-14 11:23:48','2026-12-14 11:23:48');
/*!40000 ALTER TABLE `kategori` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `migrations`
--

DROP TABLE IF EXISTS `migrations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `migrations` (
  `id` int(10) unsigned NOT NULL AUTO_INCREMENT,
  `migration` varchar(255) NOT NULL,
  `batch` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `migrations`
--

LOCK TABLES `migrations` WRITE;
/*!40000 ALTER TABLE `migrations` DISABLE KEYS */;
INSERT INTO `migrations` VALUES (1,'2026_12_14_000001_create_toko_table',1),(2,'2026_12_14_000002_create_users_table',1),(3,'2026_12_14_000003_create_kategori_table',1),(4,'2026_12_14_000004_create_produk_table',1),(5,'2026_12_14_000005_create_transaksi_stok_table',1),(6,'2026_12_14_000006_create_personal_access_tokens_table',1);
/*!40000 ALTER TABLE `migrations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `personal_access_tokens`
--

DROP TABLE IF EXISTS `personal_access_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `personal_access_tokens` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `tokenable_type` varchar(255) NOT NULL,
  `tokenable_id` bigint(20) unsigned NOT NULL,
  `name` text NOT NULL,
  `token` varchar(64) NOT NULL,
  `abilities` text DEFAULT NULL,
  `last_used_at` timestamp NULL DEFAULT NULL,
  `expires_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `personal_access_tokens_token_unique` (`token`),
  KEY `personal_access_tokens_tokenable_type_tokenable_id_index` (`tokenable_type`,`tokenable_id`),
  KEY `personal_access_tokens_expires_at_index` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `personal_access_tokens`
--

LOCK TABLES `personal_access_tokens` WRITE;
/*!40000 ALTER TABLE `personal_access_tokens` DISABLE KEYS */;
/*!40000 ALTER TABLE `personal_access_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `produk`
--

DROP TABLE IF EXISTS `produk`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `produk` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `toko_id` bigint(20) unsigned NOT NULL,
  `kategori_id` bigint(20) unsigned DEFAULT NULL,
  `nama` varchar(100) NOT NULL,
  `sku` varchar(50) DEFAULT NULL,
  `satuan` varchar(20) NOT NULL,
  `harga_beli` int(10) unsigned NOT NULL,
  `harga_jual` int(10) unsigned NOT NULL,
  `stok` int(10) unsigned NOT NULL DEFAULT 0,
  `stok_minimum` int(10) unsigned NOT NULL DEFAULT 0,
  `supplier` varchar(100) DEFAULT NULL,
  `foto` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  `deleted_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `produk_toko_id_sku_unique` (`toko_id`,`sku`),
  KEY `produk_kategori_id_foreign` (`kategori_id`),
  CONSTRAINT `produk_kategori_id_foreign` FOREIGN KEY (`kategori_id`) REFERENCES `kategori` (`id`) ON DELETE SET NULL,
  CONSTRAINT `produk_toko_id_foreign` FOREIGN KEY (`toko_id`) REFERENCES `toko` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=129 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `produk`
--

LOCK TABLES `produk` WRITE;
/*!40000 ALTER TABLE `produk` DISABLE KEYS */;
INSERT INTO `produk` VALUES (1,1,7,'Promina Puffs 15 g','PB-013','pcs',7800,9500,14,5,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(2,1,7,'Biskuit Milna 130 g','PB-012','pcs',12300,15000,14,5,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(3,1,7,'Minyak Kayu Putih Cap Lang 60 ml','PB-011','botol',18900,23000,6,2,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(4,1,7,'Cotton Bud Johnson','PB-010','pcs',7400,9000,11,4,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(5,1,7,'Bubur SUN Bayi 120 g','PB-009','pcs',8600,10500,5,4,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(6,1,7,'Susu SGM Eksplor 400 g','PB-008','pcs',39400,48000,9,2,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(7,1,7,'Tisu Basah Mitu 50 s','PB-007','pcs',9800,12000,13,3,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(8,1,7,'Shampoo Zwitsal 100 ml','PB-006','botol',11900,14500,9,3,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(9,1,7,'Sabun Zwitsal Baby 100 g','PB-005','pcs',7000,8500,12,8,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(10,1,7,'Minyak Telon My Baby 60 ml','PB-004','botol',15600,19000,9,8,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(11,1,7,'Bedak My Baby 100 g','PB-003','pcs',9000,11000,9,3,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(12,1,7,'Popok Sweety Silver L 18','PB-002','pcs',42600,52000,6,2,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(13,1,7,'Popok Mamy Poko M 20','PB-001','pcs',39400,48000,1,2,'CV Ananda Sehat',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(14,1,4,'Molto Pewangi Sachet','KB-013','pcs',800,1000,4,3,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(15,1,4,'Tisu Paseo 250 sheet','KB-012','pcs',12300,15000,4,3,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(16,1,4,'Baygon Semprot 600 ml','KB-011','botol',31200,38000,8,2,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(17,1,4,'Wipol Karbol Cemara 780 ml','KB-010','botol',13100,16000,11,6,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(18,1,4,'Sunlight Jeruk Nipis 755 ml','KB-009','pcs',13900,17000,2,6,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(19,1,4,'So Klin Pewangi 800 ml','KB-008','pcs',11500,14000,19,10,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(20,1,4,'Rinso Anti Noda 770 g','KB-007','pcs',19700,24000,11,2,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(21,1,4,'Sikat Gigi Formula','KB-006','pcs',4900,6000,9,8,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(22,1,4,'Pasta Gigi Pepsodent 190 g','KB-005','pcs',11100,13500,6,5,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(23,1,4,'Shampoo Pantene 70 ml','KB-004','botol',11500,14000,9,3,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(24,1,4,'Shampoo Sunsilk Sachet','KB-003','pcs',800,1000,6,5,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(25,1,4,'Sabun Giv Putih 76 g','KB-002','pcs',2500,3000,7,5,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(26,1,4,'Sabun Lux Soft Touch 85 g','KB-001','pcs',3700,4500,13,3,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(27,1,5,'Santan Kara 65 ml','BD-011','pcs',3300,4000,9,8,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(28,1,5,'Terasi Udang ABC','BD-010','pcs',2500,3000,7,5,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(29,1,5,'Desaku Kunyit Bubuk 8 g','BD-009','pcs',1200,1500,9,3,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(30,1,5,'Ladaku Merica Bubuk 4 g','BD-008','pcs',800,1000,11,5,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(31,1,5,'Sajiku Tepung Bumbu 80 g','BD-007','pcs',3300,4000,4,3,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(32,1,5,'Bumbu Racik Indofood Nasi Goreng','BD-006','pcs',2000,2500,7,5,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(33,1,5,'Kecap ABC Manis 275 ml','BD-005','botol',9000,11000,9,5,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(34,1,5,'Saus Tomat Del Monte 340 ml','BD-004','botol',10200,12500,9,8,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(35,1,5,'Saus Sambal ABC 335 ml','BD-003','botol',10700,13000,4,8,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(36,1,5,'Royco Sapi 100 g','BD-002','pcs',4900,6000,18,8,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(37,1,5,'Masako Ayam 100 g','BD-001','pcs',4900,6000,9,3,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(38,1,2,'Energen Coklat Sachet','MI-014','pcs',1600,2000,11,3,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(39,1,2,'Sosis So Nice 20 g','MI-013','pcs',1600,2000,16,8,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(40,1,2,'Nugget Fiesta 500 g','MI-012','pcs',34400,42000,1,2,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(41,1,2,'Kornet Pronas 198 g','MI-011','pcs',18000,22000,9,2,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(42,1,2,'Sarden ABC Tomat 155 g','MI-010','pcs',9000,11000,15,5,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(43,1,2,'Bubur Instan Sun 120 g','MI-009','pcs',7800,9500,6,5,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(44,1,2,'Pop Mie Ayam 75 g','MI-008','pcs',4900,6000,16,8,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(45,1,2,'Supermi Ayam Bawang 70 g','MI-007','pcs',2500,3000,6,5,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(46,1,2,'Sarimi Isi 2 Ayam Kecap 126 g','MI-006','pcs',3700,4500,11,5,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(47,1,2,'Mie Sedaap Soto 75 g','MI-005','pcs',2700,3300,6,5,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(48,1,2,'Mie Sedaap Goreng 90 g','MI-004','pcs',2800,3400,4,3,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(49,1,2,'Indomie Ayam Bawang 69 g','MI-003','pcs',2700,3300,7,5,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(50,1,2,'Indomie Kari Ayam 72 g','MI-002','pcs',2800,3400,9,5,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(51,1,2,'Indomie Soto 70 g','MI-001','pcs',2700,3300,9,3,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(52,1,6,'Mentos Mint Roll','MR-032','pcs',2500,3000,9,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(53,1,6,'Permen Relaxa 125 g','MR-031','pcs',4900,6000,12,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(54,1,6,'Permen Kopiko 150 g','MR-030','pcs',7000,8500,6,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(55,1,6,'Malkist Abon 105 g','MR-029','pcs',7000,8500,6,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(56,1,6,'Slai O\'lai Strawberry 240 g','MR-028','pcs',11500,14000,13,3,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(57,1,6,'Good Time Cookies 72 g','MR-027','pcs',7000,8500,12,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(58,1,6,'Astor Coklat 150 g','MR-026','pcs',13100,16000,13,3,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(59,1,6,'Kacang Atom Garuda 100 g','MR-025','pcs',7000,8500,9,3,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(60,1,6,'Momogi Jagung 8 g','MR-024','pcs',400,500,15,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(61,1,6,'Pilus Garuda 95 g','MR-023','pcs',5300,6500,18,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(62,1,6,'Cheetos Jagung Bakar 68 g','MR-022','pcs',8200,10000,15,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(63,1,6,'Twistko Jagung Bakar 70 g','MR-021','pcs',4900,6000,5,3,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(64,1,6,'Garuda Kacang Kulit 100 g','MR-020','pcs',7400,9000,13,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(65,1,6,'Sukro Kacang Original 100 g','MR-019','pcs',4900,6000,10,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(66,1,6,'Richeese Ahh 18 g','MR-018','pcs',800,1000,13,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(67,1,6,'Nabati Keju 50 g','MR-017','pcs',2000,2500,11,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(68,1,6,'Tango Wafer Coklat 130 g','MR-016','pcs',7400,9000,6,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(69,1,6,'Chocolatos Wafer 16 g','MR-015','pcs',800,1000,18,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(70,1,6,'SilverQueen Mede 58 g','MR-014','pcs',12700,15500,0,6,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(71,1,6,'Beng-Beng 20 g','MR-013','pcs',2000,2500,15,10,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(72,1,6,'Khong Guan Kaleng Mini','MR-012','pcs',20500,25000,3,2,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(73,1,6,'Biskuat Coklat 134 g','MR-011','pcs',6600,8000,18,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(74,1,6,'Roma Malkist Crackers 135 g','MR-010','pcs',6200,7500,6,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(75,1,6,'Roma Kelapa 300 g','MR-009','pcs',9000,11000,13,3,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(76,1,6,'Oreo Vanilla 133 g','MR-008','pcs',7800,9500,3,5,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(77,1,6,'Kusuka Keripik Singkong 180 g','MR-007','pcs',10700,13000,14,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(78,1,6,'Potabee BBQ 68 g','MR-006','pcs',8600,10500,16,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(79,1,6,'Lays Rumput Laut 68 g','MR-005','pcs',9000,11000,4,3,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(80,1,6,'Taro Net Seaweed 65 g','MR-004','pcs',7000,8500,18,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(81,1,6,'Qtela Singkong Balado 60 g','MR-003','pcs',6600,8000,9,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(82,1,6,'Chitato Keju 68 g','MR-002','pcs',9400,11500,16,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(83,1,6,'Chitato Sapi Panggang 68 g','MR-001','pcs',9400,11500,12,8,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(84,1,3,'Kratingdaeng 150 ml','MN-016','botol',5700,7000,4,3,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(85,1,3,'Sprite 390 ml','MN-015','botol',4900,6000,9,8,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(86,1,3,'Coca-Cola 390 ml','MN-014','botol',4900,6000,10,8,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(87,1,3,'Bear Brand 189 ml','MN-013','pcs',8600,10500,11,5,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(88,1,3,'Ultra Milk Coklat 250 ml','MN-012','pcs',5300,6500,10,8,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(89,1,3,'ABC Susu Kopi Sachet','MN-011','pcs',1200,1500,18,8,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(90,1,3,'Nescafe Classic Sachet','MN-010','pcs',1200,1500,14,8,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(91,1,3,'Good Day Cappuccino Sachet','MN-009','pcs',1400,1700,6,5,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(92,1,3,'Floridina Jeruk 360 ml','MN-008','botol',2900,3500,4,3,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(93,1,3,'Pocari Sweat 500 ml','MN-007','botol',6200,7500,16,8,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(94,1,3,'Fruit Tea Apel 500 ml','MN-006','botol',4500,5500,13,3,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(95,1,3,'Teh Botol Sosro 450 ml','MN-005','botol',4100,5000,11,5,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(96,1,3,'Teh Pucuk Harum 350 ml','MN-004','botol',3300,4000,1,3,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(97,1,3,'Aqua Galon Isi Ulang 19 L','MN-003','pcs',16400,20000,12,2,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(98,1,3,'Le Minerale 1,5 L','MN-002','botol',5300,6500,11,10,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(99,1,3,'Le Minerale 600 ml','MN-001','botol',2900,3500,11,10,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(100,1,1,'Teh Tubruk Cap Botol 40 g','SM-021','pcs',3700,4500,17,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(101,1,1,'Teh Celup Sariwangi 25s','SM-020','pcs',5700,7000,7,6,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(102,1,1,'Mie Telur Cap 3 Ayam 200 g','SM-019','pcs',6200,7500,13,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(103,1,1,'Bihun Jagung 175 g','SM-018','pcs',5300,6500,9,6,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(104,1,1,'Kacang Tanah 500 g','SM-017','pcs',13100,16000,9,4,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(105,1,1,'Kacang Hijau 500 g','SM-016','pcs',10700,13000,17,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(106,1,1,'Mentega Blue Band 200 g','SM-015','pcs',9000,11000,19,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(107,1,1,'Susu Kental Manis Indomilk 370 g','SM-014','pcs',9800,12000,5,4,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(108,1,1,'Susu Kental Manis Frisian Flag 370 g','SM-013','pcs',10200,12500,15,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(109,1,1,'Garam Refina 250 g','SM-012','pcs',3300,4000,13,6,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(110,1,1,'Tepung Tapioka 500 g','SM-011','pcs',5700,7000,7,4,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(111,1,1,'Tepung Beras Rose Brand 500 g','SM-010','pcs',6600,8000,11,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(112,1,1,'Tepung Terigu Segitiga Biru 1 kg','SM-009','pcs',11100,13500,11,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(113,1,1,'Telur Ayam 1 kg','SM-008','kg',23000,28000,3,2,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(114,1,1,'Gula Merah Aren 500 g','SM-007','pcs',11500,14000,4,3,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(115,1,1,'Gula Pasir Rose Brand 1 kg','SM-006','pcs',14400,17500,13,3,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(116,1,1,'Minyak Goreng Filma 1 L','SM-005','botol',16400,20000,10,2,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(117,1,1,'Minyak Goreng Tropical 2 L','SM-004','botol',30300,37000,11,2,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(118,1,1,'Minyak Goreng Sania 1 L','SM-003','botol',15600,19000,10,8,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(119,1,1,'Beras Rojolele 2,5 kg','SM-002','sak',29500,36000,3,2,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(120,1,1,'Beras Pandan Wangi 5 kg','SM-001','sak',55800,68000,11,2,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(121,1,5,'Kecap Bango Manis 520 ml','KC-007','botol',21000,24500,9,6,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(122,1,3,'Kopi Kapal Api Sachet','KP-015','pcs',1100,1500,60,20,'UD Sinar Jaya',NULL,'2026-12-07 11:23:48','2026-12-14 11:23:48',NULL),(123,1,4,'Sabun Lifebuoy 75 g','SB-030','pcs',3600,4500,30,10,'PT Unilever',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(124,1,3,'Aqua Botol 600 ml','AQ-021','botol',3000,4000,48,24,'PT Tirta Investama',NULL,'2026-12-07 11:23:48','2026-12-14 11:23:48',NULL),(125,1,1,'Gula Pasir Gulaku 1 kg','GL-004','pcs',15000,17000,0,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(126,1,2,'Indomie Goreng 85 g','IM-010','pcs',2800,3500,120,40,'PT Indomarco',NULL,'2026-12-07 11:23:48','2026-12-14 11:23:48',NULL),(127,1,1,'Minyak Goreng Bimoli 2 L','MG-002','botol',34000,38500,4,10,'CV Sumber Rejeki',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL),(128,1,1,'Beras Ramos Setra 5 kg','BR-001','sak',63000,68000,24,5,'UD Padi Makmur',NULL,'2026-12-07 11:23:48','2026-12-07 11:23:48',NULL);
/*!40000 ALTER TABLE `produk` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `toko`
--

DROP TABLE IF EXISTS `toko`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `toko` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) NOT NULL,
  `alamat` varchar(255) DEFAULT NULL,
  `telepon` varchar(20) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `toko`
--

LOCK TABLES `toko` WRITE;
/*!40000 ALTER TABLE `toko` DISABLE KEYS */;
INSERT INTO `toko` VALUES (1,'Toko Kelontong Bu Sari','Jl. Melati No. 12, Bandung','081234567890','2026-12-14 11:23:48','2026-12-14 11:23:48');
/*!40000 ALTER TABLE `toko` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transaksi_stok`
--

DROP TABLE IF EXISTS `transaksi_stok`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `transaksi_stok` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `produk_id` bigint(20) unsigned NOT NULL,
  `user_id` bigint(20) unsigned NOT NULL,
  `jenis` enum('masuk','keluar') NOT NULL,
  `jumlah` int(10) unsigned NOT NULL,
  `tanggal` date NOT NULL,
  `keterangan` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `transaksi_stok_produk_id_foreign` (`produk_id`),
  KEY `transaksi_stok_user_id_foreign` (`user_id`),
  CONSTRAINT `transaksi_stok_produk_id_foreign` FOREIGN KEY (`produk_id`) REFERENCES `produk` (`id`) ON DELETE CASCADE,
  CONSTRAINT `transaksi_stok_user_id_foreign` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=130 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transaksi_stok`
--

LOCK TABLES `transaksi_stok` WRITE;
/*!40000 ALTER TABLE `transaksi_stok` DISABLE KEYS */;
INSERT INTO `transaksi_stok` VALUES (1,1,1,'masuk',14,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(2,2,1,'masuk',14,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(3,3,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(4,4,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(5,5,1,'masuk',5,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(6,6,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(7,7,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(8,8,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(9,9,1,'masuk',12,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(10,10,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(11,11,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(12,12,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(13,13,1,'masuk',1,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(14,14,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(15,15,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(16,16,1,'masuk',8,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(17,17,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(18,18,1,'masuk',2,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(19,19,1,'masuk',19,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(20,20,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(21,21,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(22,22,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(23,23,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(24,24,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(25,25,1,'masuk',7,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(26,26,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(27,27,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(28,28,1,'masuk',7,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(29,29,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(30,30,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(31,31,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(32,32,1,'masuk',7,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(33,33,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(34,34,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(35,35,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(36,36,1,'masuk',18,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(37,37,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(38,38,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(39,39,1,'masuk',16,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(40,40,1,'masuk',1,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(41,41,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(42,42,1,'masuk',15,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(43,43,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(44,44,1,'masuk',16,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(45,45,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(46,46,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(47,47,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(48,48,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(49,49,1,'masuk',7,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(50,50,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(51,51,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(52,52,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(53,53,1,'masuk',12,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(54,54,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(55,55,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(56,56,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(57,57,1,'masuk',12,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(58,58,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(59,59,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(60,60,1,'masuk',15,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(61,61,1,'masuk',18,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(62,62,1,'masuk',15,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(63,63,1,'masuk',5,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(64,64,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(65,65,1,'masuk',10,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(66,66,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(67,67,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(68,68,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(69,69,1,'masuk',18,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(70,71,1,'masuk',15,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(71,72,1,'masuk',3,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(72,73,1,'masuk',18,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(73,74,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(74,75,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(75,76,1,'masuk',3,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(76,77,1,'masuk',14,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(77,78,1,'masuk',16,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(78,79,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(79,80,1,'masuk',18,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(80,81,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(81,82,1,'masuk',16,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(82,83,1,'masuk',12,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(83,84,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(84,85,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(85,86,1,'masuk',10,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(86,87,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(87,88,1,'masuk',10,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(88,89,1,'masuk',18,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(89,90,1,'masuk',14,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(90,91,1,'masuk',6,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(91,92,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(92,93,1,'masuk',16,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(93,94,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(94,95,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(95,96,1,'masuk',1,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(96,97,1,'masuk',12,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(97,98,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(98,99,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(99,100,1,'masuk',17,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(100,101,1,'masuk',7,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(101,102,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(102,103,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(103,104,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(104,105,1,'masuk',17,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(105,106,1,'masuk',19,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(106,107,1,'masuk',5,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(107,108,1,'masuk',15,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(108,109,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(109,110,1,'masuk',7,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(110,111,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(111,112,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(112,113,1,'masuk',3,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(113,114,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(114,115,1,'masuk',13,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(115,116,1,'masuk',10,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(116,117,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(117,118,1,'masuk',10,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(118,119,1,'masuk',3,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(119,120,1,'masuk',11,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(120,121,1,'masuk',9,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(121,122,1,'masuk',70,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(122,123,1,'masuk',30,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(123,124,1,'masuk',60,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(124,126,1,'masuk',125,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(125,127,1,'masuk',4,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(126,128,1,'masuk',24,'2026-12-07','Stok awal','2026-12-07 11:23:48','2026-12-07 11:23:48'),(127,122,2,'keluar',10,'2026-12-14','Penjualan eceran','2026-12-14 11:23:48','2026-12-14 11:23:48'),(128,124,2,'keluar',12,'2026-12-14','Penjualan eceran','2026-12-14 11:23:48','2026-12-14 11:23:48'),(129,126,2,'keluar',5,'2026-12-14','Penjualan eceran','2026-12-14 11:23:48','2026-12-14 11:23:48');
/*!40000 ALTER TABLE `transaksi_stok` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT,
  `toko_id` bigint(20) unsigned NOT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('pemilik','kasir') NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NULL DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `users_email_unique` (`email`),
  KEY `users_toko_id_foreign` (`toko_id`),
  CONSTRAINT `users_toko_id_foreign` FOREIGN KEY (`toko_id`) REFERENCES `toko` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,1,'Sari Wulandari','sari@tokobusari.id','$2y$12$Fw6jV860nmQw5tmGR4lRkebhGE6lMbHgcZ2zaGPu7MRRNrx1t18aS','pemilik',1,'2026-12-14 11:23:48','2026-12-14 11:23:48'),(2,1,'Rina Anggraini','rina.kasir@tokobusari.id','$2y$12$N/FUtGZE4csgpN7iERJgUezl6qeVmEhmOq2AZ2NgPAiYK7OTCcKJG','kasir',1,'2026-12-14 11:23:48','2026-12-14 11:23:48');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed
