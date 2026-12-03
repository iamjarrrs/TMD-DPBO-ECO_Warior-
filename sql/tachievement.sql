-- Database & Tabel standar sesuai spesifikasi TMD DPBO
-- Tanpa Primary Key dan tanpa tabel/kolom tambahan

CREATE DATABASE IF NOT EXISTS db_ecowarrior;
USE db_ecowarrior;

CREATE TABLE IF NOT EXISTS tachievement (
    username VARCHAR(100),
    destroyer INT DEFAULT 0,
    fire INT DEFAULT 0,
    achievement INT DEFAULT 0
)