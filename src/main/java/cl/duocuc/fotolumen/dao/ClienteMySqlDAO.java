package cl.duocuc.fotolumen.dao;

import cl.duocuc.fotolumen.database.DatabaseConnection;
import cl.duocuc.fotolumen.modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySqlDAO implements ClienteDAO {

    @Override
    public void guardar(Cliente cliente) throws SQLException {
        String sql = """
            INSERT INTO cliente 
                (codigo, nombre, correo) 
            VALUES (?, ?, ?)
            """;
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo guardar el cliente en la base de datos.");
            }
        }
    }

    @Override
    public Cliente buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT codigo, nombre, correo FROM cliente WHERE codigo = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
            }
            return null;
        }
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        String sql = "SELECT codigo, nombre, correo FROM cliente ORDER BY codigo";
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                ));
            }
            return lista;
        }
    }
}
