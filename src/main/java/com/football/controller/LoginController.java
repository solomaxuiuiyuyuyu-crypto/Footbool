package com.football.controller;

import com.football.App;
import com.football.config.Session;
import com.football.dao.AuthDao;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController extends BaseController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passField;
    @FXML private Label         msgLabel;
    @FXML private Button        loginBtn;

    @FXML
    protected void onLogin() {
        String email = emailField.getText().trim();
        String pass  = passField.getText();
        if (email.isEmpty() || pass.isEmpty()) { err(msgLabel,"Заполните все поля."); return; }
        if (!email.contains("@"))             { err(msgLabel,"Некорректный email."); return; }

        loginBtn.setDisable(true);
        info(msgLabel,"Выполняется вход…");

        new Thread(() -> {
            String error = AuthDao.get().signIn(email, pass);
            Platform.runLater(() -> {
                loginBtn.setDisable(false);
                if (error != null) {
                    err(msgLabel, error);
                } else {
                    try { App.showDashboard(Session.getRole()); }
                    catch (Exception e) { err(msgLabel, "Ошибка загрузки: " + e.getMessage()); }
                }
            });
        }).start();
    }

    @FXML
    protected void onGoRegister() {
        try { App.showRegister(); }
        catch (Exception e) { err(msgLabel, e.getMessage()); }
    }
}
