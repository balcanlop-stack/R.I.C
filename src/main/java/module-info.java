module com.ric.ric {

    // Dependencias JavaFX
    requires javafx.controls;
    requires javafx.fxml;

    // Conexión con MySQL mediante JDBC
    requires java.sql;
    requires mysql.connector.j;

    // Registro de errores técnicos
    requires java.logging;

    // Acceso de JavaFX a los controladores
    opens com.ric.ric to javafx.fxml;
    opens com.ric.ric.controller.login to javafx.fxml;
    opens com.ric.ric.controller.calificaciones to javafx.fxml;
    opens com.ric.ric.controller.director to javafx.fxml;

    // Paquetes principales
    exports com.ric.ric;
    exports com.ric.ric.controller.login;
    exports com.ric.ric.controller.calificaciones;
}