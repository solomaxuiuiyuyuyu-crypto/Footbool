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

public class AdminController extends BaseController {

    @FXML private Label userLabel;
    @FXML private Button btnTeams, btnPlayers, btnLeagues, btnMatches, btnStandings, btnUsers, btnProfile;
    @FXML private VBox secTeams, secPlayers, secLeagues, secMatches, secStandings, secUsers, secProfile;
    @FXML private StackPane rootPane;

    @FXML private FlowPane teamsPane;
    @FXML private TextField tfTName, tfTCity, tfTCountry, tfTStadium;
    @FXML private Label lblTMsg;
    private String selTeamId;

    @FXML private TableView<Row> playersTable;
    @FXML private TableColumn<Row,String> tcPId, tcPTeam, tcPFirst, tcPLast, tcPPos, tcPJersey, tcPNat, tcPType;
    @FXML private TextField tfPTeam, tfPFirst, tfPLast, tfPJersey, tfPNat;
    @FXML private ComboBox<String> cbPType, cbPPos;
    @FXML private Label lblPMsg, lblTransferMsg;
    @FXML private TextField tfTransferPid, tfTransferTid;
    private String selPlayerId;

    @FXML private TableView<Row> leaguesTable;
    @FXML private TableColumn<Row,String> tcLId, tcLName, tcLSeason, tcLCountry, tcLStart, tcLEnd;
    @FXML private TextField tfLName, tfLSeason, tfLCountry, tfLStart, tfLEnd;
    @FXML private Label lblLMsg;
    private String selLeagueId;

    @FXML private FlowPane matchesPane;
    @FXML private TextField tfMLid, tfMHome, tfMAway, tfMDate, tfMVenue;
    @FXML private Label lblMMsg;

    @FXML private TableView<Row> standingsTable;
    @FXML private TableColumn<Row,String> tcSPos, tcSTeam, tcSMP, tcSW, tcSD, tcSL, tcSGF, tcSGA, tcSGD, tcSPts;
    @FXML private TextField tfStandingsLid;

    @FXML private TableView<Row> usersTable;
    @FXML private TableColumn<Row,String> tcUName, tcUEmail, tcURole, tcUStatus;
    @FXML private Label lblUMsg;

    @FXML private Label profileName, profileEmail, profileRoleBadge;
    @FXML private TextField tfFullName, tfPhone, tfNewEmail;
    @FXML private PasswordField pfNewPass, pfConfirmPass;
    @FXML private Label lblProfileMsg, lblEmailMsg, lblPassMsg;

    private boolean usersActionColumnSetup = false;

    @FXML
    public void initialize() {
        userLabel.setText("🛡️  " + Session.getEmail() + "   |   Администратор");

        bind(tcPId,"c0"); bind(tcPTeam,"c1"); bind(tcPFirst,"c2"); bind(tcPLast,"c3");
        bind(tcPPos,"c4"); bind(tcPJersey,"c5"); bind(tcPNat,"c6"); bind(tcPType,"c7");
        if (playersTable != null) playersTable.getSelectionModel().selectedItemProperty().addListener((o,old,n) -> {
            if (n != null) {
                selPlayerId = n.c0();
                set(tfPTeam,n.c1()); set(tfPFirst,n.c2()); set(tfPLast,n.c3());
                if (cbPPos!=null) cbPPos.setValue(n.c4());
                set(tfPJersey,n.c5()); set(tfPNat,n.c6());
                if (cbPType!=null) cbPType.setValue("Основной".equals(n.c7()) ? "official" : "reserve");
                showPlayerDetail(n.c0());
            }
        });

        bind(tcLId,"c0"); bind(tcLName,"c1"); bind(tcLSeason,"c2");
        bind(tcLCountry,"c3"); bind(tcLStart,"c4"); bind(tcLEnd,"c5");
        if (leaguesTable != null) leaguesTable.getSelectionModel().selectedItemProperty().addListener((o,old,n) -> {
            if (n != null) {
                selLeagueId = n.c0();
                set(tfLName,n.c1()); set(tfLSeason,n.c2()); set(tfLCountry,n.c3());
                set(tfLStart,n.c4()); set(tfLEnd,n.c5());
            }
        });

        bind(tcSPos,"c0"); bind(tcSTeam,"c1"); bind(tcSMP,"c2"); bind(tcSW,"c3");
        bind(tcSD,"c4"); bind(tcSL,"c5"); bind(tcSGF,"c6"); bind(tcSGA,"c7");
        bind(tcSGD,"c8"); bind(tcSPts,"c9");

        bind(tcUName,"c0"); bind(tcUEmail,"c1"); bind(tcURole,"c2"); bind(tcUStatus,"c3");

        if (cbPType != null) cbPType.getItems().addAll("official","reserve");
        if (cbPPos  != null) cbPPos.getItems().addAll("Вратарь","Защитник","Полузащитник","Нападающий");

        showSection(secTeams); setActive(btnTeams);
        loadAll();
    }

