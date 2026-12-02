package cl.lamassa.lamassa.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.io.IOException;

public class ControladorPrio {

    @FXML private StackPane contenedorCentral;
    @FXML private VBox panelBienvenida;
    @FXML public void mostrarInicio() {
        contenedorCentral.getChildren().setAll(panelBienvenida);
    }

    @FXML public void mostrarPedidos() {
        cargarVista("pedidos-view.fxml");
    }

    @FXML public void mostrarClientes() {
        cargarVista("clientes-view.fxml");
    }



    private void cargarVista(String nombreFxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/lamassa/lamassa/" + nombreFxml));
            Parent vista = loader.load();
            contenedorCentral.getChildren().setAll(vista);
        } catch (IOException e) {
            System.err.println("Error al cargar la vista: " + nombreFxml);
            e.printStackTrace();
        }
    }
}


// Aqui simplemente ordené algunas cosas nada más
