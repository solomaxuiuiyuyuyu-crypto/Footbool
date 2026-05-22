package com.football.dao;

import com.football.config.Session;
import com.football.config.SupabaseConfig;
import com.football.util.Json;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

public class ProfileDao extends BaseDao {
    private static final ProfileDao I = new ProfileDao();
    public static ProfileDao get() { return I; }

    public List<String[]> getAll() throws Exception {
        return Json.array(GET("profiles","order=role,full_name"),
                "id","email","full_name","role","team_id","phone","is_blocked");
    }

    public String[] getMyProfile() throws Exception {
        String uid = Session.getUserId();
        List<String[]> rows = Json.array(
                GET("profiles","id=eq."+uid),
                "id","email","full_name","role","team_id","phone","is_blocked"
        );
        return rows.isEmpty() ? null : rows.get(0);
    }

    public void updateProfile(String fullName, String phone) throws Exception {
        String uid = Session.getUserId();
        String b = "{"+Json.str("full_name",fullName)+","+Json.str("phone",phone)+",\"updated_at\":\"now()\"}";
        PATCH("profiles","id=eq."+uid, b);
    }

    public void changeRole(String uid, String role) throws Exception {
        String body = "{\"p_target_uid\":\"" + uid + "\",\"p_new_role\":\"" + role + "\"}";
        try {
            String result = RPC("admin_set_user_role", body);
        } catch (Exception e) {
            throw e;
        }
    }

    public void blockUser(String uid) throws Exception {
        RPC("admin_set_blocked",
            "{\"p_target_uid\":\"" + uid + "\",\"p_blocked\":true}");
    }

    public void unblockUser(String uid) throws Exception {
        RPC("admin_set_blocked",
            "{\"p_target_uid\":\"" + uid + "\",\"p_blocked\":false}");
    }

    public void releaseCoach() throws Exception {
        String uid = Session.getUserId();
        PATCH("profiles", "id=eq." + uid, "{\"role\":\"user\",\"team_id\":null}");
    }

    public void assignTeam(String teamId) throws Exception {
        String uid = Session.getUserId();
        try {
            String result = PATCH("profiles", "id=eq." + uid, "{\"team_id\":" + teamId + "}");
        } catch (Exception e) {
            throw e;
        }
    }

    public String updatePassword(String newPassword) {
        try {
            String body = "{"+Json.str("password", newPassword)+"}";
            var req = HttpRequest.newBuilder()
                    .uri(URI.create(SupabaseConfig.URL + "/auth/v1/user"))
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Authorization", "Bearer " + Session.getToken())
                    .header("Content-Type", "application/json")
                    .method("PUT", HttpRequest.BodyPublishers.ofString(body)).build();
            var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200) return null;
            String msg = Json.get(res.body(), "message");
            return msg != null ? msg : "Ошибка смены пароля";
        } catch (Exception e) { return e.getMessage(); }
    }

    public String updateEmail(String newEmail) {
        try {
            String body = "{"+Json.str("email", newEmail)+"}";
            var req = HttpRequest.newBuilder()
                    .uri(URI.create(SupabaseConfig.URL + "/auth/v1/user"))
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Authorization", "Bearer " + Session.getToken())
                    .header("Content-Type", "application/json")
                    .method("PUT", HttpRequest.BodyPublishers.ofString(body)).build();
            var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200) return null;
            String msg = Json.get(res.body(), "message");
            return msg != null ? msg : "Ошибка смены email";
        } catch (Exception e) { return e.getMessage(); }
    }
}
