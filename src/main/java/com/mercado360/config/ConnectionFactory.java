package com.mercado360.config;

import com.mercado360.exception.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza conexões JDBC; nunca inclui senhas no código-fonte. */
public final class ConnectionFactory {
    private static final String DEFAULT_URL = "jdbc:postgresql://127.0.0.1:5432/mercado360_apresentacao";
    private static final String DEFAULT_USER = "postgres";

    private ConnectionFactory() { }

    public static Connection getConnection() throws PersistenciaException {
        String url = valorOuPadrao("DB_URL", DEFAULT_URL);
        String user = valorOuPadrao("DB_USER", DEFAULT_USER);
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new PersistenciaException(
                "Defina DB_PASSWORD no terminal antes de iniciar o Mercado360.",
                new IllegalStateException("Variável DB_PASSWORD ausente"));
        }
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível conectar ao PostgreSQL usando DB_URL=" + url, e);
        }
    }

    private static String valorOuPadrao(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }
}
