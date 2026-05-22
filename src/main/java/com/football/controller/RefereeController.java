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

import java.util.List;

public class RefereeController extends BaseController {

    @FXML private Label userLabel;
    @FXML private Button btnMatches, btnTeams, btnPlayers, btnStandings, btnStats, btnProfile;
    @FXML private VBox secMatches, secTeams, secPlayers, secStandings, secStats, secProfile;
    @FXML private StackPane rootPane;

    @FXML private FlowPane matchesPane;
    @FXML private TextField tfMLid, tfMHome, tfMAway, tfMDate, tfMVenue;
    @FXML private Label lblMMsg, lblScoreMsg;
    @FXML private TextField tfMHG, tfMAG;
    @FXML private ComboBox<String> cbMatchStatus;

    private String selMatchId;
    private String selMatchHome, selMatchAway;

    @FXML private FlowPane teamsPane;
    @FXML private Label lblTeamsMsg;

    @FXML private TableView<Row> playersTable;
    @FXML private TableColumn<Row,String> tcPId, tcPTeam, tcPFirst, tcPLast, tcPPos, tcPJersey, tcPNat, tcPType;

    @FXML private TableView<Row> standingsTable;
    @FXML private TableColumn<Row,String> tcSPos, tcSTeam, tcSMP, tcSW, tcSD, tcSL, tcSGF, tcSGA, tcSGD, tcSPts;
    @FXML private TextField tfStandingsLid;
    @FXML private Label lblStandingsMsg;

    @FXML private TextField tfStatsTeamId;
    @FXML private Label lblStatsMsg;
    @FXML private VBox statsContent;

    @FXML private Label profileName, profileEmail, profileRoleBadge;
    @FXML private TextField tfFullName, tfPhone, tfNewEmail;
    @FXML private PasswordField pfNewPass, pfConfirmPass;
    @FXML private Label lblProfileMsg, lblEmailMsg, lblPassMsg;

    @FXML
    public void initialize() {
        userLabel.setText("  " + Session.getEmail() + "   |   Главный судья");

        if (cbMatchStatus != null)
            cbMatchStatus.getItems().addAll("scheduled", "cancelled");

        bind(tcPId,"c0"); bind(tcPTeam,"c1"); bind(tcPFirst,"c2"); bind(tcPLast,"c3");
        bind(tcPPos,"c4"); bind(tcPJersey,"c5"); bind(tcPNat,"c6"); bind(tcPType,"c7");

        bind(tcSPos,"c0"); bind(tcSTeam,"c1"); bind(tcSMP,"c2"); bind(tcSW,"c3");
        bind(tcSD,"c4");   bind(tcSL,"c5");    bind(tcSGF,"c6"); bind(tcSGA,"c7");
        bind(tcSGD,"c8");  bind(tcSPts,"c9");

        showSection(secMatches);
        setActive(btnMatches);
        loadMatches();
        loadAllPlayers();
    }

    @FXML protected void onNavMatches()   { showSection(secMatches);   setActive(btnMatches);   loadMatches(); }
    @FXML protected void onNavTeams()     { showSection(secTeams);     setActive(btnTeams);     loadTeams(); }
    @FXML protected void onNavPlayers()   { showSection(secPlayers);   setActive(btnPlayers);   loadAllPlayers(); }
    @FXML protected void onNavStandings() { showSection(secStandings); setActive(btnStandings); }
    @FXML protected void onNavStats()     { showSection(secStats);     setActive(btnStats); }
    @FXML protected void onNavProfile()   { showSection(secProfile);   setActive(btnProfile);   loadMyProfile(); }

    private void showSection(VBox sec) {
        for (VBox s : new VBox[]{secMatches, secTeams, secPlayers, secStandings, secStats, secProfile}) {
            s.setVisible(false); s.setManaged(false);
        }
        sec.setVisible(true); sec.setManaged(true);
    }

