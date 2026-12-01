-- MySQL dump 10.13  Distrib 8.0.19, for Win64 (x86_64)
--
-- Host: localhost    Database: dacn
-- ------------------------------------------------------
-- Server version	8.0.41

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart` (
  `cart_id` int NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `kh_id` int NOT NULL,
  PRIMARY KEY (`cart_id`),
  UNIQUE KEY `UK5fmdr5iygav0egng8s1tx3l73` (`kh_id`),
  CONSTRAINT `FKknqh6gc3peq290kii8kx7ux31` FOREIGN KEY (`kh_id`) REFERENCES `khachhang` (`kh_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart`
--

LOCK TABLES `cart` WRITE;
/*!40000 ALTER TABLE `cart` DISABLE KEYS */;
INSERT INTO `cart` VALUES (1,'2026-11-16 16:55:10.251526','2026-11-16 16:55:10.251526',0,4);
/*!40000 ALTER TABLE `cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_chitiet`
--

DROP TABLE IF EXISTS `cart_chitiet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_chitiet` (
  `cart_chitiet_id` int NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `price` decimal(12,2) NOT NULL,
  `soluong` int NOT NULL,
  `total_price` decimal(12,2) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `cart_id` int NOT NULL,
  `color_id` int NOT NULL,
  `pro_id` int NOT NULL,
  `size_id` int NOT NULL,
  `ctiet_pro_id` int NOT NULL,
  PRIMARY KEY (`cart_chitiet_id`),
  UNIQUE KEY `uk_cart_variant` (`cart_id`,`ctiet_pro_id`),
  KEY `FKoi30okrtvuelb7i3sxw9t101m` (`color_id`),
  KEY `FKqux4kmwxen3gqdkity7eomqpn` (`pro_id`),
  KEY `FKt5m7o4mg4jgiai5upwx2syp70` (`size_id`),
  KEY `FK4p50r2ww5llsrli6vwrs0hkrl` (`ctiet_pro_id`),
  CONSTRAINT `FK4p50r2ww5llsrli6vwrs0hkrl` FOREIGN KEY (`ctiet_pro_id`) REFERENCES `pro_chitiet` (`ctiet_pro_id`),
  CONSTRAINT `FKan34938hni2bbfocdebnnwivt` FOREIGN KEY (`cart_id`) REFERENCES `cart` (`cart_id`),
  CONSTRAINT `FKoi30okrtvuelb7i3sxw9t101m` FOREIGN KEY (`color_id`) REFERENCES `color` (`color_id`),
  CONSTRAINT `FKqux4kmwxen3gqdkity7eomqpn` FOREIGN KEY (`pro_id`) REFERENCES `products` (`pro_id`),
  CONSTRAINT `FKt5m7o4mg4jgiai5upwx2syp70` FOREIGN KEY (`size_id`) REFERENCES `size` (`size_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_chitiet`
--

LOCK TABLES `cart_chitiet` WRITE;
/*!40000 ALTER TABLE `cart_chitiet` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart_chitiet` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `cate_id` int NOT NULL AUTO_INCREMENT,
  `cate_name` varchar(55) NOT NULL,
  `trangthai` int NOT NULL,
  PRIMARY KEY (`cate_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,'Áo thun',0),(2,'Quần',0),(3,'Áo sơ mi',0),(6,'Áo khoác',0),(7,'Giày dép',1),(8,'Phụ kiện',0),(9,'Công ty TNHH Phân Phối ABC',0);
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `color`
--

DROP TABLE IF EXISTS `color`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `color` (
  `color_id` int NOT NULL AUTO_INCREMENT,
  `color_ma` varchar(50) NOT NULL,
  `color_name` varchar(50) NOT NULL,
  PRIMARY KEY (`color_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `color`
--

LOCK TABLES `color` WRITE;
/*!40000 ALTER TABLE `color` DISABLE KEYS */;
INSERT INTO `color` VALUES (1,'#FF0000','Đỏ'),(2,'#0000FF','Xanh dương'),(3,'#000000','Đen'),(4,'#FFFFFF','Trắng');
/*!40000 ALTER TABLE `color` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `fulfillments`
--

DROP TABLE IF EXISTS `fulfillments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `fulfillments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `status` enum('CANCELLED','CONFIRMED','DELIVERED','DELIVERY_FAILED','NEW','PACKING','RETURNED','SHIPPING') NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `order_id` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKrksk0lb23na52f941uubcuea2` (`order_id`),
  CONSTRAINT `FK98g33qb17fa51n651k6bfv7es` FOREIGN KEY (`order_id`) REFERENCES `order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `fulfillments`
--

LOCK TABLES `fulfillments` WRITE;
/*!40000 ALTER TABLE `fulfillments` DISABLE KEYS */;
INSERT INTO `fulfillments` VALUES (1,'2026-11-16 18:08:33.686870','CANCELLED','2026-11-16 18:08:33.686870',0,3),(2,'2026-11-16 18:32:18.627590','SHIPPING','2026-11-16 18:36:57.736033',2,1),(8,'2026-11-18 10:40:05.190639','CANCELLED','2026-11-18 16:32:46.397915',3,6),(9,'2026-11-18 14:32:49.775873','CONFIRMED','2026-11-18 14:32:49.775873',0,7),(11,'2026-11-18 17:04:48.659757','DELIVERED','2026-11-18 17:40:22.250068',3,8);
/*!40000 ALTER TABLE `fulfillments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khachhang`
--

DROP TABLE IF EXISTS `khachhang`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `khachhang` (
  `kh_id` int NOT NULL AUTO_INCREMENT,
  `kh_address` varchar(255) DEFAULT NULL,
  `kh_mail` varchar(255) NOT NULL,
  `kh_name` varchar(255) NOT NULL,
  `kh_pass` varchar(255) NOT NULL,
  `kh_tel` varchar(255) DEFAULT NULL,
  `trangthai` int DEFAULT NULL,
  `vaitro_id` int NOT NULL,
  PRIMARY KEY (`kh_id`),
  KEY `FKcq3goilgp9vdm3p27h2pobaow` (`vaitro_id`),
  CONSTRAINT `FKcq3goilgp9vdm3p27h2pobaow` FOREIGN KEY (`vaitro_id`) REFERENCES `vaitro` (`vaitro_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khachhang`
--

LOCK TABLES `khachhang` WRITE;
/*!40000 ALTER TABLE `khachhang` DISABLE KEYS */;
INSERT INTO `khachhang` VALUES (1,'District 1, Ho Chi Minh City','nguyenvana@gmail.com','Tran Van B Updated','$2a$10$N3ScS4MzyLsPAfVcvzJkEuC3PT0xqpCqC8AonyTDPtV6o4IZb63Zy','0987654321',1,1),(2,'Thu Duc, Ho Chi Minh City','CR7@gmail.com','CR7','$2a$10$RqXeyK/FdYde55hjvLkR.u3Uxank6gCnK.ft4tIjGAlcplWIAmgQe','0901234568',0,1),(3,'Thu Duc, Ho Chi Minh City','tranvanb@gmail.com','Tran Van B','Password@123','0912345678',0,2),(4,'Thu Duc, Ho Chi Minh City','a@gmail.com','Nguyen Van A','$2a$10$BtvAx4SQhfmPss.VYKvL6e5QiNjawlALrBXULLmRKul0/zvEWUgNC','0901234567',0,2);
/*!40000 ALTER TABLE `khachhang` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nhacungcap`
--

DROP TABLE IF EXISTS `nhacungcap`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhacungcap` (
  `ncc_id` int NOT NULL AUTO_INCREMENT,
  `ncc_diachi` varchar(255) NOT NULL,
  `ncc_email` varchar(255) NOT NULL,
  `ncc_name` varchar(255) NOT NULL,
  `ncc_sdt` varchar(20) NOT NULL,
  `ncc_trangthai` int NOT NULL,
  PRIMARY KEY (`ncc_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhacungcap`
--

LOCK TABLES `nhacungcap` WRITE;
/*!40000 ALTER TABLE `nhacungcap` DISABLE KEYS */;
INSERT INTO `nhacungcap` VALUES (1,'123 Nguyễn Văn Linh, Quận 7, TP. Hồ Chí Minh','contact@abc.com','Công ty TNHH Phân Phối ABC','0901234567',0),(2,'456 Cách Mạng Tháng 8, Quận 3, TP. Hồ Chí Minh','info@xyz.com','Công ty TNHH Thương Mại XYZ','0912345678',0);
/*!40000 ALTER TABLE `nhacungcap` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order`
--

DROP TABLE IF EXISTS `order`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order` (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `order_adress` varchar(250) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `order_date` varchar(20) NOT NULL,
  `payment_method` enum('COD','MOMO','VIETQR','VNPAY') NOT NULL,
  `order_trangthai` varchar(50) NOT NULL,
  `order_totalprice` int NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `kh_id` int NOT NULL,
  `recipient_district` varchar(100) DEFAULT NULL,
  `recipient_province` varchar(100) DEFAULT NULL,
  `recipient_ward` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`order_id`),
  KEY `FK2dhjth6jij7cudk0mqvkt8pct` (`kh_id`),
  CONSTRAINT `FK2dhjth6jij7cudk0mqvkt8pct` FOREIGN KEY (`kh_id`) REFERENCES `khachhang` (`kh_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order`
--

LOCK TABLES `order` WRITE;
/*!40000 ALTER TABLE `order` DISABLE KEYS */;
INSERT INTO `order` VALUES (1,'123 Nguyễn Văn Linh, Quận 7','2026-11-16 17:34:14.576888','17-11-26','VNPAY','1',1800000,'2026-11-16 18:36:57.736033',4,4,NULL,NULL,NULL),(2,'123 Nguyễn Văn Linh, Quận 7','2026-11-16 17:48:59.624490','17-11-26','VNPAY','NEW',900000,'2026-11-16 17:54:02.709484',2,4,NULL,NULL,NULL),(3,'123 Nguyễn Văn Linh, Quận 7','2026-11-16 18:07:31.976924','17-11-26','COD','CANCELLED',900000,'2026-11-16 18:08:33.696876',2,4,NULL,NULL,NULL),(4,'123 Nguyễn Văn Linh, Quận 7','2026-11-16 18:34:16.981720','17-11-26','COD','Chờ xác nhận',900000,'2026-11-16 18:34:17.006200',1,4,'Quận 7','TP. Hồ Chí Minh','Tân Phong'),(5,'123 Nguyễn Văn Linh, Quận 7','2026-11-18 10:13:03.283548','18-11-26','COD','Chờ xác nhận',8100000,'2026-11-18 10:13:03.415754',1,4,'Quận 7','TP. Hồ Chí Minh','Tân Phong'),(6,'123 Nguyễn Văn Linh, Quận 7','2026-11-18 10:37:31.828083','18-11-26','COD','CANCELLED',2700000,'2026-11-18 16:32:46.397915',4,4,'Quận 7','TP. Hồ Chí Minh','Tân Phong'),(7,'123 Nguyễn Văn Linh, Quận 7','2026-11-18 13:05:26.680124','18-11-26','VNPAY','CONFIRMED',900000,'2026-11-18 14:32:49.777875',2,4,'Quận 7','Thành phố Hồ Chí Minh','Tân Phong'),(8,'123 Nguyễn Văn Linh, Quận 7','2026-11-18 13:43:36.824465','18-11-26','VNPAY','DELIVERED',900000,'2026-11-18 17:40:22.250068',3,4,'Quận 7','Thành phố Hồ Chí Minh','Tân Phong'),(9,'123 Nguyễn Văn Linh, Quận 7','2026-11-18 14:23:18.363590','18-11-26','VNPAY','NEW',900000,'2026-11-18 14:23:18.425725',1,4,'Quận 7','Thành phố Hồ Chí Minh','Tân Phong'),(10,'123 Nguyễn Văn Linh, Quận 7','2026-11-18 16:51:37.253628','18-11-26','VNPAY','CONFIRMED',900000,'2026-11-18 16:51:37.327193',1,4,'Quận 7','Thành phố Hồ Chí Minh','Tân Phong');
/*!40000 ALTER TABLE `order` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_chitiet`
--

DROP TABLE IF EXISTS `order_chitiet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_chitiet` (
  `order_chitiet_id` int NOT NULL AUTO_INCREMENT,
  `pro_price` int NOT NULL,
  `soluong` int NOT NULL,
  `total_price` int NOT NULL,
  `color_id` int NOT NULL,
  `order_id` int NOT NULL,
  `pro_id` int NOT NULL,
  `size_id` int NOT NULL,
  PRIMARY KEY (`order_chitiet_id`),
  KEY `FKo166t37qrcqqf0ppssq1qn6ab` (`color_id`),
  KEY `FKqovlu6ohdihbrdaj2mnpn3sbl` (`order_id`),
  KEY `FK8ia4i57qudhvenim6xg94nt7n` (`pro_id`),
  KEY `FKdjday1rnvqh9idoyiskyruy2a` (`size_id`),
  CONSTRAINT `FK8ia4i57qudhvenim6xg94nt7n` FOREIGN KEY (`pro_id`) REFERENCES `products` (`pro_id`),
  CONSTRAINT `FKdjday1rnvqh9idoyiskyruy2a` FOREIGN KEY (`size_id`) REFERENCES `size` (`size_id`),
  CONSTRAINT `FKo166t37qrcqqf0ppssq1qn6ab` FOREIGN KEY (`color_id`) REFERENCES `color` (`color_id`),
  CONSTRAINT `FKqovlu6ohdihbrdaj2mnpn3sbl` FOREIGN KEY (`order_id`) REFERENCES `order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_chitiet`
--

LOCK TABLES `order_chitiet` WRITE;
/*!40000 ALTER TABLE `order_chitiet` DISABLE KEYS */;
INSERT INTO `order_chitiet` VALUES (1,450000,2,900000,1,1,1,1),(2,450000,2,900000,2,1,1,2),(3,450000,2,900000,2,2,1,2),(4,450000,2,900000,2,3,1,2),(5,450000,2,900000,2,4,1,2),(6,450000,4,1800000,1,5,1,1),(7,450000,14,6300000,2,5,1,2),(8,450000,6,2700000,1,6,1,1),(9,450000,2,900000,1,7,1,1),(10,450000,2,900000,1,8,1,1),(11,450000,2,900000,1,9,1,1),(12,450000,2,900000,1,10,1,1);
/*!40000 ALTER TABLE `order_chitiet` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_status_histories`
--

DROP TABLE IF EXISTS `order_status_histories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_status_histories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `changed_by` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `from_status` varchar(40) DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `to_status` varchar(40) NOT NULL,
  `order_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKlxi9gltpk8g17frakk5lrf8pm` (`order_id`),
  CONSTRAINT `FKlxi9gltpk8g17frakk5lrf8pm` FOREIGN KEY (`order_id`) REFERENCES `order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_status_histories`
--

LOCK TABLES `order_status_histories` WRITE;
/*!40000 ALTER TABLE `order_status_histories` DISABLE KEYS */;
INSERT INTO `order_status_histories` VALUES (1,'a@gmail.com','2026-11-16 18:08:33.674873','NEW','Customer cancelled order','CANCELLED',3),(2,'CR7@gmail.com','2026-11-16 18:32:18.621587','NEW','Manual status update','CONFIRMED',1),(3,'CR7@gmail.com','2026-11-16 18:34:51.364507','CONFIRMED','Manual status update','PACKING',1),(4,'CR7@gmail.com','2026-11-16 18:36:57.716755','PACKING','Manual status update','SHIPPING',1),(5,'CR7@gmail.com','2026-11-18 10:40:05.176097','NEW','Manual status update','CONFIRMED',6),(10,'CR7@gmail.com','2026-11-18 10:56:53.046172','CONFIRMED','Shipment creation requested','PACKING',6),(11,'CR7@gmail.com','2026-11-18 10:57:01.167916','PACKING','GHN shipment created','SHIPPING',6),(12,'a@gmail.com','2026-11-18 14:32:49.762863','NEW','VNPAY payment reconciled','CONFIRMED',7),(13,'CR7@gmail.com','2026-11-18 16:32:46.323907','PACKING','Shipment cancelled','CANCELLED',6),(14,'CR7@gmail.com','2026-11-18 17:04:48.671756','CONFIRMED','Shipment creation requested','PACKING',8),(15,'CR7@gmail.com','2026-11-18 17:04:52.732038','PACKING','GHN shipment created','SHIPPING',8),(16,'CR7@gmail.com','2026-11-18 17:40:22.229783','SHIPPING','GHN webhook delivered: ','DELIVERED',8);
/*!40000 ALTER TABLE `order_status_histories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payment_transactions`
--

DROP TABLE IF EXISTS `payment_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_transactions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(19,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `payload` json NOT NULL,
  `provider` enum('MOMO','VIETQR','VNPAY') NOT NULL,
  `provider_transaction_id` varchar(150) NOT NULL,
  `receiving_account` varchar(100) DEFAULT NULL,
  `transaction_time` datetime(6) DEFAULT NULL,
  `payment_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKgu8q4u0cjr8aljtknj557g2i8` (`payment_id`),
  CONSTRAINT `FKgu8q4u0cjr8aljtknj557g2i8` FOREIGN KEY (`payment_id`) REFERENCES `payments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payment_transactions`
--

LOCK TABLES `payment_transactions` WRITE;
/*!40000 ALTER TABLE `payment_transactions` DISABLE KEYS */;
INSERT INTO `payment_transactions` VALUES (1,900000.00,'2026-11-18 14:32:49.756864','{\"amount\": 900000.0, \"transactionId\": \"15741968\", \"notificationId\": \"15741968\", \"transactionTime\": \"2026-11-18T14:32:49.699377600Z\", \"receivingAccount\": \"NCB\", \"transactionReference\": \"ORD-7-28477fcc660548b3\"}','VNPAY','15741968','NCB','2026-11-18 14:32:49.699378',6);
/*!40000 ALTER TABLE `payment_transactions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payment_webhook_events`
--

DROP TABLE IF EXISTS `payment_webhook_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_webhook_events` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `notification_id` varchar(150) NOT NULL,
  `payload` json NOT NULL,
  `processed` bit(1) NOT NULL,
  `processed_at` datetime(6) DEFAULT NULL,
  `provider` varchar(30) NOT NULL,
  `received_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_webhook_notification` (`provider`,`notification_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payment_webhook_events`
--

LOCK TABLES `payment_webhook_events` WRITE;
/*!40000 ALTER TABLE `payment_webhook_events` DISABLE KEYS */;
INSERT INTO `payment_webhook_events` VALUES (1,'15741968','{\"amount\": 900000.0, \"transactionId\": \"15741968\", \"notificationId\": \"15741968\", \"transactionTime\": \"2026-11-18T14:32:49.699377600Z\", \"receivingAccount\": \"NCB\", \"transactionReference\": \"ORD-7-28477fcc660548b3\"}',_binary '','2026-11-18 14:32:49.777875','VNPAY','2026-11-18 14:32:49.736593');
/*!40000 ALTER TABLE `payment_webhook_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `amount` decimal(19,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `provider` enum('MOMO','VIETQR','VNPAY') NOT NULL,
  `receiving_account` varchar(100) DEFAULT NULL,
  `status` enum('CANCELLED','EXPIRED','FAILED','PENDING','SUCCESS') NOT NULL,
  `transaction_reference` varchar(100) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `order_id` int NOT NULL,
  `provider_transaction_no` varchar(150) DEFAULT NULL,
  `provider_transaction_reference` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKrwn36natqiwaseu5c3jvaun3` (`transaction_reference`),
  KEY `FK6lrptjdw63jddlg0lsd38oox5` (`order_id`),
  CONSTRAINT `FK6lrptjdw63jddlg0lsd38oox5` FOREIGN KEY (`order_id`) REFERENCES `order` (`order_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (1,1800000.00,'2026-11-17 09:06:49.887545','2026-11-17 09:21:49.875692','VIETQR','7506205290652','SUCCESS','ORD-1-932715c31cba44ce','2026-11-17 17:14:21.136948',1,1,NULL,NULL),(2,1800000.00,'2026-11-17 17:14:21.101941','2026-11-17 17:29:21.099944','VNPAY',NULL,'EXPIRED','ORD-1-8f67f45855534992','2026-11-18 12:50:21.138895',1,1,NULL,NULL),(3,1800000.00,'2026-11-18 12:50:21.103729','2026-11-18 13:05:21.101595','VNPAY',NULL,'SUCCESS','ORD-1-bdc0b71cbaf54938','2026-11-18 12:50:21.103729',0,1,NULL,NULL),(4,900000.00,'2026-11-18 13:07:14.890112','2026-11-18 13:22:14.888602','VNPAY',NULL,'EXPIRED','ORD-7-86e398a8300743c9','2026-11-18 13:43:41.742568',1,7,NULL,NULL),(5,900000.00,'2026-11-18 13:43:41.739112','2026-11-18 13:58:41.739112','VNPAY',NULL,'EXPIRED','ORD-7-17e883c95b854c8c','2026-11-18 14:23:37.780174',1,7,NULL,NULL),(6,900000.00,'2026-11-18 14:23:37.777175','2026-11-18 14:38:37.775166','VNPAY',NULL,'SUCCESS','ORD-7-28477fcc660548b3','2026-11-18 14:32:49.777875',1,7,NULL,NULL),(9,900000.00,'2026-11-18 16:59:53.773220','2026-11-18 17:14:53.758221','VIETQR','7506205290652','SUCCESS','ORD-8-a12871137d204664','2026-11-18 16:59:53.773220',0,8,NULL,NULL);
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pro_chitiet`
--

DROP TABLE IF EXISTS `pro_chitiet`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pro_chitiet` (
  `ctiet_pro_id` int NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `gia_ban` decimal(12,2) DEFAULT NULL,
  `sku` varchar(100) NOT NULL,
  `trangthai` int NOT NULL,
  `soluong` int NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `color_id` int NOT NULL,
  `pro_id` int NOT NULL,
  `size_id` int NOT NULL,
  PRIMARY KEY (`ctiet_pro_id`),
  UNIQUE KEY `uk_pro_chitiet_sku` (`sku`),
  UNIQUE KEY `uk_pro_color_size` (`pro_id`,`color_id`,`size_id`),
  KEY `FK3bfphlgq5bpduuylfc4io2ovv` (`color_id`),
  KEY `FK8l78theoin6vwyf62kho8ggos` (`size_id`),
  CONSTRAINT `FK3bfphlgq5bpduuylfc4io2ovv` FOREIGN KEY (`color_id`) REFERENCES `color` (`color_id`),
  CONSTRAINT `FK8l78theoin6vwyf62kho8ggos` FOREIGN KEY (`size_id`) REFERENCES `size` (`size_id`),
  CONSTRAINT `FKft63ju6une3isswesi8bixydo` FOREIGN KEY (`pro_id`) REFERENCES `products` (`pro_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pro_chitiet`
--

LOCK TABLES `pro_chitiet` WRITE;
/*!40000 ALTER TABLE `pro_chitiet` DISABLE KEYS */;
INSERT INTO `pro_chitiet` VALUES (1,'2026-11-16 16:42:24.201322',NULL,'NIKE-TSHIRT-RED-S',1,0,'2026-11-18 16:51:37.290342',7,1,1,1),(2,'2026-11-16 16:42:24.209795',NULL,'NIKE-TSHIRT-BLUE-M',1,7,'2026-11-18 10:13:03.366744',7,2,1,2),(3,'2026-11-16 16:42:24.213795',NULL,'NIKE-TSHIRT-BLACK-L',1,15,'2026-11-16 16:42:24.213795',0,3,1,3),(4,'2026-11-16 16:43:27.001564',NULL,'ADIDAS-JACKET-RED-S',1,15,'2026-11-16 16:43:27.001564',0,1,2,1),(5,'2026-11-16 16:43:27.004561',NULL,'ADIDAS-JACKET-BLUE-M',1,15,'2026-11-16 16:43:27.004561',0,2,2,2),(6,'2026-11-16 16:43:27.009564',NULL,'ADIDAS-JACKET-BLACK-L',1,15,'2026-11-16 16:43:27.009564',0,3,2,3),(7,'2026-11-16 16:43:36.235083',NULL,'PUMA-JOGGER-BLACK-M',1,20,'2026-11-16 16:43:36.235083',0,3,3,2),(8,'2026-11-16 16:43:36.238084',NULL,'PUMA-JOGGER-WHITE-L',1,20,'2026-11-16 16:43:36.238084',0,4,3,3),(9,'2026-11-16 16:43:36.241082',NULL,'PUMA-JOGGER-BLUE-XL',1,20,'2026-11-16 16:43:36.241082',0,2,3,4);
/*!40000 ALTER TABLE `pro_chitiet` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `pro_id` int NOT NULL AUTO_INCREMENT,
  `pro_brand` varchar(55) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `pro_desc` text NOT NULL,
  `pro_img` varchar(255) NOT NULL,
  `pro_name` varchar(255) NOT NULL,
  `pro_price` decimal(38,2) NOT NULL,
  `trangthai` int NOT NULL,
  `pro_stock` int NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `pro_viewer` int NOT NULL,
  `cate_id` int NOT NULL,
  `ncc_id` int NOT NULL,
  PRIMARY KEY (`pro_id`),
  KEY `FKdpl2kyjni2s7rjx4ayssyin1r` (`pro_brand`),
  KEY `FKb63wba1t3es9kvrhkud5hc5b6` (`cate_id`),
  KEY `FKlmkl19u50i9xhcf758mf2vf9t` (`ncc_id`),
  CONSTRAINT `FKb63wba1t3es9kvrhkud5hc5b6` FOREIGN KEY (`cate_id`) REFERENCES `category` (`cate_id`),
  CONSTRAINT `FKdpl2kyjni2s7rjx4ayssyin1r` FOREIGN KEY (`pro_brand`) REFERENCES `thuong_hieu` (`ten_thuong_hieu`),
  CONSTRAINT `FKlmkl19u50i9xhcf758mf2vf9t` FOREIGN KEY (`ncc_id`) REFERENCES `nhacungcap` (`ncc_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'Nike','2026-11-16 16:42:24.171124','Áo thun Nike chính hãng, chất liệu cotton thoáng mát, phù hợp mặc hàng ngày.','https://res.cloudinary.com/demo/image/upload/nike-shirt.jpg','Áo thun Nike Sportswear',450000.00,0,60,'2026-11-16 16:42:24.171124',0,0,1,1),(2,'Adidas','2026-11-16 16:43:26.997562','Áo khoác Adidas phong cách thể thao, chất liệu nhẹ, giữ ấm tốt và phù hợp sử dụng hàng ngày.','https://res.cloudinary.com/demo/image/upload/adidas-jacket.jpg','Áo khoác Adidas Essentials',850000.00,0,45,'2026-11-16 16:43:26.997562',0,0,2,1),(3,'Puma','2026-11-16 16:43:36.231082','Quần jogger Puma thiết kế năng động, chất liệu co giãn thoải mái, thích hợp tập luyện và đi chơi.','https://res.cloudinary.com/demo/image/upload/puma-jogger.jpg','Quần jogger Puma Sport',550000.00,0,60,'2026-11-16 16:43:36.231082',0,0,3,2);
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shipments`
--

DROP TABLE IF EXISTS `shipments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shipments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `last_error` varchar(500) DEFAULT NULL,
  `provider` enum('GHN') NOT NULL,
  `provider_order_code` varchar(100) DEFAULT NULL,
  `status` enum('CANCELLED','CONFIRMED','CREATED','DELIVERED','DELIVERY_FAILED','PICKED_UP','RETURNED','RETURNING','SHIPPING') NOT NULL,
  `tracking_code` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `version` bigint NOT NULL,
  `fulfillment_id` bigint NOT NULL,
  `stock_released` bit(1) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKl8y5773trj4ii0kfpgvgcomx8` (`fulfillment_id`),
  CONSTRAINT `FKl8y5773trj4ii0kfpgvgcomx8` FOREIGN KEY (`fulfillment_id`) REFERENCES `fulfillments` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shipments`
--

LOCK TABLES `shipments` WRITE;
/*!40000 ALTER TABLE `shipments` DISABLE KEYS */;
INSERT INTO `shipments` VALUES (1,'2026-11-18 10:57:01.159913',NULL,'GHN','LYC7Q3','CANCELLED','LYC7Q3','2026-11-18 16:32:46.397915',1,8,_binary '\0'),(2,'2026-11-18 17:04:52.729037',NULL,'GHN','LYCGLF','DELIVERED','LYCGLF','2026-11-18 17:40:22.250068',2,11,_binary '\0');
/*!40000 ALTER TABLE `shipments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shipping_webhook_events`
--

DROP TABLE IF EXISTS `shipping_webhook_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `shipping_webhook_events` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `event_key` varchar(255) NOT NULL,
  `payload` json NOT NULL,
  `processed` bit(1) NOT NULL,
  `processed_at` datetime(6) DEFAULT NULL,
  `provider` varchar(30) NOT NULL,
  `received_at` datetime(6) NOT NULL,
  `status_id` int NOT NULL,
  `tracking_code` varchar(100) NOT NULL,
  `status_code` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shipping_webhook_event` (`provider`,`event_key`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shipping_webhook_events`
--

LOCK TABLES `shipping_webhook_events` WRITE;
/*!40000 ALTER TABLE `shipping_webhook_events` DISABLE KEYS */;
INSERT INTO `shipping_webhook_events` VALUES (1,'LYCGLF:switch_status:2026-11-19 10:30:00','{\"Time\": \"2026-11-19 10:30:00\", \"Type\": \"switch_status\", \"Reason\": \"\", \"Status\": \"delivering\", \"OrderCode\": \"LYCGLF\"}',_binary '','2026-11-18 17:26:36.802779','GHN','2026-11-18 17:26:36.669813',0,'LYCGLF','delivering'),(2,'LYCGLF:switch_status:2026-11-19T10:40:00Z','{\"Time\": \"2026-11-19T10:40:00Z\", \"Type\": \"switch_status\", \"Reason\": \"\", \"Status\": \"delivered\", \"OrderCode\": \"LYCGLF\", \"ClientOrderCode\": \"ORDER-7\"}',_binary '','2026-11-18 17:40:22.250068','GHN','2026-11-18 17:40:22.215773',0,'LYCGLF','delivered');
/*!40000 ALTER TABLE `shipping_webhook_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `size`
--

DROP TABLE IF EXISTS `size`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `size` (
  `size_id` int NOT NULL AUTO_INCREMENT,
  `size_name` varchar(50) NOT NULL,
  PRIMARY KEY (`size_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `size`
--

LOCK TABLES `size` WRITE;
/*!40000 ALTER TABLE `size` DISABLE KEYS */;
INSERT INTO `size` VALUES (1,'S'),(2,'M'),(3,'L'),(4,'XL'),(5,'XXL');
/*!40000 ALTER TABLE `size` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `thuong_hieu`
--

DROP TABLE IF EXISTS `thuong_hieu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `thuong_hieu` (
  `id` int NOT NULL AUTO_INCREMENT,
  `mo_ta` text,
  `ten_thuong_hieu` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_thuong_hieu_name` (`ten_thuong_hieu`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `thuong_hieu`
--

LOCK TABLES `thuong_hieu` WRITE;
/*!40000 ALTER TABLE `thuong_hieu` DISABLE KEYS */;
INSERT INTO `thuong_hieu` VALUES (1,'Thương hiệu thời trang và giày thể thao nổi tiếng.','Nike'),(2,'Thương hiệu chuyên sản xuất giày dép, quần áo và phụ kiện thể thao.','Adidas'),(3,'Thương hiệu thời trang thể thao đến từ Đức.','Puma'),(4,'Thương hiệu thời trang Nhật Bản với phong cách tối giản.','Uniqlo');
/*!40000 ALTER TABLE `thuong_hieu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vaitro`
--

DROP TABLE IF EXISTS `vaitro`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vaitro` (
  `vaitro_id` int NOT NULL AUTO_INCREMENT,
  `vaitro_name` varchar(255) NOT NULL,
  PRIMARY KEY (`vaitro_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vaitro`
--

LOCK TABLES `vaitro` WRITE;
/*!40000 ALTER TABLE `vaitro` DISABLE KEYS */;
INSERT INTO `vaitro` VALUES (1,'Admin'),(2,'User'),(3,'Nhân Viên'),(4,'Nhân Viên Kho');
/*!40000 ALTER TABLE `vaitro` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'dacn'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-26 17:26:43
