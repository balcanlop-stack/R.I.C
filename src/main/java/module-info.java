module com.ric.ric {

    // Dependencias JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;

    // Conexión con MySQL mediante JDBC
    requires transitive java.sql;
    requires mysql.connector.j;

    // Acceso de JavaFX a los controladores y modelos
    opens com.ric.ric to javafx.fxml;
    opens com.ric.ric.controller.login to javafx.fxml;
    opens com.ric.ric.controller.calificaciones to javafx.fxml;
    opens com.ric.ric.controller.profesor to javafx.fxml;
    opens com.ric.ric.model.profesor to javafx.base;

    // Paquetes principales
    exports com.ric.ric;
    exports com.ric.ric.database;
    exports com.ric.ric.controller.login;
    exports com.ric.ric.controller.calificaciones;
    exports com.ric.ric.controller.profesor;
    exports com.ric.ric.model.profesor;
    exports com.ric.ric.dao.profesor;
    exports com.ric.ric.service.profesor;
    opens com.ric.ric.dao.profesor to javafx.base;
}