package modelo;

public abstract class ReservaFoto implements Resumible  {
    private final String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Cliente cliente;


}
