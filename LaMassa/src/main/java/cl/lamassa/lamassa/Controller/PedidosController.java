package cl.lamassa.lamassa.Controller;

import cl.lamassa.lamassa.Clases.Cliente;
import cl.lamassa.lamassa.Clases.PedidoPizza;
import cl.lamassa.lamassa.Clases.PizzaClasica;
import cl.lamassa.lamassa.Clases.PizzaGourmet;
import cl.lamassa.lamassa.Repository.ClienteRepository;
import cl.lamassa.lamassa.Repository.PedidoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

public class PedidosController {

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cbTamano;
    @FXML private ComboBox<String> cbMasa;
    @FXML private ComboBox<String> cbTipoPedido;
    @FXML private VBox panelClasica;
    @FXML private ComboBox<String> cbIngrediente;
    @FXML private TextField txtQuesoExtra;
    @FXML private VBox panelGourmet;
    @FXML private ComboBox<String> cbEspecialidad;
    @FXML private CheckBox chkSalsaEspecial;
    @FXML private Button btnRegistrarPedido;
    @FXML private Button btnAvanzarEstado;
    @FXML private TableView<PedidoPizza> tablaPedidos;
    @FXML private TableColumn<PedidoPizza, String> colCodigo;
    @FXML private TableColumn<PedidoPizza, String> colCliente;
    @FXML private TableColumn<PedidoPizza, String> colTipo;
    @FXML private TableColumn<PedidoPizza, String> colEstado;
    @FXML private TableColumn<PedidoPizza, Number> colTotal;
    @FXML private TextArea txtComanda;

    private final PedidoRepository pedidoRepo = new PedidoRepository();
    private final ClienteRepository clienteRepo = new ClienteRepository();
    private final ObservableList<PedidoPizza> listaPedidos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombos();
        configurarTabla();
        cargarDatosIniciales();

        cbTipoPedido.setOnAction(e -> actualizarPanelesTipo());
        btnRegistrarPedido.setOnAction(e -> registrarPedido());
        btnAvanzarEstado.setOnAction(e -> avanzarEstadoSeleccionado());

        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            txtComanda.setText(sel != null ? sel.generarResumenComanda() : "");
        });

        actualizarPanelesTipo();
    }

    private void configurarCombos() {
        cbTamano.setItems(FXCollections.observableArrayList("Mediana", "Familiar"));
        cbMasa.setItems(FXCollections.observableArrayList("Tradicional", "Delgada"));
        cbTipoPedido.setItems(FXCollections.observableArrayList("Clásica", "Gourmet"));
        cbIngrediente.setItems(FXCollections.observableArrayList("Pepperoni", "Jamón Serrano", "Champiñones", "Napolitana"));
        cbEspecialidad.setItems(FXCollections.observableArrayList("Cuatro Quesos Cuatro patas", "Salmón Ahumado al churu", "Michi Suprema"));
        //se elimina borde totalmente

        cbTipoPedido.setValue("Clásica");
        txtCantidad.setText("1");
        txtQuesoExtra.setText("0");
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoPedido()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colTotal.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularPrecioTotal()));
        tablaPedidos.setItems(listaPedidos);
    }

    private void cargarDatosIniciales() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteRepo.listarTodos()));
            listaPedidos.setAll(pedidoRepo.listarTodos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudieron cargar los datos: " + e.getMessage());
        }
    }

    private void actualizarPanelesTipo() {
        boolean esClasica = "Clásica".equals(cbTipoPedido.getValue());
        panelClasica.setVisible(esClasica);
        panelClasica.setManaged(esClasica);
        panelGourmet.setVisible(!esClasica);
        panelGourmet.setManaged(!esClasica);
    }

    private void registrarPedido() {
        Cliente cliente = cbCliente.getValue();
        String codigo = txtCodigo.getText().trim().toUpperCase();
        String tamano = cbTamano.getValue();
        String masa = cbMasa.getValue();
        String tipo = cbTipoPedido.getValue();

        if (cliente == null || tamano == null || masa == null || tipo == null || !esCodigoValido(codigo)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos", "Verifica cliente, tamaño, masa y código (formato AAA-0000).");
            return;
        }

        int cantidad = leerEntero(txtCantidad.getText(), 1, 10, "La cantidad debe ser un número entre 1 y 10.");
        if (cantidad == -1) return;

        PedidoPizza nuevoPedido;
        if ("Clásica".equals(tipo)) {
            String ingrediente = cbIngrediente.getValue();
            if (ingrediente == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Falta ingrediente", "Selecciona un ingrediente principal.");
                return;
            }
            int quesoExtra = leerEntero(txtQuesoExtra.getText(), 0, 3, "El queso extra debe ser un número entre 0 y 3.");
            if (quesoExtra == -1) return;

            nuevoPedido = new PizzaClasica(codigo, cliente, tamano, masa, cantidad, ingrediente, quesoExtra);
        } else {
            String especialidad = cbEspecialidad.getValue();
            if (especialidad == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Faltan opciones", "Selecciona especialidad y borde relleno.");
                return;
            }
            nuevoPedido = new PizzaGourmet(codigo, cliente, tamano, masa, cantidad, especialidad, chkSalsaEspecial.isSelected());
        }

        try {
            pedidoRepo.guardar(nuevoPedido);
            listaPedidos.add(nuevoPedido);
            limpiarFormulario();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido Registrado", "Orden " + codigo + " ingresada a cocina.");
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    private void avanzarEstadoSeleccionado() {
        PedidoPizza seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla.");
            return;
        }

        String siguiente = switch (seleccionado.getEstado()) {
            case "Recibido" -> "En Horno";
            case "En Horno" -> "Listo para Entrega";
            case "Listo para Entrega" -> "Entregado";
            default -> "Entregado";
        };

        try {
            pedidoRepo.actualizarEstado(seleccionado.getCodigo(), siguiente);
            seleccionado.setEstado(siguiente);
            tablaPedidos.refresh();
            txtComanda.setText(seleccionado.generarResumenComanda());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar", e.getMessage());
        }
    }

    private int leerEntero(String texto, int min, int max, String mensajeError) {
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor < min || valor > max) throw new NumberFormatException();
            return valor;
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Valor inválido", mensajeError);
            return -1;
        }
    }

    private void limpiarFormulario() {
        txtCodigo.clear();
        txtCantidad.setText("1");
        txtQuesoExtra.setText("0");
        chkSalsaEspecial.setSelected(false);
    }

    private boolean esCodigoValido(String codigo) {
        if (codigo.length() != 8) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            if (!Character.isUpperCase(codigo.charAt(i))) {
                return false;
            }
        }
        if (codigo.charAt(3) != '-') {
            return false;
        }
        for (int i = 4; i < 8; i++) {
            if (!Character.isDigit(codigo.charAt(i))) {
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

