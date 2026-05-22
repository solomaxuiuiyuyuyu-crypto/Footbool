package com.football.controller;

import com.football.App;
import com.football.dao.AuthDao;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController extends BaseController {

    @FXML private TextField     nameField;
    @FXML private TextField     emailField;
    @FXML private PasswordField passField;
    @FXML private PasswordField confirmField;
    @FXML private Label         msgLabel;
    @FXML private Button        regBtn;

    @FXML
    protected void onRegister() {
        String email   = emailField.getText().trim();
        String pass    = passField.getText();
        String confirm = confirmField.getText();

        if (email.isEmpty()||pass.isEmpty()) { err(msgLabel,"Заполните все поля."); return; }
        if (!email.contains("@"))    { err(msgLabel,"Некорректный email."); return; }
        if (!pass.equals(confirm))   { err(msgLabel,"Пароли не совпадают."); return; }
        if (pass.length() < 6)       { err(msgLabel,"Пароль минимум 6 символов."); return; }

        String name = (nameField != null && !nameField.getText().trim().isEmpty())
                ? nameField.getText().trim()
                : email.split("@")[0];

        regBtn.setDisable(true);
        info(msgLabel,"Регистрация…");

        new Thread(() -> {
            String error = AuthDao.get().signUp(email, pass, name);
            Platform.runLater(() -> {
                regBtn.setDisable(false);
                if (error != null) {
                    err(msgLabel, error);
                } else {
                    ok(msgLabel, "✓ Аккаунт создан! Перенаправление…");
                    new Thread(() -> {
                        try { Thread.sleep(1800); }
                        catch (InterruptedException ignored) {}
                        Platform.runLater(() -> {
                            try { App.showLogin(); }
                            catch (Exception e) { err(msgLabel, e.getMessage()); }
                        });
                    }).start();
                }
            });
        }).start();
    }

    @FXML
    protected void onBack() {
        try { App.showLogin(); }
        catch (Exception e) { err(msgLabel, e.getMessage()); }
    }
}
