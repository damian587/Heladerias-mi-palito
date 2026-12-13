package com.mipalito.infra;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {
    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "3306");
    private static final String NAME = System.getenv().getOrDefault("DB_NAME", "heladeria_mi_palito");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("DB_PASSWORD", "");

    private Database() {}

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://" + HOST + ":" + PORT + "/" + NAME
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago&characterEncoding=utf8";
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    public static void probarConexion() throws SQLException {
        try (Connection ignored = getConnection()) { }
    }
}
