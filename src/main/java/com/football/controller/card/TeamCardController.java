package com.football.controller.card;

import com.football.controller.BaseController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class TeamCardController extends BaseController {

    @FXML private VBox  card;
    @FXML private Label lblName;
    @FXML private Label lblCity;
    @FXML private Label lblStadium;
    @FXML private Label lblPlayers;

    private String teamId;
    private Consumer<String> onClickCallback;

    public void setData(String[] t, int playerCount, Consumer<String> onClickCb) {
        this.teamId          = t[0];
        this.onClickCallback = onClickCb;

        lblName.setText(nvl(t[1], "Команда"));
        lblCity.setText("📍 " + nvl(t[2], "—") + ", " + nvl(t[3], ""));
        lblStadium.setText("🏟  " + nvl(t[4], "—"));
        lblPlayers.setText(playerCount >= 0 ? String.valueOf(playerCount) : "—");
    }

    @FXML
    private void onCardClick() {
        if (onClickCallback != null && teamId != null)
            onClickCallback.accept(teamId);
    }

    private String nvl(String s, String def) {
        return (s == null || s.isBlank()) ? def : s;
    }
}
