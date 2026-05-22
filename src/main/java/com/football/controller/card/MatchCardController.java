package com.football.controller.card;

import com.football.controller.BaseController;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class MatchCardController extends BaseController {

    @FXML private VBox  card;
    @FXML private Label lblStatus;
    @FXML private Label lblLeague;
    @FXML private Label lblTeams;
    @FXML private Label lblScore;
    @FXML private Label lblDate;
    @FXML private Label lblVenue;
    @FXML private Label lblId;

    private String matchId;
    private Consumer<String> onClickCallback;

    public void setData(String[] r, String homeTeam, String awayTeam, Consumer<String> onClickCb) {
        this.matchId         = r[0];
        this.onClickCallback = onClickCb;

        String status = nvl(r[5], "scheduled");
        lblStatus.setText(statusText(status));
        lblStatus.getStyleClass().clear();
        lblStatus.getStyleClass().addAll("badge", "badge-" + status);

        lblLeague.setText("Лига: " + nvl(r[1], "—"));

        String hn = homeTeam != null ? homeTeam : "Команда " + r[2];
        String an = awayTeam != null ? awayTeam : "Команда " + r[3];
        lblTeams.setText(hn + "  —  " + an);

        if ("finished".equals(status)) {
            lblScore.setText(nvl(r[6], "0") + " : " + nvl(r[7], "0"));
        } else {
            lblScore.setText("VS");
        }

        String dateRaw = nvl(r[4], "");
        String dateStr = dateRaw.length() > 10
                ? dateRaw.substring(0, 16).replace("T", "  ")
                : dateRaw;
        lblDate.setText("📅  " + dateStr);

        String venue = nvl(r[9], "");
        lblVenue.setText(venue.isBlank() ? "" : "🏟  " + venue);

        lblId.setText("ID: " + r[0]);
    }

    @FXML
    private void onCardClick() {
        if (onClickCallback != null && matchId != null)
            onClickCallback.accept(matchId);
    }

    private String statusText(String s) {
        return switch (s) {
            case "finished"  -> "✅  Завершён";
            case "scheduled" -> "🕐  Запланирован";
            case "cancelled" -> "❌  Отменён";
            default          -> s;
        };
    }

    private String nvl(String s, String def) {
        return (s == null || s.isBlank()) ? def : s;
    }
}
