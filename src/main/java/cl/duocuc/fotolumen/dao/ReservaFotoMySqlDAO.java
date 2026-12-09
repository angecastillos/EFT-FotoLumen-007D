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
        String sqlP = """ 
                    INSERT INTO reserva_foto
                        (codigo, descripcion, cantidad_sesiones, estado,
                        tipo, codigo_cliente) VALUES (?, ?, ?, ?, ?, ?)
                    """;

        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement psP = conexion.prepareStatement(sqlP)) {

            psP.setString(1, reserva.getCodigo());
            psP.setString(2, reserva.getDescripcion());
            psP.setInt(3, reserva.getCantidadSesiones());
            psP.setString(4, reserva.getEstado());
            psP.setString(5, reserva.getTipo());
            psP.setString(6, reserva.getCliente().getCodigo());

            if (reserva instanceof Retrato) {
                Retrato ret = (Retrato) reserva;
                String sqlR = """
                    INSERT INTO retrato 
                        (codigo_reserva, cantidad_personas, fondo) 
                        VALUES (?, ?, ?)
                    """;
                try (PreparedStatement psH = conexion.prepareStatement(sqlR)) {
                    psH.setString(1, ret.getCodigo());
                    psH.setInt(2, ret.getCantidadPersonas());
                    psH.setString(3, ret.getFondo());
                    psH.executeUpdate();
                }
            } else if (reserva instanceof Producto) {
                Producto prod = (Producto) reserva;
                String sqlPro = """
                            INSERT INTO producto 
                                (codigo_reserva, escala, 
                                 edicion) VALUES (?, ?, ?)
                            """;
                try (PreparedStatement psH = conexion.prepareStatement(sqlPro)) {
                    psH.setString(1, prod.getCodigo());
                    psH.setString(2, prod.getEscala());
                    psH.setString(3, prod.getEdicion());
                    psH.executeUpdate();
                }
            }
        }

    }

    @Override
    public void actualizar(ReservaFoto reserva) throws SQLException {
        String sqlP = "INSERT INTO reserva_foto (codigo, descripcion, cantidad_sesiones, estado, tipo, codigo_cliente) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement psP = conexion.prepareStatement(sqlP)) {

            psP.setString(1, reserva.getCodigo());
            psP.setString(2, reserva.getDescripcion());
            psP.setInt(3, reserva.getCantidadSesiones());
            psP.setString(4, reserva.getEstado());
            psP.setString(5, reserva.getTipo());
            psP.setString(6, reserva.getCliente().getCodigo());
            psP.executeUpdate();

            if (reserva instanceof Retrato) {
                Retrato ret = (Retrato) reserva;
                String sqlR = "INSERT INTO retrato (codigo_reserva, cantidad_personas, fondo) VALUES (?, ?, ?)";
                try (PreparedStatement psH = conexion.prepareStatement(sqlR)) {
                    psH.setString(1, ret.getCodigo());
                    psH.setInt(2, ret.getCantidadPersonas());
                    psH.setString(3, ret.getFondo());
                    psH.executeUpdate();
                }
            } else if (reserva instanceof Producto) {
                Producto prod = (Producto) reserva;
                String sqlPro = "INSERT INTO producto (codigo_reserva, escala, edicion) VALUES (?, ?, ?)";
                try (PreparedStatement psH = conexion.prepareStatement(sqlPro)) {
                    psH.setString(1, prod.getCodigo());
                    psH.setString(2, prod.getEscala());
                    psH.setString(3, prod.getEdicion());
                    psH.executeUpdate();
                }
            }
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM reserva_foto WHERE codigo = ?";
        try (Connection conexion = DatabaseConnection.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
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
