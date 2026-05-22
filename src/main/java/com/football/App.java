package com.football;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        showLogin();
        stage.setTitle("⚽ Football League Manager");
        stage.setMinWidth(460);
        stage.setMinHeight(560);
        stage.centerOnScreen();
        stage.show();
    }

    public static void showLogin() throws Exception {
        load("login", false, 480, 600);
    }

    public static void showRegister() throws Exception {
        load("register", false, 480, 680);
    }

    public static void showDashboard(String role) throws Exception {
        String fxml = switch (role) {
            case "admin"    -> "admin";
            case "coach"    -> "coach";
            case "referee"  -> "referee";
            default -> "client";
        };
        load(fxml, true, 1280, 820);
    }

    private static void load(String name, boolean resizable, double w, double h) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/football/fxml/" + name + ".fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(App.class.getResource("/com/football/css/app.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setResizable(resizable);
        if (!resizable) {
            primaryStage.setWidth(w);
            primaryStage.setHeight(h);
        } else {
            primaryStage.setMinWidth(1100);
            primaryStage.setMinHeight(700);
            primaryStage.setWidth(w);
            primaryStage.setHeight(h);
        }
        primaryStage.centerOnScreen();
    }

    public static Stage getStage() { return primaryStage; }
    public static void main(String[] args) { launch(args); }
}
