module com.fogoncito.examentransversal {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.sql;

    opens com.fogoncito.examentransversal to javafx.fxml;
    exports com.fogoncito.examentransversal;
    exports com.fogoncito.examentransversal.repository;
    exports com.fogoncito.examentransversal.controller;
    opens com.fogoncito.examentransversal.controller to javafx.fxml;
}