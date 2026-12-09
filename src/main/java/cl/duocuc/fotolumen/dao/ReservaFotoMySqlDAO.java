package cl.duocuc.fotolumen.dao;

import cl.duocuc.fotolumen.database.DatabaseConnection;
import cl.duocuc.fotolumen.modelo.Cliente;
import cl.duocuc.fotolumen.modelo.Producto;
import cl.duocuc.fotolumen.modelo.ReservaFoto;
import cl.duocuc.fotolumen.modelo.Retrato;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservaFotoMySqlDAO implements ReservaFotoDAO {
    @Override
    public void guardar(ReservaFoto reserva) throws SQLException {
        String sqlP = "INSERT INTO reserva_foto (codigo, descripcion, cantidad_sesiones, estado, tipo, codigo_cliente) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlP)) {
                    ps.setString(1, reserva.getCodigo());
                    ps.setString(2, reserva.getDescripcion());
                    ps.setInt(3, reserva.getCantidadSesiones());
                    ps.setString(4, reserva.getEstado());
                    ps.setString(5, reserva.getTipo());
                    ps.setString(6, reserva.getCliente().getCodigo());
                    if (ps.executeUpdate() == 0)
                        throw new SQLException("No se insertó la solicitud.");
                }
                insertarHija(con, reserva);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void insertarHija(Connection con, ReservaFoto r) throws SQLException {
        if (r instanceof Retrato ret) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO retrato (codigo_reserva, cantidad_personas, fondo) VALUES (?, ?, ?)")) {
                ps.setString(1, ret.getCodigo());
                ps.setInt(2, ret.getCantidadPersonas());
                ps.setString(3, ret.getFondo());
                if (ps.executeUpdate() == 0) throw new SQLException("No se insertó el retrato.");
            }
        } else if (r instanceof Producto prod) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO producto (codigo_reserva, escala, edicion) VALUES (?, ?, ?)")) {
                ps.setString(1, prod.getCodigo());
                ps.setString(2, prod.getEscala());
                ps.setString(3, prod.getEdicion());
                if (ps.executeUpdate() == 0) throw new SQLException("No se insertó el producto.");
            }
        }
    }

    @Override
    public void actualizar(ReservaFoto reserva) throws SQLException {
        String sqlP = "UPDATE reserva_foto SET descripcion=?, cantidad_sesiones=?, estado=?, codigo_cliente=? WHERE codigo=?";
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sqlP)) {
                    ps.setString(1, reserva.getDescripcion());
                    ps.setInt(2, reserva.getCantidadSesiones());
                    ps.setString(3, reserva.getEstado());
                    ps.setString(4, reserva.getCliente().getCodigo());
                    ps.setString(5, reserva.getCodigo());
                    if (ps.executeUpdate() == 0)
                        throw new SQLException("La solicitud no existe: " + reserva.getCodigo());
                }
                if (reserva instanceof Retrato ret) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE retrato SET cantidad_personas=?, fondo=? WHERE codigo_reserva=?")) {
                        ps.setInt(1, ret.getCantidadPersonas());
                        ps.setString(2, ret.getFondo());
                        ps.setString(3, ret.getCodigo());
                        ps.executeUpdate();
                    }
                } else if (reserva instanceof Producto prod) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "UPDATE producto SET escala=?, edicion=? WHERE codigo_reserva=?")) {
                        ps.setString(1, prod.getEscala());
                        ps.setString(2, prod.getEdicion());
                        ps.setString(3, prod.getCodigo());
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM reserva_foto WHERE codigo = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);
            if(ps.executeUpdate() == 0)
                throw new SQLException("La solicitud" + codigo + "no existe");
        }
    }

    @Override
    public ReservaFoto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT r.codigo, r.descripcion, r.cantidad_sesiones, r.estado, r.tipo, " +
                "c.codigo AS cli_codigo, c.nombre AS cli_nombre, c.correo AS cli_correo, " +
                "ret.cantidad_personas, ret.fondo, prod.escala, prod.edicion " +
                "FROM reserva_foto r " +
                "INNER JOIN cliente c ON r.codigo_cliente = c.codigo " +
                "LEFT JOIN retrato ret ON r.codigo = ret.codigo_reserva " +
                "LEFT JOIN producto prod ON r.codigo = prod.codigo_reserva " +
                "WHERE r.codigo = ?";

        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirReservaDesdeResultSet(rs);
                }
            }
            return null;
        }
    }

    @Override
    public List<ReservaFoto> listarTodas() throws SQLException {
        String sql = "SELECT r.codigo, r.descripcion, r.cantidad_sesiones, r.estado, r.tipo, " +
                "c.codigo AS cli_codigo, c.nombre AS cli_nombre, c.correo AS cli_correo, " +
                "ret.cantidad_personas, ret.fondo, prod.escala, prod.edicion " +
                "FROM reserva_foto r " +
                "INNER JOIN cliente c ON r.codigo_cliente = c.codigo " +
                "LEFT JOIN retrato ret ON r.codigo = ret.codigo_reserva " +
                "LEFT JOIN producto prod ON r.codigo = prod.codigo_reserva " +
                "ORDER BY r.codigo";

        List<ReservaFoto> lista = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(construirReservaDesdeResultSet(rs));
            }
            return lista;
        }
    }

    @Override
    public int contarPorCliente(String codigoCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reserva_foto WHERE codigo_cliente = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        }
    }
    private ReservaFoto construirReservaDesdeResultSet(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("cli_codigo"),
                rs.getString("cli_nombre"),
                rs.getString("cli_correo")
        );

        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int sesiones = rs.getInt("cantidad_sesiones");
        String estado = rs.getString("estado");
        String tipo = rs.getString("tipo");

        if ("Retrato".equalsIgnoreCase(tipo)) {
            return new Retrato(
                    codigo, descripcion, sesiones, estado, cliente,
                    rs.getInt("cantidad_personas"),
                    rs.getString("fondo")
            );
        } else {
            return new Producto(
                    codigo, descripcion, sesiones, estado, cliente,
                    rs.getString("escala"),
                    rs.getString("edicion")
            );
        }
    }
}
