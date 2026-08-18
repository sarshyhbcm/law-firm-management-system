-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: localhost    Database: ychs-base
-- ------------------------------------------------------
-- Server version	8.0.43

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
-- Current Database: `ychs-base`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `ychs-base` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `ychs-base`;

--
-- Table structure for table `contract`
--

DROP TABLE IF EXISTS `contract`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_no` varchar(50) NOT NULL COMMENT '合同号',
  `contract_type` varchar(20) DEFAULT NULL COMMENT '合同/案件类型 民事/刑事/行政/仲裁/法律顾问/专项法律服务/法援/刑事附带民事',
  `cause` varchar(200) DEFAULT NULL COMMENT '案由',
  `client_name` varchar(100) DEFAULT NULL COMMENT '委托人',
  `lawyer_id` bigint DEFAULT NULL COMMENT '承办律师ID(逻辑外键)',
  `receive_date` date DEFAULT NULL COMMENT '合同领用日期',
  `sign_date` date DEFAULT NULL COMMENT '签订日期',
  `contract_amount` decimal(12,2) DEFAULT '0.00' COMMENT '合同金额(收案金额)',
  `manage_fee` decimal(12,2) DEFAULT '0.00' COMMENT '管理费',
  `invoice_amount` decimal(12,2) DEFAULT '0.00' COMMENT '开票金额累计',
  `receipt_amount` decimal(12,2) DEFAULT '0.00' COMMENT '收据收费金额累计',
  `is_invoice` tinyint DEFAULT '0' COMMENT '是否开票业务 0否 1是',
  `pay_time` date DEFAULT NULL COMMENT '缴费时间(可滞后填写)',
  `status` tinyint DEFAULT '1' COMMENT '状态 1在用 2已变更 3已解除 4已收回',
  `contract_pdf_url` varchar(500) DEFAULT NULL COMMENT '合同PDF电子版地址',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_contract_no` (`contract_no`),
  KEY `idx_lawyer_id` (`lawyer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='委托代理合同主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract`
--

LOCK TABLES `contract` WRITE;
/*!40000 ALTER TABLE `contract` DISABLE KEYS */;
INSERT INTO `contract` VALUES (1,'HT-001','民事','民事纠纷','张三',1,'2026-08-17','2026-08-19',600.00,150.00,500.00,0.00,1,'2026-08-19',2,NULL,'','2026-08-17 14:43:17','2026-08-17 14:50:49',0),(2,'HT-002','刑事','防卫过当','李四',4,'2026-06-16','2026-06-20',1000.00,100.00,1100.00,0.00,1,'2026-08-09',1,NULL,'','2026-08-18 10:12:41','2026-08-18 10:14:01',0),(6,'HT-003','法律顾问','咨询经济风险','王五',5,'2026-08-03',NULL,8000.00,0.00,8000.00,0.00,1,'2026-08-16',1,NULL,'','2026-08-18 10:31:48','2026-08-18 10:32:45',0),(7,'HT-004','仲裁','','赵六',6,'2026-08-09','2026-08-10',6000.00,600.00,0.00,6600.00,0,'2026-08-11',1,NULL,'','2026-08-18 10:37:35','2026-08-18 10:38:36',0),(8,'HT-005','行政','','孙七',1,'2026-08-02','2026-08-04',3000.00,300.00,0.00,3300.00,0,'2026-08-09',1,NULL,'','2026-08-18 10:42:09','2026-08-18 10:42:43',0);
/*!40000 ALTER TABLE `contract` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_change`
--

DROP TABLE IF EXISTS `contract_change`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_change` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_id` bigint NOT NULL COMMENT '合同ID(逻辑外键)',
  `change_type` tinyint NOT NULL COMMENT '变更类型 1追加律师费 2退还律师费',
  `amount` decimal(12,2) DEFAULT '0.00' COMMENT '变更金额',
  `old_contract_amount` decimal(12,2) DEFAULT NULL COMMENT '变更前合同金额',
  `new_contract_amount` decimal(12,2) DEFAULT NULL COMMENT '变更后合同金额',
  `old_manage_fee` decimal(12,2) DEFAULT NULL COMMENT '变更前管理费',
  `new_manage_fee` decimal(12,2) DEFAULT NULL COMMENT '变更后管理费',
  `explain_url` varchar(500) DEFAULT NULL COMMENT '情况说明附件地址',
  `change_date` date DEFAULT NULL COMMENT '变更日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同变更记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_change`
--

LOCK TABLES `contract_change` WRITE;
/*!40000 ALTER TABLE `contract_change` DISABLE KEYS */;
INSERT INTO `contract_change` VALUES (1,1,1,100.00,500.00,600.00,50.00,150.00,'','2026-08-17','2026-08-17 14:50:49','2026-08-17 14:50:49',0);
/*!40000 ALTER TABLE `contract_change` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_fee`
--

DROP TABLE IF EXISTS `contract_fee`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_fee` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_id` bigint NOT NULL COMMENT '合同ID(逻辑外键)',
  `lawyer_id` bigint DEFAULT NULL COMMENT '收费律师ID(逻辑外键)',
  `fee_type` tinyint NOT NULL COMMENT '收费类型 1开票 2收据',
  `amount` decimal(12,2) DEFAULT '0.00' COMMENT '本次收费金额',
  `fee_time` date DEFAULT NULL COMMENT '收费/开票日期',
  `invoice_no` varchar(50) DEFAULT NULL COMMENT '发票号(开票时填)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`),
  KEY `idx_lawyer_id` (`lawyer_id`),
  KEY `idx_fee_time` (`fee_time`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同收费明细表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_fee`
--

LOCK TABLES `contract_fee` WRITE;
/*!40000 ALTER TABLE `contract_fee` DISABLE KEYS */;
INSERT INTO `contract_fee` VALUES (1,1,1,1,500.00,'2026-08-18','FP-001','','2026-08-17 14:50:12','2026-08-17 14:50:11',0),(2,2,4,1,1100.00,'2026-08-09','12300000000123','缴清','2026-08-18 10:14:01','2026-08-18 10:14:00',0),(3,6,NULL,1,8000.00,'2026-08-10','13000000000130','','2026-08-18 10:32:29','2026-08-18 10:32:28',0),(4,7,6,2,6600.00,'2026-08-11','13100000000131','','2026-08-18 10:38:36','2026-08-18 10:38:36',0),(5,8,1,2,3300.00,'2026-08-10','13200000000132','','2026-08-18 10:42:43','2026-08-18 10:42:42',0);
/*!40000 ALTER TABLE `contract_fee` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_receive`
--

DROP TABLE IF EXISTS `contract_receive`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_receive` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_no` varchar(50) NOT NULL COMMENT '合同号',
  `receive_date` date DEFAULT NULL COMMENT '领用日期',
  `receiver` varchar(50) DEFAULT NULL COMMENT '领取人',
  `is_returned` tinyint DEFAULT '0' COMMENT '合同是否交回 0否 1是',
  `client_name` varchar(100) DEFAULT NULL COMMENT '委托人',
  `contract_type` varchar(20) DEFAULT NULL COMMENT '合同类型',
  `cause` varchar(200) DEFAULT NULL COMMENT '案由',
  `amount` decimal(12,2) DEFAULT '0.00' COMMENT '合同/收据金额',
  `manage_fee` decimal(12,2) DEFAULT '0.00' COMMENT '管理费(开票业务填0)',
  `case_amount` decimal(12,2) DEFAULT '0.00' COMMENT '收案金额(开票业务填0)',
  `is_invoice` tinyint DEFAULT '0' COMMENT '是否开票业务 0否 1是',
  `pay_time` date DEFAULT NULL COMMENT '缴费时间',
  `director_fill` varchar(500) DEFAULT NULL COMMENT '主任填写栏(蓝色标注)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_contract_no` (`contract_no`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同领用登记表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_receive`
--

LOCK TABLES `contract_receive` WRITE;
/*!40000 ALTER TABLE `contract_receive` DISABLE KEYS */;
INSERT INTO `contract_receive` VALUES (1,'HT-001','2026-08-17','张三',1,'张三','民事','民事纠纷',600.00,50.00,600.00,1,'2026-08-20','','','2026-08-17 15:26:37','2026-08-18 10:40:56',0),(2,'HT-002','2026-06-16','李四',0,'李四','刑事','防卫过当',1000.00,100.00,1000.00,1,'2026-08-09',NULL,'','2026-08-18 10:14:26','2026-08-18 10:40:51',0),(3,'HT-003','2026-08-03','王五',1,'王五','法律顾问','咨询经济风险',8000.00,0.00,0.00,1,'2026-08-16','','','2026-08-18 10:16:21','2026-08-18 10:26:25',0),(4,'HT-004','2026-08-09','赵六',0,'赵六','仲裁','',6000.00,600.00,6000.00,0,'2026-08-11',NULL,'','2026-08-18 10:37:37','2026-08-18 10:37:55',0),(5,'HT-005','2026-08-02','',0,'孙七','行政','',3000.00,300.00,3000.00,0,'2026-08-09',NULL,'','2026-08-18 10:42:18','2026-08-18 10:42:17',0);
/*!40000 ALTER TABLE `contract_receive` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_retrieve`
--

DROP TABLE IF EXISTS `contract_retrieve`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_retrieve` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_id` bigint NOT NULL COMMENT '合同ID(逻辑外键)',
  `retrieve_date` date DEFAULT NULL COMMENT '收回日期',
  `pdf_url` varchar(500) DEFAULT NULL COMMENT '合同PDF电子版地址',
  `submit_lawyer_id` bigint DEFAULT NULL COMMENT '提交律师ID(逻辑外键)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同收回记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_retrieve`
--

LOCK TABLES `contract_retrieve` WRITE;
/*!40000 ALTER TABLE `contract_retrieve` DISABLE KEYS */;
/*!40000 ALTER TABLE `contract_retrieve` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_template`
--

DROP TABLE IF EXISTS `contract_template`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `template_name` varchar(100) NOT NULL COMMENT '模板名称',
  `contract_type` varchar(20) DEFAULT NULL COMMENT '适用合同类型',
  `file_url` varchar(500) DEFAULT NULL COMMENT '模板文件地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同模板表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_template`
--

LOCK TABLES `contract_template` WRITE;
/*!40000 ALTER TABLE `contract_template` DISABLE KEYS */;
INSERT INTO `contract_template` VALUES (1,'民事模版001','民事','/images/2026/08/17/1ed2c851b58541a58a6049c89f3be3cc.docx','2026-08-17 15:10:56','2026-08-17 15:10:56',0),(2,'刑事模版001','刑事','/images/2026/08/17/d9c24a662a454b7fbacf3d297cbd95fa.docx','2026-08-17 15:12:20','2026-08-17 15:12:19',0);
/*!40000 ALTER TABLE `contract_template` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contract_terminate`
--

DROP TABLE IF EXISTS `contract_terminate`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contract_terminate` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `contract_id` bigint NOT NULL COMMENT '合同ID(逻辑外键)',
  `terminate_date` date DEFAULT NULL COMMENT '解除日期',
  `material_url` varchar(500) DEFAULT NULL COMMENT '解除材料附件地址',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_contract_id` (`contract_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='合同解除记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contract_terminate`
--

LOCK TABLES `contract_terminate` WRITE;
/*!40000 ALTER TABLE `contract_terminate` DISABLE KEYS */;
/*!40000 ALTER TABLE `contract_terminate` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoice`
--

DROP TABLE IF EXISTS `invoice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoice` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `invoice_no` varchar(50) NOT NULL COMMENT '发票号码',
  `invoice_code` varchar(50) DEFAULT NULL COMMENT '发票代码',
  `invoice_date` date DEFAULT NULL COMMENT '开票日期',
  `buyer_name` varchar(200) DEFAULT NULL COMMENT '购买方名称',
  `seller_name` varchar(200) DEFAULT NULL COMMENT '销售方名称',
  `amount` decimal(12,2) DEFAULT '0.00' COMMENT '金额(不含税)',
  `tax_amount` decimal(12,2) DEFAULT '0.00' COMMENT '税额',
  `total_amount` decimal(12,2) DEFAULT '0.00' COMMENT '价税合计',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `lawyer_id` bigint DEFAULT NULL COMMENT '承办律师ID(逻辑外键,可空)',
  `contract_id` bigint DEFAULT NULL COMMENT '关联合同ID(逻辑外键,可空)',
  `archive_url` varchar(500) DEFAULT NULL COMMENT '归档附件(合同原件)地址',
  `is_archived` tinyint DEFAULT '0' COMMENT '是否已归档 0否 1是',
  `import_batch` varchar(50) DEFAULT NULL COMMENT '导入批次号',
  `import_year` int DEFAULT NULL COMMENT '所属年度',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_no` (`invoice_no`),
  KEY `idx_import_batch` (`import_batch`),
  KEY `idx_contract_id` (`contract_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发票登记表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoice`
--

LOCK TABLES `invoice` WRITE;
/*!40000 ALTER TABLE `invoice` DISABLE KEYS */;
INSERT INTO `invoice` VALUES (1,'12500000000012345678',NULL,'2025-01-15','山西某某科技有限公司','山西东奥律师事务所',50000.00,3000.00,53000.00,'法律服务费',NULL,NULL,NULL,0,'7f43428fe78747d78900c20d656b2df2',2026,'2026-08-17 17:10:44','2026-08-17 17:10:44',0),(2,'12500000000012345679',NULL,'2025-02-20','太原某某商贸有限公司','山西东奥律师事务所',30000.00,1800.00,31800.00,'常年法律顾问费',1,1,NULL,1,'7f43428fe78747d78900c20d656b2df2',2026,'2026-08-17 17:10:44','2026-08-17 17:12:01',0),(3,'12500000000012345680',NULL,'2025-03-05','个人客户-王某','山西东奥律师事务所',10000.00,600.00,10600.00,NULL,NULL,NULL,NULL,0,'7f43428fe78747d78900c20d656b2df2',2026,'2026-08-17 17:10:44','2026-08-17 17:11:32',1);
/*!40000 ALTER TABLE `invoice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoice_import_config`
--

DROP TABLE IF EXISTS `invoice_import_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoice_import_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `year` int NOT NULL COMMENT '年度',
  `config_json` text COMMENT '列映射JSON,如{"发票号码":"invoiceNo"}',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_year` (`year`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发票导入年度表头配置表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoice_import_config`
--

LOCK TABLES `invoice_import_config` WRITE;
/*!40000 ALTER TABLE `invoice_import_config` DISABLE KEYS */;
INSERT INTO `invoice_import_config` VALUES (18,2026,'{\"发票号码\":\"invoiceNo\",\"开票日期\":\"invoiceDate\",\"购买方名称\":\"buyerName\",\"销售方名称\":\"sellerName\",\"金额\":\"amount\",\"税额\":\"taxAmount\",\"价税合计\":\"totalAmount\",\"备注\":\"remark\"}','2026-08-17 16:54:40','2026-08-17 16:54:39',0);
/*!40000 ALTER TABLE `invoice_import_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoice_import_log`
--

DROP TABLE IF EXISTS `invoice_import_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoice_import_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `year` int DEFAULT NULL COMMENT '导入年度',
  `file_name` varchar(200) DEFAULT NULL COMMENT '原文件名',
  `file_url` varchar(500) DEFAULT NULL COMMENT 'Excel文件地址(留存)',
  `success_count` int DEFAULT '0' COMMENT '成功条数',
  `fail_count` int DEFAULT '0' COMMENT '失败条数',
  `import_user_id` bigint DEFAULT NULL COMMENT '导入人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发票导入记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoice_import_log`
--

LOCK TABLES `invoice_import_log` WRITE;
/*!40000 ALTER TABLE `invoice_import_log` DISABLE KEYS */;
INSERT INTO `invoice_import_log` VALUES (1,2026,'2025年度发票登记表样例.xlsx','/images/2026/08/17/32189f998f14460993519efae5c2d354.xlsx',0,3,17,'2026-08-17 17:08:08',0),(2,2026,'2025年度发票登记表样例.xlsx','/images/2026/08/17/eaf14b79615a4ecfb070875be5083ff3.xlsx',0,3,17,'2026-08-17 17:09:37',0),(3,2026,'2025年度发票登记表样例.xlsx','/images/2026/08/17/f75f443f3f404a93867c69c6424ed43f.xlsx',3,0,17,'2026-08-17 17:10:45',0);
/*!40000 ALTER TABLE `invoice_import_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer`
--

DROP TABLE IF EXISTS `lawyer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `gender` tinyint DEFAULT NULL COMMENT '性别 1男 0女',
  `nation` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '民族',
  `birth_date` date DEFAULT NULL COMMENT '出生日期',
  `graduate_school` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '毕业院校',
  `major` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '专业',
  `education` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '学历',
  `political_status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '政治面貌',
  `party_time` date DEFAULT NULL COMMENT '入党时间',
  `id_card` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '身份证号',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '邮箱',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '现居住地',
  `practice_cert_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '执业证号',
  `qualification_get_date` date DEFAULT NULL COMMENT '取得职业资格日期',
  `business_specialty` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '业务特长,逗号分隔：刑事案件,民事案件...',
  `is_partner` tinyint DEFAULT '0' COMMENT '是否合伙人 0否1是',
  `hire_date` date DEFAULT NULL COMMENT '聘用日期',
  `lawyer_type` tinyint DEFAULT '1' COMMENT '律师类型 1专职律师 2兼职律师',
  `part_time_company` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '兼职律师工作单位',
  `is_cpc_or_committee` tinyint DEFAULT '0' COMMENT '是否人大代表/政协委员 0否1是',
  `award_record` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '受过的奖励',
  `punish_record` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '受过的处分',
  `work_status` tinyint DEFAULT '1' COMMENT '律师在职状态 0离职 1在职',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '备注',
  `photo_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '蓝底一寸照片地址',
  `resume_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '个人简历附件地址(大学起简历)',
  `first_social_date` date DEFAULT NULL COMMENT '首次社保缴费日期',
  `social_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '社保编号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常1删除',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_name` (`name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='律师基础信息主表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer`
--

LOCK TABLES `lawyer` WRITE;
/*!40000 ALTER TABLE `lawyer` DISABLE KEYS */;
INSERT INTO `lawyer` VALUES (1,'张晓红',0,'汉','1990-12-12','中南政法大学','法学','硕士','党员','2020-08-15','140110200912124213','13256545689','45755655@qq.com','山西省太原市晋源区','1102452356523','2015-10-10','刑事案件,民事案件',0,'2014-10-12',1,NULL,0,NULL,NULL,1,NULL,NULL,NULL,NULL,NULL,'2026-08-11 16:19:17','2026-08-14 16:13:15',0),(4,'测试001',1,'汉','2026-08-05','中北大学','软件工程','本科','共青团员',NULL,NULL,'13011112222','111@qq.com',NULL,'1231456454',NULL,'民事',0,NULL,2,NULL,0,NULL,NULL,1,NULL,'/images/2026/08/14/152b413d039e48fd952c72c18ebc804e.jpg','/images/2026/08/14/cd589ebbe4514eaaaba0702b82f62ad0.docx',NULL,NULL,'2026-08-12 16:26:57','2026-08-18 10:06:48',0),(5,'测试002',1,'汉',NULL,'北京大学','软件工程','硕士','中共党员','2026-06-18','','13011112222','123456@qq.com','北京','10010001','2026-08-09','刑事案件',1,'2026-08-12',1,'',0,'','',1,'','','',NULL,'','2026-08-18 10:08:36','2026-08-18 10:09:01',0),(6,'测试003',1,'汉','1999-08-03','清华大学','经济管理','硕士','群众',NULL,'','13022223333','123123@qq.com','北京','10010002','2026-03-03','经济案件',0,'2026-08-10',1,'',0,'','',1,'','','',NULL,'','2026-08-18 10:11:07','2026-08-18 10:11:15',0);
/*!40000 ALTER TABLE `lawyer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer_academic`
--

DROP TABLE IF EXISTS `lawyer_academic`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer_academic` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `lawyer_id` bigint NOT NULL COMMENT '律师ID',
  `paper_title` varchar(200) NOT NULL COMMENT '论文题目',
  `publish_date` date DEFAULT NULL COMMENT '发表日期',
  `journal_issue` varchar(100) DEFAULT NULL COMMENT '期刊期数',
  `publisher` varchar(200) DEFAULT NULL COMMENT '出版社',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_lawyer_id` (`lawyer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='律师学术成果表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer_academic`
--

LOCK TABLES `lawyer_academic` WRITE;
/*!40000 ALTER TABLE `lawyer_academic` DISABLE KEYS */;
INSERT INTO `lawyer_academic` VALUES (1,1,'论文测试001','2026-08-06','1期','中北大学出版社','','2026-08-15 17:27:12','2026-08-15 17:27:12',0);
/*!40000 ALTER TABLE `lawyer_academic` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer_certificate`
--

DROP TABLE IF EXISTS `lawyer_certificate`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer_certificate` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `lawyer_id` bigint NOT NULL COMMENT '律师ID',
  `cert_name` varchar(200) NOT NULL COMMENT '证书/资质名称',
  `file_url` varchar(1000) DEFAULT NULL COMMENT '证书文件地址,多个用英文逗号分隔',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_lawyer_id` (`lawyer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='律师证书/资质表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer_certificate`
--

LOCK TABLES `lawyer_certificate` WRITE;
/*!40000 ALTER TABLE `lawyer_certificate` DISABLE KEYS */;
INSERT INTO `lawyer_certificate` VALUES (1,1,'资格证书测试001','/images/2026/08/15/8035fe56508c4b178b70e31710e28a18.docx,/images/2026/08/15/54dbed1a793942ab8d669e0aab1ba106.docx','这是测试1','2026-08-15 17:20:21','2026-08-15 17:20:37',0);
/*!40000 ALTER TABLE `lawyer_certificate` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer_counsel`
--

DROP TABLE IF EXISTS `lawyer_counsel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer_counsel` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `lawyer_id` bigint NOT NULL COMMENT '律师ID',
  `unit_name` varchar(200) NOT NULL COMMENT '常年法律顾问服务单位名称',
  `start_date` date DEFAULT NULL COMMENT '服务开始日期',
  `end_date` date DEFAULT NULL COMMENT '服务结束日期',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_lawyer_id` (`lawyer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='律师常年法律顾问服务单位表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer_counsel`
--

LOCK TABLES `lawyer_counsel` WRITE;
/*!40000 ALTER TABLE `lawyer_counsel` DISABLE KEYS */;
INSERT INTO `lawyer_counsel` VALUES (1,1,'太原英才汇硕','2026-08-02','2026-08-29','','2026-08-15 17:27:39','2026-08-15 17:27:39',0);
/*!40000 ALTER TABLE `lawyer_counsel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer_join_apply`
--

DROP TABLE IF EXISTS `lawyer_join_apply`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer_join_apply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `gender` tinyint DEFAULT NULL COMMENT '性别 1男 0女',
  `age` int DEFAULT NULL COMMENT '年龄',
  `education` varchar(20) DEFAULT NULL COMMENT '学历',
  `graduate_school` varchar(100) DEFAULT NULL COMMENT '毕业院校',
  `apply_type` varchar(20) DEFAULT NULL COMMENT '入所类别 专职/兼职/实习',
  `tutor` varchar(50) DEFAULT NULL COMMENT '指导老师',
  `intern_period` varchar(100) DEFAULT NULL COMMENT '实习考察期',
  `is_passed_law_exam` tinyint DEFAULT '0' COMMENT '是否通过法律资格考试 0否 1是',
  `cert_category` varchar(10) DEFAULT NULL COMMENT '证书类别 A/C',
  `qualification_no` varchar(50) DEFAULT NULL COMMENT '资格证号',
  `resume_text` text COMMENT '个人简介(从大学阶段开始)',
  `status` tinyint DEFAULT '1' COMMENT '状态 1待确认 2通过 3驳回',
  `reject_reason` varchar(500) DEFAULT NULL COMMENT '驳回原因',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='入所申请表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer_join_apply`
--

LOCK TABLES `lawyer_join_apply` WRITE;
/*!40000 ALTER TABLE `lawyer_join_apply` DISABLE KEYS */;
INSERT INTO `lawyer_join_apply` VALUES (1,'测试003',1,23,'本科','中北大学','专职','无','1年',1,'A','ZG-001','',1,NULL,'2026-08-17 17:33:43','2026-08-17 17:33:42',0);
/*!40000 ALTER TABLE `lawyer_join_apply` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer_join_material`
--

DROP TABLE IF EXISTS `lawyer_join_material`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer_join_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `apply_id` bigint NOT NULL COMMENT '入所申请ID(逻辑外键)',
  `material_type` varchar(50) NOT NULL COMMENT '材料类别 身份证/毕业证/学位证/法律资格证书/申请实习材料/正式执业材料/照片/简历/实习生承诺书',
  `file_url` varchar(1000) DEFAULT NULL COMMENT '文件地址,多个用英文逗号分隔',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_apply_id` (`apply_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='入所证件材料表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer_join_material`
--

LOCK TABLES `lawyer_join_material` WRITE;
/*!40000 ALTER TABLE `lawyer_join_material` DISABLE KEYS */;
/*!40000 ALTER TABLE `lawyer_join_material` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer_social_duty`
--

DROP TABLE IF EXISTS `lawyer_social_duty`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer_social_duty` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `lawyer_id` bigint NOT NULL COMMENT '律师ID',
  `org_name` varchar(200) NOT NULL COMMENT '组织名称',
  `duty_name` varchar(100) DEFAULT NULL COMMENT '职务名称',
  `start_date` date DEFAULT NULL COMMENT '开始日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_lawyer_id` (`lawyer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='律师社会职务表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer_social_duty`
--

LOCK TABLES `lawyer_social_duty` WRITE;
/*!40000 ALTER TABLE `lawyer_social_duty` DISABLE KEYS */;
INSERT INTO `lawyer_social_duty` VALUES (1,1,'太原律师协会','理事','2026-08-02','2026-08-20','','2026-08-15 17:28:07','2026-08-15 17:28:07',0);
/*!40000 ALTER TABLE `lawyer_social_duty` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lawyer_transfer`
--

DROP TABLE IF EXISTS `lawyer_transfer`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `lawyer_transfer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `lawyer_id` bigint NOT NULL COMMENT '律师ID',
  `transfer_type` tinyint NOT NULL COMMENT '转所类型 1转入 2转出',
  `old_org` varchar(200) DEFAULT NULL COMMENT '原执业机构',
  `new_org` varchar(200) DEFAULT NULL COMMENT '拟执业机构',
  `transfer_date` date DEFAULT NULL COMMENT '转所日期',
  `approval_file_url` varchar(500) DEFAULT NULL COMMENT '审批表PDF地址',
  `status` tinyint DEFAULT '1' COMMENT '状态 1待审核 2通过 3驳回',
  `reject_reason` varchar(500) DEFAULT NULL COMMENT '驳回原因',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`),
  KEY `idx_lawyer_id` (`lawyer_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='律师转所记录表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lawyer_transfer`
--

LOCK TABLES `lawyer_transfer` WRITE;
/*!40000 ALTER TABLE `lawyer_transfer` DISABLE KEYS */;
INSERT INTO `lawyer_transfer` VALUES (1,1,1,'原机构测试001','拟执业测试001','2026-08-12','/images/2026/08/15/d356a0afa369430dad29b38284154070.pdf',2,'','','2026-08-15 18:52:04','2026-08-15 18:52:22',0),(2,4,1,'原执业测试002','拟执业测试002','2026-08-06','/images/2026/08/15/e74acb0a0b3f42d1a73c58afd6035732.pdf',3,'不同意','','2026-08-15 20:01:06','2026-08-15 20:02:19',0),(3,1,1,'原执业测试002','拟执业测试002','2026-08-13','/images/2026/08/17/73de5128536f43acb94994154def2723.pdf',1,'','','2026-08-17 11:49:37','2026-08-17 11:49:36',0);
/*!40000 ALTER TABLE `lawyer_transfer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `seal_use_log`
--

DROP TABLE IF EXISTS `seal_use_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `seal_use_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `use_date` date DEFAULT NULL COMMENT '用印日期',
  `reason` varchar(500) DEFAULT NULL COMMENT '用印原因',
  `copies` int DEFAULT '1' COMMENT '份数',
  `seal_type` varchar(50) DEFAULT NULL COMMENT '公章种类 公章/合同专用章/财务专用章/发票专用章/法人章/其他',
  `lawyer_id` bigint DEFAULT NULL COMMENT '经办律师ID(逻辑外键)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` tinyint DEFAULT '0' COMMENT '删除标识 0正常 1删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='印章使用登记表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `seal_use_log`
--

LOCK TABLES `seal_use_log` WRITE;
/*!40000 ALTER TABLE `seal_use_log` DISABLE KEYS */;
INSERT INTO `seal_use_log` VALUES (1,'2026-08-06','盖章',1,'公章',1,'','2026-08-17 17:48:08','2026-08-17 17:48:08',0);
/*!40000 ALTER TABLE `seal_use_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_menu`
--

DROP TABLE IF EXISTS `sys_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_menu` (
  `menu_id` int NOT NULL AUTO_INCREMENT COMMENT '閼挎粌宕焛d',
  `parent_id` int DEFAULT NULL COMMENT '上级id',
  `title` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '菜单名称',
  `code` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '权限字段',
  `name` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '路由名称',
  `path` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '路由地址',
  `url` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '组件路径',
  `type` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '菜单类型 0:目录 1：菜单 2：按钮',
  `icon` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '菜单图标',
  `parent_name` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '上级菜单名称',
  `order_num` int DEFAULT NULL COMMENT '序号',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=127 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_menu`
--

LOCK TABLES `sys_menu` WRITE;
/*!40000 ALTER TABLE `sys_menu` DISABLE KEYS */;
INSERT INTO `sys_menu` VALUES (1,0,'系统管理','sys:manage','system','/system','','0','Setting','顶级菜单',1,'2023-09-14 09:46:23',NULL),(2,1,'用户管理','sys:user:index','userList','/userList','views/system/User/UserList.vue','1','UserFilled','顶级菜单',2,'2023-09-14 09:48:59','2024-10-11 10:01:29'),(3,1,'角色管理','sys:role:index','roleList','/roleList','views/system/Role/RoleList.vue','1','Wallet','系统管理',3,'2023-09-14 09:52:40',NULL),(4,1,'菜单管理','sys:menu:index','menuList','/menuList','views/system/Menu/MenuList.vue','1','Menu','系统管理',4,'2023-09-14 09:53:55',NULL),(8,2,'新增','sys:user:add','','','','2','','用户管理',21,'2023-09-14 09:58:43',NULL),(11,2,'编辑','sys:user:edit','','','','2','','用户管理',22,'2023-09-15 16:42:54','2023-09-27 19:19:22'),(12,2,'删除','sys:user:delete','','','','2','','用户管理',23,'2023-09-15 16:43:17',NULL),(13,3,'新增','sys:role:add','','','','2','','角色管理',31,'2023-09-15 16:44:34',NULL),(14,3,'编辑','sys:role:edit','','','','2','','角色管理',32,'2023-09-15 16:44:56',NULL),(15,3,'删除','sys:role:delete','','','','2','','角色管理',33,'2023-09-15 16:45:17',NULL),(16,4,'新增','sys:menu:add','','','','2','','菜单管理',41,'2023-09-15 16:45:46',NULL),(17,4,'编辑','sys:menu:edit','','','','2','','菜单管理',42,'2023-09-15 16:46:08',NULL),(18,4,'删除','sys:menu:delete','','','','2','','菜单管理',43,'2023-09-15 16:46:28',NULL),(19,3,'分配权限','sys:role:assign','','','','2','','角色管理',34,'2023-09-27 19:17:40',NULL),(20,2,'重置密码','sys:user:reset','','','','2','','用户管理',24,'2023-09-27 19:20:06',NULL),(105,0,'律师档案管理','sys:lawyerRoot','lawyerRoot','/lawyerRoot','','0','Avatar','顶级菜单',2,'2026-08-12 16:09:34',NULL),(106,105,'律师档案列表','sys:lawyer:index','lawyer','/lawyer','views/lawyer/index.vue','1','Message','律师档案管理',21,'2026-08-12 16:11:49',NULL),(107,106,'新增','sys:lawyer:add','','','','2','','律师档案列表',211,'2026-08-12 16:12:28',NULL),(108,106,'编辑','sys:lawyer:edit','','','','2','','律师档案列表',212,'2026-08-12 16:13:08',NULL),(109,106,'完善档案','sys:lawyer:record','','','','2','','律师档案列表',213,'2026-08-12 16:13:59','2026-08-12 16:14:58'),(110,106,'删除','sys:lawyer:delete','','','','2','','律师档案列表',214,'2026-08-12 16:14:23',NULL),(111,105,'转所审批','sys:transfer:index','transferAudit','/transferAudit','views/lawyer/TransferList.vue','1','Switch','律师档案管理',22,'2026-08-15 18:26:28',NULL),(112,111,'审核','sys:transfer:audit','','','','2','','转所审批',221,'2026-08-15 18:27:28',NULL),(113,0,'委托代理合同管理','sys:contractRoot','contractRoot','/contractRoot','','0','Document','顶级菜单',3,'2026-08-17 14:15:09',NULL),(114,113,'合同列表','sys:contract:index','contractList','/contractList','views/contract/ContractList.vue','1','Tickets','委托代理合同管理',31,'2026-08-17 14:15:09',NULL),(115,113,'领用登记','sys:contractReceive:index','contractReceive','/contractReceive','views/contract/ContractReceiveList.vue','1','EditPen','委托代理合同管理',32,'2026-08-17 14:15:09',NULL),(116,113,'模板管理','sys:contractTemplate:index','contractTemplate','/contractTemplate','views/contract/ContractTemplateList.vue','1','FolderOpened','委托代理合同管理',33,'2026-08-17 14:15:09',NULL),(117,113,'统计报表','sys:contractStats:index','contractStats','/contractStats','views/contract/ContractStats.vue','1','DataAnalysis','委托代理合同管理',34,'2026-08-17 16:13:41',NULL),(118,0,'财务管理','sys:financeRoot','financeRoot','/financeRoot','','0','Money','顶级菜单',4,'2026-08-17 16:42:55',NULL),(119,118,'发票管理','sys:invoice:index','invoiceList','/invoiceList','views/finance/InvoiceList.vue','1','Tickets','财务管理',41,'2026-08-17 16:42:55',NULL),(120,118,'表头配置','sys:invoiceConfig:index','invoiceConfig','/invoiceConfig','views/finance/InvoiceConfigList.vue','1','Setting','财务管理',42,'2026-08-17 16:42:55',NULL),(121,0,'入所管理','sys:joinRoot','joinRoot','/joinRoot','','0','User','顶级菜单',5,'2026-08-17 17:27:06',NULL),(122,121,'入所申请','sys:join:index','joinApply','/joinApply','views/join/JoinApplyList.vue','1','EditPen','入所管理',51,'2026-08-17 17:27:06',NULL),(123,121,'入所审批','sys:joinAudit:index','joinAudit','/joinAudit','views/join/JoinAuditList.vue','1','Checked','入所管理',52,'2026-08-17 17:27:06',NULL),(124,123,'审核','sys:join:audit','','','','2','','入所审批',521,'2026-08-17 17:27:06',NULL),(125,0,'用章管理','sys:sealRoot','sealRoot','/sealRoot','','0','Stamp','顶级菜单',6,'2026-08-17 17:42:35',NULL),(126,125,'印章登记','sys:seal:index','sealList','/sealList','views/seal/SealList.vue','1','Postcard','用章管理',61,'2026-08-17 17:42:35',NULL);
/*!40000 ALTER TABLE `sys_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role`
--

DROP TABLE IF EXISTS `sys_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role` (
  `role_id` int NOT NULL AUTO_INCREMENT COMMENT '角色id',
  `role_name` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '角色名称',
  `type` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '类型',
  `remark` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '描述',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role`
--

LOCK TABLES `sys_role` WRITE;
/*!40000 ALTER TABLE `sys_role` DISABLE KEYS */;
INSERT INTO `sys_role` VALUES (11,'部门管理人员',NULL,'部门管理人员','2023-09-10 08:00:00','2023-09-11 15:55:15'),(13,'系统管理员',NULL,'系统管理员','2023-09-10 08:00:00','2023-09-11 15:54:48'),(18,'测试角色2',NULL,'','2024-10-11 08:00:00','2024-10-11 14:37:23'),(19,'测试角色1',NULL,'','2024-10-11 14:37:18',NULL),(27,'测试角色3',NULL,'',NULL,NULL);
/*!40000 ALTER TABLE `sys_role` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_role_menu`
--

DROP TABLE IF EXISTS `sys_role_menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_role_menu` (
  `role_menu_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` int DEFAULT NULL COMMENT '角色id',
  `menu_id` int DEFAULT NULL COMMENT '菜单id',
  PRIMARY KEY (`role_menu_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=250 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_role_menu`
--

LOCK TABLES `sys_role_menu` WRITE;
/*!40000 ALTER TABLE `sys_role_menu` DISABLE KEYS */;
INSERT INTO `sys_role_menu` VALUES (86,14,2),(87,14,8),(88,14,11),(89,14,12),(90,14,20),(91,14,1),(107,19,13),(108,19,1),(109,19,3),(152,20,8),(153,20,13),(154,20,14),(155,20,15),(156,20,1),(157,20,2),(158,20,3),(183,11,1),(184,11,2),(185,11,3),(186,11,4),(187,11,8),(188,11,11),(189,11,12),(203,13,8),(204,13,11),(205,13,12),(206,13,3),(207,13,13),(208,13,14),(209,13,15),(210,13,19),(211,13,105),(212,13,106),(213,13,107),(214,13,108),(215,13,109),(216,13,110),(217,13,111),(218,13,112),(219,13,1),(220,13,2),(221,18,8),(222,18,11),(223,18,12),(224,18,13),(225,18,14),(226,18,15),(227,18,106),(228,18,107),(229,18,108),(230,18,109),(231,18,110),(232,18,1),(233,18,2),(234,18,3),(235,18,105),(236,13,113),(237,13,114),(238,13,115),(239,13,116),(240,13,117),(241,13,118),(242,13,119),(243,13,120),(244,13,121),(245,13,122),(246,13,123),(247,13,124),(248,13,125),(249,13,126);
/*!40000 ALTER TABLE `sys_role_menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `user_id` int NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `username` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '登录账户',
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '登录密码',
  `phone` varchar(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '电话',
  `email` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '邮箱',
  `sex` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '性别',
  `is_admin` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '是否是超级管理员 1：是 0：否',
  `is_account_non_expired` tinyint DEFAULT NULL COMMENT '账户是否过期 1 未过期，0已过期',
  `is_account_non_locked` tinyint DEFAULT NULL COMMENT '帐户是否被锁定(1 未锁定，0已锁定)',
  `is_credentials_non_expired` tinyint DEFAULT NULL COMMENT '密码是否过期(1 未过期，0已过期)',
  `is_enabled` tinyint DEFAULT NULL COMMENT '帐户是否可用(1 可用，0 删除用户)',
  `nick_name` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '姓名',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (12,'test005','$2a$10$aoTyA4.10mkRVzrUUU1IJuGUWaHAemDHJ6FJOAne3M1eCR7EFKx9G','13456789890','admin@qq.com','0','',1,1,1,1,'测试五号','2025-03-26 15:23:38','2026-08-15 19:52:56'),(14,'test004','$2a$10$OaR8ISDmNHuHw47BI4Zbuemn71QEvhhiaEQohpAOm4IRfHCA7p5zq','13234567890','admin','0',NULL,1,1,1,1,'测试四号','2025-04-04 12:50:30','2026-08-15 19:52:16'),(17,'admin','$2a$10$ED2z3O8IjWMFpPHXlUWHCOnaqwnI33Jwlry5MWfFIlsy3WhgqhLSe','13245678789','23546677@qq.com','0','1',1,1,1,1,'admin','2025-04-09 16:10:51','2025-04-09 16:11:59'),(18,'test003','$2a$10$rBekvDq8TpqH1aP9lvKldejajNRPX4gjm5cdYZQbum.SBnSgwVewu','13554567890','lily110@qq.com','0',NULL,1,1,1,1,'测试三号','2025-04-11 11:25:39','2026-08-15 19:51:57'),(30,'test002','$2a$10$UsNm9ut3Z6GnYxi0XP9xvuhf6wb5jUueyFwDdrltLIR8hHa8mIL06','12345678910','','0',NULL,1,1,1,1,'测试二号','2026-08-03 14:55:16','2026-08-15 19:51:14'),(35,'test001','$2a$10$69Jwr.bYzv5UjgkKBM/a4OeEmiTvJpDO9.D0AqFit3zj2MINaadh6','13800001111',NULL,'0',NULL,1,1,1,1,'测试一号','2026-08-11 12:17:28','2026-08-15 19:56:26');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user_role`
--

DROP TABLE IF EXISTS `sys_user_role`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user_role` (
  `user_role_id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int DEFAULT NULL COMMENT '用户id',
  `role_id` int DEFAULT NULL COMMENT '角色id',
  PRIMARY KEY (`user_role_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=90 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user_role`
--

LOCK TABLES `sys_user_role` WRITE;
/*!40000 ALTER TABLE `sys_user_role` DISABLE KEYS */;
INSERT INTO `sys_user_role` VALUES (58,17,11),(83,30,18),(86,18,13),(87,14,18),(88,12,13),(89,35,13);
/*!40000 ALTER TABLE `sys_user_role` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-08-18 11:54:10
