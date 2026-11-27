-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost:8889
-- Generation Time: Nov 02, 2025 at 07:56 AM
-- Server version: 8.0.40
-- PHP Version: 8.3.14

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `loan_management`
--

-- --------------------------------------------------------

--
-- Table structure for table `loans`
--

CREATE TABLE `loans` (
  `id` bigint NOT NULL,
  `created_date` date NOT NULL,
  `customer_name` varchar(255) NOT NULL,
  `interest_rate` decimal(5,2) NOT NULL,
  `monthly_emi_amount` decimal(19,4) NOT NULL,
  `principal_amount` decimal(19,4) NOT NULL,
  `status` enum('ACTIVE','CLOSED','DEFAULTED') NOT NULL,
  `tenure_month` int NOT NULL,
  `total_repayable_amount` decimal(19,4) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `loans`
--

INSERT INTO `loans` (`id`, `created_date`, `customer_name`, `interest_rate`, `monthly_emi_amount`, `principal_amount`, `status`, `tenure_month`, `total_repayable_amount`) VALUES
(1, '2025-11-02', 'Uchchwas Das', 12.00, 9333.3300, 100000.0000, 'ACTIVE', 12, 112000.0000),
(2, '2025-11-02', 'Mr. X', 12.00, 17666.6700, 100000.0000, 'CLOSED', 6, 106000.0000),
(3, '2025-11-02', 'My Y', 12.00, 51000.0000, 100000.0000, 'CLOSED', 2, 102000.0000),
(4, '2025-11-02', 'Mr. Test', 12.00, 9333.3300, 100000.0000, 'CLOSED', 12, 112000.0000);

-- --------------------------------------------------------

--
-- Table structure for table `payments`
--

CREATE TABLE `payments` (
  `id` bigint NOT NULL,
  `amount_paid` decimal(19,4) NOT NULL,
  `payment_date` date NOT NULL,
  `loan_id` bigint NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `payments`
--

INSERT INTO `payments` (`id`, `amount_paid`, `payment_date`, `loan_id`) VALUES
(1, 8791.6700, '2025-11-02', 1),
(2, 8791.6700, '2025-11-02', 1),
(3, 50000.0000, '2025-11-02', 2),
(4, 50000.0000, '2025-11-02', 2),
(6, 6000.0000, '2025-11-02', 2),
(7, 70000.0000, '2025-11-02', 3),
(8, 3500.0000, '2025-11-02', 3),
(9, 28500.0000, '2025-11-02', 3),
(10, 50000.0000, '2025-11-02', 4),
(11, 62000.0000, '2025-11-02', 4);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `loans`
--
ALTER TABLE `loans`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `payments`
--
ALTER TABLE `payments`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK3l3vmiw2j6ei20w7rjjh04o9y` (`loan_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `loans`
--
ALTER TABLE `loans`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `payments`
--
ALTER TABLE `payments`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `payments`
--
ALTER TABLE `payments`
  ADD CONSTRAINT `FK3l3vmiw2j6ei20w7rjjh04o9y` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
