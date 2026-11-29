module com.relief {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires javafx.web; 
    requires json.simple;
    requires junit;

    opens com.controllers to javafx.fxml;
    opens com.relief to javafx.fxml;
    opens com.movement to javafx.fxml;
    exports com.relief;
    exports com.controllers;
    exports com.model;
    exports com.movement;
}
