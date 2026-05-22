package com.football.controller;

import com.football.controller.card.MatchCardController;
import com.football.controller.card.PlayerCardController;
import com.football.controller.card.TeamCardController;
import com.football.controller.modal.MatchDetailController;
import com.football.controller.modal.PlayerDetailController;
import com.football.controller.modal.TeamDetailController;
import com.football.dao.MatchDao;
import com.football.dao.PlayerDao;
import com.football.dao.TeamDao;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;

import java.io.IOException;
import java.util.List;

public class CardFactory {

    private static final String PLAYER_CARD   = "/fxml/PlayerCard.fxml";
    private static final String MATCH_CARD    = "/fxml/MatchCard.fxml";
    private static final String TEAM_CARD     = "/fxml/TeamCard.fxml";

    private static final String PLAYER_MODAL  = "/fxml/PlayerDetailModal.fxml";
    private static final String MATCH_MODAL   = "/fxml/MatchDetailModal.fxml";
    private static final String TEAM_MODAL    = "/fxml/TeamDetailModal.fxml";

    public static void loadMatchCards(FlowPane pane, StackPane rootPane) {
        new Thread(() -> {
            try {
                List<String[]> matches = MatchDao.get().getAll();
                List<String[]> teams = TeamDao.get().getAll();
                Platform.runLater(() -> {
                    pane.getChildren().clear();
                    for (String[] m : matches) {
                        String homeName = findTeamName(teams, m[2]);
                        String awayName = findTeamName(teams, m[3]);
                        Node card = buildMatchCard(m, homeName, awayName, rootPane);
                        if (card != null) pane.getChildren().add(card);
                    }
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private static Node buildMatchCard(String[] r, String homeName, String awayName, StackPane rootPane) {
        try {
            FXMLLoader loader = new FXMLLoader(CardFactory.class.getResource(MATCH_CARD));
            Node node = loader.load();
            MatchCardController ctrl = loader.getController();
            ctrl.setData(r, homeName, awayName, matchId -> openMatchDetail(matchId, rootPane));
            return node;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void loadTeamCards(FlowPane pane, StackPane rootPane) {
        new Thread(() -> {
            try {
                List<String[]> teams = TeamDao.get().getAll();
                Platform.runLater(() -> {
                    pane.getChildren().clear();
                    for (String[] t : teams) {
                        Node card = buildTeamCard(t, -1, rootPane);
                        if (card != null) pane.getChildren().add(card);
                    }
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private static Node buildTeamCard(String[] t, int playerCount, StackPane rootPane) {
        try {
            FXMLLoader loader = new FXMLLoader(CardFactory.class.getResource(TEAM_CARD));
            Node node = loader.load();
            TeamCardController ctrl = loader.getController();
            ctrl.setData(t, playerCount, teamId -> openTeamDetail(teamId, rootPane));
            return node;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void loadPlayerCards(FlowPane pane, String teamId, StackPane rootPane) {
        new Thread(() -> {
            try {
                List<String[]> players = (teamId == null)
                        ? PlayerDao.get().getAll()
                        : PlayerDao.get().getByTeam(teamId);
                Platform.runLater(() -> {
                    pane.getChildren().clear();
                    for (String[] p : players) {
                        Node card = buildPlayerCard(p, rootPane);
                        if (card != null) pane.getChildren().add(card);
                    }
                });
            } catch (Exception ignored) {}
        }).start();
    }

    private static Node buildPlayerCard(String[] p, StackPane rootPane) {
        try {
            FXMLLoader loader = new FXMLLoader(CardFactory.class.getResource(PLAYER_CARD));
            Node node = loader.load();
            PlayerCardController ctrl = loader.getController();
            ctrl.setData(p, playerId -> openPlayerDetail(playerId, rootPane));
            return node;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void openPlayerDetail(String playerId, StackPane rootPane) {
        new Thread(() -> {
            try {
                String[] p = PlayerDao.get().getById(playerId);
                if (p == null) return;
                String teamName = "";
                if (p[1] != null && !p[1].isBlank()) {
                    String[] team = TeamDao.get().getById(p[1]);
                    if (team != null) teamName = team[1];
                }
                final String tn = teamName;
                Platform.runLater(() -> showPlayerModal(p, tn, rootPane));
            } catch (Exception ignored) {}
        }).start();
    }

    private static void showPlayerModal(String[] p, String teamName, StackPane rootPane) {
        try {
            FXMLLoader loader = new FXMLLoader(CardFactory.class.getResource(PLAYER_MODAL));
            Node overlay = loader.load();
            PlayerDetailController ctrl = loader.getController();
            ctrl.setRootPane(rootPane);
            ctrl.setData(p, teamName);
            rootPane.getChildren().add(overlay);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void openMatchDetail(String matchId, StackPane rootPane) {
        new Thread(() -> {
            try {
                String[] m = MatchDao.get().getById(matchId);
                if (m == null) return;
                String[] homeTeam = TeamDao.get().getById(m[2]);
                String[] awayTeam = TeamDao.get().getById(m[3]);
                List<String[]> homePlayers = PlayerDao.get().getByTeam(m[2]);
                List<String[]> awayPlayers = PlayerDao.get().getByTeam(m[3]);
                Platform.runLater(() -> showMatchModal(m, homeTeam, awayTeam, homePlayers, awayPlayers, rootPane));
            } catch (Exception ignored) {}
        }).start();
    }

    private static void showMatchModal(String[] m, String[] homeTeam, String[] awayTeam,
                                        List<String[]> homePlayers, List<String[]> awayPlayers,
                                        StackPane rootPane) {
        try {
            FXMLLoader loader = new FXMLLoader(CardFactory.class.getResource(MATCH_MODAL));
            Node overlay = loader.load();
            MatchDetailController ctrl = loader.getController();
            ctrl.setRootPane(rootPane);
            ctrl.setData(m, homeTeam, awayTeam, homePlayers, awayPlayers);
            rootPane.getChildren().add(overlay);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void openTeamDetail(String teamId, StackPane rootPane) {
        new Thread(() -> {
            try {
                String[] t = TeamDao.get().getById(teamId);
                if (t == null) return;
                List<String[]> players = PlayerDao.get().getByTeam(teamId);
                Platform.runLater(() -> showTeamModal(t, players, rootPane));
            } catch (Exception ignored) {}
        }).start();
    }

    private static void showTeamModal(String[] t, List<String[]> players, StackPane rootPane) {
        try {
            FXMLLoader loader = new FXMLLoader(CardFactory.class.getResource(TEAM_MODAL));
            Node overlay = loader.load();
            TeamDetailController ctrl = loader.getController();
            ctrl.setRootPane(rootPane);
            ctrl.setOnPlayerClick(pid -> openPlayerDetail(pid, rootPane));
            ctrl.setData(t, players);
            rootPane.getChildren().add(overlay);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String findTeamName(List<String[]> teams, String teamId) {
        if (teamId == null || teamId.isBlank()) return null;
        return teams.stream()
                .filter(t -> teamId.equals(t[0]))
                .map(t -> t[1])
                .findFirst()
                .orElse(null);
    }
}
