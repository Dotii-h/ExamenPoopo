module cl.lamassa.lamassa {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.lamassa.lamassa to javafx.fxml;
    opens cl.lamassa.lamassa.Controller to javafx.fxml;
    opens cl.lamassa.lamassa.Clases to javafx.base;

    exports cl.lamassa.lamassa;
}