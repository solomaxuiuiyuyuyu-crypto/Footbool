package com.football.controller;

import com.football.App;
import com.football.config.Session;
import com.football.dao.*;
import javafx.application.Platform;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.Collections;
import java.util.List;

public class ClientController extends BaseController {

    @FXML private Label userLabel;
    @FXML private Button btnMatches, btnTeams, btnPlayers, btnLeagues, btnStandings, btnProfile;
    @FXML private VBox secMatches, secTeams, secPlayers, secLeagues, secStandings, secProfile;
    @FXML private StackPane rootPane;

    @FXML private FlowPane matchesPane;

    @FXML private FlowPane teamsPane;

    @FXML private TableView<Row> playersTable;
    @FXML private TableColumn<Row,String> tcPId,tcPTeam,tcPFirst,tcPLast,tcPPos,tcPJersey,tcPNat,tcPType;

    @FXML private TableView<Row> leaguesTable;
    @FXML private TableColumn<Row,String> tcLId,tcLName,tcLSeason,tcLCountry,tcLStart,tcLEnd;

    @FXML private TableView<Row> standingsTable;
    @FXML private TableColumn<Row,String> tcSPos,tcSTeam,tcSMP,tcSW,tcSD,tcSL,tcSGF,tcSGA,tcSGD,tcSPts;
    @FXML private TextField tfStandingsLid;
    @FXML private Label lblStandingsMsg;

    @FXML private Label profileName, profileEmail, profileRoleBadge;
    @FXML private TextField tfFullName, tfPhone, tfNewEmail;
    @FXML private VBox      secBecomeCoach;
    @FXML private TextField tfNewTeamName, tfNewTeamCity, tfNewTeamCountry, tfNewTeamStadium;
    @FXML private Label     lblBecomeCoachMsg;
    @FXML private PasswordField pfNewPass, pfConfirmPass;
    @FXML private Label lblProfileMsg, lblEmailMsg, lblPassMsg;

    @FXML
    public void initialize() {
        userLabel.setText("👤  " + Session.getEmail() + "   |   Пользователь");
        bind(tcPId,"c0"); bind(tcPTeam,"c1"); bind(tcPFirst,"c2"); bind(tcPLast,"c3");
        bind(tcPPos,"c4"); bind(tcPJersey,"c5"); bind(tcPNat,"c6"); bind(tcPType,"c7");

        bind(tcLId,"c0"); bind(tcLName,"c1"); bind(tcLSeason,"c2");
        bind(tcLCountry,"c3"); bind(tcLStart,"c4"); bind(tcLEnd,"c5");

        bind(tcSPos,"c0"); bind(tcSTeam,"c1"); bind(tcSMP,"c2"); bind(tcSW,"c3");
        bind(tcSD,"c4"); bind(tcSL,"c5"); bind(tcSGF,"c6"); bind(tcSGA,"c7");
        bind(tcSGD,"c8"); bind(tcSPts,"c9");

        if (playersTable != null)
            playersTable.getSelectionModel().selectedItemProperty().addListener((o, old, n) -> {
                if (n != null) showPlayerDetail(n.c0());
            });

        showSection(secMatches); setActive(btnMatches);
        loadAll();
    }

    @FXML protected void onNavMatches()   { showSection(secMatches);   setActive(btnMatches); }
    @FXML protected void onNavTeams()     { showSection(secTeams);     setActive(btnTeams); }
    @FXML protected void onNavPlayers()   { showSection(secPlayers);   setActive(btnPlayers); }
    @FXML protected void onNavLeagues()   { showSection(secLeagues);   setActive(btnLeagues); }
    @FXML protected void onNavStandings() { showSection(secStandings); setActive(btnStandings); }
    @FXML protected void onNavProfile()   {
        showSection(secProfile); setActive(btnProfile); loadMyProfile();
    }

    private void showSection(VBox sec) {
        for (VBox s : new VBox[]{secMatches,secTeams,secPlayers,secLeagues,secStandings,secProfile})
        { s.setVisible(false); s.setManaged(false); }
        sec.setVisible(true); sec.setManaged(true);
    }
    private void setActive(Button btn) {
        for (Button b : new Button[]{btnMatches,btnTeams,btnPlayers,btnLeagues,btnStandings,btnProfile})
            b.getStyleClass().remove("nav-active");
        btn.getStyleClass().add("nav-active");
    }

