package cl.lamassa.lamassa.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

//Controlador principal este deriva a los otros ojo  no mezclar OJO PIOJO

public class ControladorPrio {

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