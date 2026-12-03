package cl.lamassa.lamassa.Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:mysql://localhost:3306/la_massa_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Connection conexion;

    public Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            conexion = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return conexion;
    }
}


/*
* Se intentó usar el MYSQL workbench pero nos tiró un error.
* Referente a este error, buscando la info era un problema
* referente a las version del workbench con
* la version del xammp.
* Decidimos usar Phpmyadmin directamente del Xammp
* como se hizo en el taller de reforzamiento
* */
