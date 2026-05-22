package com.football.controller;

import javafx.application.Platform;
import javafx.scene.control.Label;

public abstract class BaseController {

    protected interface Task { void run() throws Exception; }

    protected void async(Task task, Label errLabel) {
        new Thread(() -> {
            try { task.run(); }
            catch (Exception e) {
                String msg = e.getMessage();
                if (msg != null) {
                    String m = com.football.util.Json.get(msg, "message");
                    if (m != null) msg = m;
                    else {
                        m = com.football.util.Json.get(msg, "error_description");
                        if (m != null) msg = m;
                    }
                }
                final String finalMsg = msg != null ? msg : "Неизвестная ошибка";
                Platform.runLater(() -> err(errLabel, finalMsg));
            }
        }).start();
    }

    protected void ok(Label l, String msg) {
        if (l == null) return;
        l.setText(msg);
        l.setStyle("-fx-text-fill:#27ae60;");
    }

    protected void okAuto(Label l, String msg) {
        if (l == null) return;
        Platform.runLater(() -> {
            l.setText(msg);
            l.setStyle("-fx-text-fill:#27ae60;");
        });
        new Thread(() -> {
            try { Thread.sleep(4500); } catch (InterruptedException ignored) {}
            Platform.runLater(() -> { if (msg.equals(l.getText())) l.setText(""); });
        }).start();
    }

    protected void err(Label l, String msg) {
        if (l == null) return;
        l.setText(msg);
        l.setStyle("-fx-text-fill:#e74c3c;");
    }

    protected void info(Label l, String msg) {
        if (l == null) return;
        l.setText(msg);
        l.setStyle("-fx-text-fill:#7f8c8d;");
    }
}
