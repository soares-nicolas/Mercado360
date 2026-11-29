package com.mercado360.config;

import com.mercado360.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/mercado360";
    private static final String DEFAULT_USER = "postgres";
    private static final String DEFAULT_PASSWORD = "root";

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws PersistenciaException {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao conectar ao PostgreSQL em " + url, e);
        }
    }
}