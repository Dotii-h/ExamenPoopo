package cl.lamassa.lamassa.Controller;

import cl.lamassa.lamassa.Clases.Cliente;
import cl.lamassa.lamassa.Repository.ClienteRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;

import java.sql.SQLException;
import java.util.Optional;

public class ClientesController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtDireccion;
    @FXML private Button btnGuardarCliente;
    @FXML private Button btnLimpiarCliente;
    @FXML private ImageView imgBannerCliente;

    @FXML private TextField txtBuscarRut;
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colDireccion;

    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> clientesFiltrados;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarBuscador();
        configurarEventos();
        cargarClientesDesdeBD();
    }

    private void configurarTabla() {
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccionEntrega"));

        clientesFiltrados = new FilteredList<>(listaClientes, p -> true);
        tablaClientes.setItems(clientesFiltrados);

        // Al seleccionar una fila, carga sus datos en el formulario para editar
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                txtRut.setText(seleccionado.getRut());
                txtRut.setDisable(true); // La clave primaria RUT no se edita directamente
                txtNombre.setText(seleccionado.getNombreCompleto());
                txtTelefono.setText(seleccionado.getTelefono());
                txtDireccion.setText(seleccionado.getDireccionEntrega());
                btnGuardarCliente.setText("Actualizar Cliente");
            }
        });
    }

    private void configurarBuscador() {
        txtBuscarRut.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            clientesFiltrados.setPredicate(cliente -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return cliente.getRut().toLowerCase().contains(filtro)
                        || cliente.getNombreCompleto().toLowerCase().contains(filtro);
            });
        });
    }

    private void configurarEventos() {
        btnGuardarCliente.setOnAction(e -> guardarOActualizarCliente());
        btnLimpiarCliente.setOnAction(e -> limpiarFormulario());
    }

    private void cargarClientesDesdeBD() {
        try {
            listaClientes.setAll(clienteRepository.listarTodos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los clientes desde MySQL.\nDetalle: " + e.getMessage());
        }
    }

    private void guardarOActualizarCliente() {
        String rut = txtRut.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos",
                    "Por favor completa todos los datos del cliente antes de guardar.");
            return;
        }

        if (!rut.contains("-")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato de RUT inválido",
                    "Ingresa el RUT con guion y dígito verificador (ej. 12345678-9).");
            return;
        }

        if (!telefono.matches("\\d{9}")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Teléfono inválido",
                    "El teléfono debe contener exactamente 9 dígitos numéricos (ej. 912345678).");
            return;
        }

        Cliente cliente = new Cliente(rut, nombre, telefono, direccion);

        try {
            if (txtRut.isDisabled()) {
                // Modo actualización
                if (clienteRepository.actualizar(cliente)) {
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente actualizado",
                            "Los datos de " + nombre + " se actualizaron correctamente.");
                    limpiarFormulario();
                    cargarClientesDesdeBD();
                }
            } else {
                // Modo registro nuevo
                if (clienteRepository.buscarPorRut(rut) != null) {
                    Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmacion.setTitle("RUT ya registrado");
                    confirmacion.setHeaderText("El RUT " + rut + " ya existe en el sistema.");
                    confirmacion.setContentText("¿Deseas actualizar sus datos con la información ingresada?");
                    Optional<ButtonType> resultado = confirmacion.showAndWait();

                    if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                        clienteRepository.actualizar(cliente);
                        limpiarFormulario();
                        cargarClientesDesdeBD();
                    }
                    return;
                }

                if (clienteRepository.guardar(cliente)) {
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente registrado",
                            "Cliente " + nombre + " guardado exitosamente.");
                    limpiarFormulario();
                    cargarClientesDesdeBD();
                }
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar en MySQL",
                    "Ocurrió un problema al guardar el cliente.\nDetalle: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        txtDireccion.clear();
        btnGuardarCliente.setText("Guardar Cliente");
        tablaClientes.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}



/*
 * Ojazo: Revisar en la clase Cliente que los métodos getters se llamen
 * exactamente: getRut(), getNombreCompleto(), getTelefono() y getDireccionEntrega(),
 * sinó PropertyValueFactory no los va a pillar nica.
 */