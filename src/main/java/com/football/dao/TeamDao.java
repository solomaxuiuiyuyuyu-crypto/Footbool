package com.football.dao;

import com.football.util.Json;
import java.util.List;

public class TeamDao extends BaseDao {
    private static final TeamDao I = new TeamDao();
    public static TeamDao get() { return I; }

    public List<String[]> getAll() throws Exception {
        return Json.array(GET("teams","order=name"),
            "id","name","city","country","stadium_name","logo_url");
    }

    public String resolveId(String nameOrId) throws Exception {
        if (nameOrId == null || nameOrId.isBlank()) return null;
        if (nameOrId.matches("\\d+")) return nameOrId;
        String encoded = java.net.URLEncoder.encode(nameOrId.trim(), "UTF-8");
        List<String[]> rows = Json.array(
                GET("teams", "name=ilike." + encoded + "&select=id&limit=1"), "id");
        if (rows.isEmpty()) {
            rows = Json.array(
                    GET("teams", "name=ilike.*" + encoded + "*&select=id&limit=1"), "id");
        }
        return rows.isEmpty() ? null : rows.get(0)[0];
    }

    public String[] getById(String id) throws Exception {
        List<String[]> rows = Json.array(
            GET("teams","id=eq."+id+"&select=id,name,city,country,stadium_name,logo_url"),
            "id","name","city","country","stadium_name","logo_url"
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void insert(String name, String city, String country, String stadium) throws Exception {
        String b = "{"+Json.str("name",name)+","+Json.str("city",city)+","
                      +Json.str("country",country)+","+Json.str("stadium_name",stadium)+"}";
        POST("teams", b);
    }

    public void update(String id, String name, String city, String country, String stadium) throws Exception {
        String b = "{"+Json.str("name",name)+","+Json.str("city",city)+","
                      +Json.str("country",country)+","+Json.str("stadium_name",stadium)+"}";
        PATCH("teams","id=eq."+id, b);
    }

    public void delete(String id) throws Exception { DELETE("teams","id=eq."+id); }
}
