package com.football.controller.modal;

import com.football.controller.BaseController;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.input.MouseEvent;

import java.util.List;
import java.util.function.Consumer;

public class TeamDetailController extends BaseController {

    @FXML private StackPane overlay;
    @FXML private Label     lblHeaderName;
    @FXML private Label     lblCity;
    @FXML private Label     lblCountry;
    @FXML private Label     lblStadium;
    @FXML private Label     lblTotalPlayers;
    @FXML private Label     lblOfficialPlayers;
    @FXML private Label     lblReservePlayers;
    @FXML private VBox      officialSection;
    @FXML private VBox      reserveSection;

    private StackPane        rootPane;
    private Consumer<String> onPlayerClick;

    public void setRootPane(StackPane rootPane) {
        this.rootPane = rootPane;
    }
    public void setOnPlayerClick(Consumer<String> cb) {
        this.onPlayerClick = cb;
    }

    public void setData(String[] t, List<String[]> players) {
        lblHeaderName.setText(nvl(t[1], "Команда"));
        lblCity.setText(nvl(t[2], "—"));
        lblCountry.setText(nvl(t[3], "—"));
        lblStadium.setText(nvl(t[4], "—"));

        List<String[]> official = players.stream()
                .filter(p -> "official".equals(p[7])).toList();
        List<String[]> reserve  = players.stream()
                .filter(p -> !"official".equals(p[7])).toList();

        lblTotalPlayers.setText(String.valueOf(players.size()));
        lblOfficialPlayers.setText(String.valueOf(official.size()));
        lblReservePlayers.setText(String.valueOf(reserve.size()));

        buildSection(officialSection, official);
        buildSection(reserveSection, reserve);

        reserveSection.setVisible(!reserve.isEmpty());
        reserveSection.setManaged(!reserve.isEmpty());
    }

    private void buildSection(VBox section, List<String[]> players) {
        if (section.getChildren().size() > 1)
            section.getChildren().remove(1, section.getChildren().size());

        if (players.isEmpty()) {
            Label empty = new Label("Нет игроков");
            empty.getStyleClass().add("card-subtitle");
            section.getChildren().add(empty);
            return;
        }

        for (String[] p : players) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color:white;-fx-background-radius:8;" +
                         "-fx-padding:8 12 8 12;-fx-border-color:#F0F0F0;-fx-border-radius:8;");

            Label num = new Label("#" + nvl(p[5], "?"));
            num.getStyleClass().add("player-jersey");
            num.setPrefWidth(40);

            VBox nameBox = new VBox(2);
            Label name = new Label(nvl(p[2], "") + " " + nvl(p[3], ""));
            name.getStyleClass().add("card-team");
            Label pos = new Label(nvl(p[4], "—") + " · " + nvl(p[6], ""));
            pos.getStyleClass().add("card-subtitle");
            nameBox.getChildren().addAll(name, pos);
            HBox.setHgrow(nameBox, Priority.ALWAYS);

            Label stats = new Label("⚽" + nvl(p[8], "0") + "  🅰" + nvl(p[9], "0") + "  🎮" + nvl(p[10], "0"));
            stats.getStyleClass().add("card-subtitle");

            boolean isOfficial = "official".equals(p[7]);
            Label badge = new Label(isOfficial ? "Основной" : "Запасной");
            badge.getStyleClass().add(isOfficial ? "official-badge" : "reserve-badge");

            row.getChildren().addAll(num, nameBox, stats, badge);

            if (onPlayerClick != null) {
                final String pid = p[0];
                row.setStyle(row.getStyle() + "-fx-cursor:hand;");
                row.setOnMouseClicked(e -> onPlayerClick.accept(pid));
            }

            section.getChildren().add(row);
        }
    }

    @FXML
    private void onClose() { close(); }

    @FXML
    private void onOverlayClick(MouseEvent e) {
        if (e.getTarget() == overlay) close();
    }

    private void close() {
        if (rootPane != null) rootPane.getChildren().remove(overlay);
    }

    private String nvl(String s, String def) {
        return (s == null || s.isBlank()) ? def : s;
    }
}
