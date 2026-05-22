package com.football.dao;

import com.football.util.Json;
import java.util.List;

public class MatchDao extends BaseDao {
    private static final MatchDao I = new MatchDao();
    public static MatchDao get() { return I; }

    public List<String[]> getAll() throws Exception {
        return Json.array(
            GET("matches","order=match_date.desc&select=id,league_id,home_team_id,away_team_id,match_date,match_status,home_goals,away_goals,attendance,venue"),
            "id","league_id","home_team_id","away_team_id","match_date","match_status","home_goals","away_goals","attendance","venue"
        );
    }

    public String[] getById(String id) throws Exception {
        List<String[]> rows = Json.array(
            GET("matches","id=eq."+id+"&select=id,league_id,home_team_id,away_team_id,match_date,match_status,home_goals,away_goals,attendance,venue"),
            "id","league_id","home_team_id","away_team_id","match_date","match_status","home_goals","away_goals","attendance","venue"
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void insert(String lid, String homeId, String awayId, String matchDate, String venue) throws Exception {
        String b = "{"+Json.num("league_id",lid)+","+Json.num("home_team_id",homeId)+","
                      +Json.num("away_team_id",awayId)+","+Json.str("match_date",matchDate)+","
                      +Json.str("match_status","scheduled")+","+Json.str("venue",venue)+"}";
        POST("matches", b);
    }

    public void finishMatch(String id, String homeGoals, String awayGoals) throws Exception {
        RPC("finish_match","{\"p_match_id\":"+id+",\"p_home_goals\":"+homeGoals+",\"p_away_goals\":"+awayGoals+"}");
    }

    public void cancelMatch(String id) throws Exception {
        PATCH("matches","id=eq."+id, "{\"match_status\":\"cancelled\"}");
    }

    public void delete(String id) throws Exception { DELETE("matches","id=eq."+id); }

    public List<String[]> getScheduledByTeam(String teamId) throws Exception {
        return Json.array(
            GET("matches","or=(home_team_id.eq."+teamId+",away_team_id.eq."+teamId+")&match_status=eq.scheduled&order=match_date&select=id,league_id,home_team_id,away_team_id,match_date,match_status,home_goals,away_goals,attendance,venue"),
            "id","league_id","home_team_id","away_team_id","match_date","match_status","home_goals","away_goals","attendance","venue"
        );
    }
}
