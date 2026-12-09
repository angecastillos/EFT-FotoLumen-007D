package cl.duocuc.fotolumen.dao;

import cl.duocuc.fotolumen.modelo.ReservaFoto;

import java.sql.SQLException;
import java.util.List;

public interface ReservaFotoDAO {
    void guardar(ReservaFoto reserva) throws SQLException;
    void actualizar(ReservaFoto reserva) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    ReservaFoto buscarPorCodigo(String codigo) throws SQLException;
    List<ReservaFoto> listarTodas() throws SQLException;
    int contarPorCliente(String codigoCliente) throws SQLException;
}
