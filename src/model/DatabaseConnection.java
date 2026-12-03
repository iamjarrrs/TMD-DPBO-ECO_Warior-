package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pengelola koneksi JDBC ke database MySQL.
 * Sesuaikan URL, USER, dan PASSWORD dengan konfigurasi MySQL lokal.
 */
public class DatabaseConnection {
    /** Alamat JDBC menuju database db_ecowarrior di port standar MySQL (3306) */
    private static final String URL = "jdbc:mysql://localhost:3306/db_ecowarrior";
    /** Username login database MySQL */
    private static final String USER = "root";
    /** Password login database MySQL */
    private static final String PASSWORD = "";

    /**
     * Membuka koneksi baru ke MySQL menggunakan driver Connector/J.
     */
    public Connection getConnection() throws SQLException {
        try {
            // Memuat class driver MySQL Connector/J dari folder lib/
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver tidak ditemukan di classpath (lib/).", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
