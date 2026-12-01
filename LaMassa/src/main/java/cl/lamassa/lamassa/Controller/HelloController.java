package cl.lamassa.lamassa.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class HelloController {

    @FXML
    private Label lblTitulo;

    @FXML
    private Button btnAccion;

    @FXML
    private Label lblEstado;

    @FXML
    private void onBtnAccionClick() {
        lblEstado.setText("Boton presionado");
    }
}