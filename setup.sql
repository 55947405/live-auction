-- MySQL Database Setup for Live Auction
-- Run this with: mysql -u root -p < setup.sql

-- Create database
CREATE DATABASE IF NOT EXISTS live_auction;

-- Use the database
USE live_auction;

-- Create user with password 'auction_pass'
CREATE USER IF NOT EXISTS 'auction'@'localhost' IDENTIFIED BY 'auction_pass';

-- Grant all privileges to auction user
GRANT ALL PRIVILEGES ON live_auction.* TO 'auction'@'localhost';

-- Refresh privileges
FLUSH PRIVILEGES;

-- Verify setup
SELECT User, Host FROM mysql.user WHERE User='auction';
