package cl.duoc.gestor.reservahotel.controller;

import cl.duoc.gestor.reservahotel.exception.ReservaInvalidaException;
import cl.duoc.gestor.reservahotel.model.Huesped;
import cl.duoc.gestor.reservahotel.model.Reserva;
import cl.duoc.gestor.reservahotel.model.ReservaEstandar;
import cl.duoc.gestor.reservahotel.model.ReservaSuite;
import cl.duoc.gestor.reservahotel.repository.ReservaRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.util.Optional;

public class ReservaController {

    private static final int TARIFA_BASE = 45000;

    @FXML
    private ComboBox<Huesped> cbHuesped;

    @FXML
    private Button btnNuevoHuesped;

    @FXML
    private Button btnEliminarHuesped;

    @FXML
    private ComboBox<String> cbTipo;

    @FXML
    private TextField txtHabitacion;

    @FXML
    private TextField txtNoches;

    @FXML
    private Label lblTarifaInfo;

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

    private final ReservaRepository repositorio = new ReservaRepository();
    private final ObservableList<Reserva> listaReservas = FXCollections.observableArrayList();
    private Reserva reservaSeleccionada;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("ESTANDAR", "SUITE"));
        cbTipo.getSelectionModel().selectFirst();

        colHuesped.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getHuesped().getNombre()));
        colHabitacion.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNroHabitacion()));
        colTipo.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getTipo()));
        colNoches.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getNoches()).asObject());
        colTotal.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().calcularTotal()).asObject());

        tablaReservas.setItems(listaReservas);

        tablaReservas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            reservaSeleccionada = newVal;
            if (newVal != null) {
                cargarFormularioDesdeReserva(newVal);
            }
        });

        cargarHuespedes();
        cargarReservas();
    }

    @FXML
    private void onNuevoHuesped() {
        Dialog<Huesped> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Huésped");
        dialog.setHeaderText("Registrar un huésped nuevo para la reserva");

        ButtonType guardarBtnType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(guardarBtnType, ButtonType.CANCEL);

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 18.456.789-0");

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Ej: Valentina Soto");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("Ej: +56 9 1234 5678");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("RUT:"), 0, 0);
        grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre:"), 0, 1);
        grid.add(txtNombre, 1, 1);
        grid.add(new Label("Teléfono:"), 0, 2);
        grid.add(txtTelefono, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == guardarBtnType) {
                try {
                    return repositorio.crearHuesped(
                            txtRut.getText(),
                            txtNombre.getText(),
                            txtTelefono.getText()
                    );
                } catch (Exception e) {
                    mostrarAlerta("Error al guardar huésped", e.getMessage());
                }
            }
            return null;
        });

        Optional<Huesped> resultado = dialog.showAndWait();
        resultado.ifPresent(huespedCreado -> {
            cargarHuespedes();
            for (Huesped h : cbHuesped.getItems()) {
                if (h.getId() == huespedCreado.getId()) {
                    cbHuesped.getSelectionModel().select(h);
                    break;
                }
            }
        });
    }

    @FXML
    private void onEliminarHuesped() {
        Huesped seleccionado = cbHuesped.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Sin selección", "Selecciona un huésped para eliminarlo.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Eliminar al huésped " + seleccionado.getNombre() + " de la base de datos?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminarHuesped(seleccionado.getId());
                cargarHuespedes();
                cargarReservas();
                onLimpiar();
            } catch (SQLException e) {
                mostrarAlerta(
                        "No se pudo eliminar",
                        "Es posible que este huésped tenga reservas asociadas. Elimina primero sus reservas o revisa el detalle: " + e.getMessage()
                );
            }
        }
    }

    @FXML
    private void onCrearReserva() {
        try {
            Reserva nueva = construirReservaDesdeFormulario(0);
            repositorio.crearReserva(nueva);
            cargarReservas();
            onLimpiar();
        } catch (IllegalArgumentException | ReservaInvalidaException e) {
            mostrarAlerta("Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onActualizarReserva() {
        if (reservaSeleccionada == null) {
            mostrarAlerta("Sin selección", "Selecciona una reserva en la tabla para actualizarla.");
            return;
        }
        try {
            Reserva actualizada = construirReservaDesdeFormulario(reservaSeleccionada.getId());
            repositorio.actualizarReserva(actualizada);
            cargarReservas();
            onLimpiar();
        } catch (IllegalArgumentException | ReservaInvalidaException e) {
            mostrarAlerta("Datos inválidos", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminarReserva() {
        if (reservaSeleccionada == null) {
            mostrarAlerta("Sin selección", "Selecciona una reserva en la tabla para eliminarla.");
            return;
        }
        try {
            repositorio.eliminarReserva(reservaSeleccionada.getId());
            cargarReservas();
            onLimpiar();
        } catch (SQLException e) {
            mostrarAlerta("Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        reservaSeleccionada = null;
        tablaReservas.getSelectionModel().clearSelection();
        txtHabitacion.clear();
        txtNoches.clear();
        cbTipo.getSelectionModel().selectFirst();
        if (!cbHuesped.getItems().isEmpty()) {
            cbHuesped.getSelectionModel().selectFirst();
        }
    }

    private void cargarHuespedes() {
        try {
            cbHuesped.setItems(FXCollections.observableArrayList(repositorio.listarHuespedes()));
            if (!cbHuesped.getItems().isEmpty() && cbHuesped.getSelectionModel().getSelectedItem() == null) {
                cbHuesped.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarAlerta("Error al cargar huéspedes", e.getMessage());
        }
    }

    private void cargarReservas() {
        try {
            listaReservas.setAll(repositorio.listarReservas());
        } catch (SQLException | ReservaInvalidaException e) {
            mostrarAlerta("Error al cargar reservas", e.getMessage());
        }
    }

    private void cargarFormularioDesdeReserva(Reserva reserva) {
        txtHabitacion.setText(reserva.getNroHabitacion());
        txtNoches.setText(String.valueOf(reserva.getNoches()));
        cbTipo.getSelectionModel().select(reserva.getTipo());

        for (Huesped h : cbHuesped.getItems()) {
            if (h.getId() == reserva.getHuesped().getId()) {
                cbHuesped.getSelectionModel().select(h);
                break;
            }
        }
    }

    private Reserva construirReservaDesdeFormulario(int id) throws ReservaInvalidaException {
        Huesped huesped = cbHuesped.getSelectionModel().getSelectedItem();
        if (huesped == null) {
            throw new IllegalArgumentException("Debes seleccionar un huésped.");
        }

        String habitacion = txtHabitacion.getText() == null ? "" : txtHabitacion.getText().trim();
        if (habitacion.isEmpty()) {
            throw new IllegalArgumentException("Debes ingresar el número de habitación.");
        }

        int noches;
        try {
            noches = Integer.parseInt(txtNoches.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Las noches deben ser un número entero válido.");
        }

        if (noches <= 0) {
            throw new IllegalArgumentException("Las noches deben ser mayores a cero.");
        }

        String tipo = cbTipo.getSelectionModel().getSelectedItem();
        if ("SUITE".equalsIgnoreCase(tipo)) {
            return new ReservaSuite(id, habitacion, noches, TARIFA_BASE, huesped);
        }
        return new ReservaEstandar(id, habitacion, noches, TARIFA_BASE, huesped);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
