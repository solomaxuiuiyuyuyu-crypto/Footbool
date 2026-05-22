module com.football {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires java.logging;

    opens com.football to javafx.fxml;
    opens com.football.controller to javafx.fxml;

    exports com.football;
    exports com.football.controller;
    exports com.football.dao;
    exports com.football.config;
    exports com.football.util;
}
