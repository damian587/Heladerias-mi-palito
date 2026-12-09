package cl.duoc.heladeria.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    public Conexion() {
    }

    public Connection getCone() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/heladeria_practica";
        String usuario = "root";
        String clave = "";
        return DriverManager.getConnection(url, usuario, clave);
    }
}
