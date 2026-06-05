-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: localhost    Database: lab_management
-- ------------------------------------------------------
-- Server version	8.0.45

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
-- Table structure for table `apply`
--

DROP TABLE IF EXISTS `apply`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `apply` (
  `apply_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint DEFAULT NULL COMMENT 'ID',
  `device_id` bigint DEFAULT NULL COMMENT 'ID',
  `purpose` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `start_time` datetime NOT NULL,
  `end_time` datetime NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '////',
  `approve_user_id` bigint DEFAULT NULL COMMENT 'ID',
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `approve_time` datetime(6) DEFAULT NULL,
  `approve_level` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'ONE' COMMENT 'ONE|TWO',
  `need_return` tinyint(1) DEFAULT '1' COMMENT '1 0',
  PRIMARY KEY (`apply_id`),
  KEY `user_id` (`user_id`),
  KEY `device_id` (`device_id`),
  KEY `approve_user_id` (`approve_user_id`),
  CONSTRAINT `apply_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `apply_ibfk_2` FOREIGN KEY (`device_id`) REFERENCES `device` (`device_id`),
  CONSTRAINT `apply_ibfk_3` FOREIGN KEY (`approve_user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `apply`
--

LOCK TABLES `apply` WRITE;
/*!40000 ALTER TABLE `apply` DISABLE KEYS */;
INSERT INTO `apply` VALUES (1,3,4,'姣旇禌浣跨敤','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'','2026-03-26 21:34:08','2026-03-26 21:43:59.480733','ONE',1),(2,3,4,'姣旇禌浣跨敤','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'','2026-03-26 21:35:34','2026-03-26 21:43:57.978125','ONE',1),(3,3,4,'姣旇禌浣跨敤','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'','2026-03-26 21:36:02','2026-03-26 21:43:56.320426','ONE',1),(4,3,4,'姣旇禌浣跨敤','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'','2026-03-26 21:44:34','2026-03-26 21:48:03.988600','ONE',1),(5,3,4,'姣旇禌浣跨敤','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'','2026-03-26 21:44:36','2026-03-26 21:48:01.238003','ONE',1),(6,3,4,'姣旇禌浣跨敤','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'','2026-03-26 21:44:38','2026-03-26 21:47:59.635251','ONE',1),(7,3,4,'姣旇禌浣跨敤','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'鏃堕棿绮剧‘鍒版椂鍒?,'2026-03-26 21:48:28','2026-03-26 21:52:40.309601','ONE',1),(8,3,4,'璇捐','2026-03-26 00:00:00','2026-03-28 00:00:00','宸查┏鍥?,NULL,'璇ユ満鍣ㄧ洰鍓嶆棤娉曞€熷嚭','2026-03-26 22:08:57','2026-03-26 22:09:49.432430','ONE',1),(9,3,2,'鐢ㄤ綔鏈嶅姟鍣?,'2026-03-27 00:00:00','2026-03-29 00:00:00','宸查┏鍥?,NULL,'涓嶅缓璁敤浣滄湇鍔″櫒','2026-03-27 09:09:19','2026-03-27 09:10:04.429438','ONE',1),(10,3,4,'璇剧▼瀹為獙','2026-03-27 00:00:00','2026-03-29 00:00:00','宸查€氳繃',NULL,'鍚屾剰鍊熺敤','2026-03-27 15:50:27','2026-03-27 15:50:51.842954','ONE',1);
/*!40000 ALTER TABLE `apply` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `borrow_record`
--

DROP TABLE IF EXISTS `borrow_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `borrow_record` (
  `record_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `apply_id` bigint DEFAULT NULL COMMENT 'ID',
  `device_id` bigint DEFAULT NULL COMMENT 'ID',
  `user_id` bigint DEFAULT NULL COMMENT 'ID',
  `borrow_time` datetime DEFAULT NULL,
  `return_time` datetime DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '//',
  PRIMARY KEY (`record_id`),
  KEY `apply_id` (`apply_id`),
  KEY `device_id` (`device_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `borrow_record_ibfk_1` FOREIGN KEY (`apply_id`) REFERENCES `apply` (`apply_id`),
  CONSTRAINT `borrow_record_ibfk_2` FOREIGN KEY (`device_id`) REFERENCES `device` (`device_id`),
  CONSTRAINT `borrow_record_ibfk_3` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `borrow_record`
--

LOCK TABLES `borrow_record` WRITE;
/*!40000 ALTER TABLE `borrow_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `borrow_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `device`
--

DROP TABLE IF EXISTS `device`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `device` (
  `device_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `device_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `model` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `type_id` bigint DEFAULT NULL COMMENT 'ID',
  `lab_id` bigint DEFAULT NULL COMMENT 'ID',
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '///',
  `price` decimal(10,2) DEFAULT NULL,
  `purchase_date` date DEFAULT NULL,
  `remark` text COLLATE utf8mb4_unicode_ci,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `enable_date` date DEFAULT NULL,
  `device_code` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `manager_id` bigint DEFAULT NULL,
  `device_type` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'fixed|state|instrument|consumables',
  `stock` int DEFAULT '0',
  PRIMARY KEY (`device_id`),
  UNIQUE KEY `UK_d4oub5aijk6xejcytw46b60m` (`device_code`),
  KEY `type_id` (`type_id`),
  KEY `lab_id` (`lab_id`),
  KEY `FK7ram50plvvst4fojshynengwy` (`manager_id`),
  CONSTRAINT `device_ibfk_1` FOREIGN KEY (`type_id`) REFERENCES `device_type` (`type_id`),
  CONSTRAINT `device_ibfk_2` FOREIGN KEY (`lab_id`) REFERENCES `lab` (`lab_id`),
  CONSTRAINT `FK7ram50plvvst4fojshynengwy` FOREIGN KEY (`manager_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `device`
--

LOCK TABLES `device` WRITE;
/*!40000 ALTER TABLE `device` DISABLE KEYS */;
INSERT INTO `device` VALUES (1,'鑱旀兂绗旇鏈?,'Y9000',1,1,'姝ｅ父',NULL,NULL,NULL,'2026-03-25 21:54:30',NULL,NULL,NULL,NULL,0),(2,'瀹忕绗旇鏈?,'鏆楀奖楠戝＋',1,1,'姝ｅ父',NULL,NULL,NULL,'2026-03-25 21:54:59',NULL,NULL,NULL,NULL,0),(3,'鏈烘鑷傛暟鎺ф満鍣ㄤ汉','',2,1,'姝ｅ父',NULL,NULL,NULL,'2026-03-25 21:56:04',NULL,NULL,NULL,NULL,0),(4,'瀹囨爲','',2,1,'姝ｅ父',NULL,NULL,NULL,'2026-03-25 22:00:43',NULL,NULL,NULL,NULL,0),(5,'鑻变紵杈捐缁冩樉鍗?,'A100',1,1,'姝ｅ父',NULL,NULL,NULL,'2026-03-27 16:07:05',NULL,NULL,NULL,NULL,0),(6,'楂樻竻鎽勫儚澶?,'灏煎悍s9',2,1,'姝ｅ父',NULL,'2026-03-26',NULL,'2026-03-27 16:19:56','2026-03-27',NULL,NULL,NULL,0);
/*!40000 ALTER TABLE `device` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `device_type`
--

DROP TABLE IF EXISTS `device_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `device_type` (
  `type_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `type_name` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`type_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `device_type`
--

LOCK TABLES `device_type` WRITE;
/*!40000 ALTER TABLE `device_type` DISABLE KEYS */;
INSERT INTO `device_type` VALUES (1,'fixed'),(2,'state'),(3,'instrument'),(4,'consumables');
/*!40000 ALTER TABLE `device_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lab`
--

DROP TABLE IF EXISTS `lab`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lab` (
  `lab_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `lab_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `location` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `manager_id` bigint DEFAULT NULL COMMENT 'ID',
  `status` int DEFAULT NULL,
  PRIMARY KEY (`lab_id`),
  KEY `manager_id` (`manager_id`),
  CONSTRAINT `lab_ibfk_1` FOREIGN KEY (`manager_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lab`
--

LOCK TABLES `lab` WRITE;
/*!40000 ALTER TABLE `lab` DISABLE KEYS */;
INSERT INTO `lab` VALUES (1,'AI瀹為獙瀹?,'淇℃帶妤?01',1,1);
/*!40000 ALTER TABLE `lab` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `repair`
--

DROP TABLE IF EXISTS `repair`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `repair` (
  `repair_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `device_id` bigint DEFAULT NULL COMMENT 'ID',
  `user_id` bigint DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '///',
  `handle_user_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `finish_time` datetime DEFAULT NULL,
  PRIMARY KEY (`repair_id`),
  KEY `device_id` (`device_id`),
  KEY `user_id` (`user_id`),
  KEY `handle_user_id` (`handle_user_id`),
  CONSTRAINT `repair_ibfk_1` FOREIGN KEY (`device_id`) REFERENCES `device` (`device_id`),
  CONSTRAINT `repair_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `repair_ibfk_3` FOREIGN KEY (`handle_user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `repair`
--

LOCK TABLES `repair` WRITE;
/*!40000 ALTER TABLE `repair` DISABLE KEYS */;
/*!40000 ALTER TABLE `repair` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `real_name` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'student/teacher/admin',
  `phone` varchar(11) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` int DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin','$2a$10$hm4yC66hOQsh5gw4cmiDuu0odvQDy70Xk6MP8upqn7kBVnTxtKYpe','绯荤粺璐熻矗浜?,'璐熻矗浜?,NULL,NULL,1,'2026-03-22 18:40:43'),(2,'manager','$2a$10$VO.CROlod/Rivpx2Zg5sR.5DHd/CL/n/5mc6nXzDSbNCKfmCY9LAe','鏅€氱鐞嗗憳','绠＄悊鍛?,NULL,NULL,1,'2026-03-22 18:40:43'),(3,'user','$2a$10$D3okLq6keUROS49Yxn2Squq/nnefEzuYfVvo.ylKAL0P0LAsTXz4m','绀轰緥瀛︾敓','鐢ㄦ埛',NULL,NULL,1,'2026-03-23 13:07:52');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-28 13:14:26
