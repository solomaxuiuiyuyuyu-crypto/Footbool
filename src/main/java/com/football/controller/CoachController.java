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

import java.util.Collections;
import java.util.List;

public class CoachController extends BaseController {

    private static final int MAX_OFFICIAL = 11;
    private static final int MAX_RESERVE  = 3;
    private static final int MAX_TOTAL    = MAX_OFFICIAL + MAX_RESERVE;

    @FXML private Label userLabel;
    @FXML private Button btnMyTeam, btnFreePlayers, btnAllPlayers, btnMatches, btnStandings, btnTeamStats, btnProfile;
    @FXML private VBox secMyTeam, secFreePlayers, secAllPlayers, secMatches, secStandings, secTeamStats, secProfile;
    @FXML private StackPane rootPane;

    @FXML private Label myTeamLabel;
    @FXML private VBox  officialSection;
    @FXML private VBox  reserveSection;
    @FXML private Label lblOfficialCount;
    @FXML private Label lblReserveCount;
    @FXML private Label lblMyTeamMsg;

    @FXML private FlowPane freePlayersPane;
    @FXML private Label    lblFreeMsg;
    @FXML private Label    lblFreeCount;

    @FXML private TableView<Row> playersTable;
    @FXML private TableColumn<Row,String> tcPId, tcPTeam, tcPFirst, tcPLast, tcPPos, tcPJersey, tcPNat, tcPType;

    @FXML private FlowPane matchesPane;
    @FXML private Label lblMMsg;

    @FXML private TableView<Row> standingsTable;
    @FXML private TableColumn<Row,String> tcSPos, tcSTeam, tcSMP, tcSW, tcSD, tcSL, tcSGF, tcSGA, tcSGD, tcSPts;
    @FXML private TextField tfStandingsLid;
    @FXML private Label lblStandingsMsg;

    @FXML private VBox statsContent;
    @FXML private Label lblStatsMsg;

    @FXML private Label  profileName, profileEmail, profileRoleBadge;
    @FXML private Label  profileTeamName;
    @FXML private TextField tfFullName, tfPhone, tfNewEmail;
    @FXML private PasswordField pfNewPass, pfConfirmPass;
    @FXML private Label lblProfileMsg, lblEmailMsg, lblPassMsg;

    @FXML private VBox      secBecomeCoach;
    @FXML private TextField tfNewTeamName, tfNewTeamCity, tfNewTeamCountry, tfNewTeamStadium;
    @FXML private Label     lblBecomeCoachMsg;

    private String myTeamId   = null;
    private String myTeamName = null;

    @FXML
    public void initialize() {
        userLabel.setText("   " + Session.getEmail() + "   |   Тренер");

        bind(tcPId,"c0"); bind(tcPTeam,"c1"); bind(tcPFirst,"c2"); bind(tcPLast,"c3");
        bind(tcPPos,"c4"); bind(tcPJersey,"c5"); bind(tcPNat,"c6"); bind(tcPType,"c7");

        bind(tcSPos,"c0"); bind(tcSTeam,"c1"); bind(tcSMP,"c2"); bind(tcSW,"c3");
        bind(tcSD,"c4");   bind(tcSL,"c5");    bind(tcSGF,"c6"); bind(tcSGA,"c7");
        bind(tcSGD,"c8");  bind(tcSPts,"c9");

        if (playersTable != null) {
            playersTable.setRowFactory(tv -> {
                TableRow<Row> row = new TableRow<>();
                row.setOnMouseClicked(e -> {
                    if (e.getClickCount() == 2 && !row.isEmpty())
                        showPlayerDetail(row.getItem().c0());
                });
                return row;
            });
        }

        showSection(secMyTeam);
        setActive(btnMyTeam);
        loadProfileAndThenAll();
    }

    @FXML protected void onNavMyTeam()      { showSection(secMyTeam);     setActive(btnMyTeam);      loadMyTeam(); }
    @FXML protected void onNavFreePlayers() { showSection(secFreePlayers); setActive(btnFreePlayers); loadFreePlayers(); }
    @FXML protected void onNavAllPlayers()  { showSection(secAllPlayers);  setActive(btnAllPlayers);  loadAllPlayers(); }
    @FXML protected void onNavMatches()     { showSection(secMatches);     setActive(btnMatches);     loadMatches(); }
    @FXML protected void onNavStandings()   { showSection(secStandings);   setActive(btnStandings); }
    @FXML protected void onNavTeamStats()   { showSection(secTeamStats);   setActive(btnTeamStats);   loadMyTeamStats(); }
    @FXML protected void onNavProfile()     { showSection(secProfile);     setActive(btnProfile);     loadMyProfile(); }

    private void showSection(VBox sec) {
        VBox[] all = {secMyTeam, secFreePlayers, secAllPlayers, secMatches, secStandings, secTeamStats, secProfile};
        for (VBox s : all) {
            if (s != null) { s.setVisible(false); s.setManaged(false); }
        }
        if (sec != null) { sec.setVisible(true); sec.setManaged(true); }
    }

    private void setActive(Button btn) {
        Button[] all = {btnMyTeam, btnFreePlayers, btnAllPlayers, btnMatches, btnStandings, btnTeamStats, btnProfile};
        for (Button b : all) if (b != null) b.getStyleClass().remove("nav-active");
        if (btn != null) btn.getStyleClass().add("nav-active");
    }