    private void setActive(Button btn) {
        for (Button b : new Button[]{btnMatches, btnTeams, btnPlayers, btnStandings, btnStats, btnProfile})
            b.getStyleClass().remove("nav-active");
        btn.getStyleClass().add("nav-active");
    }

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
            } catch (Exception e) {
                Platform.runLater(() -> err(lblMMsg, e.getMessage()));
            }
        }).start();
    }

    private VBox buildMatchCard(String[] r, List<String[]> teams) {
        VBox card = new VBox(8);
        card.getStyleClass().add("match-card");
        card.setPrefWidth(320);

        String status = nvl(r[5], "scheduled");
        Label lStatus = new Label(statusText(status));
        lStatus.getStyleClass().addAll("badge", "badge-" + status);

        String hn = findTeamName(teams, r[2]);
        String an = findTeamName(teams, r[3]);
        Label teamsLbl = new Label("  " + hn + "  —  " + an);
        teamsLbl.getStyleClass().add("card-team");
        teamsLbl.setWrapText(true);

        Label score = new Label("finished".equals(status) ? nvl(r[6], "0") + " : " + nvl(r[7], "0") : "VS");
        score.getStyleClass().add("card-score");
        score.setMaxWidth(Double.MAX_VALUE); score.setAlignment(Pos.CENTER);

        String dateStr = nvl(r[4], "");
        if (dateStr.length() > 10) dateStr = dateStr.substring(0, 16).replace("T", "  ");
        Label lDate = new Label("  " + dateStr + (nvl(r[9], "").isBlank() ? "" : "     " + r[9]));
        lDate.getStyleClass().add("card-date");

        Label lId = new Label("ID: " + r[0] + "  |  Лига: " + r[1]);
        lId.getStyleClass().add("card-id");

        card.getChildren().addAll(lStatus, teamsLbl, score, lDate, lId);

        if ("scheduled".equals(status)) {
            Button btnSel = new Button("  Зафиксировать результат");
            btnSel.getStyleClass().add("btn-sm");
            btnSel.setOnAction(e -> {
                selMatchId   = r[0];
                selMatchHome = hn;
                selMatchAway = an;
                if (tfMHG != null) tfMHG.clear();
                if (tfMAG != null) tfMAG.clear();
                ok(lblScoreMsg, "Выбран: " + hn + " vs " + an);
            });

            Button btnCancel = new Button("  Отменить матч");
            btnCancel.getStyleClass().addAll("btn-sm", "btn-danger");
            btnCancel.setOnAction(e -> cancelMatch(r[0], hn, an));

            HBox actRow = new HBox(8);
            actRow.getChildren().addAll(btnSel, btnCancel);
            card.getChildren().add(actRow);
        }

        if ("finished".equals(status)) {
            HBox editRow = new HBox(6); editRow.setAlignment(Pos.CENTER_LEFT);
            TextField hgEdit = new TextField(nvl(r[6], "0")); hgEdit.setPrefWidth(56); hgEdit.setMinHeight(30);
            TextField agEdit = new TextField(nvl(r[7], "0")); agEdit.setPrefWidth(56); agEdit.setMinHeight(30);
            Button btnEdit = new Button("✏ Изменить счёт"); btnEdit.getStyleClass().add("btn-sm");
            Label editMsg = new Label(); editMsg.getStyleClass().add("msg-label");
            btnEdit.setOnAction(e -> {
                try {
                    int hg2 = Integer.parseInt(hgEdit.getText().trim());
                    int ag2 = Integer.parseInt(agEdit.getText().trim());
                    if (hg2 < 0 || ag2 < 0) throw new NumberFormatException();
                    String scoreStr = hg2 + " : " + ag2;
                    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                    confirm.setTitle("Изменить счёт"); confirm.setHeaderText(null);
                    confirm.setContentText("Изменить счёт " + hn + " " + scoreStr + " " + an + "?");
                    confirm.showAndWait().ifPresent(btn -> {
                        if (btn == ButtonType.OK) {
                            String mid = r[0];
                            async(() -> {
                                MatchDao.get().finishMatch(mid, String.valueOf(hg2), String.valueOf(ag2));
                                Platform.runLater(() -> { okAuto(lblMMsg, "✓ Счёт обновлён."); loadMatches(); });
                            }, lblMMsg);
                        }
                    });
                } catch (NumberFormatException ex) { editMsg.setText("Некорректный счёт"); }
            });
            editRow.getChildren().addAll(hgEdit, new Label(":"), agEdit, btnEdit, editMsg);
            card.getChildren().add(editRow);
            card.setOnMouseClicked(e -> showMatchDetail(r, teams));
        }

        return card;
    }

    private void cancelMatch(String matchId, String home, String away) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Отменить матч");
        confirm.setHeaderText(null);
        confirm.setContentText("Отменить матч " + home + " vs " + away + "?");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                async(() -> {
                    MatchDao.get().cancelMatch(matchId);
                    Platform.runLater(() -> { okAuto(lblMMsg, "✓ Матч отменён."); loadMatches(); });
                }, lblMMsg);
            }
        });
    }

    @FXML protected void onAddMatch() {
        if (tfMLid == null || tfMLid.getText().isBlank()
                || tfMHome == null || tfMHome.getText().isBlank()
                || tfMAway == null || tfMAway.getText().isBlank()) {
            err(lblMMsg, "Лига, хозяева и гости обязательны.");
            return;
        }
        String li = tfMLid.getText().trim();
        String hi = tfMHome.getText().trim();
        String ai = tfMAway.getText().trim();
        String rawDate = tfMDate  != null ? tfMDate.getText().trim()  : "";
        String venue   = tfMVenue != null ? tfMVenue.getText().trim() : "";
        async(() -> {
            String lid = LeagueDao.get().resolveId(li);
            if (lid == null) { Platform.runLater(() -> err(lblMMsg, "Лига «" + li + "» не найдена.")); return; }
            String homeId = TeamDao.get().resolveId(hi);
            if (homeId == null) { Platform.runLater(() -> err(lblMMsg, "Команда хозяев «" + hi + "» не найдена.")); return; }
            String awayId = TeamDao.get().resolveId(ai);
            if (awayId == null) { Platform.runLater(() -> err(lblMMsg, "Команда гостей «" + ai + "» не найдена.")); return; }
            if (homeId.equals(awayId)) { Platform.runLater(() -> err(lblMMsg, "Хозяева и гости не могут быть одной командой.")); return; }
            MatchDao.get().insert(lid, homeId, awayId, parseMatchDate(rawDate), venue);
            Platform.runLater(() -> {
                okAuto(lblMMsg, "✓ Матч запланирован.");
                clearMatchForm();
                loadMatches();
            });
        }, lblMMsg);
    }

    private String parseMatchDate(String raw) {
        if (raw == null || raw.isBlank()) return "";
        raw = raw.trim();
        if (raw.contains("T") || raw.matches("\\d{4}-.*")) return raw;
        try {
            String[] parts = raw.split("[\\s]+", 2);
            String[] d = parts[0].split("\\.");
            String year = d[2].length() == 2 ? "20" + d[2] : d[2];
            return String.format("%s-%02d-%02dT%s:00+03:00",
                    year, Integer.parseInt(d[1]), Integer.parseInt(d[0]),
                    parts.length > 1 ? parts[1] : "00:00");
        } catch (Exception e) { return raw; }
    }

    @FXML protected void onFinishMatch() {
        if (selMatchId == null) { err(lblScoreMsg, "Выберите матч."); return; }
        if (tfMHG == null || tfMAG == null || tfMHG.getText().isBlank() || tfMAG.getText().isBlank()) {
            err(lblScoreMsg, "Введите счёт."); return;
        }
        try {
            int hg = Integer.parseInt(tfMHG.getText().trim());
            int ag = Integer.parseInt(tfMAG.getText().trim());
            if (hg < 0 || ag < 0) throw new NumberFormatException();

            String home     = selMatchHome;
            String away     = selMatchAway;
            String scoreStr = hg + " : " + ag;

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Подтвердить результат");
            confirm.setHeaderText(null);
            confirm.setContentText("Зафиксировать счёт " + home + " " + scoreStr + " " + away + "?");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.OK) {
                    final String mid = selMatchId;
                    async(() -> {
                        MatchDao.get().finishMatch(mid, String.valueOf(hg), String.valueOf(ag));
                        Platform.runLater(() -> {
                            okAuto(lblScoreMsg, "✓ Результат зафиксирован: " + home + " " + scoreStr + " " + away);
                            selMatchId   = null;
                            selMatchHome = null;
                            selMatchAway = null;
                            tfMHG.clear(); tfMAG.clear();
                            loadMatches();
                        });
                    }, lblScoreMsg);
                }
            });
        } catch (NumberFormatException e) {
            err(lblScoreMsg, "Счёт должен быть целым числом >= 0.");
        }
    }

    private void showMatchDetail(String[] r, List<String[]> teams) {
        String hn = findTeamName(teams, r[2]);
        String an = findTeamName(teams, r[3]);

        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setAlignment(Pos.CENTER);

        VBox box = new VBox(0);
        box.getStyleClass().add("modal-box");
        box.setPrefWidth(480); box.setMaxWidth(480);

        HBox header = buildModalHeader("  " + hn + " vs " + an, overlay);

        VBox body = new VBox(14);
        body.getStyleClass().add("modal-body");

        VBox scoreBox = new VBox(6);
        scoreBox.setAlignment(Pos.CENTER);
        scoreBox.getStyleClass().add("detail-section");
        Label lStatus = new Label(statusText(r[5]));
        lStatus.getStyleClass().addAll("badge", "badge-" + r[5]);
        Label scoreLabel = new Label(nvl(r[6], "0") + "  :  " + nvl(r[7], "0"));
        scoreLabel.getStyleClass().add("card-score");
        scoreBox.getChildren().addAll(lStatus, scoreLabel);

        VBox details = new VBox(6);
        details.getStyleClass().add("detail-section");
        addDetail(details, "  Дата",
                r[4].length() > 10 ? r[4].substring(0, 16).replace("T", " ") : r[4]);
        if (!nvl(r[9], "").isBlank()) addDetail(details, "  Стадион", r[9]);
        if (!nvl(r[8], "").isBlank()) addDetail(details, "  Зрители", r[8]);
        addDetail(details, "  Лига ID", r[1]);

        body.getChildren().addAll(scoreBox, details);
        box.getChildren().addAll(header, body);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget() == overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private void clearMatchForm() {
        if (tfMLid  != null) tfMLid.clear();
        if (tfMHome != null) tfMHome.clear();
        if (tfMAway != null) tfMAway.clear();
        if (tfMDate != null) tfMDate.clear();
        if (tfMVenue != null) tfMVenue.clear();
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
            } catch (Exception e) {
                Platform.runLater(() -> err(lblTeamsMsg, e.getMessage()));
            }
        }).start();
    }

    private VBox buildTeamCard(String[] r) {
        VBox card = new VBox(8);
        card.getStyleClass().add("team-card");
        card.setPrefWidth(230); card.setAlignment(Pos.CENTER);

        Label avatar  = new Label(""); avatar.getStyleClass().add("team-avatar");
        Label name    = new Label(r[1]); name.getStyleClass().add("team-name"); name.setWrapText(true);
        Label city    = new Label("  " + nvl(r[2], "") + ", " + nvl(r[3], ""));
        city.getStyleClass().add("card-subtitle");
        Label stadium = new Label("   " + nvl(r[4], "—"));
        stadium.getStyleClass().add("card-subtitle");

        Button btnStats = new Button("  Статистика");
        btnStats.getStyleClass().add("btn-sm");
        btnStats.setOnAction(e -> loadTeamStats(r[0], r[1]));

        card.getChildren().addAll(avatar, name, city, stadium, btnStats);
        return card;
    }

    @FXML protected void onLoadTeamStats() {
        if (tfStatsTeamId == null || tfStatsTeamId.getText().isBlank()) {
            err(lblStatsMsg, "Введите название или ID команды."); return;
        }
        String input = tfStatsTeamId.getText().trim();
        async(() -> {
            String resolvedId = TeamDao.get().resolveId(input);
            if (resolvedId == null) {
                Platform.runLater(() -> err(lblStatsMsg, "Команда «" + input + "» не найдена."));
                return;
            }
            Platform.runLater(() -> loadTeamStats(resolvedId, null));
        }, lblStatsMsg);
    }

    private void loadTeamStats(String teamId, String teamNameHint) {
        showSection(secStats); setActive(btnStats);
        new Thread(() -> {
            try {
                String[] team = TeamDao.get().getById(teamId);
                if (team == null) {
                    Platform.runLater(() -> err(lblStatsMsg, "Команда не найдена."));
                    return;
                }
                List<String[]> allMatches = MatchDao.get().getAll();
                List<String[]> players    = PlayerDao.get().getByTeam(teamId);

                int played = 0, wins = 0, draws = 0, losses = 0, gf = 0, ga = 0;
                String[] lastMatch = null;
                for (String[] m : allMatches) {
                    if (!"finished".equals(m[5])) continue;
                    boolean isHome = teamId.equals(m[2]);
                    boolean isAway = teamId.equals(m[3]);
                    if (!isHome && !isAway) continue;
                    played++;
                    int hg = parseI(m[6]), ag = parseI(m[7]);
                    int myGoals    = isHome ? hg : ag;
                    int theirGoals = isHome ? ag : hg;
                    gf += myGoals; ga += theirGoals;
                    if (myGoals > theirGoals) wins++;
                    else if (myGoals == theirGoals) draws++;
                    else losses++;
                    lastMatch = m;
                }

                final int fp = played, fw = wins, fd = draws, fl = losses, fgf = gf, fga = ga;
                final String[] fLast = lastMatch;
                final String[] fTeam = team;
                final List<String[]> fPlayers    = players;
                final List<String[]> fAllMatches = allMatches;

                Platform.runLater(() -> buildStatsUI(fTeam, fp, fw, fd, fl, fgf, fga, fLast, fPlayers, fAllMatches));
            } catch (Exception e) {
                Platform.runLater(() -> err(lblStatsMsg, e.getMessage()));
            }
        }).start();
    }

    private void buildStatsUI(String[] team, int played, int wins, int draws, int losses,
                              int gf, int ga, String[] lastMatch,
                              List<String[]> players, List<String[]> allMatches) {
        if (statsContent == null) return;
        statsContent.getChildren().clear();
        if (lblStatsMsg != null) lblStatsMsg.setText("");

        HBox teamHeader = new HBox(12); teamHeader.setAlignment(Pos.CENTER_LEFT);
        Label teamAvatar = new Label(""); teamAvatar.getStyleClass().add("team-avatar");
        VBox teamInfo = new VBox(2);
        Label teamName = new Label(team[1]); teamName.getStyleClass().add("section-title");
        Label teamCity = new Label("  " + nvl(team[2], "") + ", " + nvl(team[3], "") + "    " + nvl(team[4], "—"));
        teamCity.getStyleClass().add("card-subtitle");
        teamInfo.getChildren().addAll(teamName, teamCity);
        teamHeader.getChildren().addAll(teamAvatar, teamInfo);

        HBox statsRow = new HBox(12); statsRow.setAlignment(Pos.CENTER);
        statsRow.getChildren().addAll(
                buildBigStat("", "Матчи",     String.valueOf(played)),
                buildBigStat("", "Победы",    String.valueOf(wins)),
                buildBigStat("", "Ничьи",     String.valueOf(draws)),
                buildBigStat("", "Поражения", String.valueOf(losses)),
                buildBigStat("", "Голы",      gf + ":" + ga),
                buildBigStat("", "Очки",      String.valueOf(wins * 3 + draws))
        );

        double winPct = played > 0 ? (wins * 100.0 / played) : 0;
        Label winRate = new Label(String.format("  Процент побед: %.1f%%  |  Разница голов: %+d", winPct, gf - ga));
        winRate.getStyleClass().add("section-desc");

        VBox lastMatchBox = new VBox(8);
        lastMatchBox.getStyleClass().add("detail-section");
        Label lastTitle = new Label("  Последний сыгранный матч");
        lastTitle.getStyleClass().add("subsection-title");
        lastMatchBox.getChildren().add(lastTitle);
        if (lastMatch != null) {
            boolean isHome = team[0].equals(lastMatch[2]);
            String opp     = isHome ? lastMatch[3] : lastMatch[2];
            int mg = isHome ? parseI(lastMatch[6]) : parseI(lastMatch[7]);
            int og = isHome ? parseI(lastMatch[7]) : parseI(lastMatch[6]);
            String result = mg > og ? "Победа" : (mg == og ? "Ничья" : "Поражение");
            String resultEmoji = mg > og ? "" : (mg == og ? "" : "");

            HBox lmRow = new HBox(12); lmRow.setAlignment(Pos.CENTER_LEFT);
            Label lmResult = new Label(resultEmoji + " " + result); lmResult.getStyleClass().add("card-team");
            Label lmScore  = new Label(mg + " : " + og); lmScore.getStyleClass().add("card-score");
            lmScore.setStyle("-fx-font-size:22px;");
            Label lmDate = new Label("vs ID " + opp + "    "
                    + lastMatch[4].substring(0, Math.min(10, lastMatch[4].length())));
            lmDate.getStyleClass().add("card-subtitle");
            VBox lmInfo = new VBox(4, lmResult, lmDate);
            HBox.setHgrow(lmInfo, Priority.ALWAYS);
            lmRow.getChildren().addAll(lmInfo, lmScore);
            lastMatchBox.getChildren().add(lmRow);
        } else {
            lastMatchBox.getChildren().add(new Label("Нет сыгранных матчей"));
        }

        VBox nextMatchBox = new VBox(8);
        nextMatchBox.getStyleClass().add("detail-section");
        Label nextTitle = new Label("  Ближайшие матчи");
        nextTitle.getStyleClass().add("subsection-title");
        nextMatchBox.getChildren().add(nextTitle);
        List<String[]> upcoming = allMatches.stream()
                .filter(m -> "scheduled".equals(m[5]) && (team[0].equals(m[2]) || team[0].equals(m[3])))
                .limit(3).toList();
        if (upcoming.isEmpty()) {
            nextMatchBox.getChildren().add(new Label("Нет запланированных матчей"));
        } else {
            for (String[] m : upcoming) {
                boolean ih = team[0].equals(m[2]);
                String venue = nvl(m[9], "");
                Label lm = new Label("  " + m[4].substring(0, Math.min(10, m[4].length()))
                        + (ih ? "  vs ID " + m[3] : "  @ ID " + m[2])
                        + (venue.isBlank() ? "" : "    " + venue));
                lm.getStyleClass().add("card-subtitle");
                nextMatchBox.getChildren().add(lm);
            }
        }

        VBox squadBox = new VBox(8);
        squadBox.getStyleClass().add("detail-section");
        Label squadTitle = new Label("  Состав (" + players.size() + " игроков)");
        squadTitle.getStyleClass().add("subsection-title");
        squadBox.getChildren().add(squadTitle);

        List<String[]> topScorers = players.stream()
                .filter(p -> parseI(p[8]) > 0)
                .sorted((a, b) -> parseI(b[8]) - parseI(a[8]))
                .limit(3).toList();
        if (!topScorers.isEmpty()) {
            Label topTitle = new Label("  Топ бомбардиры:");
            topTitle.getStyleClass().add("section-desc");
            squadBox.getChildren().add(topTitle);
            for (String[] p : topScorers) {
                Label pl = new Label("    " + p[2] + " " + p[3] + " — " + p[8] + " голов");
                pl.getStyleClass().add("card-subtitle");
                squadBox.getChildren().add(pl);
            }
        }

        statsContent.getChildren().addAll(teamHeader, statsRow, winRate, lastMatchBox, nextMatchBox, squadBox);
    }

    private VBox buildBigStat(String emoji, String label, String value) {
        VBox s = new VBox(4); s.getStyleClass().add("stat-box"); s.setAlignment(Pos.CENTER);
        s.setPrefWidth(100); s.setMinHeight(70);
        Label v = new Label(value); v.getStyleClass().add("stat-num");
        Label l = new Label(emoji + " " + label); l.getStyleClass().add("stat-label");
        s.getChildren().addAll(v, l);
        return s;
    }

    private void loadAllPlayers() {
        new Thread(() -> {
            try {
                List<String[]> rows = PlayerDao.get().getAll();
                ObservableList<Row> list = FXCollections.observableArrayList();
                for (String[] r : rows)
                    list.add(new Row(r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7]));
                Platform.runLater(() -> { if (playersTable != null) playersTable.setItems(list); });
            } catch (Exception e) {
                Platform.runLater(() -> err(null, e.getMessage()));
            }
        }).start();
    }

    @FXML protected void onLoadStandings() {
        if (tfStandingsLid == null || tfStandingsLid.getText().isBlank()) {
            err(lblStandingsMsg, "Введите название или ID лиги."); return;
        }
        String input = tfStandingsLid.getText().trim();
        async(() -> {
            List<String[]> rows = LeagueDao.get().getStandingsByName(input);
            ObservableList<Row> list = FXCollections.observableArrayList();
            for (String[] r : rows)
                list.add(new Row(r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8], r[9]));
            Platform.runLater(() -> { if (standingsTable != null) standingsTable.setItems(list); });
        }, lblStandingsMsg);
    }

    private void loadMyProfile() {
        async(() -> {
            String[] p = ProfileDao.get().getMyProfile();
            Platform.runLater(() -> {
                if (p == null) return;
                String name = nvl(p[2], "").isBlank() ? p[1].split("@")[0] : p[2];
                if (profileName      != null) profileName.setText(name);
                if (profileEmail     != null) profileEmail.setText(p[1]);
                if (profileRoleBadge != null) profileRoleBadge.setText("  Главный судья");
                if (tfFullName       != null) tfFullName.setText(nvl(p[2], ""));
                if (tfPhone          != null) tfPhone.setText(nvl(p[5], ""));
            });
        }, lblProfileMsg);
    }

    @FXML protected void onSaveProfile() {
        async(() -> {
            ProfileDao.get().updateProfile(
                    tfFullName != null ? tfFullName.getText() : "",
                    tfPhone    != null ? tfPhone.getText()    : "");
            Platform.runLater(() -> { okAuto(lblProfileMsg, "✓ Данные сохранены."); loadMyProfile(); });
        }, lblProfileMsg);
    }

    @FXML protected void onChangeEmail() {
        if (tfNewEmail == null || tfNewEmail.getText().isBlank()) { err(lblEmailMsg, "Введите email."); return; }
        async(() -> {
            String er = ProfileDao.get().updateEmail(tfNewEmail.getText().trim());
            Platform.runLater(() -> {
                if (er == null) okAuto(lblEmailMsg, "✓ Email изменён."); else err(lblEmailMsg, er);
            });
        }, lblEmailMsg);
    }

    @FXML protected void onChangePassword() {
        if (pfNewPass == null || pfNewPass.getText().isBlank()) { err(lblPassMsg, "Введите пароль."); return; }
        if (!pfNewPass.getText().equals(pfConfirmPass != null ? pfConfirmPass.getText() : "")) {
            err(lblPassMsg, "Пароли не совпадают."); return;
        }
        if (pfNewPass.getText().length() < 6) { err(lblPassMsg, "Минимум 6 символов."); return; }
        async(() -> {
            String er = ProfileDao.get().updatePassword(pfNewPass.getText());
            Platform.runLater(() -> {
                if (er == null) {
                    okAuto(lblPassMsg, "✓ Пароль изменён.");
                    pfNewPass.clear();
                    if (pfConfirmPass != null) pfConfirmPass.clear();
                } else {
                    err(lblPassMsg, er);
                }
            });
        }, lblPassMsg);
    }

    @FXML protected void onRefresh() { loadMatches(); }

    @FXML protected void onLogout() {
        AuthDao.get().signOut();
        try { App.showLogin(); } catch (Exception e) { e.printStackTrace(); }
    }

    private HBox buildModalHeader(String titleText, StackPane overlay) {
        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(titleText); title.getStyleClass().add("modal-header-title");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button close = new Button("✕"); close.getStyleClass().add("modal-close-btn");
        close.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, sp, close);
        return header;
    }

    private void addDetail(VBox c, String l, String v) {
        HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(l); lbl.getStyleClass().add("detail-label"); lbl.setMinWidth(120);
        Label val = new Label(nvl(v, "—")); val.getStyleClass().add("detail-value");
        row.getChildren().addAll(lbl, val);
        c.getChildren().add(row);
    }

    private String statusText(String s) {
        return switch (s) {
            case "finished"  -> "  Завершён";
            case "scheduled" -> "  Запланирован";
            case "cancelled" -> "  Отменён";
            default -> s;
        };
    }

    private String nvl(String s, String def) { return (s == null || s.isBlank()) ? def : s; }

    private int parseI(String s) {
        try { return Integer.parseInt(s == null ? "0" : s.trim()); } catch (Exception e) { return 0; }
    }

    private String findTeamName(List<String[]> teams, String id) {
        if (id == null || id.isBlank()) return "—";
        return teams.stream().filter(t -> id.equals(t[0])).map(t -> t[1]).findFirst().orElse("Команда " + id);
    }

    private void bind(TableColumn<Row, String> col, String prop) {
        if (col != null) col.setCellValueFactory(new PropertyValueFactory<>(prop));
    }
}