module com.ric.ric {

    // Dependencias JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;

    // Conexión con MySQL
    requires transitive java.sql;
    requires mysql.connector.j;

    // Registro de errores técnicos
    requires java.logging;

    // Acceso de JavaFX a los controladores
    opens com.ric.ric to javafx.fxml;
    opens com.ric.ric.controller.login to javafx.fxml;
    opens com.ric.ric.controller.calificaciones to javafx.fxml;
    opens com.ric.ric.controller.profesor to javafx.fxml;
    opens com.ric.ric.controller.director to javafx.fxml;

    // Acceso de JavaFX a modelos
    opens com.ric.ric.model.profesor to javafx.base;
    opens com.ric.ric.model.calificaciones to javafx.base;
    opens com.ric.ric.model.director to javafx.base;

    // Paquetes principales
    exports com.ric.ric;
    exports com.ric.ric.database;

    exports com.ric.ric.controller.login;
    exports com.ric.ric.controller.calificaciones;
    exports com.ric.ric.controller.profesor;
    exports com.ric.ric.controller.director;

    exports com.ric.ric.model.profesor;
    exports com.ric.ric.model.calificaciones;
    exports com.ric.ric.model.director;

    exports com.ric.ric.dao.profesor;
    exports com.ric.ric.dao.calificaciones;
    exports com.ric.ric.dao.director;

    exports com.ric.ric.service.profesor;
    exports com.ric.ric.service.calificaciones;
    exports com.ric.ric.service.director;

    // Acceso de JavaFX a DAO utilizados por reflexión
    opens com.ric.ric.dao.profesor to javafx.base;
    opens com.ric.ric.dao.calificaciones to javafx.base;
    opens com.ric.ric.dao.director to javafx.base;
}