    private void loadProfileAndThenAll() {
        new Thread(() -> {
            try {
                String[] p = ProfileDao.get().getMyProfile();
                if (p != null) {
                    myTeamId = (p[4] != null && !p[4].isBlank()) ? p[4] : null;
                    if (myTeamId != null) {
                        String[] team = TeamDao.get().getById(myTeamId);
                        if (team != null) myTeamName = team[1];
                    }
                }
                Platform.runLater(() -> {
                    updateTeamHeader();
                    loadMyTeam();
                    loadAllPlayers();
                    loadMatches();
                });
            } catch (Exception e) {
                Platform.runLater(() -> err(lblMyTeamMsg, e.getMessage()));
            }
        }).start();
    }

    private void updateTeamHeader() {
        if (myTeamLabel != null) {
            myTeamLabel.setText(myTeamId != null
                    ? "   " + nvl(myTeamName, "Моя команда")
                    : "   У вас нет команды");
        }
        if (secBecomeCoach != null) {
            boolean noTeam = myTeamId == null;
            secBecomeCoach.setVisible(noTeam);
            secBecomeCoach.setManaged(noTeam);
        }
    }

    private void loadMyTeam() {
        if (myTeamId == null) {
            Platform.runLater(() -> {
                clearSection(officialSection, 1);
                clearSection(reserveSection, 1);
                if (lblOfficialCount != null) lblOfficialCount.setText("0/" + MAX_OFFICIAL);
                if (lblReserveCount  != null) lblReserveCount.setText("0/" + MAX_RESERVE);
                if (myTeamLabel != null) myTeamLabel.setText("   Нет команды — создайте в Профиле");
            });
            return;
        }
        new Thread(() -> {
            try {
                List<String[]> players  = PlayerDao.get().getByTeam(myTeamId);
                List<String[]> official = players.stream().filter(p -> "official".equals(p[7])).toList();
                List<String[]> reserve  = players.stream().filter(p -> !"official".equals(p[7])).toList();
                Platform.runLater(() -> {
                    buildMyTeamSection(officialSection, official, "official");
                    buildMyTeamSection(reserveSection,  reserve,  "reserve");
                    if (lblOfficialCount != null) lblOfficialCount.setText(official.size() + "/" + MAX_OFFICIAL);
                    if (lblReserveCount  != null) lblReserveCount.setText(reserve.size()  + "/" + MAX_RESERVE);
                    if (myTeamLabel != null)
                        myTeamLabel.setText("   " + nvl(myTeamName, "Команда") + " (" + players.size() + "/" + MAX_TOTAL + ")");
                });
            } catch (Exception e) {
                Platform.runLater(() -> err(lblMyTeamMsg, e.getMessage()));
            }
        }).start();
    }

    private void buildMyTeamSection(VBox section, List<String[]> players, String type) {
        if (section == null) return;
        clearSection(section, 1);
        if (players.isEmpty()) {
            Label empty = new Label("Нет игроков");
            empty.getStyleClass().add("section-desc");
            section.getChildren().add(empty);
            return;
        }
        for (String[] p : players) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color:white;-fx-background-radius:10;" +
                    "-fx-padding:10 14 10 14;-fx-border-color:#E2E8F0;" +
                    "-fx-border-radius:10;-fx-cursor:hand;");

            Label jersey = new Label("#" + nvl(p[5], "?"));
            jersey.getStyleClass().add("player-jersey");
            jersey.setMinWidth(44); jersey.setPrefWidth(44);

            VBox nameBox = new VBox(2);
            Label name = new Label(nvl(p[2], "") + ' ' + nvl(p[3], ""));
            name.getStyleClass().add("card-team");
            Label pos = new Label(AdminController.posRu(nvl(p[4], "—")) + " · " + nvl(p[6], ""));
            pos.getStyleClass().add("card-subtitle");
            nameBox.getChildren().addAll(name, pos);
            HBox.setHgrow(nameBox, Priority.ALWAYS);

            Label stats = new Label("" + nvl(p[8], "0") + "  " + nvl(p[9], "0") + "  " + nvl(p[10], "0"));
            stats.getStyleClass().add("card-subtitle");

            HBox actions = new HBox(6);
            actions.setAlignment(Pos.CENTER_RIGHT);

            ComboBox<String> cbPos = new ComboBox<>();
            cbPos.getItems().addAll("Вратарь", "Защитник", "Полузащитник", "Нападающий");
            cbPos.setValue(AdminController.posRu(nvl(p[4], "Полузащитник")));
            cbPos.setPrefWidth(130);
            cbPos.getStyleClass().add("combo-sm");
            cbPos.setOnAction(e -> changePlayerPosition(p[0], cbPos.getValue(), p));

            if ("official".equals(type)) {
                Button toRes = new Button("→ Запас");
                toRes.getStyleClass().addAll("btn-sm", "btn-warn");
                toRes.setOnAction(e -> changePlayerType(p[0], "reserve"));
                actions.getChildren().add(toRes);
            } else {
                Button toOff = new Button("→ Основной");
                toOff.getStyleClass().addAll("btn-sm", "btn-success");
                toOff.setOnAction(e -> changePlayerType(p[0], "official"));
                actions.getChildren().add(toOff);
            }

