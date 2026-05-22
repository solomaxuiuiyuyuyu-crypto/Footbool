package com.football.controller.modal;

import com.football.controller.BaseController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class PlayerDetailController extends BaseController {

    @FXML private StackPane overlay;
    @FXML private Label     lblHeaderName;
    @FXML private Label     lblJersey;
    @FXML private Label     lblTypeBadge;
    @FXML private Label     lblNat;
    @FXML private Label     lblPosition;
    @FXML private Label     lblTeam;
    @FXML private Label     lblDob;
    @FXML private Label     lblValue;
    @FXML private Label     lblGoals;
    @FXML private Label     lblAssists;
    @FXML private Label     lblMatches;
    @FXML private Label     lblYellow;
    @FXML private Label     lblRed;

    private StackPane rootPane;

    public void setRootPane(StackPane rootPane) {
        this.rootPane = rootPane;
    }

    public void setData(String[] p, String teamName) {
        String fullName = nvl(p[2], "") + " " + nvl(p[3], "");
        lblHeaderName.setText("⭐  " + fullName.trim());
        lblJersey.setText("#" + nvl(p[5], "?"));
        lblNat.setText("🌍 " + nvl(p[6], "—"));

        boolean official = "official".equals(p[7]);
        lblTypeBadge.setText(official ? "Основной" : "Запасной");
        lblTypeBadge.getStyleClass().clear();
        lblTypeBadge.getStyleClass().add(official ? "official-badge" : "reserve-badge");

        lblPosition.setText(nvl(p[4], "—"));
        lblTeam.setText(teamName.isBlank() ? "Свободный агент" : teamName);
        lblDob.setText(nvl(p[11], "—"));

        String market = nvl(p[12], "");
        lblValue.setText(market.isBlank() ? "—" : "$" + market);

        lblGoals.setText(nvl(p[8],  "0"));
        lblAssists.setText(nvl(p[9],  "0"));
        lblMatches.setText(nvl(p[10], "0"));
        lblYellow.setText(nvl(p[13], "0"));
        lblRed.setText(nvl(p[14], "0"));
    }

    @FXML
    private void onClose() {
        close();
    }

    @FXML
    private void onOverlayClick(javafx.scene.input.MouseEvent e) {
        if (e.getTarget() == overlay) close();
    }

    private void close() {
        if (rootPane != null) rootPane.getChildren().remove(overlay);
    }

    private String nvl(String s, String def) {
        return (s == null || s.isBlank()) ? def : s;
    }
}
