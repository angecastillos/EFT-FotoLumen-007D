package cl.duocuc.fotolumen.dao;

import cl.duocuc.fotolumen.modelo.ReservaFoto;

import java.sql.SQLException;
import java.util.List;

public class ReservaFotoMySqlDAO implements ReservaFotoDAO {
    @Override
    public void guardar(ReservaFoto reserva) throws SQLException {

    }

    @Override
    public void actualizar(ReservaFoto reserva) throws SQLException {

    }

    @Override
    public void eliminar(String codigo) throws SQLException {

    }

    @Override
    public ReservaFoto buscarPorCodigo(String codigo) throws SQLException {
        return null;
    }

    @Override
    public List<ReservaFoto> listarTodas() throws SQLException {
        return List.of();
    }

    @Override
    public int contarPorCliente(String codigoCliente) throws SQLException {
        return 0;
    }
}
