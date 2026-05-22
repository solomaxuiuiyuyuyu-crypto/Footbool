package com.football.controller.card;

import com.football.controller.BaseController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class PlayerCardController extends BaseController {

    @FXML private VBox    card;
    @FXML private Label   lblJersey;
    @FXML private Label   lblName;
    @FXML private Label   lblPosition;
    @FXML private Label   lblType;
    @FXML private Label   lblGoals;
    @FXML private Label   lblAssists;
    @FXML private Label   lblMatches;

    private String playerId;
    private Consumer<String> onClickCallback;

    @FXML
    public void initialize() {
    }

    public void setData(String[] p, Consumer<String> onClickCb) {
        this.playerId        = p[0];
        this.onClickCallback = onClickCb;

        lblJersey.setText("#" + nvl(p[5], "?"));
        lblName.setText(nvl(p[2], "") + " " + nvl(p[3], ""));
        lblPosition.setText(nvl(p[4], "—"));
        lblGoals.setText(nvl(p[8], "0"));
        lblAssists.setText(nvl(p[9], "0"));
        lblMatches.setText(nvl(p[10], "0"));

        boolean official = "official".equals(p[7]);
        lblType.setText(official ? "Основной" : "Запасной");
        lblType.getStyleClass().clear();
        lblType.getStyleClass().add(official ? "official-badge" : "reserve-badge");
    }

    @FXML
    private void onCardClick() {
        if (onClickCallback != null && playerId != null)
            onClickCallback.accept(playerId);
    }

    private String nvl(String s, String def) {
        return (s == null || s.isBlank()) ? def : s;
    }
}
