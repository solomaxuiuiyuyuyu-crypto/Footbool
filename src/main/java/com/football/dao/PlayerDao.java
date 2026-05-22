package com.football.dao;

import com.football.util.Json;
import java.util.List;

public class PlayerDao extends BaseDao {
    private static final PlayerDao I = new PlayerDao();
    public static PlayerDao get() { return I; }

    public List<String[]> getAll() throws Exception {
        return Json.array(
                GET("players","order=last_name&select=id,team_id,first_name,last_name,position,jersey_number,nationality,player_type,goals_scored,assists,matches_played"),
                "id","team_id","first_name","last_name","position","jersey_number","nationality","player_type","goals_scored","assists","matches_played"
        );
    }

    public List<String[]> getByTeam(String teamId) throws Exception {
        return Json.array(
                GET("players","team_id=eq."+teamId+"&order=player_type.asc,last_name&select=id,team_id,first_name,last_name,position,jersey_number,nationality,player_type,goals_scored,assists,matches_played,date_of_birth,market_value_usd"),
                "id","team_id","first_name","last_name","position","jersey_number","nationality","player_type","goals_scored","assists","matches_played","date_of_birth","market_value_usd"
        );
    }

    public List<String[]> getFree() throws Exception {
        return Json.array(
                GET("players","team_id=is.null&order=last_name&select=id,team_id,first_name,last_name,position,jersey_number,nationality,player_type,goals_scored,assists,matches_played"),
                "id","team_id","first_name","last_name","position","jersey_number","nationality","player_type","goals_scored","assists","matches_played"
        );
    }

    public String[] getById(String id) throws Exception {
        List<String[]> rows = Json.array(
                GET("players","id=eq."+id+"&select=id,team_id,first_name,last_name,position,jersey_number,nationality,player_type,goals_scored,assists,matches_played,date_of_birth,market_value_usd,yellow_cards,red_cards,active"),
                "id","team_id","first_name","last_name","position","jersey_number","nationality","player_type","goals_scored","assists","matches_played","date_of_birth","market_value_usd","yellow_cards","red_cards","active"
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public String resolvePlayerId(String nameOrIdOrJersey, String teamId) throws Exception {
        if (nameOrIdOrJersey == null || nameOrIdOrJersey.isBlank()) return null;
        if (nameOrIdOrJersey.matches("\\d+") && (teamId == null || teamId.isBlank())) return nameOrIdOrJersey;
        if (nameOrIdOrJersey.matches("\\d+") && teamId != null && !teamId.isBlank()) {
            List<String[]> rows = Json.array(
                    GET("players","jersey_number=eq."+nameOrIdOrJersey+"&team_id=eq."+teamId+"&select=id&limit=1"), "id");
            if (!rows.isEmpty()) return rows.get(0)[0];
            return nameOrIdOrJersey;
        }
        String[] parts = nameOrIdOrJersey.trim().split("\\s+", 2);
        String q = parts.length == 2
                ? "first_name=ilike.*"+java.net.URLEncoder.encode(parts[0],"UTF-8")+"*&last_name=ilike.*"+java.net.URLEncoder.encode(parts[1],"UTF-8")+"*"
                : "last_name=ilike.*"+java.net.URLEncoder.encode(parts[0],"UTF-8")+"*";
        List<String[]> rows = Json.array(GET("players", q+"&select=id&limit=1"), "id");
        return rows.isEmpty() ? null : rows.get(0)[0];
    }

    public boolean isJerseyTaken(String teamId, String jersey, String excludePlayerId) throws Exception {
        if (teamId == null || teamId.isBlank() || jersey == null || jersey.isBlank()) return false;
        String filter = "team_id=eq."+teamId+"&jersey_number=eq."+jersey+"&select=id&limit=1";
        if (excludePlayerId != null && !excludePlayerId.isBlank()) {
            filter += "&id=neq." + excludePlayerId;
        }
        List<String[]> rows = Json.array(GET("players", filter), "id");
        return !rows.isEmpty();
    }

    public void insert(String teamId, String fn, String ln, String pos, String jersey, String nat, String type) throws Exception {
        String b = "{"+Json.num("team_id",teamId)+","+Json.str("first_name",fn)+","+Json.str("last_name",ln)+","
                +Json.str("position",pos)+","+Json.num("jersey_number",jersey)+","+Json.str("nationality",nat)+","
                +Json.str("player_type",type.isBlank()?"official":type)+","+Json.bool("active",true)+"}";
        POST("players", b);
    }

    public void update(String id, String fn, String ln, String pos, String jersey, String nat, String type) throws Exception {
        String b = "{"+Json.str("first_name",fn)+","+Json.str("last_name",ln)+","
                +Json.str("position",pos)+","+Json.num("jersey_number",jersey)+","
                +Json.str("nationality",nat)+","+Json.str("player_type",type.isBlank()?"official":type)+"}";
        PATCH("players","id=eq."+id, b);
    }

    public void delete(String id)  throws Exception { DELETE("players","id=eq."+id); }

    public void transfer(String pid, String newTeamId) throws Exception {
        RPC("transfer_player", "{\"p_player_id\":"+pid+",\"p_new_team_id\":"+newTeamId+"}");
    }

    public void removeFromTeam(String playerId) throws Exception {
        PATCH("players", "id=eq." + playerId, "{\"team_id\":null}");
    }
}
