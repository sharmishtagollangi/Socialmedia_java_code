-- Run as root/admin. Replace the password with a long unique secret.
CREATE DATABASE IF NOT EXISTS socialapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'socialuser'@'localhost' IDENTIFIED BY 'Replace-With-Strong-DB-Password';
GRANT ALL PRIVILEGES ON socialapp.* TO 'socialuser'@'localhost';
FLUSH PRIVILEGES;
