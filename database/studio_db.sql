-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 22, 2026 at 02:55 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `studio_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `albums`
--

CREATE TABLE `albums` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `year` int(11) NOT NULL,
  `artist_id` int(11) NOT NULL,
  `is_archived` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `albums`
--

INSERT INTO `albums` (`id`, `name`, `year`, `artist_id`, `is_archived`) VALUES
(1, 'Limasawa Street', 2019, 1, 0),
(2, 'Cutterpillow', 1995, 2, 0),
(3, 'Kulayan Natin', 2019, 3, 0),
(4, 'Sa Wakas', 2003, 4, 0),
(5, 'Patutunguhan', 2023, 5, 0);

-- --------------------------------------------------------

--
-- Table structure for table `artists`
--

CREATE TABLE `artists` (
  `id` int(11) NOT NULL,
  `name` varchar(50) NOT NULL,
  `is_archived` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `artists`
--

INSERT INTO `artists` (`id`, `name`, `is_archived`) VALUES
(1, 'Ben&Ben', 0),
(2, 'Eraserheads', 0),
(3, 'Munimuni', 0),
(4, 'Sugarfree', 0),
(5, 'Itchyworms', 0),
(7, 'Ebe Dancel', 0),
(8, 'Rey Valera', 0);

-- --------------------------------------------------------

--
-- Table structure for table `playlists`
--

CREATE TABLE `playlists` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `date_created` timestamp NOT NULL DEFAULT current_timestamp(),
  `user_id` int(11) NOT NULL,
  `is_archived` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `playlists`
--

INSERT INTO `playlists` (`id`, `name`, `date_created`, `user_id`, `is_archived`) VALUES
(1, 'Indie Folk & Acoustic', '2026-12-17 02:15:00', 1, 0),
(2, 'Pinoy Alt-Rock Classics', '2026-12-17 02:15:00', 2, 0),
(3, 'Late Night OPM', '2026-12-17 02:15:00', 3, 0),
(4, '2000s & 90s OPM Throwback', '2026-12-17 02:15:00', 4, 0),
(5, 'Modern OPM Essentials', '2026-12-17 02:15:00', 5, 0),
(6, 'Test Playlist', '2026-12-22 01:31:57', 9, 0);

-- --------------------------------------------------------

--
-- Table structure for table `playlist_songs`
--

CREATE TABLE `playlist_songs` (
  `id` int(11) NOT NULL,
  `playlist_id` int(11) NOT NULL,
  `song_id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `playlist_songs`
--

INSERT INTO `playlist_songs` (`id`, `playlist_id`, `song_id`) VALUES
(9, 1, 1),
(4, 1, 3),
(8, 2, 2),
(7, 2, 5),
(1, 3, 3),
(2, 3, 4),
(3, 3, 5),
(5, 4, 2),
(6, 4, 4),
(10, 5, 1),
(11, 5, 5);

-- --------------------------------------------------------

--
-- Table structure for table `songs`
--

