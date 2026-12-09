package cl.duocuc.fotolumen.dao;

import cl.duocuc.fotolumen.modelo.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDAO {
        void guardar(Cliente cliente) throws SQLException;
        Cliente buscarPorCodigo(String codigo) throws SQLException;
        List<Cliente> listarTodos() throws SQLException;
}
