module com.ric.ric {

    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires transitive java.sql;

    opens com.ric.ric to javafx.fxml;
    opens com.ric.ric.profesor.controller to javafx.fxml;
    opens com.ric.ric.profesor.model to javafx.base;

    opens com.ric.ric.controller to javafx.fxml;

    exports com.ric.ric;
    exports com.ric.ric.profesor.model;
    exports com.ric.ric.profesor.dao;
    exports com.ric.ric.profesor.service;
    exports com.ric.ric.controller;

}