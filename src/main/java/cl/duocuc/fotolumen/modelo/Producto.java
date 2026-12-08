package cl.duocuc.fotolumen.modelo;

public class Producto extends ReservaFoto{
    private String escala;
    private String edicion;

    public Producto(String codigo, String descripcion, int cantidadSesiones, String estado, Cliente cliente, String escala, String edicion){
        super(codigo, descripcion, cantidadSesiones, estado, cliente);
        this.escala = escala;
        this.edicion = edicion;
    }

    public String getEscala() {
        return escala;
    }

    public void setEscala(String escala) {
        this.escala = escala;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    @Override
    public String getTipo() {
        return "Producto";
    }

    @Override
    public int calcularValor() {
        int tarifaEscala = 2000;
        if("grande".equalsIgnoreCase(escala)){
            tarifaEscala = 3500;
        }
        int recargoEdicion = 0;
        if("avanzada".equalsIgnoreCase(edicion)){
            recargoEdicion = 500;
        }
        return getCantidadSesiones()*(tarifaEscala + recargoEdicion);
    }

    @Override
    public String obtenerResumen() {
        return getCodigo()+"|Producto | Sesiones:"+ getCantidadSesiones()
                +"|Escala: " + escala +"|Edicion: " + edicion
                +"|Total: $" + calcularValor();
    }
}
