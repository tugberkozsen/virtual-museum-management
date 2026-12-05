-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: museum_db
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `artifact`
--

DROP TABLE IF EXISTS `artifact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `artifact` (
  `artifact_id` int unsigned NOT NULL AUTO_INCREMENT,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `medium` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `dimensions` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `origin_country` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `creation_year` smallint DEFAULT NULL,
  `acquisition_date` date DEFAULT NULL,
  `condition_status` enum('Excellent','Good','Fair','Poor','Under Restoration') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Good',
  `is_on_display` tinyint(1) NOT NULL DEFAULT '0',
  `estimated_value` decimal(15,2) DEFAULT NULL,
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `artist_id` int unsigned DEFAULT NULL,
  `collection_id` int unsigned DEFAULT NULL,
  PRIMARY KEY (`artifact_id`),
  KEY `fk_artifact_artist` (`artist_id`),
  KEY `fk_artifact_collection` (`collection_id`),
  CONSTRAINT `fk_artifact_artist` FOREIGN KEY (`artist_id`) REFERENCES `artist` (`artist_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `fk_artifact_collection` FOREIGN KEY (`collection_id`) REFERENCES `collection` (`collection_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `chk_artifact_value` CHECK (((`estimated_value` is null) or (`estimated_value` >= 0)))
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `artifact`
--

LOCK TABLES `artifact` WRITE;
/*!40000 ALTER TABLE `artifact` DISABLE KEYS */;
INSERT INTO `artifact` VALUES (1,'Study of Human Proportions','Detailed anatomical sketches exploring ideal human form, inspired by Vitruvius.','Ink on paper','34 cm × 25 cm','Italy',1490,'1985-07-12','Excellent',1,4200000.00,'https://museum.org/images/da-vinci-proportions.jpg',1,1),(2,'Portrait of a Merchant','Half-length portrait of an unidentified Amsterdam merchant in dark attire.','Oil on panel','82 cm × 66 cm','Netherlands',1635,'1992-03-22','Good',1,8750000.00,'https://museum.org/images/rembrandt-merchant.jpg',2,1),(3,'Madonna and Child — Study','Preparatory chalk study for a large altarpiece; unusually intimate scale.','Chalk on vellum','29 cm × 21 cm','Italy',1478,'2001-09-09','Fair',0,1950000.00,'https://museum.org/images/da-vinci-madonna-study.jpg',1,1),(4,'Water Lilies at Dusk','One of Monet\'s later water-lily panels; soft pinks and purples at twilight.','Oil on canvas','200 cm × 425 cm','France',1916,'1998-11-30','Excellent',1,31000000.00,'https://museum.org/images/monet-water-lilies-dusk.jpg',3,2),(5,'Haystacks in Morning Light','Part of Monet\'s celebrated Haystacks series; warm ochre tones.','Oil on canvas','65 cm × 92 cm','France',1891,'2005-04-17','Good',1,18500000.00,'https://museum.org/images/monet-haystacks.jpg',3,2),(6,'Sunflowers and Blue Vase','Van Gogh\'s vivid study of cut sunflowers; influenced Monet\'s floral works.','Oil on canvas','73 cm × 58 cm','Netherlands',1888,'2010-06-03','Good',1,22000000.00,'https://museum.org/images/vangogh-sunflowers.jpg',10,2),(7,'The Great Wave Study — Proof Print','Rare proof print from Hokusai\'s Thirty-six Views of Mount Fuji series.','Woodblock print','25 cm × 37 cm','Japan',1831,'2003-10-14','Good',1,2100000.00,'https://museum.org/images/hokusai-great-wave.jpg',5,3),(8,'Sudden Rain over Ohashi Bridge','Hiroshige\'s iconic depiction of rain on the Ohashi Bridge, Edo.','Woodblock print','36 cm × 24 cm','Japan',1857,'2008-07-25','Excellent',1,1650000.00,'https://museum.org/images/hiroshige-rain-bridge.jpg',9,3),(9,'Tang Dynasty Horse','Glazed ceramic horse in tri-colour (sancai) ware, burial figurine.','Glazed ceramic','38 cm tall','China',710,'1977-02-28','Fair',1,950000.00,'https://museum.org/images/tang-horse.jpg',NULL,3),(10,'Self-Portrait with Monkeys','Kahlo\'s introspective self-portrait flanked by four spider monkeys.','Oil on hardboard','81 cm × 63 cm','Mexico',1943,'2015-09-01','Excellent',1,27500000.00,'https://museum.org/images/kahlo-monkeys.jpg',4,4),(11,'Weeping Woman — Study III','One of Picasso\'s emotional studies following the bombing of Guernica.','Oil and enamel on canvas','55 cm × 46 cm','Spain',1937,'2018-12-11','Good',1,14000000.00,'https://museum.org/images/picasso-weeping-woman.jpg',7,4),(12,'Red Hills and Bones','O\'Keeffe\'s haunting New Mexico landscape; bleached bones against red earth.','Oil on canvas','76 cm × 102 cm','United States',1941,'2017-03-20','Excellent',1,9800000.00,'https://museum.org/images/okeeffe-red-hills.jpg',8,4),(13,'Infinity Nets — Yellow','Kusama\'s signature net painting; thousands of interlocked arcs in cadmium yellow.','Acrylic on canvas','162 cm × 162 cm','Japan',2006,'2021-11-15','Excellent',0,3500000.00,'https://museum.org/images/kusama-infinity-nets.jpg',11,4),(14,'Ushabti of Amenhotep','Faience funerary figurine inscribed with Chapter 6 of the Book of the Dead.','Faience','18 cm tall','Egypt',-1350,'1963-05-05','Good',1,480000.00,'https://museum.org/images/ushabti-amenhotep.jpg',NULL,5),(15,'Attic Red-Figure Kylix','Drinking cup attributed to the Brygos Painter; interior shows Heracles and the Nemean Lion.','Terracotta','32 cm diameter','Greece',-490,'1971-08-16','Fair',1,620000.00,'https://museum.org/images/kylix-brygos.jpg',NULL,5),(16,'Cuneiform Tablet — Land Registry','Baked clay tablet recording a field transaction in southern Mesopotamia.','Baked clay','9 cm × 7 cm','Iraq',-2100,'1958-12-01','Good',1,310000.00,'https://museum.org/images/cuneiform-land.jpg',NULL,5),(17,'Roman Bronze Equestrian','Small votive bronze of a rider, likely an officer; found near Bath, England.','Bronze','22 cm tall','United Kingdom',150,'1990-09-30','Excellent',1,870000.00,'https://museum.org/images/roman-bronze-rider.jpg',NULL,5),(18,'Balloon Girl — Signed Giclée','Banksy\'s iconic image of a girl releasing a heart-shaped balloon; artist-signed edition.','Archival giclée on cotton rag','70 cm × 50 cm','United Kingdom',2004,'2022-06-18','Excellent',1,550000.00,'https://museum.org/images/banksy-balloon-girl.jpg',12,6),(19,'Starry Night — Chromogenic Print','Large-format chromogenic print reproduction of Van Gogh\'s masterpiece, digitally remastered.','Chromogenic print','90 cm × 114 cm','Netherlands',1889,'2020-01-10','Excellent',1,120000.00,'https://museum.org/images/vangogh-starry-night-print.jpg',10,2),(20,'The Thinker — Half-Scale Cast','Authorised posthumous cast from the original Musée Rodin plaster; half scale.','Bronze','100 cm tall','France',1902,'2006-04-22','Good',1,1800000.00,'https://museum.org/images/rodin-thinker.jpg',6,4);
/*!40000 ALTER TABLE `artifact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `artist`
--

DROP TABLE IF EXISTS `artist`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `artist` (
  `artist_id` int unsigned NOT NULL AUTO_INCREMENT,
  `first_name` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `last_name` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nationality` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `birth_year` smallint DEFAULT NULL,
  `death_year` smallint DEFAULT NULL,
  `bio` text COLLATE utf8mb4_unicode_ci,
  `style` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`artist_id`),
  CONSTRAINT `chk_artist_years` CHECK (((`death_year` is null) or (`death_year` >= `birth_year`)))
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `artist`
--

LOCK TABLES `artist` WRITE;
/*!40000 ALTER TABLE `artist` DISABLE KEYS */;
INSERT INTO `artist` VALUES (1,'Leonardo','da Vinci','Italian',1452,1519,'Renaissance polymath — painter, sculptor, architect and scientist.','High Renaissance'),(2,'Rembrandt','van Rijn','Dutch',1606,1669,'Master of light and shadow; prolific self-portraitist of the Dutch Golden Age.','Baroque'),(3,'Claude','Monet','French',1840,1926,'Founder of French Impressionist painting; famous for water-lily series.','Impressionism'),(4,'Frida','Kahlo','Mexican',1907,1954,'Known for self-portraits blending reality and fantasy.','Surrealism / Symbolism'),(5,'Katsushika','Hokusai','Japanese',1760,1849,'Ukiyo-e painter and printmaker; famous for The Great Wave.','Ukiyo-e'),(6,'Auguste','Rodin','French',1840,1917,'Considered the founder of modern sculpture.','Realism / Impressionism'),(7,'Pablo','Picasso','Spanish',1881,1973,'Co-founder of Cubism; one of the most influential artists of the 20th century.','Cubism'),(8,'Georgia','O\'Keeffe','American',1887,1986,'Known for paintings of enlarged flowers and New Mexico landscapes.','Modernism'),(9,'Utagawa','Hiroshige','Japanese',1797,1858,'Ukiyo-e artist celebrated for One Hundred Famous Views of Edo.','Ukiyo-e'),(10,'Vincent','van Gogh','Dutch',1853,1890,'Post-Impressionist painter famed for bold colours and swirling brushwork.','Post-Impressionism'),(11,'Yayoi','Kusama','Japanese',1929,NULL,'Contemporary artist known for polka-dot installations.','Contemporary / Pop Art'),(12,'Banksy','','British',1974,NULL,'Anonymous street artist and political activist.','Street Art / Satire');
/*!40000 ALTER TABLE `artist` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `collection`
--

DROP TABLE IF EXISTS `collection`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `collection` (
  `collection_id` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `theme` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `curator_id` int unsigned DEFAULT NULL,
  `date_created` date NOT NULL DEFAULT (curdate()),
  `is_public` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`collection_id`),
  KEY `fk_collection_curator` (`curator_id`),
  CONSTRAINT `fk_collection_curator` FOREIGN KEY (`curator_id`) REFERENCES `user` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `collection`
--

LOCK TABLES `collection` WRITE;
/*!40000 ALTER TABLE `collection` DISABLE KEYS */;
INSERT INTO `collection` VALUES (1,'Renaissance Masterworks','A curated selection of paintings and sculptures from the European Renaissance.','European Renaissance',4,'2020-06-01',1),(2,'Impressionist Garden','Works celebrating nature, light, and the outdoor experience.','Impressionism',5,'2021-03-15',1),(3,'East Asian Treasures','Prints, ceramics and bronzes from China, Japan, and Korea spanning 800 years.','East Asian Art',6,'2022-01-20',1),(4,'Modern Visions','Bold, boundary-breaking pieces from the early 20th century onwards.','Modernism & Contemporary',7,'2022-09-05',1),(5,'Ancient Civilisations','Artefacts from Egypt, Mesopotamia, Greece, and Rome.','Antiquity',4,'2019-11-11',1),(6,'Street & Urban Art','Works that blur the line between fine art and street culture.','Urban / Contemporary',7,'2023-02-28',0);
/*!40000 ALTER TABLE `collection` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exhibition`
--

DROP TABLE IF EXISTS `exhibition`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exhibition` (
  `exhibition_id` int unsigned NOT NULL AUTO_INCREMENT,
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `location` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `ticket_price` decimal(8,2) NOT NULL DEFAULT '0.00',
  `max_capacity` int unsigned DEFAULT NULL,
  `organizer_id` int unsigned DEFAULT NULL,
  `status` enum('Planned','Ongoing','Completed','Cancelled') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Planned',
  PRIMARY KEY (`exhibition_id`),
  KEY `fk_exhibition_organizer` (`organizer_id`),
  CONSTRAINT `fk_exhibition_organizer` FOREIGN KEY (`organizer_id`) REFERENCES `user` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `chk_exhibition_dates` CHECK ((`end_date` >= `start_date`)),
  CONSTRAINT `chk_exhibition_price` CHECK ((`ticket_price` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exhibition`
--

LOCK TABLES `exhibition` WRITE;
/*!40000 ALTER TABLE `exhibition` DISABLE KEYS */;
INSERT INTO `exhibition` VALUES (1,'Masters of the Renaissance','A landmark survey of Italian and Northern European painting from 1400 to 1600.','Grand Hall A, Second Floor','2024-01-15','2024-04-30',12.50,200,4,'Completed'),(2,'Impressions of Nature','Exploring how Impressionist painters captured the fleeting qualities of light.','East Wing Gallery','2024-06-01','2024-09-15',10.00,150,5,'Completed'),(3,'Visions of the East','Japanese woodblock prints and Chinese ceramics from our permanent collection.','Asian Arts Pavilion','2025-02-01','2025-05-31',8.00,120,6,'Completed'),(4,'Surrealism & the Modern Psyche','Dive into the subconscious through Kahlo, Picasso, and their contemporaries.','Modern Wing, Rooms 7–9','2025-09-10','2026-01-15',15.00,180,7,'Completed'),(5,'Ancient Worlds — Rediscovered','Artefacts from Egypt, Mesopotamia, Greece and Rome tell civilisation\'s earliest stories.','Lower Level, Archaeology Suite','2026-03-01','2026-08-31',12.00,250,4,'Ongoing'),(6,'Urban Canvas: Street Art in Focus','From Banksy stencils to large-scale murals — how streets became galleries.','Rooftop Contemporary Space','2026-10-01','2027-02-28',18.00,100,7,'Planned');
/*!40000 ALTER TABLE `exhibition` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `exhibition_artifact`
--

DROP TABLE IF EXISTS `exhibition_artifact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `exhibition_artifact` (
  `exhibition_id` int unsigned NOT NULL,
  `artifact_id` int unsigned NOT NULL,
  `display_order` smallint unsigned DEFAULT NULL,
  `notes` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`exhibition_id`,`artifact_id`),
  KEY `fk_ea_artifact` (`artifact_id`),
  CONSTRAINT `fk_ea_artifact` FOREIGN KEY (`artifact_id`) REFERENCES `artifact` (`artifact_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_ea_exhibition` FOREIGN KEY (`exhibition_id`) REFERENCES `exhibition` (`exhibition_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `exhibition_artifact`
--

LOCK TABLES `exhibition_artifact` WRITE;
/*!40000 ALTER TABLE `exhibition_artifact` DISABLE KEYS */;
INSERT INTO `exhibition_artifact` VALUES (1,1,1,'Focal piece; displayed with original sketching tools on loan.'),(1,2,2,'Companion portrait — spotlit to emphasise chiaroscuro.'),(1,3,3,'Displayed in low-light case to protect chalk medium.'),(2,4,1,'Centrepiece installation on long wall; ambient lighting.'),(2,5,2,'Placed opposite water-lily panel for seasonal contrast.'),(2,6,3,'Van Gogh guest work; label notes his influence on Monet.'),(2,19,4,'Print companion panel — remastered for educational display.'),(3,7,1,'Rare proof; UV-filtered glass case.'),(3,8,2,'Hiroshige pair with Great Wave — stylistic comparison.'),(3,9,3,'Tang horse on rotating plinth in centre of gallery.'),(4,10,1,'Kahlo self-portrait — introductory centerpiece.'),(4,11,2,'Picasso beside archival footage of Guernica newsreel.'),(4,12,3,'O\'Keeffe landscape — desert theme links to surreal space.'),(4,20,4,'Rodin bronze — sculpture counterpoint to painted works.'),(5,14,1,'Ushabti inside climate-controlled case.'),(5,15,2,'Kylix on rotating padded stand.'),(5,16,3,'Cuneiform tablet with magnifying-glass viewer for visitors.'),(5,17,4,'Roman bronze as room-centre feature.'),(6,18,1,'Balloon Girl — artist-signed edition is headline piece.');
/*!40000 ALTER TABLE `exhibition_artifact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `restoration`
--

DROP TABLE IF EXISTS `restoration`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `restoration` (
  `restoration_id` int unsigned NOT NULL AUTO_INCREMENT,
  `artifact_id` int unsigned NOT NULL,
  `performed_by` int unsigned DEFAULT NULL,
  `start_date` date NOT NULL,
  `end_date` date DEFAULT NULL,
  `technique` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `cost` decimal(12,2) DEFAULT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `outcome` enum('Successful','Partial','Failed','In Progress') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'In Progress',
  PRIMARY KEY (`restoration_id`),
  KEY `fk_restoration_artifact` (`artifact_id`),
  KEY `fk_restoration_user` (`performed_by`),
  CONSTRAINT `fk_restoration_artifact` FOREIGN KEY (`artifact_id`) REFERENCES `artifact` (`artifact_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_restoration_user` FOREIGN KEY (`performed_by`) REFERENCES `user` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT `chk_restoration_cost` CHECK (((`cost` is null) or (`cost` >= 0))),
  CONSTRAINT `chk_restoration_dates` CHECK (((`end_date` is null) or (`end_date` >= `start_date`)))
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `restoration`
--

LOCK TABLES `restoration` WRITE;
/*!40000 ALTER TABLE `restoration` DISABLE KEYS */;
INSERT INTO `restoration` VALUES (1,3,2,'2015-03-10','2015-08-20','Dry cleaning; consolidation of flaking chalk with Paraloid B-72.',24000.00,'Surface cleaning of 16th-century grime. Chalk stabilised with conservation-grade adhesive.','Successful'),(2,9,1,'2019-06-01','2019-11-30','Electrolytic reduction; selective in-painting of glaze losses.',38000.00,'Bronze armature corrosion treated. Sancai glaze losses carefully in-painted to museum standard.','Successful'),(3,15,3,'2022-01-15','2022-04-10','Wet/dry micro-cleaning; Hxtal consolidant for hairline cracks.',17500.00,'Two hairline cracks along the rim stabilised. Interior figure restored to 90%.','Partial'),(4,4,2,'2023-05-01','2023-06-15','Preventive conservation: varnish removal and revarnishing with Regalrez 1094.',55000.00,'Yellowed varnish layer removed. Revarnished under controlled humidity to prevent cracking.','Successful'),(5,2,1,'2024-09-01',NULL,'Structural panel support; cradling reversal.',NULL,'Oak panel showing active support crack; cradling being carefully reversed. Ongoing monitoring.','In Progress'),(6,6,4,'2025-02-10','2025-03-28','Surface consolidation with BEVA 371 film.',21000.00,'Minor impasto flaking along lower edge stabilised. Inpainting minimal — artist\'s texture preserved.','Successful'),(7,7,6,'2025-07-05','2025-07-20','Paper deacidification; mount replacement.',9500.00,'Acid migration from old mount neutralised. Remounted on conservation-grade board.','Successful'),(8,16,3,'2026-01-10','2026-02-28','Consolidation with Primal AC-33; climate-controlled storage upgrade.',12000.00,'Surface flaking consolidated. Tablet transferred to new custom-fit padded housing.','Successful');
/*!40000 ALTER TABLE `restoration` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ticket`
--

DROP TABLE IF EXISTS `ticket`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ticket` (
  `ticket_id` int unsigned NOT NULL AUTO_INCREMENT,
  `visitor_id` int unsigned NOT NULL,
  `exhibition_id` int unsigned NOT NULL,
  `booking_date` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `visit_date` date NOT NULL,
  `seat_number` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `amount_paid` decimal(8,2) NOT NULL DEFAULT '0.00',
  `payment_status` enum('Pending','Paid','Refunded','Cancelled') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Pending',
  `ticket_code` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`ticket_id`),
  UNIQUE KEY `ticket_code` (`ticket_code`),
  KEY `fk_ticket_visitor` (`visitor_id`),
  KEY `fk_ticket_exhibition` (`exhibition_id`),
  CONSTRAINT `fk_ticket_exhibition` FOREIGN KEY (`exhibition_id`) REFERENCES `exhibition` (`exhibition_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_ticket_visitor` FOREIGN KEY (`visitor_id`) REFERENCES `user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `chk_ticket_amount` CHECK ((`amount_paid` >= 0)),
  CONSTRAINT `chk_ticket_visit_date` CHECK ((`visit_date` >= cast(`booking_date` as date)))
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ticket`
--

LOCK TABLES `ticket` WRITE;
/*!40000 ALTER TABLE `ticket` DISABLE KEYS */;
INSERT INTO `ticket` VALUES (1,8,1,'2024-01-10 09:15:00','2024-01-20','A-01',12.50,'Paid','TKT-0001-UUID-ABCD'),(2,9,1,'2024-01-14 11:30:00','2024-02-05','A-02',12.50,'Paid','TKT-0002-UUID-EFGH'),(3,10,1,'2024-03-01 14:00:00','2024-03-15','B-07',12.50,'Paid','TKT-0003-UUID-IJKL'),(4,11,2,'2024-05-28 10:05:00','2024-06-10','C-03',10.00,'Paid','TKT-0004-UUID-MNOP'),(5,12,2,'2024-06-01 16:45:00','2024-06-22','C-04',10.00,'Paid','TKT-0005-UUID-QRST'),(6,13,2,'2024-08-10 09:00:00','2024-08-25',NULL,10.00,'Refunded','TKT-0006-UUID-UVWX'),(7,8,3,'2025-01-20 13:20:00','2025-02-14','D-11',8.00,'Paid','TKT-0007-UUID-YZAB'),(8,14,3,'2025-02-05 10:10:00','2025-02-20','D-12',8.00,'Paid','TKT-0008-UUID-CDEF'),(9,15,3,'2025-02-25 17:30:00','2025-03-10',NULL,8.00,'Cancelled','TKT-0009-UUID-GHIJ'),(10,9,4,'2025-09-01 08:55:00','2025-09-20','E-05',15.00,'Paid','TKT-0010-UUID-KLMN'),(11,10,4,'2025-10-10 11:00:00','2025-10-25','E-06',15.00,'Paid','TKT-0011-UUID-OPQR'),(12,11,4,'2025-12-01 14:30:00','2025-12-18','F-02',15.00,'Pending','TKT-0012-UUID-STUV'),(13,8,5,'2026-02-20 09:00:00','2026-03-05','G-09',12.00,'Paid','TKT-0013-UUID-WXYZ'),(14,12,5,'2026-03-01 10:45:00','2026-03-22','G-10',12.00,'Paid','TKT-0014-UUID-1234'),(15,14,5,'2026-04-15 15:15:00','2026-05-01',NULL,12.00,'Paid','TKT-0015-UUID-5678');
/*!40000 ALTER TABLE `ticket` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `user_id` int unsigned NOT NULL AUTO_INCREMENT,
  `username` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` enum('Admin','Curator','Visitor') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Visitor',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `date_joined` date NOT NULL DEFAULT (curdate()),
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  CONSTRAINT `chk_user_email` CHECK ((`email` like _utf8mb4'%@%.%'))
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin_eleanor','Eleanor Voss','eleanor.voss@museum.org','pbkdf2$120000$Fk1UZ4Uplc5+s9/liyHqKw==$3zVwxwbxvONY/RIi298moC9suBdtYtvjh8tCFcWnRcw=','Admin','+1-202-555-0101','2019-03-15',1),(2,'admin_james','James Thornton','james.thornton@museum.org','pbkdf2$120000$O7BcCMjqGS5C5+qDrdDPTw==$MvX6rhDEoWfiPB20+FPxcNmKUJQXqGrufXrcJv8qoXM=','Admin','+1-202-555-0102','2018-11-01',1),(3,'admin_priya','Priya Menon','priya.menon@museum.org','pbkdf2$120000$2srKt1R48YXeQKn5A/8RiQ==$pZ0KUXECCklRgbj7N1K/D77/A+BfkT45mX8GlfscIq4=','Admin','+1-202-555-0103','2020-07-22',1),(4,'curator_sophia','Sophia Andersen','sophia.andersen@museum.org','pbkdf2$120000$Po0e6dhe31fEWP2V9Pa8zw==$Mno4yopEbIh4E09iq75Lpo93d9Yqk6NdAmBGdsZDEcU=','Curator','+1-202-555-0201','2021-01-10',1),(5,'curator_henry','Henry Beaumont','henry.beaumont@museum.org','pbkdf2$120000$WPyGNvHVv8GnnZAbSAprFQ==$kgp1aSeDOos0zGRpsBHZE57e6qmn9fVVKP6e9b9WPF8=','Curator','+1-202-555-0202','2020-05-18',1),(6,'curator_liu','Liu Wei','liu.wei@museum.org','pbkdf2$120000$c3mmet/N1zNNgvU3Mdr7aw==$lPNHLIximbAjznr9QU/1pWGERPDTcGLzH3V25xDn4HI=','Curator','+86-10-5551234','2022-03-30',1),(7,'curator_amara','Amara Diallo','amara.diallo@museum.org','pbkdf2$120000$Tn9JnpHxGUiyVmeTyeTYQQ==$XdsAXE+GnZwMIBseCSsZmDp3D3y+BGypqKrsrX/bP7s=','Curator','+33-1-5550001','2021-09-14',1),(8,'visitor_oliver','Oliver Bennett','oliver.bennett@gmail.com','pbkdf2$120000$Xyn8wmYiIqtTLwTDij7cuw==$0iDf98fI60q0gTtKujWOI994c6+I2P15AJOvaHIdhno=','Visitor',NULL,'2023-01-05',1),(9,'visitor_chloe','Chloe Martineau','chloe.martineau@yahoo.fr','pbkdf2$120000$tdT315IBw0aVzffm1ph0aA==$Dxv3yBWMYnFrODeIB4ACIsrfvA25vk0NxbJfJQHn1k0=','Visitor',NULL,'2023-04-17',1),(10,'visitor_rafael','Rafael Herrera','rafael.herrera@hotmail.com','pbkdf2$120000$OkAxSTdr5/dek95Vi6DqYQ==$xk4hqWFm8dnVDJvmA+pA9bZP6w0lAHo1SnpLJUGseCc=','Visitor','+34-91-5550303','2023-06-09',1),(11,'visitor_naomi','Naomi Okafor','naomi.okafor@gmail.com','pbkdf2$120000$ZEZPfofgUYpGkww25WZACQ==$KFNinzslgP4K+JcsFeNuSfu04MaItpa7h7AWgFAmk7Q=','Visitor',NULL,'2022-11-28',1),(12,'visitor_tom','Thomas Fischer','thomas.fischer@web.de','pbkdf2$120000$Q27FePJX2Eg1eFG6tqfi+w==$Ie6/zmeC2a7W6qwHqdHAOFrIN51hJJdfw4CEzRHkT0I=','Visitor','+49-30-5550405','2024-02-14',1),(13,'visitor_hana','Hana Suzuki','hana.suzuki@docomo.ne.jp','pbkdf2$120000$/bqXjFbj3rLq3b+nyH6+lQ==$OM8/lXOdQu/bDBL0f7q7jqSdi4tbTnO/sitTXycupKE=','Visitor',NULL,'2024-03-01',1),(14,'visitor_lucas','Lucas Petrov','lucas.petrov@mail.ru','pbkdf2$120000$Jz5sIrUUjYm/olAdFMhRCA==$O1vU5BcbnG3JYUQxqPr14G16TAG/Lk/SNYnEwHwpSqY=','Visitor',NULL,'2023-08-19',1),(15,'visitor_aisha','Aisha Al-Rashid','aisha.alrashid@gmail.com','pbkdf2$120000$IO27wRpN/39FjeC2igRM6A==$42gptD7KJsjbrBSIikuO5Cd1HmDQB3568Argl/4ygvM=','Visitor','+971-50-5550606','2024-05-10',1),(16,'tugberk','Tuğberk Özşen','tugberk@museum.org','pbkdf2$120000$vXgfv1g0mTmQeLp4XY7JVA==$zCMS9RkHb8s3RPzodRtMR4p/+Ub3Qq4L+JBlpMtSGEI=','Admin',NULL,'2026-05-09',1),(17,'özşen','Özşen','ozsen@museum.org','pbkdf2$120000$Byaz040fPtMdPfNj7yKFaw==$3Cmmsl+SiiJNZhYv5QYozDY4CVVxNWvUZyUtl6IT2ms=','Curator',NULL,'2026-05-09',1);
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

-- Dump completed on 2026-05-17 18:26:47