CREATE TABLE `songs` (
  `id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `genre` varchar(50) NOT NULL,
  `length` varchar(10) NOT NULL,
  `album_id` int(11) NOT NULL,
  `is_archived` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `songs`
--

INSERT INTO `songs` (`id`, `title`, `genre`, `length`, `album_id`, `is_archived`) VALUES
(1, 'Fall', 'Indie Folk', '4:01', 1, 0),
(2, 'Ang Huling El Bimbo', 'Alternative Rock', '7:27', 2, 0),
(3, 'Bawat Piyesa', 'Indie Folk', '6:26', 3, 0),
(4, 'Burnout', 'Alternative Rock', '3:29', 4, 0),
(5, 'Estranghero', 'Pop Rock', '3:06', 5, 0);

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `email` varchar(100) NOT NULL,
  `role` varchar(10) NOT NULL DEFAULT 'USER',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_archived` tinyint(1) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password`, `email`, `role`, `created_at`, `is_archived`) VALUES
(1, 'vinsmoke_sanji', '$2a$10$cM65RAEwYko49XrlRsh.tu5p9cZHsruqZZ5aDb24yITrU2.cjuBUq', 'vinsmoke.sanji@gmail.com', 'USER', '2026-12-17 02:07:16', 0),
(2, 'satorou_gojo', '$2a$10$cM65RAEwYko49XrlRsh.tu5p9cZHsruqZZ5aDb24yITrU2.cjuBUq', 'satorou.gojo@gmail.com', 'USER', '2026-12-17 02:07:16', 0),
(3, 'leni_robredo', '$2a$10$cM65RAEwYko49XrlRsh.tu5p9cZHsruqZZ5aDb24yITrU2.cjuBUq', 'leni.robredo@gmail.com', 'USER', '2026-12-17 02:09:13', 0),
(4, 'john_rafael_lirio', '$2a$10$cM65RAEwYko49XrlRsh.tu5p9cZHsruqZZ5aDb24yITrU2.cjuBUq', 'john.lirio@gmail.com', 'USER', '2026-12-17 02:09:13', 0),
(5, 'private_benjamin', '$2a$10$cM65RAEwYko49XrlRsh.tu5p9cZHsruqZZ5aDb24yITrU2.cjuBUq', 'private.benjamin@gmail.com', 'USER', '2026-12-17 02:10:16', 0),
(7, 'rafael_12', '$2a$10$.yPN5PBOLRdcoG2K7nQW3.zMkQmgqFEyWKNbkhLuD5IgZGDxaOMPG', 'rafael@example.com', 'USER', '2026-12-20 15:05:19', 0),
(8, 'admin', '$2a$10$NF2c7MzXF8BTgaGONnsJ2uLQAZKAu2/BkbnrYSvYOiC7XF1L2J0cK', 'admin@gmail.com', 'ADMIN', '2026-12-20 15:15:31', 0),
(9, 'testuser', '$2a$10$mRrO0S8fK49g02YqTaDlNeGBZxJXbmm1xe4WBZIhjszpDwvUMNz82', 'test@email.com', 'USER', '2026-12-22 01:29:02', 0);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `albums`
--
ALTER TABLE `albums`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_artists_album_id` (`artist_id`);

--
-- Indexes for table `artists`
--
ALTER TABLE `artists`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `playlists`
--
ALTER TABLE `playlists`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_playlists_user_id` (`user_id`);

--
-- Indexes for table `playlist_songs`
--
ALTER TABLE `playlist_songs`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_playlist_song` (`playlist_id`,`song_id`),
  ADD KEY `fk_playlist_songs_song_id` (`song_id`);

--
-- Indexes for table `songs`
--
ALTER TABLE `songs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_songs_album_id` (`album_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_email` (`email`),
  ADD UNIQUE KEY `uq_username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `albums`
--
ALTER TABLE `albums`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `artists`
--
ALTER TABLE `artists`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `playlists`
--
ALTER TABLE `playlists`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `playlist_songs`
--
ALTER TABLE `playlist_songs`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `songs`
--
ALTER TABLE `songs`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `albums`
--
ALTER TABLE `albums`
  ADD CONSTRAINT `fk_artists_album_id` FOREIGN KEY (`artist_id`) REFERENCES `artists` (`id`) ON UPDATE CASCADE;

--
-- Constraints for table `playlists`
--
ALTER TABLE `playlists`
  ADD CONSTRAINT `fk_playlists_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE;

--
-- Constraints for table `playlist_songs`
--
ALTER TABLE `playlist_songs`
  ADD CONSTRAINT `fk_playlist_songs_playlist_id` FOREIGN KEY (`playlist_id`) REFERENCES `playlists` (`id`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_playlist_songs_song_id` FOREIGN KEY (`song_id`) REFERENCES `songs` (`id`) ON UPDATE CASCADE;

--
-- Constraints for table `songs`
--
ALTER TABLE `songs`
  ADD CONSTRAINT `fk_songs_album_id` FOREIGN KEY (`album_id`) REFERENCES `albums` (`id`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
