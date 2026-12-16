-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Máy chủ: localhost:3307
-- Thời gian đã tạo: Th12 16, 2026 lúc 01:55 AM
-- Phiên bản máy phục vụ: 8.0.30
-- Phiên bản PHP: 8.1.10

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `quanlybanhangvnua`
--

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `orders`
--

CREATE TABLE `orders` (
  `id` int NOT NULL,
  `customer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_amount` decimal(12,0) NOT NULL DEFAULT '0',
  `status` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'Moi',
  `order_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `order_detail`
--

CREATE TABLE `order_detail` (
  `id` int NOT NULL,
  `order_id` int NOT NULL,
  `product_detail_id` int NOT NULL,
  `quantity` int NOT NULL,
  `price` decimal(12,0) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `product`
--

CREATE TABLE `product` (
  `id` int NOT NULL,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  `price` decimal(12,0) NOT NULL,
  `main_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `category` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Đang đổ dữ liệu cho bảng `product`
--

INSERT INTO `product` (`id`, `name`, `description`, `price`, `main_image`, `category`, `created_at`) VALUES
(1, 'Áo thun basic cotton', 'Áo thun cổ tròn chất liệu cotton 100%, thoáng mát, form regular.', 149000, 'images/ao-thun-basic.webp', 'Áo thun', '2026-12-12 02:05:28'),
(2, 'Áo sơ mi trắng công sở', 'Áo sơ mi dài tay, vải kate mềm, ít nhăn, phù hợp đi làm.', 269000, 'images/ao-so-mi.webp', 'Áo sơ mi', '2026-12-12 02:05:28'),
(3, 'Áo polo nam thể thao', 'Áo polo vải cá sấu, cổ bẻ, thấm hút mồ hôi tốt.', 199000, 'images/ao-polo.webp', 'Áo polo', '2026-12-12 02:05:28'),
(4, 'Áo hoodie nỉ unisex', 'Hoodie nỉ bông dày dặn, có mũ và túi kangaroo, giữ ấm tốt.', 329000, 'images/hoodie.webp', 'Áo khoác', '2026-12-12 02:05:28'),
(5, 'Áo khoác bomber', 'Áo khoác bomber hai lớp, bo gấu và cổ tay, phong cách trẻ trung.', 399000, 'images/bomber.webp', 'Áo khoác', '2026-12-12 02:05:28'),
(6, 'Quần jean slim fit', 'Quần jean co giãn nhẹ, form slim fit, màu xanh đậm.', 379000, 'images/jean.webp', 'Quần jean', '2026-12-12 02:05:28'),
(7, 'Quần kaki ống đứng', 'Quần kaki cotton, ống đứng, dễ phối đồ đi học và đi làm.', 299000, 'images/kaki.webp', 'Quần kaki', '2026-12-12 02:05:28'),
(8, 'Quần short thể thao', 'Quần short thun lạnh, lưng thun, có túi khóa kéo.', 159000, 'images/short.webp', 'Quần short', '2026-12-12 02:05:28'),
(9, 'Váy liền hoa nhí', 'Váy liền tay ngắn, họa tiết hoa nhí, chất voan nhẹ.', 289000, 'images/vay.webp', 'Váy đầm', '2026-12-12 02:05:28'),
(10, 'Chân váy chữ A', 'Chân váy chữ A lưng cao, dài qua gối, có lót trong.', 219000, 'images/chan-vay.webp', 'Váy đầm', '2026-12-12 02:05:28');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `product_detail`
--

CREATE TABLE `product_detail` (
  `id` int NOT NULL,
  `product_id` int NOT NULL,
  `color` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `size` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity` int NOT NULL DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Đang đổ dữ liệu cho bảng `product_detail`
--

INSERT INTO `product_detail` (`id`, `product_id`, `color`, `size`, `quantity`) VALUES
(1, 1, 'Trắng', 'S', 30),
(2, 1, 'Trắng', 'M', 40),
(3, 1, 'Trắng', 'L', 35),
(4, 1, 'Đen', 'M', 25),
(5, 1, 'Đen', 'L', 20),
(6, 2, 'Trắng', 'M', 20),
(7, 2, 'Trắng', 'L', 25),
(8, 2, 'Trắng', 'XL', 15),
(9, 2, 'Xanh nhạt', 'M', 18),
(10, 2, 'Xanh nhạt', 'L', 12),
(11, 3, 'Xanh navy', 'M', 22),
(12, 3, 'Xanh navy', 'L', 28),
(13, 3, 'Đỏ đô', 'M', 15),
(14, 3, 'Đỏ đô', 'L', 10),
(15, 4, 'Xám', 'M', 20),
(16, 4, 'Xám', 'L', 25),
(17, 4, 'Xám', 'XL', 10),
(18, 4, 'Đen', 'M', 18),
(19, 4, 'Đen', 'L', 22),
(20, 5, 'Đen', 'M', 12),
(21, 5, 'Đen', 'L', 14),
(22, 5, 'Xanh rêu', 'M', 8),
(23, 5, 'Xanh rêu', 'L', 9),
(24, 6, 'Xanh đậm', '29', 15),
(25, 6, 'Xanh đậm', '30', 20),
(26, 6, 'Xanh đậm', '31', 18),
(27, 6, 'Xanh đậm', '32', 12),
(28, 6, 'Đen', '30', 10),
(29, 6, 'Đen', '31', 10),
(30, 7, 'Be', '29', 14),
(31, 7, 'Be', '30', 20),
(32, 7, 'Be', '31', 16),
(33, 7, 'Đen', '30', 18),
(34, 7, 'Đen', '31', 15),
(35, 8, 'Đen', 'M', 30),
(36, 8, 'Đen', 'L', 30),
(37, 8, 'Đen', 'XL', 20),
(38, 8, 'Xám', 'M', 25),
(39, 8, 'Xám', 'L', 25),
(40, 9, 'Hồng', 'S', 12),
(41, 9, 'Hồng', 'M', 15),
(42, 9, 'Hồng', 'L', 10),
(43, 9, 'Vàng', 'S', 8),
(44, 9, 'Vàng', 'M', 10),
(45, 10, 'Đen', 'S', 15),
(46, 10, 'Đen', 'M', 20),
(47, 10, 'Đen', 'L', 12),
(48, 10, 'Be', 'S', 10),
(49, 10, 'Be', 'M', 14);

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `order_detail`
--
ALTER TABLE `order_detail`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_od_order` (`order_id`),
  ADD KEY `fk_od_pd` (`product_detail_id`);

--
-- Chỉ mục cho bảng `product`
--
ALTER TABLE `product`
  ADD PRIMARY KEY (`id`);

--
-- Chỉ mục cho bảng `product_detail`
--
ALTER TABLE `product_detail`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_pd` (`product_id`,`color`,`size`);

--
-- AUTO_INCREMENT cho các bảng đã đổ
--

--
-- AUTO_INCREMENT cho bảng `orders`
--
ALTER TABLE `orders`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `order_detail`
--
ALTER TABLE `order_detail`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT cho bảng `product`
--
ALTER TABLE `product`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT cho bảng `product_detail`
--
ALTER TABLE `product_detail`
  MODIFY `id` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=50;

--
-- Ràng buộc đối với các bảng kết xuất
--

--
-- Ràng buộc cho bảng `order_detail`
--
ALTER TABLE `order_detail`
  ADD CONSTRAINT `fk_od_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_od_pd` FOREIGN KEY (`product_detail_id`) REFERENCES `product_detail` (`id`);

--
-- Ràng buộc cho bảng `product_detail`
--
ALTER TABLE `product_detail`
  ADD CONSTRAINT `fk_pd_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
