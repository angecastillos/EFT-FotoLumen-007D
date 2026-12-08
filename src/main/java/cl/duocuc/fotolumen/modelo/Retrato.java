package cl.duocuc.fotolumen.modelo;

public class Retrato extends ReservaFoto {
    private int cantidadPersonas;
    private String fondo;

    public Retrato(String codigo, String descripcion, int cantidadSesiones, String estado, Cliente cliente,
                   int cantidadPersonas, String fondo) {
        super(codigo, descripcion, cantidadSesiones, estado, cliente);
        this.cantidadPersonas = cantidadPersonas;
        this.fondo = fondo;
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        this.cantidadPersonas = cantidadPersonas;
    }

    public String getFondo() {
        return fondo;
    }

    public void setFondo(String fondo) {
        this.fondo = fondo;
    }

    @Override
    public String getTipo() {
        return "Retrato";
    }

    @Override
    public int calcularValor() {
        int tarifa = 50;
        if ("especial".equalsIgnoreCase(fondo)) {
            tarifa = 150;
        } return getCantidadSesiones() * cantidadPersonas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | Retrato | Sesiones: " + getCantidadSesiones()
                + " | Personas: " + cantidadPersonas + " | Fondo: " + fondo
                + " | Total: $" + calcularValor();
    }
}
