package cl.duocuc.fotolumen.controller;

import cl.duocuc.fotolumen.dao.ClienteMySqlDAO;
import cl.duocuc.fotolumen.dao.ReservaFotoMySqlDAO;
import cl.duocuc.fotolumen.modelo.ReservaFoto;
import cl.duocuc.fotolumen.repository.ReservaFotoRepository;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<ReservaFoto> tablaReservas;
    @FXML private TableColumn<ReservaFoto, String> colCodigo;
    @FXML private TableColumn<ReservaFoto, String> colTipo;
    @FXML private TableColumn<ReservaFoto, String> colCliente;
    @FXML private TableColumn<ReservaFoto, String> colEstado;
    @FXML private TableColumn<ReservaFoto, String> colValor;
    @FXML private TableColumn<ReservaFoto, String> colDescripcion;
    @FXML private Label lblTotal;
    @FXML private Label lblResumen;

    private ReservaFotoRepository repository;
    private ObservableList<ReservaFoto> listaTabla;
    private List<ReservaFoto> todasLasReservas;

    @FXML
    public void initialize() {
        repository = new ReservaFotoRepository(new ReservaFotoMySqlDAO(), new ClienteMySqlDAO());
        listaTabla = FXCollections.observableArrayList();
        todasLasReservas = new ArrayList<>();

        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente().getCodigo() + " - " + cell.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado()));
        colValor.setCellValueFactory(cell -> new SimpleStringProperty("$" + cell.getValue().calcularValor()));
        colDescripcion.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescripcion()));

        tablaReservas.setItems(listaTabla);

        // Variante I2: Estilo distinto para cada estado en las filas de la tabla
        tablaReservas.setRowFactory(tv -> new TableRow<ReservaFoto>() {
            @Override
            protected void updateItem(ReservaFoto item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-pendiente", "fila-en-proceso", "fila-finalizada");
                if (!empty && item != null) {
                    if ("Pendiente".equals(item.getEstado())) {
                        getStyleClass().add("fila-pendiente");
                    } else if ("En proceso".equals(item.getEstado())) {
                        getStyleClass().add("fila-en-proceso");
                    } else if ("Finalizada".equals(item.getEstado())) {
                        getStyleClass().add("fila-finalizada");
                    }
                }
            }
        });

        // RF3: Búsqueda en tiempo real sin botón
        txtBuscar.textProperty().addListener((obs, anterior, nuevoTexto) -> filtrarTabla(nuevoTexto));

        // RF7: Mostrar resumen polimórfico al seleccionar fila
        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, ant, seleccionada) -> {
            if (seleccionada != null) {
                lblResumen.setText(seleccionada.obtenerResumen());
            } else {
                lblResumen.setText("Seleccione una solicitud de la tabla para ver su resumen.");
            }
        });

        cargarDatosDesdeBD();
    }

    private void cargarDatosDesdeBD() {
        try {
            todasLasReservas = repository.listarTodas();
            filtrarTabla(txtBuscar.getText());
            lblTotal.setText("Total estimado: $" + repository.calcularTotalGeneral());
        } catch (SQLException e) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void filtrarTabla(String texto) {
        listaTabla.clear();
        if (texto == null || texto.trim().isEmpty()) {
            listaTabla.addAll(todasLasReservas);
            return;
        }

        String filtro = texto.trim().toLowerCase();
        for (ReservaFoto r : todasLasReservas) {
            boolean coincideCodigo = r.getCodigo().toLowerCase().contains(filtro);
            boolean coincideCliente = r.getCliente().getNombre().toLowerCase().contains(filtro);
            if (coincideCodigo || coincideCliente) {
                listaTabla.add(r);
            }
        }
    }

    @FXML
    private void handleLimpiarBusqueda() {
        txtBuscar.clear();
    }

    @FXML
    private void handleNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarSolicitud() {
        ReservaFoto seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje(Alert.AlertType.WARNING, "Aviso", "Debe seleccionar una solicitud para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarSolicitud() {
        ReservaFoto seleccionada = tablaReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje(Alert.AlertType.WARNING, "Aviso", "Debe seleccionar una solicitud para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar la solicitud " + seleccionada.getCodigo() + "?");
        Optional<ButtonType> resultado = confirmacion.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarSolicitud(seleccionada.getCodigo());
                cargarDatosDesdeBD();
            } catch (SQLException e) {
                mostrarMensaje(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(ReservaFoto reservaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duocuc/fotolumen/view/formulario-view.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.cargarDatos(repository, reservaEditar);

            Stage stage = new Stage();
            stage.setTitle(reservaEditar == null ? "Nueva Solicitud" : "Editar Solicitud");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (controller.isGuardado()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarMensaje(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarMensaje(Alert.AlertType tipo, String titulo, String texto) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(texto);
        alert.showAndWait();
    }
}