module cl.lamassa.lamassa {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.lamassa.lamassa to javafx.fxml;
    exports cl.lamassa.lamassa;
    exports cl.lamassa.lamassa.Conexion;
    exports cl.lamassa.lamassa.Controller;
    opens cl.lamassa.lamassa.Controller to javafx.fxml;
}