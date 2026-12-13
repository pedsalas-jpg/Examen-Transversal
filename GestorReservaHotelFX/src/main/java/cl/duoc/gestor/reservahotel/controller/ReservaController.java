package cl.duoc.gestor.reservahotel.controller;

import cl.duoc.gestor.reservahotel.exception.ReservaInvalidaException;
import cl.duoc.gestor.reservahotel.model.Huesped;
import cl.duoc.gestor.reservahotel.model.Reserva;
import cl.duoc.gestor.reservahotel.repository.ReservaRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;

public class ReservaController {

    @FXML
    private ComboBox<Huesped> cbHuesped;

    @FXML
    private ComboBox<String> cbTipo;

    @FXML
    private TextField txtHabitacion;

    @FXML
    private TextField txtNoches;

    @FXML
    private TextField txtTarifa;

    @FXML
    private TableView<Reserva> tablaReservas;

    @FXML
    private TableColumn<Reserva, String> colHuesped;

    @FXML
    private TableColumn<Reserva, String> colHabitacion;

    @FXML
    private TableColumn<Reserva, String> colTipo;

    @FXML
    private TableColumn<Reserva, Integer> colNoches;

    @FXML
    private TableColumn<Reserva, Integer> colTotal;

    private final ReservaRepository repository = new ReservaRepository();
    private final ObservableList<Reserva> datosReservas = FXCollections.observableArrayList();
    private Reserva reservaSeleccionada;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("ESTANDAR", "SUITE"));
        cbTipo.getSelectionModel().selectFirst();

        colHuesped.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getHuesped().getNombre()));
        colHabitacion.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getNroHabitacion()));
        colTipo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTipo()));
        colNoches.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().getNoches()).asObject());
        colTotal.setCellValueFactory(cell ->
                new SimpleIntegerProperty(cell.getValue().calcularTotal()).asObject());

        tablaReservas.setItems(datosReservas);
        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            reservaSeleccionada = newVal;
            if (newVal != null) {
                cargarEnFormulario(newVal);
            }
        });

        cargarHuespedes();
        cargarReservas();
    }

    @FXML
    private void onCrearReserva() {
        try {
            Huesped huesped = cbHuesped.getValue();
            String tipo = cbTipo.getValue();
            String habitacion = txtHabitacion.getText();
            int noches = Integer.parseInt(txtNoches.getText().trim());
            int tarifa = Integer.parseInt(txtTarifa.getText().trim());

            repository.crearReserva(tipo, habitacion, noches, tarifa, huesped);
            cargarReservas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva creada", "La reserva se guardó correctamente.");
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato numérico inválido", "Noches y tarifa deben ser números enteros.");
        } catch (ReservaInvalidaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onActualizarReserva() {
        if (reservaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una reserva en la tabla para editar.");
            return;
        }
        try {
            Huesped huesped = cbHuesped.getValue();
            String tipo = cbTipo.getValue();
            String habitacion = txtHabitacion.getText();
            int noches = Integer.parseInt(txtNoches.getText().trim());
            int tarifa = Integer.parseInt(txtTarifa.getText().trim());

            repository.actualizarReserva(reservaSeleccionada.getId(), tipo, habitacion, noches, tarifa, huesped);
            cargarReservas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva actualizada", "Los cambios se guardaron correctamente.");
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato numérico inválido", "Noches y tarifa deben ser números enteros.");
        } catch (ReservaInvalidaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminarReserva() {
        if (reservaSeleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona una reserva en la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarReserva(reservaSeleccionada.getId());
            cargarReservas();
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Reserva eliminada", "La reserva fue eliminada.");
        } catch (ReservaInvalidaException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
    }

    private void cargarHuespedes() {
        try {
            List<Huesped> huespedes = repository.obtenerHuespedes();
            cbHuesped.setItems(FXCollections.observableArrayList(huespedes));
            if (!huespedes.isEmpty()) {
                cbHuesped.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar huéspedes", e.getMessage());
        }
    }

    private void cargarReservas() {
        try {
            datosReservas.setAll(repository.listarReservas());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar reservas", e.getMessage());
        }
    }

    private void cargarEnFormulario(Reserva reserva) {
        cbHuesped.getSelectionModel().select(reserva.getHuesped());
        cbTipo.getSelectionModel().select(reserva.getTipo());
        txtHabitacion.setText(reserva.getNroHabitacion());
        txtNoches.setText(String.valueOf(reserva.getNoches()));
        txtTarifa.setText(String.valueOf(reserva.getTarifaNoche()));
    }

    private void limpiarFormulario() {
        reservaSeleccionada = null;
        tablaReservas.getSelectionModel().clearSelection();
        txtHabitacion.clear();
        txtNoches.clear();
        txtTarifa.clear();
        cbTipo.getSelectionModel().selectFirst();
        if (!cbHuesped.getItems().isEmpty()) {
            cbHuesped.getSelectionModel().selectFirst();
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
