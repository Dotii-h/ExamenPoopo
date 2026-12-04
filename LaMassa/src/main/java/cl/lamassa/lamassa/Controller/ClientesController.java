package cl.lamassa.lamassa.Controller;

import cl.lamassa.lamassa.Clases.Cliente;
import cl.lamassa.lamassa.Repository.ClienteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;

public class ClientesController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private Button btnGuardarCliente;
    @FXML private Button btnLimpiarCliente;

    @FXML private TextField txtBuscarRut;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colDireccion;

    private final ClienteRepository clienteRepo = new ClienteRepository();
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefono()));
        colDireccion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDireccionEntrega()));

        FilteredList<Cliente> filtrados = new FilteredList<>(listaClientes, p -> true);
        txtBuscarRut.textProperty().addListener((obs, ant, filtro) -> {
            String texto = filtro == null ? "" : filtro.trim().toLowerCase();
            filtrados.setPredicate(c -> texto.isEmpty() || c.getRut().toLowerCase().contains(texto));
        });
        tablaClientes.setItems(filtrados);

        btnGuardarCliente.setOnAction(e -> guardarCliente());
        btnLimpiarCliente.setOnAction(e -> limpiarFormulario());

        cargarClientes();
    }

    private void cargarClientes() {
        try {
            listaClientes.setAll(clienteRepo.listarTodos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void guardarCliente() {
        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos vacíos", "Completa todos los datos del MichiCliente.");
            return;
        }
        if (!esTelefonoValido(telefono)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Teléfono inválido", "El teléfono debe tener exactamente 9 dígitos.");
            return;
        }

        Cliente cliente = new Cliente(rut, nombre, telefono, direccion);
        try {
            clienteRepo.guardar(cliente);
            listaClientes.add(cliente);
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Guardado", "MichiCliente registrado correctamente.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtDireccion.clear();
    }

    private boolean esTelefonoValido(String telefono) {
        if (telefono.length() != 9) {
            return false;
        }

        for (int i = 0; i < 9; i++) {
            if (!Character.isDigit(telefono.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

