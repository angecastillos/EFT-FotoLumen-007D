package cl.duocuc.fotolumen.database;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            System.out.println("Conexión exitosa a MySQL");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
