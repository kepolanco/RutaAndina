module cl.duoc.rutaandina {
    requires javafx.controls;
    requires javafx.fxml;

    // Permite utilizar JDBC (Connection, PreparedStatement, ResultSet)
    requires java.sql;

    // Permisos para JavaFX
    opens cl.duoc.rutaandina to javafx.fxml;
    opens cl.duoc.rutaandina.controller to javafx.fxml;
    opens cl.duoc.rutaandina.model to javafx.base;
    exports cl.duoc.rutaandina;
}
