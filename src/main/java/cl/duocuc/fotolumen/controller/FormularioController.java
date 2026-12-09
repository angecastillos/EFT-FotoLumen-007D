package cl.duocuc.fotolumen.controller;

import cl.duocuc.fotolumen.modelo.Cliente;
import cl.duocuc.fotolumen.modelo.Producto;
import cl.duocuc.fotolumen.modelo.ReservaFoto;
import cl.duocuc.fotolumen.modelo.Retrato;
import cl.duocuc.fotolumen.repository.ReservaFotoRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class FormularioController {

    @FXML private Label lblTituloForm;
    @FXML private TextField txtCodigo;
    @FXML private RadioButton rbRetrato;
    @FXML private RadioButton rbProducto;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxRetrato;
    @FXML private TextField txtPersonas;
    @FXML private ComboBox<String> cmbFondo;

    @FXML private VBox boxProducto;
    @FXML private ComboBox<String> cmbEscala;
    @FXML private ComboBox<String> cmbEdicion;

    @FXML private CheckBox chkNuevoCliente;
    @FXML private ComboBox<Cliente> cmbClientes;
    @FXML private GridPane gridNuevoCliente;
    @FXML private TextField txtCliCodigo;
    @FXML private TextField txtCliNombre;
    @FXML private TextField txtCliCorreo;

    private ReservaFotoRepository repository;
    private ReservaFoto reservaOriginal;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
        cmbEstado.setValue("Pendiente");

        cmbFondo.setItems(FXCollections.observableArrayList("simple", "especial"));
        cmbFondo.setValue("simple");

        cmbEscala.setItems(FXCollections.observableArrayList("pequeña", "grande"));
        cmbEscala.setValue("pequeña");

        cmbEdicion.setItems(FXCollections.observableArrayList("básica", "avanzada"));
        cmbEdicion.setValue("básica");

        rbRetrato.selectedProperty().addListener((obs, ant, sel) -> actualizarCamposTipo());
        rbProducto.selectedProperty().addListener((obs, ant, sel) -> actualizarCamposTipo());
        actualizarCamposTipo();

        chkNuevoCliente.selectedProperty().addListener((obs, ant, nuevo) -> {
            cmbClientes.setDisable(nuevo);
            gridNuevoCliente.setDisable(!nuevo);
        });
    }

    public void cargarDatos(ReservaFotoRepository repository, ReservaFoto reservaEditar) {
        this.repository = repository;
        this.reservaOriginal = reservaEditar;

        try {
            cmbClientes.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }

        if (reservaEditar == null) {
            lblTituloForm.setText("Registrar Nueva Solicitud");
            cmbEstado.setValue("Pendiente");
            cmbEstado.setDisable(true);
        } else {
            lblTituloForm.setText("Editar Solicitud");
            txtCodigo.setText(reservaEditar.getCodigo());
            txtCodigo.setDisable(true);
            rbRetrato.setDisable(true);
            rbProducto.setDisable(true);
            txtDescripcion.setText(reservaEditar.getDescripcion());
            txtSesiones.setText(String.valueOf(reservaEditar.getCantidadSesiones()));
            cmbEstado.setDisable(false);
            cmbEstado.setValue(reservaEditar.getEstado());

            if (reservaEditar instanceof Retrato) {
                Retrato ret = (Retrato) reservaEditar;
                rbRetrato.setSelected(true);
                txtPersonas.setText(String.valueOf(ret.getCantidadPersonas()));
                cmbFondo.setValue(ret.getFondo());
            } else if (reservaEditar instanceof Producto) {
                Producto prod = (Producto) reservaEditar;
                rbProducto.setSelected(true);
                cmbEscala.setValue(prod.getEscala());
                cmbEdicion.setValue(prod.getEdicion());
            }

            for (Cliente c : cmbClientes.getItems()) {
                if (c.getCodigo().equals(reservaEditar.getCliente().getCodigo())) {
                    cmbClientes.setValue(c);
                    break;
                }
            }
        }
    }

    private void actualizarCamposTipo() {
        boolean esRetrato = rbRetrato.isSelected();
        boxRetrato.setDisable(!esRetrato);
        boxProducto.setDisable(esRetrato);
    }

    @FXML
    private void handleGuardar() {
        try {
            // 1. Validar código FOT-0000
            String codigo = txtCodigo.getText().trim().toUpperCase();
            if (codigo.length() != 8 || !codigo.startsWith("FOT-") || !sonNumeros(codigo.substring(4))) {
                throw new IllegalArgumentException("El código debe tener formato FOT-0000 (ejemplo: FOT-0004).");
            }

            // 2. Validar descripción
            String descripcion = txtDescripcion.getText().trim();
            if (descripcion.isEmpty()) {
                throw new IllegalArgumentException("La descripción no puede estar vacía.");
            }

            // 3. Validar sesiones (1 a 100)
            int sesiones = Integer.parseInt(txtSesiones.getText().trim());
            if (sesiones < 1 || sesiones > 100) {
                throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
            }

            String estado = cmbEstado.getValue();

            // 4. Validar cliente (existente o nuevo)
            Cliente cliente;
            boolean esClienteNuevo = chkNuevoCliente.isSelected();
            if (esClienteNuevo) {
                String cliCodigo = txtCliCodigo.getText().trim().toUpperCase();
                String cliNombre = txtCliNombre.getText().trim();
                String cliCorreo = txtCliCorreo.getText().trim();

                if (cliCodigo.length() != 8 || !cliCodigo.startsWith("ENT-") || !sonNumeros(cliCodigo.substring(4))) {
                    throw new IllegalArgumentException("El código de cliente debe tener formato ENT-0000.");
                }
                if (cliNombre.isEmpty()) {
                    throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
                }
                int arroba = cliCorreo.indexOf('@');
                int punto = cliCorreo.lastIndexOf('.');
                if (cliCorreo.contains(" ") || arroba <= 0 || punto <= arroba + 1 || punto >= cliCorreo.length() - 1) {
                    throw new IllegalArgumentException("Ingrese un correo válido para el cliente.");
                }
                cliente = new Cliente(cliCodigo, cliNombre, cliCorreo);
            } else {
                cliente = cmbClientes.getValue();
                if (cliente == null) {
                    throw new IllegalArgumentException("Debe seleccionar un cliente existente.");
                }
            }

            // 5. Crear Retrato o Producto leyendo solo los campos habilitados
            ReservaFoto solicitud;
            if (rbRetrato.isSelected()) {
                int personas = Integer.parseInt(txtPersonas.getText().trim());
                if (personas < 1 || personas > 500) {
                    throw new IllegalArgumentException("La cantidad de personas debe estar entre 1 y 500.");
                }
                String fondo = cmbFondo.getValue();
                solicitud = new Retrato(codigo, descripcion, sesiones, estado, cliente, personas, fondo);
            } else {
                String escala = cmbEscala.getValue();
                String edicion = cmbEdicion.getValue();
                solicitud = new Producto(codigo, descripcion, sesiones, estado, cliente, escala, edicion);
            }

            // 6. Guardar o editar en base de datos
            if (reservaOriginal == null) {
                repository.registrarSolicitud(solicitud, esClienteNuevo);
            } else {
                repository.editarSolicitud(solicitud, reservaOriginal.getCliente().getCodigo(), esClienteNuevo);
            }

            guardado = true;
            cerrar();

        } catch (NumberFormatException e) {
            mostrarError("Sesiones y Personas deben ser números enteros válidos.");
        } catch (IllegalArgumentException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    private boolean sonNumeros(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    @FXML
    private void handleCancelar() {
        guardado = false;
        cerrar();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void cerrar() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}