    @FXML protected void onNavTeams()     { showSection(secTeams);     setActive(btnTeams); }
    @FXML protected void onNavPlayers()   { showSection(secPlayers);   setActive(btnPlayers); }
    @FXML protected void onNavLeagues()   { showSection(secLeagues);   setActive(btnLeagues); }
    @FXML protected void onNavMatches()   { showSection(secMatches);   setActive(btnMatches); }
    @FXML protected void onNavStandings() { showSection(secStandings); setActive(btnStandings); }
    @FXML protected void onNavUsers()     { showSection(secUsers);     setActive(btnUsers); }
    @FXML protected void onNavProfile()   { showSection(secProfile);   setActive(btnProfile); loadMyProfile(); }

    private void showSection(VBox sec) {
        for (VBox s : new VBox[]{secTeams,secPlayers,secLeagues,secMatches,secStandings,secUsers,secProfile})
            { s.setVisible(false); s.setManaged(false); }
        sec.setVisible(true); sec.setManaged(true);
    }
    private void setActive(Button btn) {
        for (Button b : new Button[]{btnTeams,btnPlayers,btnLeagues,btnMatches,btnStandings,btnUsers,btnProfile})
            b.getStyleClass().remove("nav-active");
        btn.getStyleClass().add("nav-active");
    }

    private void loadAll() { loadTeams(); loadPlayers(); loadLeagues(); loadMatches(); loadUsers(); }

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
        VBox card = new VBox(8);
        card.getStyleClass().add("team-card");
        card.setPrefWidth(230);
        card.setAlignment(Pos.CENTER);

        Label avatar = new Label("⚽"); avatar.getStyleClass().add("team-avatar");
        Label name = new Label(r[1]); name.getStyleClass().add("team-name"); name.setWrapText(true); name.setMaxWidth(200);
        Label city = new Label("📍 " + r[2] + ", " + r[3]); city.getStyleClass().add("card-subtitle");
        Label stadium = new Label("🏟  " + r[4]); stadium.getStyleClass().add("card-subtitle");

        Button btnEdit = new Button("✏ Редактировать"); btnEdit.getStyleClass().add("btn-sm");
        btnEdit.setOnAction(e -> {
            selTeamId = r[0];
            set(tfTName,r[1]); set(tfTCity,r[2]); set(tfTCountry,r[3]); set(tfTStadium,r[4]);
            okAuto(lblTMsg,"Данные загружены — отредактируйте и сохраните.");
        });

