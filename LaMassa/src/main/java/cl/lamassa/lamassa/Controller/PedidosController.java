package cl.lamassa.lamassa.Controller;

import cl.lamassa.lamassa.Clases.Cliente;
import cl.lamassa.lamassa.Clases.ComboPromocional;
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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.sql.SQLException;

public class PedidosController {
    // Intentaré separar cada uno para que se vea ordenado
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtCodigo;
    @FXML private Spinner<Integer> spCantidad;
    @FXML private ComboBox<String> cbTamano;
    @FXML private ComboBox<String> cbMasa;
    @FXML private ComboBox<String> cbTipoPedido;

    // este es para la pizza clasica
    @FXML private VBox panelClasica;
    @FXML private ComboBox<String> cbIngrediente;
    @FXML private Spinner<Integer> spQuesoExtra;

    // pizza gourmet
    @FXML private VBox panelGourmet;
    @FXML private ComboBox<String> cbEspecialidad;
    @FXML private ComboBox<String> cbBorde;
    @FXML private CheckBox chkSalsaEspecial;

    // combo
    @FXML private VBox panelCombo;
    @FXML private ComboBox<String> cbBebida;
    @FXML private ComboBox<String> cbAcompanamiento;

    @FXML private Button btnRegistrarPedido;

    // Cocina y comanda
    @FXML private Button btnAvanzarEstado;
    @FXML private TableView<PedidoPizza> tablaPedidos;
    @FXML private TableColumn<PedidoPizza, String> colCodigo;
    @FXML private TableColumn<PedidoPizza, String> colCliente;
    @FXML private TableColumn<PedidoPizza, String> colTipo;
    @FXML private TableColumn<PedidoPizza, String> colEstado;
    @FXML private TableColumn<PedidoPizza, Number> colTotal;
    @FXML private TextArea txtComanda;

    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final PedidoRepository pedidoRepository = new PedidoRepository();
    private final ObservableList<PedidoPizza> listaPedidos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarCombosYSpinners();
        configurarPanelesDinamicos();
        configurarTabla();
        configurarEventos();
        cargarDatosDesdeBD();
    }

    private void configurarCombosYSpinners() {
        cbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return (c == null) ? "" : c.getRut() + " - " + c.getNombreCompleto();
            }

            @Override
            public Cliente fromString(String string) {
                return null;
            }
        });

        spCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
        spQuesoExtra.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 3, 0));

        cbTamano.setItems(FXCollections.observableArrayList("Individual", "Mediana", "Familiar", "XL"));
        cbMasa.setItems(FXCollections.observableArrayList("Tradicional", "Delgada", "A la Piedra", "Integral"));
        cbTipoPedido.setItems(FXCollections.observableArrayList("Pizza Clásica", "Pizza Gourmet", "Combo Promocional"));

        // Opciones Clásica
        cbIngrediente.setItems(FXCollections.observableArrayList(
                "Pepperoni", "Jamón Serrano", "Champiñones", "Napolitana", "Pollo BBQ", "Cuatro Quesos"
        ));

        // Opciones Gourmet
        cbEspecialidad.setItems(FXCollections.observableArrayList(
                "Trufa Negra y Burrata", "Prosciutto y Rúcula", "Salmón Ahumado y Alcaparras", "Pera, Gorgonzola y Nueces"
        ));
        cbBorde.setItems(FXCollections.observableArrayList(
                "Sin Borde Relleno", "Queso Mozzarella", "Queso Crema y Ciboulette", "Ajo y Parmesano"
        ));

        // Opciones Combo
        cbBebida.setItems(FXCollections.observableArrayList(
                "Coca-Cola 1.5L", "Coca-Cola Zero 1.5L", "Sprite 1.5L", "Fanta 1.5L", "Jugo Natural 1L"
        ));
        cbAcompanamiento.setItems(FXCollections.observableArrayList(
                "Palitos de Ajo (6 un.)", "Papas Rústicas", "Empanaditas de Queso (5 un.)", "Alitas BBQ (6 un.)"
        ));
    }

    private void configurarPanelesDinamicos() {
        actualizarVisibilidadPaneles(null);
        cbTipoPedido.valueProperty().addListener((obs, anterior, seleccion) -> actualizarVisibilidadPaneles(seleccion));
    }

    private void actualizarVisibilidadPaneles(String tipo) {
        boolean esClasica = "Pizza Clásica".equals(tipo);
        boolean esGourmet = "Pizza Gourmet".equals(tipo);
        boolean esCombo = "Combo Promocional".equals(tipo);

        panelClasica.setVisible(esClasica);
        panelClasica.setManaged(esClasica);

        panelGourmet.setVisible(esGourmet);
        panelGourmet.setManaged(esGourmet);

        panelCombo.setVisible(esCombo);
        panelCombo.setManaged(esCombo);
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCliente().getNombreCompleto()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoPedido()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado()));
        colTotal.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().calcularPrecioTotal()));

        tablaPedidos.setItems(listaPedidos);

        tablaPedidos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, pedido) -> {
            if (pedido != null) {
                mostrarComanda(pedido);
            } else {
                txtComanda.clear();
            }
        });
    }

    private void configurarEventos() {
        btnRegistrarPedido.setOnAction(e -> registrarPedido());
        btnAvanzarEstado.setOnAction(e -> avanzarEstadoPedido());
    }

    public void cargarDatosDesdeBD() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteRepository.listarTodos()));
            listaPedidos.setAll(pedidoRepository.listarTodos());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión MySQL",
                    "No se pudieron cargar los datos desde la base de datos.\nDetalle: " + e.getMessage());
        }
    }

    private void registrarPedido() {
        Cliente cliente = cbCliente.getValue();
        String codigo = txtCodigo.getText().trim().toUpperCase();
        Integer cantidad = spCantidad.getValue();
        String tamano = cbTamano.getValue();
        String masa = cbMasa.getValue();
        String tipo = cbTipoPedido.getValue();

        if (cliente == null || codigo.isEmpty() || tamano == null || masa == null || tipo == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos incompletos",
                    "Selecciona cliente, código, tamaño, tipo de masa y tipo de pedido.");
            return;
        }

        if (!codigo.matches("[A-Z]{3}-\\d{4}")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato de código inválido",
                    "El código debe seguir el formato AAA-0000 (ej. PIZ-0001).");
            return;
        }

        PedidoPizza nuevoPedido = construirPedidoPorTipo(codigo, cliente, tamano, masa, cantidad, tipo);
        if (nuevoPedido == null) {
            return;
        }

        try {
            if (pedidoRepository.guardar(nuevoPedido)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido registrado",
                        "Pedido " + codigo + " guardado.\nTotal: $" + nuevoPedido.calcularPrecioTotal()
                                + " | Tiempo estimado: " + nuevoPedido.calcularTiempoPreparacion() + " min.");
                limpiarFormulario();
                cargarDatosDesdeBD();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar pedido",
                    "Verifica que el código no esté repetido.\nDetalle: " + e.getMessage());
        }
    }

    private PedidoPizza construirPedidoPorTipo(String codigo, Cliente cliente, String tamano, String masa, int cantidad, String tipo) {
        switch (tipo) {
            case "Pizza Clásica" -> {
                String ingrediente = cbIngrediente.getValue();
                if (ingrediente == null) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Falta ingrediente", "Selecciona el ingrediente principal.");
                    return null;
                }
                return new PizzaClasica(codigo, cliente, tamano, masa, cantidad, ingrediente, spQuesoExtra.getValue());
            }
            case "Pizza Gourmet" -> {
                String especialidad = cbEspecialidad.getValue();
                String borde = cbBorde.getValue();
                if (especialidad == null || borde == null) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Datos Gourmet incompletos", "Selecciona especialidad de autor y borde relleno.");
                    return null;
                }
                return new PizzaGourmet(codigo, cliente, tamano, masa, cantidad, especialidad, borde, chkSalsaEspecial.isSelected());
            }
            case "Combo Promocional" -> {
                String bebida = cbBebida.getValue();
                String acompanamiento = cbAcompanamiento.getValue();
                if (bebida == null || acompanamiento == null) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Datos Combo incompletos", "Selecciona bebida y acompañamiento.");
                    return null;
                }
                return new ComboPromocional(codigo, cliente, tamano, masa, cantidad, bebida, acompanamiento);
            }
            default -> {
                return null;
            }
        }
    }

    private void avanzarEstadoPedido() {
        PedidoPizza seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla para avanzar su estado.");
            return;
        }

        String siguienteEstado = switch (seleccionado.getEstado()) {
            case "Recibido" -> "En Horno";
            case "En Horno" -> "Listo";
            case "Listo" -> "Entregado";
            default -> null;
        };

        if (siguienteEstado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido finalizado", "Este pedido ya fue marcado como Entregado.");
            return;
        }

        try {
            if (pedidoRepository.actualizarEstado(seleccionado.getCodigo(), siguienteEstado)) {
                seleccionado.setEstado(siguienteEstado);
                tablaPedidos.refresh();
                mostrarComanda(seleccionado);
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar estado", e.getMessage());
        }
    }

    private void mostrarComanda(PedidoPizza pedido) {
        StringBuilder sb = new StringBuilder();
        sb.append("COMANDA #").append(pedido.getCodigo()).append(" [").append(pedido.getEstado().toUpperCase()).append("]\n");
        sb.append("Cliente: ").append(pedido.getCliente().getNombreCompleto())
                .append(" (").append(pedido.getCliente().getDireccionEntrega()).append(")\n");
        sb.append("Producto: ").append(pedido.getCantidad()).append("x ").append(pedido.getTipoPedido())
                .append(" | Tamaño: ").append(pedido.getTamano()).append(" | Masa: ").append(pedido.getTipoMasa()).append("\n");

        if (pedido instanceof PizzaClasica c) {
            sb.append("Detalle: Ingrediente ").append(c.getIngredientePrincipal())
                    .append(" | Queso Extra: ").append(c.getPorcionesQuesoExtra()).append(" porciones\n");
        } else if (pedido instanceof PizzaGourmet g) {
            sb.append("Detalle: Especialidad ").append(g.getEspecialidadAutor())
                    .append(" | Borde: ").append(g.getBordeRelleno())
                    .append(" | Salsa Especial: ").append(g.isSalsaEspecial() ? "Sí" : "No").append("\n");
        } else if (pedido instanceof ComboPromocional combo) {
            sb.append("Detalle: Bebida ").append(combo.getBebidaIncluida())
                    .append(" | Acompañamiento: ").append(combo.getAcompanamiento()).append("\n");
        }

        sb.append("Tiempo Estimado: ").append(pedido.calcularTiempoPreparacion()).append(" min")
                .append("  |  TOTAL: $").append(pedido.calcularPrecioTotal());

        txtComanda.setText(sb.toString());
    }

        //Limpia todas las cosas
    private void limpiarFormulario() {
        txtCodigo.clear();
        spCantidad.getValueFactory().setValue(1);
        cbTamano.getSelectionModel().clearSelection();
        cbMasa.getSelectionModel().clearSelection();
        cbTipoPedido.getSelectionModel().clearSelection();
        cbIngrediente.getSelectionModel().clearSelection();
        spQuesoExtra.getValueFactory().setValue(0);
        cbEspecialidad.getSelectionModel().clearSelection();
        cbBorde.getSelectionModel().clearSelection();
        chkSalsaEspecial.setSelected(false);
        cbBebida.getSelectionModel().clearSelection();
        cbAcompanamiento.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}