    private void loadAll() { loadMatches(); loadTeams(); loadPlayers(); loadLeagues(); }

    private void loadMatches() {
        new Thread(() -> {
            try {
                List<String[]> rows  = MatchDao.get().getAll();
                List<String[]> teams = TeamDao.get().getAll();
                Platform.runLater(() -> {
                    if (matchesPane == null) return;
                    matchesPane.getChildren().clear();
                    for (String[] r : rows) matchesPane.getChildren().add(buildMatchCard(r, teams));
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private String findTeamName(List<String[]> teams, String id) {
        if (id == null || id.isBlank()) return "—";
        return teams.stream().filter(t -> id.equals(t[0])).map(t -> t[1]).findFirst().orElse("Команда " + id);
    }

    private VBox buildMatchCard(String[] r, List<String[]> teams) {
        VBox card = new VBox(8);
        card.getStyleClass().add("match-card");
        card.setPrefWidth(320);

        String status = r[5];
        Label lStatus = new Label(statusText(status));
        lStatus.getStyleClass().addAll("badge","badge-"+status);

        Label lLeague = new Label("Лига: " + r[1]);
        lLeague.getStyleClass().add("card-subtitle");

        HBox topRow = new HBox(); topRow.setAlignment(Pos.CENTER_LEFT);
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        topRow.getChildren().addAll(lStatus, sp, lLeague);

        String hn = findTeamName(teams, r[2]);
        String an = findTeamName(teams, r[3]);
        Label teamsLbl = new Label("⚽  " + hn + "  —  " + an);
        teamsLbl.getStyleClass().add("card-team");

        Label score = new Label("finished".equals(status) ? r[6] + " : " + r[7] : "VS");
        score.getStyleClass().add("card-score");
        score.setAlignment(Pos.CENTER);

        String dateStr = r[4].length() > 10 ? r[4].substring(0,16).replace("T","  ") : r[4];
        Label lDate = new Label("📅  " + dateStr + (r[9].isBlank() ? "" : "   🏟  "+r[9]));
        lDate.getStyleClass().add("card-date");

        card.getChildren().addAll(topRow, teamsLbl, score, lDate);
        card.setOnMouseClicked(e -> showMatchDetail(r[0]));
        return card;
    }

    private void showMatchDetail(String matchId) {
        new Thread(() -> {
            try {
                String[] m = MatchDao.get().getById(matchId);
                if (m == null) return;
                String[] ht = TeamDao.get().getById(m[2]);
                String[] at = TeamDao.get().getById(m[3]);
                List<String[]> hPlayers = PlayerDao.get().getByTeam(m[2]);
                List<String[]> aPlayers = PlayerDao.get().getByTeam(m[3]);
                Platform.runLater(() -> openMatchModal(m, ht, at, hPlayers, aPlayers));
            } catch (Exception ignored) {}
        }).start();
    }

    private void openMatchModal(String[] m, String[] ht, String[] at,
                                List<String[]> hPl, List<String[]> aPl) {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setAlignment(Pos.CENTER);

        VBox box = new VBox(0);
        box.getStyleClass().add("modal-box");
        box.setPrefWidth(620);
        box.setMaxWidth(620);

        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        String htName = ht != null ? ht[1] : "Команда "+m[2];
        String atName = at != null ? at[1] : "Команда "+m[3];
        Label title = new Label(htName + "  vs  " + atName);
        title.getStyleClass().add("modal-header-title");
        Region hSp = new Region(); HBox.setHgrow(hSp, Priority.ALWAYS);
        Button closeBtn = new Button("✕");
        closeBtn.getStyleClass().add("modal-close-btn");
        closeBtn.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, hSp, closeBtn);

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox body = new VBox(16);
        body.getStyleClass().add("modal-body");

        VBox scoreBox = new VBox(6);
        scoreBox.setAlignment(Pos.CENTER);
        scoreBox.getStyleClass().add("detail-section");
        Label statusLabel = new Label(statusText(m[5]));
        statusLabel.getStyleClass().addAll("badge","badge-"+m[5]);
        Label scoreLabel = new Label("finished".equals(m[5]) ? m[6] + "  :  " + m[7] : "Матч не сыгран");
        scoreLabel.getStyleClass().add("card-score");
        scoreBox.getChildren().addAll(statusLabel, scoreLabel);

        VBox details = new VBox(6);
        addDetail(details,"📅 Дата", m[4].length()>10 ? m[4].substring(0,16).replace("T"," ") : m[4]);
        if (!m[9].isBlank()) addDetail(details,"🏟 Стадион", m[9]);
        if (!m[8].isBlank()) addDetail(details,"👥 Зрители", m[8]);
        addDetail(details,"🏆 Лига ID", m[1]);

        HBox rosters = new HBox(14);
        rosters.getChildren().addAll(buildRosterBox(htName, hPl), buildRosterBox(atName, aPl));

        body.getChildren().addAll(scoreBox, details, rosters);
        scroll.setContent(body);

        box.getChildren().addAll(header, scroll);

        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget() == overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private VBox buildRosterBox(String teamName, List<String[]> players) {
        VBox box = new VBox(6);
        box.getStyleClass().add("detail-section");
        HBox.setHgrow(box, Priority.ALWAYS);
        Label title = new Label("⚽ " + teamName);
        title.getStyleClass().add("subsection-title");
        box.getChildren().add(title);
        if (players.isEmpty()) {
            box.getChildren().add(new Label("Нет данных"));
        } else {
            for (String[] p : players) {
                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);
                String jerseyNum = (p[5] == null || p[5].isBlank()) ? "?" : p[5];
                Label num = new Label("#" + jerseyNum);
                num.getStyleClass().add("player-jersey");
                num.setMinWidth(40);
                num.setPrefWidth(40);
                Label name = new Label(p[2] + " " + p[3]);
                name.getStyleClass().add("card-team");
                HBox.setHgrow(name, javafx.scene.layout.Priority.ALWAYS);
                Label pos = new Label(p[4] == null || p[4].isBlank() ? "—" : p[4]);
                pos.getStyleClass().add("card-subtitle");
                row.getChildren().addAll(num, name, pos);
                box.getChildren().add(row);
            }
        }
        return box;
    }

    private void loadTeams() {
        new Thread(() -> {
            try {
                List<String[]> rows = TeamDao.get().getAll();
                Platform.runLater(() -> {
                    if (teamsPane == null) return;
                    teamsPane.getChildren().clear();
                    for (String[] r : rows) teamsPane.getChildren().add(buildTeamCard(r));
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private VBox buildTeamCard(String[] r) {
        VBox card = new VBox(6);
        card.getStyleClass().add("team-card");
        card.setPrefWidth(240);
        card.setAlignment(Pos.CENTER);

        Label avatar = new Label("⚽");
        avatar.getStyleClass().add("team-avatar");
        Label name = new Label(r[1]);
        name.getStyleClass().add("team-name");
        name.setWrapText(true); name.setMaxWidth(200);
        Label city = new Label("📍 "+r[2]+", "+r[3]);
        city.getStyleClass().add("card-subtitle");
        Label stadium = new Label("🏟  "+r[4]);
        stadium.getStyleClass().add("card-subtitle");

        card.getChildren().addAll(avatar, name, city, stadium);
        card.setOnMouseClicked(e -> showTeamDetail(r[0]));
        return card;
    }

    private void showTeamDetail(String teamId) {
        new Thread(() -> {
            try {
                String[] t = TeamDao.get().getById(teamId);
                List<String[]> players = PlayerDao.get().getByTeam(teamId);
                Platform.runLater(() -> openTeamModal(t, players));
            } catch (Exception ignored) {}
        }).start();
    }

    private void openTeamModal(String[] t, List<String[]> players) {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setAlignment(Pos.CENTER);

        VBox box = new VBox(0);
        box.getStyleClass().add("modal-box");
        box.setPrefWidth(560);

        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("⚽  " + (t != null ? t[1] : "Команда"));
        title.getStyleClass().add("modal-header-title");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button close = new Button("✕");
        close.getStyleClass().add("modal-close-btn");
        close.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, sp, close);

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox body = new VBox(16);
        body.getStyleClass().add("modal-body");

        if (t != null) {
            VBox info = new VBox(6);
            info.getStyleClass().add("detail-section");
            addDetail(info,"🏙 Город", t[2]+", "+t[3]);
            addDetail(info,"🏟 Стадион", t[4]);
            body.getChildren().add(info);
        }

        List<String[]> official = players.stream().filter(p -> "official".equals(p[7])).toList();
        List<String[]> reserve  = players.stream().filter(p -> !"official".equals(p[7])).toList();

        body.getChildren().add(buildPlayerSection("Основной состав (" + official.size() + ")", official, true));
        if (!reserve.isEmpty())
            body.getChildren().add(buildPlayerSection("Запасные игроки (" + reserve.size() + ")", reserve, false));

        scroll.setContent(body);
        box.getChildren().addAll(header, scroll);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget() == overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private VBox buildPlayerSection(String sectionTitle, List<String[]> players, boolean official) {
        VBox sec = new VBox(8);
        Label secLabel = new Label(sectionTitle);
        secLabel.getStyleClass().add("subsection-title");
        sec.getChildren().add(secLabel);
        for (String[] p : players) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: white; -fx-background-radius: 8; -fx-padding: 8 12 8 12; -fx-border-color: #F0F0F0; -fx-border-radius: 8;");
            String jNum = (p[5] == null || p[5].isBlank()) ? "?" : p[5];
            Label num = new Label("#" + jNum);
            num.getStyleClass().add("player-jersey");
            num.setMinWidth(44);
            num.setPrefWidth(44);
            VBox nameBox = new VBox(2);
            Label name = new Label(p[2]+" "+p[3]);
            name.getStyleClass().add("card-team");
            Label pos = new Label(p[4]+" · "+p[6]);
            pos.getStyleClass().add("card-subtitle");
            nameBox.getChildren().addAll(name, pos);
            HBox.setHgrow(nameBox, Priority.ALWAYS);
            Label badge = new Label(official ? "Основной" : "Запасной");
            badge.getStyleClass().add(official ? "official-badge" : "reserve-badge");
            Label stats = new Label("⚽"+p[8]+"  🅰"+p[9]+"  🎮"+p[10]);
            stats.getStyleClass().add("card-subtitle");
            row.getChildren().addAll(num, nameBox, stats, badge);
            row.setOnMouseClicked(e -> showPlayerDetail(p[0]));
            sec.getChildren().add(row);
        }
        return sec;
    }

    private void loadPlayers() {
        new Thread(() -> {
            try {
                List<String[]> rows = PlayerDao.get().getAll();
                ObservableList<Row> list = FXCollections.observableArrayList();
                for (String[] r : rows)
                    list.add(new Row(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],r[8],r[9]));
                Platform.runLater(() -> { if (playersTable!=null) playersTable.setItems(list); });
            } catch (Exception ignored) {}
        }).start();
    }

    private void showPlayerDetail(String playerId) {
        new Thread(() -> {
            try {
                String[] p = PlayerDao.get().getById(playerId);
                if (p == null) return;
                String teamName = "";
                if (!p[1].isBlank()) {
                    String[] team = TeamDao.get().getById(p[1]);
                    if (team != null) teamName = team[1];
                }
                final String tn = teamName;
                Platform.runLater(() -> openPlayerModal(p, tn));
            } catch (Exception ignored) {}
        }).start();
    }

    private void openPlayerModal(String[] p, String teamName) {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setAlignment(Pos.CENTER);

        VBox box = new VBox(0);
        box.getStyleClass().add("modal-box");
        box.setPrefWidth(480);

        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("⭐  " + p[2] + " " + p[3]);
        title.getStyleClass().add("modal-header-title");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button close = new Button("✕");
        close.getStyleClass().add("modal-close-btn");
        close.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, sp, close);

        VBox body = new VBox(14);
        body.getStyleClass().add("modal-body");

        HBox topRow = new HBox(12);
        topRow.setAlignment(Pos.CENTER_LEFT);
        Label jersey = new Label("#" + (p[5] == null || p[5].isBlank() ? "?" : p[5]));
        jersey.getStyleClass().add("player-jersey");
        Label typeBadge = new Label("official".equals(p[7]) ? "Основной" : "Запасной");
        typeBadge.getStyleClass().add("official".equals(p[7]) ? "official-badge" : "reserve-badge");
        topRow.getChildren().addAll(jersey, typeBadge);

        VBox info = new VBox(6);
        info.getStyleClass().add("detail-section");
        addDetail(info,"🎯 Позиция",  p[4].isBlank() ? "—" : p[4]);
        addDetail(info,"🌍 Нац.",     p[6].isBlank() ? "—" : p[6]);
        if (!teamName.isBlank()) addDetail(info,"👥 Команда", teamName);
        if (!p[11].isBlank())   addDetail(info,"🎂 Дата рожд.", p[11]);

        HBox stats = new HBox(10);
        stats.setAlignment(Pos.CENTER);
        stats.getChildren().addAll(
                buildStat("⚽","Голы",       p[8]),
                buildStat("🅰","Передачи",   p[9]),
                buildStat("🎮","Матчи",      p[10]),
                buildStat("🟨","Жёлтые",    p[13]),
                buildStat("🟥","Красные",   p[14])
        );

        body.getChildren().addAll(topRow, info, stats);
        box.getChildren().addAll(header, body);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget() == overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private VBox buildStat(String emoji, String label, String value) {
        VBox s = new VBox(2);
        s.getStyleClass().add("stat-box");
        s.setAlignment(Pos.CENTER);
        Label v = new Label(value.isBlank() ? "0" : value);
        v.getStyleClass().add("stat-num");
        Label l = new Label(emoji+" "+label);
        l.getStyleClass().add("stat-label");
        s.getChildren().addAll(v, l);
        return s;
    }

    private void loadLeagues() {
        new Thread(() -> {
            try {
                List<String[]> rows = LeagueDao.get().getAll();
                ObservableList<Row> list = FXCollections.observableArrayList();
                for (String[] r : rows) list.add(new Row(r[0],r[1],r[2],r[3],r[4],r[5]));
                Platform.runLater(() -> { if (leaguesTable!=null) leaguesTable.setItems(list); });
            } catch (Exception ignored) {}
        }).start();
    }

    @FXML protected void onLoadStandings() {
        if (tfStandingsLid==null||tfStandingsLid.getText().isBlank()) {
            err(lblStandingsMsg,"Введите название или ID лиги."); return;
        }
        String input = tfStandingsLid.getText().trim();
        async(() -> {
            List<String[]> rows = LeagueDao.get().getStandingsByName(input);
            ObservableList<Row> list = FXCollections.observableArrayList();
            for (String[] r : rows) list.add(new Row(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],r[8],r[9]));
            Platform.runLater(() -> standingsTable.setItems(list));
        }, lblStandingsMsg);
    }

    private void loadMyProfile() {
        async(() -> {
            String[] p = ProfileDao.get().getMyProfile();
            Platform.runLater(() -> {
                if (p == null) return;
                String name = p[2].isBlank() ? p[1].split("@")[0] : p[2];
                profileName.setText(name);
                profileEmail.setText(p[1]);
                profileRoleBadge.setText(roleRu(p[3]));
                if (tfFullName!=null) tfFullName.setText(p[2]);
                if (tfPhone!=null)    tfPhone.setText(p[4]);
                boolean isClient = "client".equals(p[3]) || "user".equals(p[3]);
                if (secBecomeCoach != null) {
                    secBecomeCoach.setVisible(isClient);
                    secBecomeCoach.setManaged(isClient);
                }
            });
        }, lblProfileMsg);
    }

    @FXML protected void onSaveProfile() {
        if (tfFullName==null) return;
        async(() -> {
            ProfileDao.get().updateProfile(tfFullName.getText(), tfPhone!=null?tfPhone.getText():"");
            Platform.runLater(() -> { okAuto(lblProfileMsg, "✓ Данные сохранены."); loadMyProfile(); });
        }, lblProfileMsg);
    }

    @FXML protected void onChangeEmail() {
        if (tfNewEmail==null||tfNewEmail.getText().isBlank()) { err(lblEmailMsg,"Введите email."); return; }
        if (!tfNewEmail.getText().contains("@")) { err(lblEmailMsg,"Некорректный email."); return; }
        async(() -> {
            String err = ProfileDao.get().updateEmail(tfNewEmail.getText().trim());
            Platform.runLater(() -> {
                if (err==null) okAuto(lblEmailMsg, "✓ Email изменён. Проверьте почту.");
                else this.err(lblEmailMsg, err);
            });
        }, lblEmailMsg);
    }

    @FXML protected void onChangePassword() {
        if (pfNewPass==null||pfNewPass.getText().isBlank()) { err(lblPassMsg,"Введите пароль."); return; }
        if (!pfNewPass.getText().equals(pfConfirmPass!=null?pfConfirmPass.getText():"")) {
            err(lblPassMsg,"Пароли не совпадают."); return;
        }
        if (pfNewPass.getText().length() < 6) { err(lblPassMsg,"Минимум 6 символов."); return; }
        async(() -> {
            String err = ProfileDao.get().updatePassword(pfNewPass.getText());
            Platform.runLater(() -> {
                if (err==null) { okAuto(lblPassMsg, "✓ Пароль изменён."); pfNewPass.clear(); if(pfConfirmPass!=null)pfConfirmPass.clear(); }
                else this.err(lblPassMsg, err);
            });
        }, lblPassMsg);
    }

    @FXML protected void onBecomeCoach() {
        if (tfNewTeamName == null || tfNewTeamName.getText().isBlank()) {
            err(lblBecomeCoachMsg, "Введите название команды."); return;
        }
        String name    = tfNewTeamName.getText().trim();
        String city    = tfNewTeamCity    != null ? tfNewTeamCity.getText().trim()    : "";
        String country = tfNewTeamCountry != null ? tfNewTeamCountry.getText().trim() : "";
        String stadium = tfNewTeamStadium != null ? tfNewTeamStadium.getText().trim() : "";
        info(lblBecomeCoachMsg, "Создаём команду…");
        new Thread(() -> {
            try {
                TeamDao.get().insert(name, city, country, stadium);

                List<String[]> all = TeamDao.get().getAll();
                String newTeamId = all.stream()
                        .filter(t -> name.equals(t[1])).findFirst()
                        .map(t -> t[0]).orElse(null);
                if (newTeamId == null) throw new Exception("Не удалось найти созданную команду.");

                ProfileDao.get().assignTeam(newTeamId);

                ProfileDao.get().changeRole(Session.getUserId(), "coach");
                Platform.runLater(() -> {
                    okAuto(lblBecomeCoachMsg, "✓ Команда «" + name + "» создана! Перезайдите для смены панели.");
                    if (tfNewTeamName    != null) tfNewTeamName.clear();
                    if (tfNewTeamCity    != null) tfNewTeamCity.clear();
                    if (tfNewTeamCountry != null) tfNewTeamCountry.clear();
                    if (tfNewTeamStadium != null) tfNewTeamStadium.clear();
                    if (secBecomeCoach != null) {
                        secBecomeCoach.setVisible(false);
                        secBecomeCoach.setManaged(false);
                    }
                    showReloginAlert();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> err(lblBecomeCoachMsg, "Ошибка: " + e.getMessage()));
            }
        }).start();
    }

    private void showReloginAlert() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Роль изменена");
        alert.setHeaderText("Вы стали тренером! 🏆");
        alert.setContentText("Выйдите и войдите снова, чтобы открылась панель тренера.");
        alert.showAndWait();
    }

    @FXML protected void onRefresh() { loadAll(); }
    @FXML protected void onLogout() {
        AuthDao.get().signOut();
        try { App.showLogin(); } catch (Exception e) { e.printStackTrace(); }
    }

    private void addDetail(VBox container, String label, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        Label l = new Label(label);
        l.getStyleClass().add("detail-label");
        Label v = new Label(value.isBlank() ? "—" : value);
        v.getStyleClass().add("detail-value");
        row.getChildren().addAll(l, v);
        container.getChildren().add(row);
    }

    private String statusText(String s) {
        return switch (s) {
            case "finished"  -> "✅  Завершён";
            case "scheduled" -> "🕐  Запланирован";
            case "cancelled" -> "❌  Отменён";
            default -> s;
        };
    }
    private String roleRu(String r) {
        return switch (r) {
            case "admin" -> "Администратор";
            case "coach" -> "Тренер";
            default      -> "Пользователь";
        };
    }
    private void bind(TableColumn<Row,String> col, String prop) {
        if (col!=null) col.setCellValueFactory(new PropertyValueFactory<>(prop));
    }
}