        card.getChildren().addAll(avatar, name, city, stadium, btnEdit);
        card.setOnMouseClicked(e -> { if (e.getTarget() == card || e.getTarget() == avatar || e.getTarget() == name) showTeamDetail(r[0]); });
        return card;
    }

    @FXML protected void onUpdateTeam() {
        if (selTeamId==null) { err(lblTMsg,"Выберите команду (нажмите Редактировать)."); return; }
        async(() -> {
            TeamDao.get().update(selTeamId,tfTName.getText(),tfTCity.getText(),tfTCountry.getText(),tfTStadium.getText());
            Platform.runLater(() -> { okAuto(lblTMsg,"✓ Обновлено."); loadTeams(); });
        }, lblTMsg);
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
        VBox box = new VBox(0); box.getStyleClass().add("modal-box"); box.setPrefWidth(560); box.setMaxWidth(560);
        HBox header = buildModalHeader("⚽  " + (t!=null?t[1]:"Команда"), overlay, box);
        ScrollPane scroll = buildScrollPane();
        VBox body = new VBox(16); body.getStyleClass().add("modal-body");
        if (t != null) {
            VBox info = new VBox(6); info.getStyleClass().add("detail-section");
            addDetail(info,"🏙 Город", t[2]+", "+t[3]);
            addDetail(info,"🏟 Стадион", t[4]);
            body.getChildren().add(info);
        }
        List<String[]> official = players.stream().filter(p -> "official".equals(p[7])).toList();
        List<String[]> reserve  = players.stream().filter(p -> !"official".equals(p[7])).toList();
        if (!official.isEmpty()) body.getChildren().add(buildPlayerSection("🏅 Основной состав (" + official.size() + ")", official));
        if (!reserve.isEmpty())  body.getChildren().add(buildPlayerSection("🔄 Запасные (" + reserve.size() + ")", reserve));
        if (official.isEmpty() && reserve.isEmpty()) {
            Label e = new Label("Нет игроков в этой команде"); e.getStyleClass().add("section-desc"); body.getChildren().add(e);
        }
        scroll.setContent(body);
        box.getChildren().addAll(header, scroll);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget()==overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private VBox buildPlayerSection(String title, List<String[]> players) {
        VBox sec = new VBox(8);
        Label lbl = new Label(title); lbl.getStyleClass().add("subsection-title"); sec.getChildren().add(lbl);
        for (String[] p : players) {
            HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color:white;-fx-background-radius:8;-fx-padding:8 12;-fx-border-color:#F0F0F0;-fx-border-radius:8;-fx-cursor:hand;");
            Label num = new Label("#"+p[5]); num.getStyleClass().add("player-jersey"); num.setPrefWidth(40);
            VBox nb = new VBox(2);
            Label nm = new Label(p[2]+" "+p[3]); nm.getStyleClass().add("card-team");
            Label ps = new Label(posRu(p[4])+" · "+p[6]); ps.getStyleClass().add("card-subtitle");
            nb.getChildren().addAll(nm, ps); HBox.setHgrow(nb, Priority.ALWAYS);
            Label stats = new Label("⚽"+p[8]+"  🅰"+p[9]+"  🎮"+p[10]); stats.getStyleClass().add("card-subtitle");
            Label badge = new Label("official".equals(p[7])?"Основной":"Запасной");
            badge.getStyleClass().add("official".equals(p[7])?"official-badge":"reserve-badge");
            row.getChildren().addAll(num, nb, stats, badge);
            row.setOnMouseClicked(e -> showPlayerDetail(p[0]));
            sec.getChildren().add(row);
        }
        return sec;
    }

    private void loadPlayers() {
        async(() -> {
            List<String[]> rows = PlayerDao.get().getAll();
            ObservableList<Row> list = FXCollections.observableArrayList();
            for (String[] r : rows) {
                String typeRu = "official".equals(r[7]) ? "Основной" : "reserve".equals(r[7]) ? "Резервный" : r[7];
                list.add(new Row(r[0],r[1],r[2],r[3],posRu(r[4]),r[5],r[6],typeRu,r[8],r[9]));
            }
            Platform.runLater(() -> { if (playersTable!=null) playersTable.setItems(list); });
        }, lblPMsg);
    }

    @FXML protected void onAddPlayer() {
        if (tfPFirst==null||tfPFirst.getText().isBlank()||tfPLast.getText().isBlank()) { err(lblPMsg,"Имя и фамилия обязательны."); return; }
        String pos    = cbPPos!=null&&cbPPos.getValue()!=null ? cbPPos.getValue() : "";
        String tName  = tfPTeam!=null ? tfPTeam.getText().trim() : "";
        String jersey = tfPJersey!=null ? tfPJersey.getText().trim() : "";
        String nat    = tfPNat!=null ? tfPNat.getText().trim() : "";
        async(() -> {
            String teamId = null;
            if (!tName.isBlank()) {
                teamId = TeamDao.get().resolveId(tName);
                if (teamId == null) { Platform.runLater(() -> err(lblPMsg,"Команда «"+tName+"» не найдена.")); return; }
            }
            if (teamId != null && !jersey.isBlank() && PlayerDao.get().isJerseyTaken(teamId, jersey, null)) {
                Platform.runLater(() -> err(lblPMsg,"Номер #"+jersey+" уже занят в этой команде.")); return;
            }
            PlayerDao.get().insert(teamId!=null?teamId:"",tfPFirst.getText(),tfPLast.getText(),pos,jersey,nat,"official");
            Platform.runLater(() -> { okAuto(lblPMsg,"✓ Игрок добавлен."); loadPlayers(); });
        }, lblPMsg);
    }

    @FXML protected void onUpdatePlayer() {
        if (selPlayerId==null) { err(lblPMsg,"Выберите строку."); return; }
        String pos    = cbPPos!=null&&cbPPos.getValue()!=null ? cbPPos.getValue() : "";
        String type   = cbPType!=null&&cbPType.getValue()!=null ? cbPType.getValue() : "official";
        String jersey = tfPJersey!=null ? tfPJersey.getText().trim() : "";
        async(() -> {
            String[] cur = PlayerDao.get().getById(selPlayerId);
            if (cur != null && !cur[1].isBlank() && !jersey.isBlank() && PlayerDao.get().isJerseyTaken(cur[1], jersey, selPlayerId)) {
                Platform.runLater(() -> err(lblPMsg,"Номер #"+jersey+" уже занят в этой команде.")); return;
            }
            PlayerDao.get().update(selPlayerId,tfPFirst.getText(),tfPLast.getText(),pos,jersey,tfPNat!=null?tfPNat.getText():"",type);
            Platform.runLater(() -> { okAuto(lblPMsg,"✓ Обновлено."); loadPlayers(); });
        }, lblPMsg);
    }

    @FXML protected void onDeletePlayer() {
        if (selPlayerId==null) { err(lblPMsg,"Выберите строку."); return; }
        async(() -> {
            PlayerDao.get().delete(selPlayerId);
            Platform.runLater(() -> { okAuto(lblPMsg,"✓ Удалено."); selPlayerId=null; loadPlayers(); });
        }, lblPMsg);
    }

    @FXML protected void onTransfer() {
        String pval = tfTransferPid!=null?tfTransferPid.getText().trim():"";
        String tval = tfTransferTid!=null?tfTransferTid.getText().trim():"";
        if (pval.isBlank()||tval.isBlank()) { err(lblTransferMsg,"Заполните поля."); return; }
        async(() -> {
            String pid = pval.matches("\\d+") ? pval : PlayerDao.get().resolvePlayerId(pval, null);
            if (pid==null) { Platform.runLater(() -> err(lblTransferMsg,"Игрок «"+pval+"» не найден.")); return; }
            String tid = TeamDao.get().resolveId(tval);
            if (tid==null) { Platform.runLater(() -> err(lblTransferMsg,"Команда «"+tval+"» не найдена.")); return; }
            PlayerDao.get().transfer(pid,tid);
            Platform.runLater(() -> { okAuto(lblTransferMsg,"✓ Трансфер выполнен."); loadPlayers(); });
        }, lblTransferMsg);
    }

    private void showPlayerDetail(String playerId) {
        new Thread(() -> {
            try {
                String[] p = PlayerDao.get().getById(playerId);
                if (p==null) return;
                String teamName = "";
                if (!p[1].isBlank()) { String[] team=TeamDao.get().getById(p[1]); if(team!=null) teamName=team[1]; }
                final String tn = teamName;
                Platform.runLater(() -> openPlayerModal(p, tn));
            } catch (Exception ignored) {}
        }).start();
    }

    private void openPlayerModal(String[] p, String teamName) {
        StackPane overlay = new StackPane(); overlay.getStyleClass().add("modal-overlay"); overlay.setAlignment(Pos.CENTER);
        VBox box = new VBox(0); box.getStyleClass().add("modal-box"); box.setPrefWidth(480); box.setMaxWidth(480);
        HBox header = buildModalHeader("⭐  "+p[2]+" "+p[3], overlay, box);
        VBox body = new VBox(14); body.getStyleClass().add("modal-body");
        HBox topRow = new HBox(12); topRow.setAlignment(Pos.CENTER_LEFT);
        Label jersey = new Label("#"+p[5]); jersey.getStyleClass().add("player-jersey");
        Label typeBadge = new Label("official".equals(p[7])?"Основной":"Запасной");
        typeBadge.getStyleClass().add("official".equals(p[7])?"official-badge":"reserve-badge");
        topRow.getChildren().addAll(jersey, typeBadge);
        VBox info = new VBox(6); info.getStyleClass().add("detail-section");
        addDetail(info,"🎯 Позиция", posRu(p[4]).isBlank()?"—":posRu(p[4]));
        addDetail(info,"🌍 Нац.",    p[6].isBlank()?"—":p[6]);
        if (!teamName.isBlank()) addDetail(info,"👥 Команда", teamName);
        if (!p[11].isBlank())   addDetail(info,"🎂 Дата рожд.", p[11]);
        if (!p[12].isBlank()) { try { addDetail(info,"💰 Стоимость","$"+String.format("%,.0f",Double.parseDouble(p[12]))); } catch (NumberFormatException ignored) {} }
        HBox stats = new HBox(8); stats.setAlignment(Pos.CENTER);
        stats.getChildren().addAll(buildStat("⚽","Голы",p[8]),buildStat("🅰","Передачи",p[9]),buildStat("🎮","Матчи",p[10]),buildStat("🟨","Жёлтые",p[13]),buildStat("🟥","Красные",p[14]));
        body.getChildren().addAll(topRow, info, stats);
        box.getChildren().addAll(header, body);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget()==overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private void loadLeagues() {
        async(() -> {
            List<String[]> rows = LeagueDao.get().getAll();
            ObservableList<Row> list = FXCollections.observableArrayList();
            for (String[] r : rows) list.add(new Row(r[0],r[1],r[2],r[3],r[4],r[5]));
            Platform.runLater(() -> { if (leaguesTable!=null) leaguesTable.setItems(list); });
        }, lblLMsg);
    }

    @FXML protected void onAddLeague() {
        if (tfLName==null||tfLName.getText().isBlank()) { err(lblLMsg,"Название обязательно."); return; }
        async(() -> {
            LeagueDao.get().insert(tfLName.getText(),tfLSeason.getText(),tfLCountry.getText(),tfLStart.getText(),tfLEnd.getText());
            Platform.runLater(() -> { okAuto(lblLMsg,"✓ Лига добавлена."); loadLeagues(); });
        }, lblLMsg);
    }

    @FXML protected void onUpdateLeague() {
        if (selLeagueId==null) { err(lblLMsg,"Выберите строку."); return; }
        async(() -> {
            LeagueDao.get().update(selLeagueId,tfLName.getText(),tfLSeason.getText(),tfLCountry.getText(),tfLStart.getText(),tfLEnd.getText());
            Platform.runLater(() -> { okAuto(lblLMsg,"✓ Обновлено."); loadLeagues(); });
        }, lblLMsg);
    }

    @FXML protected void onDeleteLeague() {
        if (selLeagueId==null) { err(lblLMsg,"Выберите строку."); return; }
        async(() -> {
            LeagueDao.get().delete(selLeagueId);
            Platform.runLater(() -> { okAuto(lblLMsg,"✓ Удалено."); selLeagueId=null; loadLeagues(); });
        }, lblLMsg);
    }

    private void loadMatches() {
        new Thread(() -> {
            try {
                List<String[]> rows  = MatchDao.get().getAll();
                List<String[]> teams = TeamDao.get().getAll();
                Platform.runLater(() -> {
                    if (matchesPane==null) return;
                    matchesPane.getChildren().clear();
                    for (String[] r : rows) matchesPane.getChildren().add(buildMatchCard(r, teams));
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private String teamName(List<String[]> teams, String id) {
        for (String[] t : teams) if (t[0].equals(id)) return t[1];
        return "Команда " + id;
    }

    private VBox buildMatchCard(String[] r, List<String[]> teams) {
        VBox card = new VBox(8); card.getStyleClass().add("match-card"); card.setPrefWidth(320);
        Label lStatus = new Label(statusText(r[5])); lStatus.getStyleClass().addAll("badge","badge-"+r[5]);
        Label lInfo = new Label("ID:"+r[0]+"  Лига:"+r[1]); lInfo.getStyleClass().add("card-id");
        HBox topRow = new HBox(); topRow.setAlignment(Pos.CENTER_LEFT);
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        topRow.getChildren().addAll(lStatus, sp, lInfo);
        String hn = teamName(teams, r[2]);
        String an = teamName(teams, r[3]);
        Label teamsLbl = new Label(hn + "  —  " + an); teamsLbl.getStyleClass().add("card-team");
        Label score = new Label("finished".equals(r[5]) ? r[6]+" : "+r[7] : "VS"); score.getStyleClass().add("card-score");
        String dateStr = r[4].length()>10 ? r[4].substring(0,16).replace("T","  ") : r[4];
        Label lDate = new Label("📅  "+dateStr+(r[9].isBlank()?"":" 🏟 "+r[9])); lDate.getStyleClass().add("card-date");
        card.getChildren().addAll(topRow, teamsLbl, score, lDate);
        if ("scheduled".equals(r[5])) {
            HBox fr = new HBox(6); fr.setAlignment(Pos.CENTER_LEFT);
            TextField hg = new TextField(); hg.setPromptText("Гол X"); hg.setPrefWidth(64); hg.setMinHeight(30);
            TextField ag = new TextField(); ag.setPromptText("Гол Г"); ag.setPrefWidth(64); ag.setMinHeight(30);
            Button btnF = new Button("✓ Завершить"); btnF.getStyleClass().add("btn-sm");
            Label msgL = new Label(); msgL.getStyleClass().add("msg-label");
            btnF.setOnAction(e -> {
                if (hg.getText().isBlank()||ag.getText().isBlank()) { msgL.setText("Введите счёт"); return; }
                async(() -> { MatchDao.get().finishMatch(r[0],hg.getText(),ag.getText()); Platform.runLater(() -> { okAuto(lblMMsg,"✓ Завершён."); loadMatches(); }); }, lblMMsg);
            });
            fr.getChildren().addAll(hg, ag, btnF, msgL);
            card.getChildren().add(fr);
        }
        Button btnDel = new Button("🗑 Удалить"); btnDel.getStyleClass().addAll("btn-sm","btn-danger");
        btnDel.setOnAction(e -> async(() -> { MatchDao.get().delete(r[0]); Platform.runLater(() -> { okAuto(lblMMsg,"✓ Матч удалён."); loadMatches(); }); }, lblMMsg));
        card.getChildren().add(btnDel);
        if ("finished".equals(r[5])) card.setOnMouseClicked(e -> showMatchDetail(r[0]));
        return card;
    }

    private void showMatchDetail(String matchId) {
        new Thread(() -> {
            try {
                String[] m = MatchDao.get().getById(matchId);
                if (m==null) return;
                String[] ht = TeamDao.get().getById(m[2]);
                String[] at = TeamDao.get().getById(m[3]);
                List<String[]> hPl = PlayerDao.get().getByTeam(m[2]);
                List<String[]> aPl = PlayerDao.get().getByTeam(m[3]);
                Platform.runLater(() -> openMatchModal(m, ht, at, hPl, aPl));
            } catch (Exception ignored) {}
        }).start();
    }

    private void openMatchModal(String[] m, String[] ht, String[] at, List<String[]> hPl, List<String[]> aPl) {
        StackPane overlay = new StackPane(); overlay.getStyleClass().add("modal-overlay"); overlay.setAlignment(Pos.CENTER);
        VBox box = new VBox(0); box.getStyleClass().add("modal-box"); box.setPrefWidth(640); box.setMaxWidth(640);
        String htName = ht!=null?ht[1]:"Команда "+m[2]; String atName = at!=null?at[1]:"Команда "+m[3];
        HBox header = buildModalHeader(htName + "  vs  " + atName, overlay, box);
        ScrollPane scroll = buildScrollPane();
        VBox body = new VBox(16); body.getStyleClass().add("modal-body");
        VBox scoreBox = new VBox(6); scoreBox.setAlignment(Pos.CENTER); scoreBox.getStyleClass().add("detail-section");
        Label lStatus = new Label(statusText(m[5])); lStatus.getStyleClass().addAll("badge","badge-"+m[5]);
        Label scoreLabel = new Label("finished".equals(m[5]) ? m[6]+"  :  "+m[7] : "Матч не сыгран"); scoreLabel.getStyleClass().add("card-score");
        scoreBox.getChildren().addAll(lStatus, scoreLabel);
        VBox details = new VBox(6); details.getStyleClass().add("detail-section");
        addDetail(details,"📅 Дата", m[4].length()>10?m[4].substring(0,16).replace("T"," "):m[4]);
        if (!m[9].isBlank()) addDetail(details,"🏟 Стадион", m[9]);
        if (!m[8].isBlank()) addDetail(details,"👥 Зрители", m[8]);
        HBox rosters = new HBox(14);
        rosters.getChildren().addAll(buildRosterBox(htName, hPl), buildRosterBox(atName, aPl));
        body.getChildren().addAll(scoreBox, details, rosters);
        scroll.setContent(body);
        box.getChildren().addAll(header, scroll);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget()==overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private VBox buildRosterBox(String teamName, List<String[]> players) {
        VBox box = new VBox(6); box.getStyleClass().add("detail-section"); HBox.setHgrow(box, Priority.ALWAYS);
        Label title = new Label("⚽ "+teamName); title.getStyleClass().add("subsection-title"); box.getChildren().add(title);
        if (players.isEmpty()) { box.getChildren().add(new Label("Нет данных")); }
        else for (String[] p : players) {
            HBox row = new HBox(8); row.setAlignment(Pos.CENTER_LEFT);
            Label num = new Label("#"+p[5]); num.getStyleClass().add("player-jersey"); num.setPrefWidth(36);
            Label nm = new Label(p[2]+" "+p[3]); nm.getStyleClass().add("card-team"); HBox.setHgrow(nm, Priority.ALWAYS);
            Label pos = new Label(posRu(p[4])); pos.getStyleClass().add("card-subtitle");
            row.getChildren().addAll(num, nm, pos); box.getChildren().add(row);
        }
        return box;
    }

    @FXML protected void onAddMatch() {
        if (tfMLid==null||tfMLid.getText().isBlank()||tfMHome==null||tfMHome.getText().isBlank()||tfMAway==null||tfMAway.getText().isBlank()) {
            err(lblMMsg,"Лига, хозяева и гости обязательны."); return;
        }
        String rawDate=tfMDate!=null?tfMDate.getText().trim():""; String venue=tfMVenue!=null?tfMVenue.getText().trim():"";
        String li=tfMLid.getText().trim(); String hi=tfMHome.getText().trim(); String ai=tfMAway.getText().trim();
        async(() -> {
            String lid=LeagueDao.get().resolveId(li);
            if (lid==null) { Platform.runLater(() -> err(lblMMsg,"Лига «"+li+"» не найдена.")); return; }
            String homeId=TeamDao.get().resolveId(hi);
            if (homeId==null) { Platform.runLater(() -> err(lblMMsg,"Команда хозяев «"+hi+"» не найдена.")); return; }
            String awayId=TeamDao.get().resolveId(ai);
            if (awayId==null) { Platform.runLater(() -> err(lblMMsg,"Команда гостей «"+ai+"» не найдена.")); return; }
            if (homeId.equals(awayId)) { Platform.runLater(() -> err(lblMMsg,"Хозяева и гости не могут быть одной командой.")); return; }
            MatchDao.get().insert(lid,homeId,awayId,parseMatchDate(rawDate),venue);
            Platform.runLater(() -> { okAuto(lblMMsg,"✓ Матч добавлен."); loadMatches(); });
        }, lblMMsg);
    }

    private String parseMatchDate(String raw) {
        if (raw==null||raw.isBlank()) return "";
        raw = raw.trim();
        if (raw.contains("T") || raw.matches("\\d{4}-.*")) return raw;
        try {
            String[] parts = raw.split("[\\s]+", 2);
            String[] d = parts[0].split("\\.");
            String year = d[2].length()==2?"20"+d[2]:d[2];
            return String.format("%s-%02d-%02dT%s:00+03:00",year,Integer.parseInt(d[1]),Integer.parseInt(d[0]),parts.length>1?parts[1]:"00:00");
        } catch (Exception e) { return raw; }
    }

    @FXML protected void onLoadStandings() {
        if (tfStandingsLid==null||tfStandingsLid.getText().isBlank()) return;
        String input = tfStandingsLid.getText().trim();
        async(() -> {
            List<String[]> rows = LeagueDao.get().getStandingsByName(input);
            ObservableList<Row> list = FXCollections.observableArrayList();
            for (String[] r : rows) list.add(new Row(r[0],r[1],r[2],r[3],r[4],r[5],r[6],r[7],r[8],r[9]));
            Platform.runLater(() -> { if (standingsTable!=null) standingsTable.setItems(list); });
        }, null);
    }

    private void loadUsers() {
        new Thread(() -> {
            try {
                List<String[]> rows = ProfileDao.get().getAll();
                ObservableList<Row> list = FXCollections.observableArrayList();
                for (String[] r : rows) {
                    boolean isBlocked = "true".equalsIgnoreCase(r.length > 6 ? r[6] : "false");
                    list.add(new Row(
                            r[2].isBlank() ? "(без имени)" : r[2],
                            r[1],
                            roleRu(r[3]),
                            isBlocked ? "🔴  Заблокирован" : "🟢  Активен",
                            r[0],
                            r[3],
                            String.valueOf(isBlocked)
                    ));
                }
                Platform.runLater(() -> {
                    if (usersTable == null) return;
                    usersTable.setItems(list);
                    usersTable.refresh();
                    setupUsersActionColumn();
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private void setupUsersActionColumn() {
        if (usersActionColumnSetup) return;
        usersActionColumnSetup = true;
        TableColumn<Row, Void> tcActions = new TableColumn<>("Действия");
        tcActions.setPrefWidth(270);
        tcActions.setSortable(false);
        tcActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnRole   = new Button("✏ Роль");
            private final Button btnBlock  = new Button("🔒 Блок");
            private final Button btnUnblock = new Button("🔓 Разблок");
            private final HBox hbox = new HBox(6, btnRole, btnBlock, btnUnblock);
            {
                btnRole.getStyleClass().add("btn-sm");
                btnBlock.getStyleClass().addAll("btn-sm","btn-warn");
                btnUnblock.getStyleClass().add("btn-sm");
                hbox.setAlignment(Pos.CENTER_LEFT);
                btnRole.setOnAction(e -> {
                    Row r = getTableView().getItems().get(getIndex());
                    if (r.c4().equals(Session.getUserId())) { err(lblUMsg,"Используйте раздел Профиль."); return; }
                    showRoleDialog(r.c4());
                });
                btnBlock.setOnAction(e -> {
                    Row r = getTableView().getItems().get(getIndex());
                    if (r.c4().equals(Session.getUserId())) { err(lblUMsg,"Нельзя заблокировать себя."); return; }
                    if ("admin".equals(r.c5())) { err(lblUMsg,"Нельзя заблокировать администратора."); return; }
                    if ("true".equals(r.c6())) { err(lblUMsg,"Пользователь уже заблокирован."); return; }
                    async(() -> { ProfileDao.get().blockUser(r.c4()); Platform.runLater(() -> { okAuto(lblUMsg,"✓ Заблокирован."); loadUsers(); }); }, lblUMsg);
                });
                btnUnblock.setOnAction(e -> {
                    Row r = getTableView().getItems().get(getIndex());
                    async(() -> { ProfileDao.get().unblockUser(r.c4()); Platform.runLater(() -> { okAuto(lblUMsg,"✓ Разблокирован."); loadUsers(); }); }, lblUMsg);
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
        usersTable.getColumns().add(tcActions);
    }

    private void blockUserById(String uid, String role) {
        if (uid.equals(Session.getUserId())) { err(lblUMsg, "Нельзя заблокировать себя."); return; }
        if ("admin".equals(role))            { err(lblUMsg, "Нельзя заблокировать администратора."); return; }
        async(() -> {
            ProfileDao.get().blockUser(uid);
            Platform.runLater(() -> { okAuto(lblUMsg, "✓ Заблокирован."); loadUsers(); });
        }, lblUMsg);
    }

    @FXML protected void onBlockSelectedUser() {
        Row sel = usersTable!=null ? usersTable.getSelectionModel().getSelectedItem() : null;
        if (sel==null) { err(lblUMsg,"Выберите пользователя в таблице."); return; }
        String uid=sel.c4(); String role=sel.c5();
        if (uid.equals(Session.getUserId())) { err(lblUMsg,"Нельзя заблокировать самого себя."); return; }
        if ("admin".equals(role)) { err(lblUMsg,"Нельзя заблокировать администратора."); return; }
        async(() -> { ProfileDao.get().blockUser(uid); Platform.runLater(() -> { okAuto(lblUMsg,"✓ Заблокирован."); loadUsers(); }); }, lblUMsg);
    }

    @FXML protected void onUnblockSelectedUser() {
        Row sel = usersTable!=null ? usersTable.getSelectionModel().getSelectedItem() : null;
        if (sel==null) { err(lblUMsg,"Выберите пользователя в таблице."); return; }
        async(() -> { ProfileDao.get().unblockUser(sel.c4()); Platform.runLater(() -> { okAuto(lblUMsg,"✓ Разблокирован."); loadUsers(); }); }, lblUMsg);
    }

    @FXML protected void onChangeSelectedRole() {
        Row sel = usersTable!=null ? usersTable.getSelectionModel().getSelectedItem() : null;
        if (sel==null) { err(lblUMsg,"Выберите пользователя в таблице."); return; }
        if (sel.c4().equals(Session.getUserId())) { err(lblUMsg,"Используйте раздел Профиль для изменения своих данных."); return; }
        showRoleDialog(sel.c4());
    }

    private void showRoleDialog(String uid) {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setAlignment(Pos.CENTER);

        VBox box = new VBox(0);
        box.getStyleClass().add("modal-box");
        box.setPrefWidth(320); box.setMaxWidth(320);
        box.setMaxHeight(240);

        HBox header = new HBox(12); header.getStyleClass().add("modal-header"); header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("✏  Изменить роль"); title.getStyleClass().add("modal-header-title");
        Region hSp = new Region(); HBox.setHgrow(hSp, Priority.ALWAYS);
        Button closeBtn = new Button("✕"); closeBtn.getStyleClass().add("modal-close-btn");
        closeBtn.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, hSp, closeBtn);

        VBox body = new VBox(14); body.getStyleClass().add("modal-body");
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("Администратор", "Тренер", "Главный судья", "Пользователь");
        cbRole.setPromptText("Выберите роль…");
        cbRole.setPrefWidth(260);

        Label msgL = new Label(); msgL.getStyleClass().add("msg-label");

        HBox btns = new HBox(10);
        Button btnSave   = new Button("✓ Сохранить"); btnSave.getStyleClass().add("btn-sm");
        Button btnCancel = new Button("Отмена");      btnCancel.getStyleClass().addAll("btn-sm", "btn-secondary");
        btnCancel.setOnAction(e -> rootPane.getChildren().remove(overlay));
        btns.getChildren().addAll(btnSave, btnCancel);

        btnSave.setOnAction(e -> {
            if (cbRole.getValue() == null) { msgL.setText("Выберите роль."); return; }
            String rawRole = switch (cbRole.getValue()) {
                case "Администратор"  -> "admin";
                case "Тренер"         -> "coach";
                case "Главный судья"  -> "referee";
                default               -> "user";
            };
            async(() -> {
                ProfileDao.get().changeRole(uid, rawRole);
                Platform.runLater(() -> {
                    rootPane.getChildren().remove(overlay);
                    okAuto(lblUMsg, "✓ Роль изменена.");
                    loadUsers();
                });
            }, msgL);
        });

        body.getChildren().addAll(cbRole, btns, msgL);
        box.getChildren().addAll(header, body);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget() == overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    private void loadMyProfile() {
        async(() -> {
            String[] p = ProfileDao.get().getMyProfile();
            Platform.runLater(() -> {
                if (p==null) return;
                String name = p[2].isBlank()?p[1].split("@")[0]:p[2];
                profileName.setText(name); profileEmail.setText(p[1]);
                profileRoleBadge.setText(roleRu(p[3]));
                if(tfFullName!=null) tfFullName.setText(p[2]);
                if(tfPhone!=null)    tfPhone.setText(p[4].isBlank()?"":p[4]);
            });
        }, lblProfileMsg);
    }

    @FXML protected void onSaveProfile() {
        async(() -> { ProfileDao.get().updateProfile(tfFullName!=null?tfFullName.getText():"",tfPhone!=null?tfPhone.getText():""); Platform.runLater(() -> { okAuto(lblProfileMsg,"✓ Данные сохранены."); loadMyProfile(); }); }, lblProfileMsg);
    }

    @FXML protected void onChangeEmail() {
        if (tfNewEmail==null||tfNewEmail.getText().isBlank()) { err(lblEmailMsg,"Введите email."); return; }
        if (!tfNewEmail.getText().contains("@")) { err(lblEmailMsg,"Некорректный email."); return; }
        async(() -> { String er=ProfileDao.get().updateEmail(tfNewEmail.getText().trim()); Platform.runLater(() -> { if(er==null) okAuto(lblEmailMsg,"✓ Email изменён."); else err(lblEmailMsg,er); }); }, lblEmailMsg);
    }

    @FXML protected void onChangePassword() {
        if (pfNewPass==null||pfNewPass.getText().isBlank()) { err(lblPassMsg,"Введите пароль."); return; }
        if (!pfNewPass.getText().equals(pfConfirmPass!=null?pfConfirmPass.getText():"")) { err(lblPassMsg,"Пароли не совпадают."); return; }
        if (pfNewPass.getText().length()<6) { err(lblPassMsg,"Минимум 6 символов."); return; }
        async(() -> { String er=ProfileDao.get().updatePassword(pfNewPass.getText()); Platform.runLater(() -> { if(er==null){okAuto(lblPassMsg,"✓ Пароль изменён.");pfNewPass.clear();if(pfConfirmPass!=null)pfConfirmPass.clear();}else err(lblPassMsg,er); }); }, lblPassMsg);
    }

    @FXML protected void onRefresh() { loadAll(); }

    @FXML protected void onLogout() {
        AuthDao.get().signOut();
        try { App.showLogin(); } catch (Exception e) { e.printStackTrace(); }
    }

    private HBox buildModalHeader(String titleText, StackPane overlay, VBox box) {
        HBox header = new HBox(12); header.getStyleClass().add("modal-header"); header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label(titleText); title.getStyleClass().add("modal-header-title");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button close = new Button("✕"); close.getStyleClass().add("modal-close-btn");
        close.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, sp, close);
        return header;
    }

    private ScrollPane buildScrollPane() {
        ScrollPane s = new ScrollPane();
        s.setFitToWidth(true); s.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        s.setStyle("-fx-background-color:transparent;-fx-background:transparent;");
        s.setMaxHeight(520);
        return s;
    }

    private void addDetail(VBox c, String l, String v) {
        HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(l); lbl.getStyleClass().add("detail-label");
        Label val = new Label(v==null||v.isBlank()?"—":v); val.getStyleClass().add("detail-value");
        row.getChildren().addAll(lbl, val); c.getChildren().add(row);
    }

    private VBox buildStat(String emoji, String label, String value) {
        VBox s = new VBox(2); s.getStyleClass().add("stat-box"); s.setAlignment(Pos.CENTER);
        Label v = new Label(value==null||value.isBlank()?"0":value); v.getStyleClass().add("stat-num");
        Label l = new Label(emoji+" "+label); l.getStyleClass().add("stat-label");
        s.getChildren().addAll(v,l); return s;
    }

    private String statusText(String s) {
        return switch(s){ case "finished"->"✅  Завершён"; case "scheduled"->"🕐  Запланирован"; case "cancelled"->"❌  Отменён"; default->s; };
    }

    private String roleRu(String r) {
        return switch(r){ case "admin"->"Администратор"; case "coach"->"Тренер"; case "referee"->"Главный судья"; case "banned"->"Заблокирован"; default->"Пользователь"; };
    }

    static String posRu(String p) {
        if (p==null||p.isBlank()) return p!=null?p:"";
        return switch(p.trim()) {
            case "Goalkeeper" -> "Вратарь";
            case "Defender"   -> "Защитник";
            case "Midfielder" -> "Полузащитник";
            case "Forward","Winger" -> "Нападающий";
            default -> p;
        };
    }

    private void bind(TableColumn<Row,String> col, String prop) { if(col!=null) col.setCellValueFactory(new PropertyValueFactory<>(prop)); }
    private void set(TextField tf, String v) { if(tf!=null) tf.setText(v==null?"":v); }
}
