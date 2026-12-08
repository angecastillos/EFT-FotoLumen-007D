package cl.duocuc.fotolumen.modelo;

public abstract class ReservaFoto implements Resumible {
    private final String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Cliente cliente;

    public ReservaFoto(String codigo, String descripcion, int cantidadSesiones, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadSesiones = cantidadSesiones;
        // Si no tiene el estado, para que quede pendiente
        this.estado = (estado != null) ? estado : "Pendiente";
        this.cliente = cliente;
    }

    public abstract String getTipo();

    public abstract int calcularValor();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadSesiones() {
        return cantidadSesiones;
    }

    public void setCantidadSesiones(int cantidadSesiones) {
        this.cantidadSesiones = cantidadSesiones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
}

