package com.football.controller.modal;

import com.football.controller.BaseController;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class MatchDetailController extends BaseController {

    @FXML private StackPane overlay;
    @FXML private Label     lblHeaderTitle;
    @FXML private Label     lblStatus;
    @FXML private Label     lblScore;
    @FXML private Label     lblHomeTeam;
    @FXML private Label     lblAwayTeam;
    @FXML private Label     lblDate;
    @FXML private Label     lblVenue;
    @FXML private Label     lblAttendance;
    @FXML private Label     lblLeague;
    @FXML private VBox      homeRosterBox;
    @FXML private VBox      awayRosterBox;
    @FXML private Label     lblHomeRosterTitle;
    @FXML private Label     lblAwayRosterTitle;

    private StackPane rootPane;

    public void setRootPane(StackPane rootPane) {
        this.rootPane = rootPane;
    }

    public void setData(String[] m,
                        String[] homeTeam, String[] awayTeam,
                        List<String[]> homePlayers, List<String[]> awayPlayers) {

        String hn = homeTeam != null ? homeTeam[1] : "Команда " + m[2];
        String an = awayTeam != null ? awayTeam[1] : "Команда " + m[3];

        lblHeaderTitle.setText(hn + "  vs  " + an);
        lblHomeTeam.setText(hn);
        lblAwayTeam.setText(an);

        String status = nvl(m[5], "scheduled");
        lblStatus.setText(statusText(status));
        lblStatus.getStyleClass().clear();
        lblStatus.getStyleClass().addAll("badge", "badge-" + status);

        if ("finished".equals(status)) {
            lblScore.setText(nvl(m[6], "0") + "  :  " + nvl(m[7], "0"));
        } else {
            lblScore.setText("Матч не сыгран");
        }

        String dateRaw = nvl(m[4], "");
        lblDate.setText(dateRaw.length() > 10
                ? dateRaw.substring(0, 16).replace("T", " ") : dateRaw);
        lblVenue.setText(nvl(m[9], "—"));
        lblAttendance.setText(nvl(m[8], "—"));
        lblLeague.setText("ID " + m[1]);

        lblHomeRosterTitle.setText("⚽ " + hn);
        lblAwayRosterTitle.setText("⚽ " + an);
        fillRoster(homeRosterBox, homePlayers, 1);
        fillRoster(awayRosterBox, awayPlayers, 1);
    }

    private void fillRoster(VBox box, List<String[]> players, int insertFrom) {
        if (box.getChildren().size() > insertFrom)
            box.getChildren().remove(insertFrom, box.getChildren().size());

        if (players == null || players.isEmpty()) {
            Label empty = new Label("Нет данных");
            empty.getStyleClass().add("card-subtitle");
            box.getChildren().add(empty);
            return;
        }

        for (String[] p : players) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);

            Label num = new Label("#" + nvl(p[5], "?"));
            num.getStyleClass().add("player-jersey");
            num.setPrefWidth(36);

            Label name = new Label(nvl(p[2], "") + " " + nvl(p[3], ""));
            name.getStyleClass().add("card-team");
            HBox.setHgrow(name, Priority.ALWAYS);

            Label pos = new Label(nvl(p[4], ""));
            pos.getStyleClass().add("card-subtitle");

            row.getChildren().addAll(num, name, pos);
            box.getChildren().add(row);
        }
    }

    @FXML
    private void onClose() { close(); }

    @FXML
    private void onOverlayClick(javafx.scene.input.MouseEvent e) {
        if (e.getTarget() == overlay) close();
    }

    private void close() {
        if (rootPane != null) rootPane.getChildren().remove(overlay);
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
