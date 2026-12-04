package com.ric.ric.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionDB {

    private static final String URL =
            System.getenv().getOrDefault(
                    "RIC_DB_URL",
                    "jdbc:mysql://localhost:3306/ric_db?serverTimezone=UTC"
            );

    private static final String USUARIO =
            System.getenv("RIC_DB_USER");

    private static final String CONTRASENA =
            System.getenv("RIC_DB_PASSWORD");

    private ConexionDB() {
        // Evita crear instancias de esta clase.
    }

    public static Connection obtenerConexion() throws SQLException {

        if (USUARIO == null || CONTRASENA == null) {
            throw new SQLException(
                    "Faltan las variables de entorno RIC_DB_USER o RIC_DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(
                URL,
                USUARIO,
                CONTRASENA
        );
    }
}