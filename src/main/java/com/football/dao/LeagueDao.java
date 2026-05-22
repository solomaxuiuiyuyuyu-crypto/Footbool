package com.football.dao;

import com.football.util.Json;
import java.util.List;

public class LeagueDao extends BaseDao {
    private static final LeagueDao I = new LeagueDao();
    public static LeagueDao get() { return I; }

    public List<String[]> getAll() throws Exception {
        return Json.array(GET("leagues","order=season.desc,name"),
                "id","name","season","country","start_date","end_date");
    }

    public void insert(String name, String season, String country, String sd, String ed) throws Exception {
        String b = "{" + Json.str("name",name)+","+Json.num("season",season)+","
                       + Json.str("country",country)
                       + (sd!=null&&!sd.isBlank() ? ","+Json.str("start_date",sd) : "")
                       + (ed!=null&&!ed.isBlank() ? ","+Json.str("end_date",ed)   : "")
                       + "}";
        POST("leagues", b);
    }

    public void update(String id, String name, String season, String country, String sd, String ed) throws Exception {
        String b = "{" + Json.str("name",name)+","+Json.num("season",season)+","
                       + Json.str("country",country)
                       + (sd!=null&&!sd.isBlank() ? ","+Json.str("start_date",sd) : "")
                       + (ed!=null&&!ed.isBlank() ? ","+Json.str("end_date",ed)   : "")
                       + "}";
        PATCH("leagues","id=eq."+id, b);
    }

    public void delete(String id) throws Exception { DELETE("leagues","id=eq."+id); }

    public String resolveId(String nameOrId) throws Exception {
        if (nameOrId == null || nameOrId.isBlank()) return null;
        if (nameOrId.matches("\\d+")) return nameOrId;
        String encoded = java.net.URLEncoder.encode(nameOrId.trim(), "UTF-8");
        List<String[]> rows = Json.array(
                GET("leagues", "name=ilike." + encoded + "&select=id&limit=1"), "id");
        if (rows.isEmpty()) {
            rows = Json.array(
                    GET("leagues", "name=ilike.*" + encoded + "*&select=id&limit=1"), "id");
        }
        return rows.isEmpty() ? null : rows.get(0)[0];
    }

    public List<String[]> getStandings(String lid) throws Exception {
        return Json.array(RPC("get_league_standings","{\"p_league_id\":"+lid+"}"),
                "pos","team_name","matches_played","wins","draws","losses","goals_for","goals_against","goal_diff","points");
    }

    public List<String[]> getStandingsByName(String nameOrId) throws Exception {
        String id = resolveId(nameOrId);
        if (id == null) throw new Exception("Лига «" + nameOrId + "» не найдена");
        return getStandings(id);
    }

    public void addTeamToLeague(String lid, String tid) throws Exception {
        String b = "{\"league_id\":"+lid+",\"team_id\":"+tid
                 + ",\"matches_played\":0,\"wins\":0,\"draws\":0,\"losses\":0"
                 + ",\"goals_for\":0,\"goals_against\":0,\"points\":0,\"position\":0}";
        UPSERT("league_teams", b);
    }
}
