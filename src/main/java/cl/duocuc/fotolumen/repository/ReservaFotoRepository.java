package cl.duocuc.fotolumen.repository;

import cl.duocuc.fotolumen.dao.ClienteDAO;
import cl.duocuc.fotolumen.dao.ReservaFotoDAO;
import cl.duocuc.fotolumen.modelo.Cliente;
import cl.duocuc.fotolumen.modelo.ReservaFoto;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservaFotoRepository {
    private ReservaFotoDAO reservaDAO;
    private ClienteDAO clienteDAO;

    public ReservaFotoRepository(ReservaFotoDAO reservaDAO, ClienteDAO clienteDAO) {
        this.reservaDAO = reservaDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<ReservaFoto> listarTodas() throws SQLException {
        return reservaDAO.listarTodas();
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarTodos();
    }

    public void registrarSolicitud(ReservaFoto reserva, boolean esClienteNuevo) throws SQLException {
        if (reservaDAO.buscarPorCodigo(reserva.getCodigo()) != null) {
            throw new IllegalArgumentException("El código " + reserva.getCodigo() + " ya existe");
        }

        if (esClienteNuevo) {
            if (clienteDAO.buscarPorCodigo(reserva.getCliente().getCodigo()) != null) {
                throw new IllegalArgumentException("El código de cliente " + reserva.getCliente().getCodigo() + " ya existe");
            }
            clienteDAO.guardar(reserva.getCliente());
        }

        int totalCliente = reservaDAO.contarPorCliente(reserva.getCliente().getCodigo());
        if (totalCliente >= 5) {
            throw new IllegalArgumentException("Este cliente ya tiene el máximo de 5 solicitudes registradas");
        }

        reservaDAO.guardar(reserva);
    }

    public void editarSolicitud(ReservaFoto reservaEditada, String codigoClienteAnterior, boolean esClienteNuevo)
            throws SQLException {
        if (esClienteNuevo) {
            if (clienteDAO.buscarPorCodigo(reservaEditada.getCliente().getCodigo()) != null) {
                throw new IllegalArgumentException("El código de cliente " + reservaEditada.getCliente().getCodigo() + " ya existe");
            }
            clienteDAO.guardar(reservaEditada.getCliente());
        }

        String codigoClienteNuevo = reservaEditada.getCliente().getCodigo();
        if (!codigoClienteNuevo.equalsIgnoreCase(codigoClienteAnterior)) {
            int totalNuevoCliente = reservaDAO.contarPorCliente(codigoClienteNuevo);
            if (totalNuevoCliente >= 5) {
                throw new IllegalArgumentException("El cliente seleccionado ya alcanzó el máximo de 5 solicitudes");
            }
        }

        reservaDAO.actualizar(reservaEditada);
    }

    public void eliminarSolicitud(String codigo) throws SQLException {
        reservaDAO.eliminar(codigo);
    }

    public ReservaFoto buscar(String codigo) throws SQLException {
        return reservaDAO.buscarPorCodigo(codigo);
    }

    public List<ReservaFoto> buscar(Cliente cliente) throws SQLException {
        List<ReservaFoto> todas = reservaDAO.listarTodas();
        List<ReservaFoto> resultado = new ArrayList<>();
        for (ReservaFoto r : todas) {
            if (r.getCliente().getCodigo().equalsIgnoreCase(cliente.getCodigo())) {
                resultado.add(r);
            }
        }
        return resultado;
    }

    public int calcularTotalGeneral() throws SQLException {
        List<ReservaFoto> todas = reservaDAO.listarTodas();
        int total = 0;
        for (ReservaFoto r : todas) {
            total += r.calcularValor();
        }
        return total;
    }
}