            Button removeBtn = new Button("✕");
            removeBtn.getStyleClass().addAll("btn-icon", "btn-danger");
            removeBtn.setTooltip(new Tooltip("Убрать из команды"));
            removeBtn.setOnAction(e -> removeFromTeam(p[0]));
            actions.getChildren().add(removeBtn);

            row.getChildren().addAll(jersey, nameBox, stats, cbPos, actions);
            row.setOnMouseClicked(e -> {
                if (!(e.getTarget() instanceof Button) && !(e.getTarget() instanceof ComboBox))
                    showPlayerDetail(p[0]);
            });
            section.getChildren().add(row);
        }
    }

    private void changePlayerPosition(String playerId, String newPosition, String[] p) {
        new Thread(() -> {
            try {
                PlayerDao.get().update(playerId, p[2], p[3], newPosition, p[5], p[6], p[7]);
                Platform.runLater(() -> {
                    if (lblMyTeamMsg != null) okAuto(lblMyTeamMsg, "✓ Позиция изменена на " + newPosition);
                    loadMyTeam();
                });
            } catch (Exception e) {
                Platform.runLater(() -> err(lblMyTeamMsg, e.getMessage()));
            }
        }).start();
    }

    private void changePlayerType(String playerId, String newType) {
        new Thread(() -> {
            try {
                List<String[]> players   = PlayerDao.get().getByTeam(myTeamId);
                long officialCount = players.stream().filter(p -> "official".equals(p[7])).count();
                long reserveCount  = players.stream().filter(p -> !"official".equals(p[7])).count();

                if ("official".equals(newType) && officialCount >= MAX_OFFICIAL) {
                    List<String[]> officials = players.stream().filter(p -> "official".equals(p[7])).toList();
                    Platform.runLater(() -> showSwapDialog(playerId, "official", officials,
                            "Основной состав заполнен (" + MAX_OFFICIAL + "). Выберите кого заменить:"));
                    return;
                }
                if ("reserve".equals(newType) && reserveCount >= MAX_RESERVE) {
                    List<String[]> reserves = players.stream().filter(p -> !"official".equals(p[7])).toList();
                    Platform.runLater(() -> showSwapDialog(playerId, "reserve", reserves,
                            "Запасных уже " + MAX_RESERVE + ". Выберите кого заменить:"));
                    return;
                }
                String[] p = PlayerDao.get().getById(playerId);
                if (p != null) PlayerDao.get().update(playerId, p[2], p[3], p[4], p[5], p[6], newType);
                Platform.runLater(this::loadMyTeam);
            } catch (Exception e) {
                Platform.runLater(() -> err(lblMyTeamMsg, e.getMessage()));
            }
        }).start();
    }

    private void showSwapDialog(String targetId, String newType, List<String[]> candidates, String message) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Замена игрока");
        dialog.setHeaderText(message);

        VBox content = new VBox(8);
        content.setStyle("-fx-padding:10;");
        ToggleGroup tg = new ToggleGroup();
        for (String[] c : candidates) {
            String lbl = "#" + nvl(c[5], "?") + " " + nvl(c[2], "") + " " + nvl(c[3], "")
                    + " (" + AdminController.posRu(nvl(c[4], "—")) + ")";
            RadioButton rb = new RadioButton(lbl);
            rb.setToggleGroup(tg);
            rb.setUserData(c[0]);
            content.getChildren().add(rb);
        }
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK && tg.getSelectedToggle() != null)
                return (String) tg.getSelectedToggle().getUserData();
            return null;
        });

        dialog.showAndWait().ifPresent(swapId -> {
            if (swapId == null) return;
            String oppositeType = "official".equals(newType) ? "reserve" : "official";
            new Thread(() -> {
                try {
                    String[] target = PlayerDao.get().getById(targetId);
                    if (target != null)
                        PlayerDao.get().update(targetId, target[2], target[3], target[4], target[5], target[6], newType);
                    String[] swap = PlayerDao.get().getById(swapId);
                    if (swap != null)
                        PlayerDao.get().update(swapId, swap[2], swap[3], swap[4], swap[5], swap[6], oppositeType);
                    Platform.runLater(() -> {
                        if (lblMyTeamMsg != null) okAuto(lblMyTeamMsg, "✓ Игроки поменяны местами.");
                        loadMyTeam();
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> err(lblMyTeamMsg, e.getMessage()));
                }
            }).start();
        });
    }

    private void removeFromTeam(String playerId) {
        new Thread(() -> {
            try {
                PlayerDao.get().removeFromTeam(playerId);
                Platform.runLater(() -> {
                    loadMyTeam();
                    if (lblMyTeamMsg != null) okAuto(lblMyTeamMsg, "✓ Игрок убран из команды.");
                });
            } catch (Exception e) {
                Platform.runLater(() -> { if (lblMyTeamMsg != null) err(lblMyTeamMsg, e.getMessage()); });
            }
        }).start();
    }

    private void loadFreePlayers() {
        new Thread(() -> {
            try {
                List<String[]> free = PlayerDao.get().getFree();
                List<String[]> transferable = (myTeamId != null)
                        ? PlayerDao.get().getAll().stream()
                        .filter(p -> !nvl(p[1], "").isBlank() && !p[1].equals(myTeamId)).toList()
                        : Collections.emptyList();
                Platform.runLater(() -> {
                    if (freePlayersPane == null) return;
                    freePlayersPane.getChildren().clear();
                    if (!free.isEmpty()) {
                        addSectionHeader(freePlayersPane, " Свободные агенты (" + free.size() + ")");
                        for (String[] p : free) freePlayersPane.getChildren().add(buildFreeCard(p, true));
                    }
                    if (!transferable.isEmpty()) {
                        addSectionHeader(freePlayersPane, " Из других команд (" + transferable.size() + ")");
                        for (String[] p : transferable) freePlayersPane.getChildren().add(buildFreeCard(p, false));
                    }
                    if (free.isEmpty() && transferable.isEmpty()) {
                        Label empty = new Label("Нет доступных игроков");
                        empty.getStyleClass().add("section-desc");
                        freePlayersPane.getChildren().add(empty);
                    }
                    if (lblFreeCount != null)
                        lblFreeCount.setText("Свободных: " + free.size() + " | Из других команд: " + transferable.size());
                });
            } catch (Exception e) {
                Platform.runLater(() -> err(lblFreeMsg, e.getMessage()));
            }
        }).start();
    }

    private void addSectionHeader(FlowPane pane, String title) {
        Label h = new Label(title);
        h.getStyleClass().add("subsection-title");
        HBox wrapper = new HBox(h);
        wrapper.setMaxWidth(Double.MAX_VALUE);
        wrapper.setPrefWidth(900);
        pane.getChildren().add(wrapper);
    }

    private VBox buildFreeCard(String[] p, boolean isFree) {
        VBox card = new VBox(8);
        card.getStyleClass().add("player-card");
        card.setPrefWidth(200);
        card.setAlignment(Pos.CENTER);

        Label jersey = new Label("#" + nvl(p[5], "?"));
        jersey.getStyleClass().add("player-jersey");
        Label name = new Label(nvl(p[2], "") + ' ' + nvl(p[3], ""));
        name.getStyleClass().add("player-name");
        name.setWrapText(true);
        name.setAlignment(Pos.CENTER);
        Label pos = new Label(AdminController.posRu(nvl(p[4], "—")));
        pos.getStyleClass().add("player-pos");
        card.getChildren().addAll(jersey, name, pos);

        if (!isFree) {
            Label tl = new Label("Команда ID: " + p[1]);
            tl.getStyleClass().add("card-subtitle");
            card.getChildren().add(tl);
        }
        if (myTeamId != null) {
            Button addBtn = new Button(isFree ? "+ В команду" : " Трансфер");
            addBtn.getStyleClass().add(isFree ? "btn-assign" : "btn-sm");
            addBtn.setMaxWidth(Double.MAX_VALUE);
            addBtn.setOnAction(e -> addPlayerToMyTeam(p[0], isFree));
            card.getChildren().add(addBtn);
        } else {
            card.getChildren().add(new Label("Создайте команду"));
        }
        card.setOnMouseClicked(e -> { if (!(e.getTarget() instanceof Button)) showPlayerDetail(p[0]); });
        return card;
    }

    private void addPlayerToMyTeam(String playerId, boolean isFree) {
        if (myTeamId == null) { err(lblFreeMsg, "У вас нет команды."); return; }
        new Thread(() -> {
            try {
                List<String[]> current = PlayerDao.get().getByTeam(myTeamId);
                if (current.size() >= MAX_TOTAL) {
                    Platform.runLater(() -> {
                        err(lblFreeMsg, "Команда заполнена (" + MAX_TOTAL + "/" + MAX_TOTAL + " игроков).");
                        showLimitAlert("Достигнут максимум: " + MAX_TOTAL + " игроков.");
                    });
                    return;
                }
                long officialCount = current.stream().filter(p -> "official".equals(p[7])).count();
                String playerType  = officialCount < MAX_OFFICIAL ? "official" : "reserve";
                PlayerDao.get().transfer(playerId, myTeamId);
                String[] playerData = PlayerDao.get().getById(playerId);
                if (playerData != null && !playerType.equals(playerData[7]))
                    PlayerDao.get().update(playerId, playerData[2], playerData[3], playerData[4],
                            playerData[5], playerData[6], playerType);
                Platform.runLater(() -> {
                    okAuto(lblFreeMsg, "✓ Игрок добавлен в команду!");
                    if (freePlayersPane != null) freePlayersPane.getChildren().clear();
                });
                Thread.sleep(300);
                Platform.runLater(() -> { loadFreePlayers(); loadMyTeam(); });
            } catch (Exception e) {
                Platform.runLater(() -> err(lblFreeMsg, e.getMessage()));
            }
        }).start();
    }

    private void loadAllPlayers() {
        new Thread(() -> {
            try {
                List<String[]> rows = PlayerDao.get().getAll();
                ObservableList<Row> list = FXCollections.observableArrayList();
                for (String[] r : rows) {
                    String typeRu = "official".equals(r[7]) ? "Основной"
                            : "reserve".equals(r[7])  ? "Резервный" : r[7];
                    list.add(new Row(r[0], r[1], r[2], r[3], AdminController.posRu(r[4]), r[5], r[6], typeRu));
                }
                Platform.runLater(() -> { if (playersTable != null) playersTable.setItems(list); });
            } catch (Exception e) {
                Platform.runLater(() -> err(null, e.getMessage()));
            }
        }).start();
    }

    private void showPlayerDetail(String playerId) {
        new Thread(() -> {
            try {
                String[] p = PlayerDao.get().getById(playerId);
                if (p == null) return;
                String teamName = "";
                if (!nvl(p[1], "").isBlank()) {
                    String[] team = TeamDao.get().getById(p[1]);
                    if (team != null) teamName = team[1];
                }
                final String tn = teamName;
                Platform.runLater(() -> openPlayerModal(p, tn));
            } catch (Exception e) {
                Platform.runLater(() -> err(lblMyTeamMsg, e.getMessage()));
            }
        }).start();
    }

    private void openPlayerModal(String[] p, String teamName) {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setAlignment(Pos.CENTER);

        VBox box = new VBox(0);
        box.getStyleClass().add("modal-box");
        box.setPrefWidth(520); box.setMaxWidth(520);

        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("  " + nvl(p[2], "") + ' ' + nvl(p[3], ""));
        title.getStyleClass().add("modal-header-title");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button close = new Button("✕");
        close.getStyleClass().add("modal-close-btn");
        close.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, sp, close);

        VBox body = new VBox(16);
        body.getStyleClass().add("modal-body");

        HBox topRow = new HBox(12); topRow.setAlignment(Pos.CENTER_LEFT);
        Label jersey = new Label("#" + nvl(p[5], "?"));
        jersey.getStyleClass().add("player-jersey");
        boolean isOfficial = "official".equals(p[7]);
        Label typeBadge = new Label(isOfficial ? "Основной" : "Запасной");
        typeBadge.getStyleClass().add(isOfficial ? "official-badge" : "reserve-badge");
        topRow.getChildren().addAll(jersey, typeBadge);

        VBox info = new VBox(6);
        info.getStyleClass().add("detail-section");
        addDetail(info, "  Позиция",   AdminController.posRu(nvl(p[4], "—")));
        addDetail(info, "  Нац.",       nvl(p[6], "—"));
        if (!teamName.isBlank()) addDetail(info, "  Команда", teamName);
        if (p.length > 11 && !nvl(p[11], "").isBlank()) addDetail(info, "  Дата рожд.", p[11]);
        if (p.length > 12 && !nvl(p[12], "").isBlank()) {
            try { addDetail(info, "  Стоимость", "$" + String.format("%,.0f", Double.parseDouble(p[12]))); }
            catch (NumberFormatException ignored) {}
        }

        HBox statsRow = new HBox(8); statsRow.setAlignment(Pos.CENTER);
        statsRow.getChildren().addAll(
                buildStat("", "Голы",     nvl(p[8],  "0")),
                buildStat("", "Передачи", nvl(p[9],  "0")),
                buildStat("", "Матчи",    nvl(p[10], "0")),
                buildStat("", "Жёлтые",  p.length > 13 ? nvl(p[13], "0") : "0"),
                buildStat("", "Красные",  p.length > 14 ? nvl(p[14], "0") : "0")
        );

        body.getChildren().addAll(topRow, info, statsRow);

        if (myTeamId != null) {
            HBox actionRow = new HBox(10);
            actionRow.setAlignment(Pos.CENTER);
            actionRow.setStyle("-fx-padding:8 0 0 0;");
            boolean inMyTeam = myTeamId.equals(nvl(p[1], ""));
            boolean isFree   = nvl(p[1], "").isBlank();

            if (inMyTeam) {
                if (isOfficial) {
                    Button toRes = new Button("→ В запас");
                    toRes.getStyleClass().addAll("btn-sm", "btn-warn");
                    toRes.setOnAction(e -> { rootPane.getChildren().remove(overlay); changePlayerType(p[0], "reserve"); });
                    actionRow.getChildren().add(toRes);
                } else {
                    Button toOff = new Button("→ Основной");
                    toOff.getStyleClass().addAll("btn-sm", "btn-success");
                    toOff.setOnAction(e -> { rootPane.getChildren().remove(overlay); changePlayerType(p[0], "official"); });
                    actionRow.getChildren().add(toOff);
                }
                ComboBox<String> cbPos = new ComboBox<>();
                cbPos.getItems().addAll("Вратарь", "Защитник", "Полузащитник", "Нападающий");
                cbPos.setValue(AdminController.posRu(nvl(p[4], "Полузащитник")));
                cbPos.setPrefWidth(130);
                Button applyPos = new Button("Сменить позицию");
                applyPos.getStyleClass().add("btn-sm");
                applyPos.setOnAction(e -> { changePlayerPosition(p[0], cbPos.getValue(), p); rootPane.getChildren().remove(overlay); });
                actionRow.getChildren().addAll(cbPos, applyPos);

                Button removeBtn = new Button("✕ Убрать из команды");
                removeBtn.getStyleClass().addAll("btn-sm", "btn-danger");
                removeBtn.setOnAction(e -> { rootPane.getChildren().remove(overlay); removeFromTeam(p[0]); });
                actionRow.getChildren().add(removeBtn);
            } else if (isFree) {
                Button addBtn = new Button("+ Добавить в команду");
                addBtn.getStyleClass().addAll("btn-sm", "btn-success");
                addBtn.setOnAction(e -> { addPlayerToMyTeam(p[0], true); rootPane.getChildren().remove(overlay); });
                actionRow.getChildren().add(addBtn);
            } else {
                Button transferBtn = new Button(" Запросить трансфер");
                transferBtn.getStyleClass().add("btn-sm");
                transferBtn.setOnAction(e -> { addPlayerToMyTeam(p[0], false); rootPane.getChildren().remove(overlay); });
                actionRow.getChildren().add(transferBtn);
            }
            body.getChildren().add(actionRow);
        }

        box.getChildren().addAll(header, body);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget() == overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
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
        card.setPrefWidth(310);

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
        score.setMaxWidth(Double.MAX_VALUE);
        score.setAlignment(Pos.CENTER);

        String dateStr = nvl(r[4], "");
        if (dateStr.length() > 10) dateStr = dateStr.substring(0, 16).replace("T", "  ");
        Label lDate = new Label("  " + dateStr + (nvl(r[9], "").isBlank() ? "" : " " + r[9]));
        lDate.getStyleClass().add("card-date");

        card.getChildren().addAll(lStatus, teamsLbl, score, lDate);

        if (myTeamId != null && (myTeamId.equals(r[2]) || myTeamId.equals(r[3]))) {
            Label ourBadge = new Label(" Наш матч");
            ourBadge.getStyleClass().addAll("badge", "badge-scheduled");
            card.getChildren().add(ourBadge);
        }
        card.setStyle("-fx-cursor:hand;");
        card.setOnMouseClicked(e -> showMatchDetailCoach(r, teams));
        return card;
    }

    private void showMatchDetailCoach(String[] r, List<String[]> teams) {
        String hn = findTeamName(teams, r[2]);
        String an = findTeamName(teams, r[3]);

        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        overlay.setAlignment(Pos.CENTER);

        VBox box = new VBox(0);
        box.getStyleClass().add("modal-box");
        box.setPrefWidth(480); box.setMaxWidth(480);

        HBox header = new HBox(12);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("  " + hn + " vs " + an);
        title.getStyleClass().add("modal-header-title");
        Region hsp = new Region(); HBox.setHgrow(hsp, Priority.ALWAYS);
        Button close = new Button("✕");
        close.getStyleClass().add("modal-close-btn");
        close.setOnAction(e -> rootPane.getChildren().remove(overlay));
        header.getChildren().addAll(title, hsp, close);

        VBox body = new VBox(16);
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
        String ds = r[4].length() > 10 ? r[4].substring(0, 16).replace("T", " ") : r[4];
        addDetail(details, "  Дата", ds);
        if (!nvl(r[9], "").isBlank()) addDetail(details, "  Стадион", r[9]);
        if (!nvl(r[8], "").isBlank()) addDetail(details, "  Зрители",  r[8]);

        if (myTeamId != null) {
            boolean isHome  = myTeamId.equals(r[2]);
            boolean inMatch = isHome || myTeamId.equals(r[3]);
            if (inMatch && "finished".equals(r[5])) {
                int mg = parseI(isHome ? r[6] : r[7]);
                int og = parseI(isHome ? r[7] : r[6]);
                String result = mg > og ? " Победа" : mg == og ? " Ничья" : " Поражение";
                Label resLbl = new Label(result);
                resLbl.getStyleClass().add("official-badge");
                resLbl.setStyle("-fx-font-size:14px;-fx-padding:4 10 4 10;");
                scoreBox.getChildren().add(resLbl);
            }
        }

        body.getChildren().addAll(scoreBox, details);
        box.getChildren().addAll(header, body);
        overlay.getChildren().add(box);
        overlay.setOnMouseClicked(e -> { if (e.getTarget() == overlay) rootPane.getChildren().remove(overlay); });
        rootPane.getChildren().add(overlay);
    }

    @FXML protected void onLoadStandings() {
        if (tfStandingsLid == null || tfStandingsLid.getText().isBlank()) {
            err(lblStandingsMsg, "Введите название или ID лиги.");
            return;
        }
        async(() -> {
            List<String[]> rows = LeagueDao.get().getStandingsByName(tfStandingsLid.getText().trim());
            ObservableList<Row> list = FXCollections.observableArrayList();
            for (String[] r : rows)
                list.add(new Row(r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8], r[9]));
            Platform.runLater(() -> { if (standingsTable != null) standingsTable.setItems(list); });
        }, lblStandingsMsg);
    }

    private void loadMyTeamStats() {
        if (myTeamId == null) {
            if (lblStatsMsg != null) err(lblStatsMsg, "У вас нет команды.");
            return;
        }
        new Thread(() -> {
            try {
                String[]       team       = TeamDao.get().getById(myTeamId);
                List<String[]> allMatches = MatchDao.get().getAll();
                List<String[]> players    = PlayerDao.get().getByTeam(myTeamId);

                int played = 0, wins = 0, draws = 0, losses = 0, gf = 0, ga = 0;
                String[] lastMatch = null;
                for (String[] m : allMatches) {
                    if (!"finished".equals(m[5])) continue;
                    boolean isHome = myTeamId.equals(m[2]);
                    boolean isAway = myTeamId.equals(m[3]);
                    if (!isHome && !isAway) continue;
                    played++;
                    int hg = parseI(m[6]), ag = parseI(m[7]);
                    int my = isHome ? hg : ag, their = isHome ? ag : hg;
                    gf += my; ga += their;
                    if (my > their) wins++;
                    else if (my == their) draws++;
                    else losses++;
                    lastMatch = m;
                }
                final int fp = played, fw = wins, fd = draws, fl = losses, fgf = gf, fga = ga;
                final String[] fm = lastMatch, fteam = team;
                final List<String[]> fplayers = players, fallM = allMatches;
                Platform.runLater(() -> buildStatsUI(fteam, fp, fw, fd, fl, fgf, fga, fm, fplayers, fallM));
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

        HBox th = new HBox(12); th.setAlignment(Pos.CENTER_LEFT);
        Label avatar = new Label(""); avatar.getStyleClass().add("team-avatar");
        VBox ti = new VBox(2);
        Label tname = new Label(team != null ? team[1] : "Команда");
        tname.getStyleClass().add("section-title");
        Label tcity = new Label(team != null
                ? "  " + nvl(team[2], "") + ", " + nvl(team[3], "") + "   " + nvl(team[4], "—") : "");
        tcity.getStyleClass().add("card-subtitle");
        ti.getChildren().addAll(tname, tcity);
        th.getChildren().addAll(avatar, ti);

        HBox statsRow = new HBox(12); statsRow.setAlignment(Pos.CENTER_LEFT);
        statsRow.getChildren().addAll(
                buildBigStat("", "Матчи",   String.valueOf(played)),
                buildBigStat("", "Победы",  String.valueOf(wins)),
                buildBigStat("", "Ничьи",   String.valueOf(draws)),
                buildBigStat("", "Пораж.",  String.valueOf(losses)),
                buildBigStat("", "Голы",    gf + ":" + ga),
                buildBigStat("", "Очки",    String.valueOf(wins * 3 + draws))
        );
        double winPct = played > 0 ? (wins * 100.0 / played) : 0;
        Label winRate = new Label(String.format("  %% побед: %.1f%%  |  Разница голов: %+d", winPct, gf - ga));
        winRate.getStyleClass().add("section-desc");

        VBox lastBox = new VBox(8);
        lastBox.getStyleClass().add("detail-section");
        lastBox.getChildren().add(label("  Последний сыгранный матч", "subsection-title"));
        if (lastMatch != null) {
            boolean isHome = myTeamId.equals(lastMatch[2]);
            int mg = isHome ? parseI(lastMatch[6]) : parseI(lastMatch[7]);
            int og = isHome ? parseI(lastMatch[7]) : parseI(lastMatch[6]);
            String result = mg > og ? "  Победа" : mg == og ? "  Ничья" : "  Поражение";
            HBox lr = new HBox(12); lr.setAlignment(Pos.CENTER_LEFT);
            Label lres = new Label(result); lres.getStyleClass().add("card-team");
            Label lsc  = new Label(mg + " : " + og); lsc.getStyleClass().add("card-score");
            lsc.setStyle("-fx-font-size:24px;");
            String opp = isHome ? lastMatch[3] : lastMatch[2];
            Label ldate = new Label("  Соперник ID " + opp + "  |  "
                    + lastMatch[4].substring(0, Math.min(10, lastMatch[4].length())));
            ldate.getStyleClass().add("card-subtitle");
            VBox linfo = new VBox(4, lres, ldate);
            HBox.setHgrow(linfo, Priority.ALWAYS);
            lr.getChildren().addAll(linfo, lsc);
            lastBox.getChildren().add(lr);
        } else {
            lastBox.getChildren().add(new Label("Нет сыгранных матчей"));
        }

        VBox nextBox = new VBox(8);
        nextBox.getStyleClass().add("detail-section");
        nextBox.getChildren().add(label("  Ближайшие матчи", "subsection-title"));
        List<String[]> upcoming = allMatches.stream()
                .filter(m -> "scheduled".equals(m[5]) && (myTeamId.equals(m[2]) || myTeamId.equals(m[3])))
                .limit(3).toList();
        if (upcoming.isEmpty()) {
            nextBox.getChildren().add(new Label("Нет запланированных матчей"));
        } else {
            for (String[] m : upcoming) {
                boolean ih = myTeamId.equals(m[2]);
                Label lm = new Label("  " + m[4].substring(0, Math.min(10, m[4].length()))
                        + (ih ? "  vs ID " + m[3] : "  @ ID " + m[2])
                        + (nvl(m[9], "").isBlank() ? "" : " | " + m[9]));
                lm.getStyleClass().add("card-subtitle");
                nextBox.getChildren().add(lm);
            }
        }

        VBox squad = new VBox(8);
        squad.getStyleClass().add("detail-section");
        squad.getChildren().add(label("  Состав (" + players.size() + " игроков)", "subsection-title"));
        List<String[]> top = players.stream()
                .filter(p -> parseI(p[8]) > 0)
                .sorted((a, b) -> parseI(b[8]) - parseI(a[8]))
                .limit(5).toList();
        if (!top.isEmpty()) {
            squad.getChildren().add(label("  Топ бомбардиры:", "section-desc"));
            for (String[] p : top)
                squad.getChildren().add(label("    " + p[2] + " " + p[3] + " — " + p[8] + " голов", "card-subtitle"));
        }

        statsContent.getChildren().addAll(th, statsRow, winRate, lastBox, nextBox, squad);
    }

    private void loadMyProfile() {
        async(() -> {
            String[] p = ProfileDao.get().getMyProfile();
            Platform.runLater(() -> {
                if (p == null) return;
                String name = nvl(p[2], "").isBlank() ? p[1].split("@")[0] : p[2];
                if (profileName      != null) profileName.setText(name);
                if (profileEmail     != null) profileEmail.setText(p[1]);
                if (profileRoleBadge != null) profileRoleBadge.setText("  Тренер");
                if (tfFullName       != null) tfFullName.setText(nvl(p[2], ""));
                if (tfPhone          != null) tfPhone.setText(nvl(p[5], ""));
                myTeamId = (p[4] != null && !p[4].isBlank()) ? p[4] : null;
                if (profileTeamName != null)
                    profileTeamName.setText(myTeamName != null ? "  " + myTeamName : "Команда не назначена");
                updateTeamHeader();
            });
        }, lblProfileMsg);
    }

    @FXML protected void onBecomeCoach() {
        if (myTeamId != null) { err(lblBecomeCoachMsg, "У вас уже есть команда!"); return; }
        if (tfNewTeamName == null || tfNewTeamName.getText().isBlank()) {
            err(lblBecomeCoachMsg, "Введите название команды."); return;
        }
        String name    = tfNewTeamName.getText().trim();
        String city    = tfNewTeamCity    != null ? tfNewTeamCity.getText().trim()    : "";
        String country = tfNewTeamCountry != null ? tfNewTeamCountry.getText().trim() : "";
        String stadium = tfNewTeamStadium != null ? tfNewTeamStadium.getText().trim() : "";
        async(() -> {
            TeamDao.get().insert(name, city, country, stadium);
            List<String[]> allTeams = TeamDao.get().getAll();
            String newTeamId = allTeams.stream()
                    .filter(t -> name.equals(t[1])).findFirst().map(t -> t[0]).orElse(null);
            if (newTeamId == null) throw new Exception("Не удалось найти созданную команду.");
            ProfileDao.get().assignTeam(newTeamId);
            ProfileDao.get().changeRole(Session.getUserId(), "coach");
            final String tid = newTeamId, tname = name;
            Platform.runLater(() -> {
                myTeamId   = tid;
                myTeamName = tname;
                okAuto(lblBecomeCoachMsg, "✓ Команда «" + tname + "» создана!");
                updateTeamHeader();
                loadMyTeam();
                if (tfNewTeamName    != null) tfNewTeamName.clear();
                if (tfNewTeamCity    != null) tfNewTeamCity.clear();
                if (tfNewTeamCountry != null) tfNewTeamCountry.clear();
                if (tfNewTeamStadium != null) tfNewTeamStadium.clear();
            });
        }, lblBecomeCoachMsg);
    }

    @FXML protected void onResignCoach() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Покинуть роль тренера");
        confirm.setHeaderText(null);
        confirm.setContentText(
                "Вы уверены? При отказе от роли тренера:\n"
                        + "  • Все запланированные матчи вашей команды будут отменены\n"
                        + "  • Все игроки команды станут свободными агентами\n"
                        + "  • Вы станете обычным пользователем\n\n"
                        + "Команда останется в системе.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                async(() -> {
                    if (myTeamId != null) {
                        List<String[]> players   = PlayerDao.get().getByTeam(myTeamId);
                        for (String[] pl : players) PlayerDao.get().removeFromTeam(pl[0]);
                        List<String[]> scheduled = MatchDao.get().getScheduledByTeam(myTeamId);
                        for (String[] m : scheduled) MatchDao.get().cancelMatch(m[0]);
                    }
                    ProfileDao.get().releaseCoach();
                    Platform.runLater(() -> {
                        try { App.showDashboard("user"); } catch (Exception e) { e.printStackTrace(); }
                    });
                }, lblProfileMsg);
            }
        });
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

    @FXML protected void onRefresh() { loadProfileAndThenAll(); }

    @FXML protected void onLogout() {
        AuthDao.get().signOut();
        try { App.showLogin(); } catch (Exception e) { e.printStackTrace(); }
    }

    private void showLimitAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Лимит состава");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void clearSection(VBox section, int keepFromIndex) {
        if (section == null) return;
        if (section.getChildren().size() > keepFromIndex)
            section.getChildren().remove(keepFromIndex, section.getChildren().size());
    }

    private void addDetail(VBox c, String l, String v) {
        HBox row = new HBox(10); row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(l); lbl.getStyleClass().add("detail-label"); lbl.setMinWidth(130);
        Label val = new Label(nvl(v, "—")); val.getStyleClass().add("detail-value");
        row.getChildren().addAll(lbl, val);
        c.getChildren().add(row);
    }

    private VBox buildStat(String emoji, String lbl, String value) {
        VBox s = new VBox(2); s.getStyleClass().add("stat-box"); s.setAlignment(Pos.CENTER);
        Label v = new Label(nvl(value, "0")); v.getStyleClass().add("stat-num");
        Label l = new Label(emoji + " " + lbl); l.getStyleClass().add("stat-label");
        s.getChildren().addAll(v, l);
        return s;
    }

    private VBox buildBigStat(String emoji, String lbl, String value) {
        VBox s = new VBox(4); s.getStyleClass().add("stat-box"); s.setAlignment(Pos.CENTER);
        s.setPrefWidth(90); s.setMinHeight(70);
        Label v = new Label(value); v.getStyleClass().add("stat-num");
        Label l = new Label(emoji + " " + lbl); l.getStyleClass().add("stat-label");
        s.getChildren().addAll(v, l);
        return s;
    }

    private Label label(String text, String... styles) {
        Label l = new Label(text);
        for (String s : styles) l.getStyleClass().add(s);
        return l;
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