package com.football.dao;

import com.football.config.Session;
import com.football.config.SupabaseConfig;
import com.football.util.Json;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class AuthDao extends BaseDao {

    private static final AuthDao I = new AuthDao();
    public static AuthDao get() { return I; }

    public String signIn(String email, String password) {
        try {
            String body = "{" + Json.str("email", email) + "," + Json.str("password", password) + "}";
            var req = HttpRequest.newBuilder()
                    .uri(URI.create(SupabaseConfig.URL + "/auth/v1/token?grant_type=password"))
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) return errMsg(res.body());

            String token        = Json.get(res.body(), "access_token");
            String refreshToken = Json.get(res.body(), "refresh_token");
            String userId       = Json.get(Json.block(res.body(), "user"), "id");
            if (userId == null) userId = Json.get(res.body(), "id");
            String role = loadRole(token, userId);

            if ("blocked".equals(role)) {
                try {
                    var logoutReq = HttpRequest.newBuilder()
                            .uri(URI.create(SupabaseConfig.URL + "/auth/v1/logout"))
                            .header("apikey", SupabaseConfig.ANON_KEY)
                            .header("Authorization", "Bearer " + token)
                            .POST(HttpRequest.BodyPublishers.noBody()).build();
                    HTTP.send(logoutReq, HttpResponse.BodyHandlers.ofString());
                } catch (Exception ignored) {}
                return "Ваш аккаунт заблокирован. Обратитесь к администратору.";
            }

            Session.set(token, email, role, userId);
            if (refreshToken != null) Session.setRefreshToken(refreshToken);
            return null;
        } catch (Exception e) { return "Ошибка сети: " + e.getMessage(); }
    }

    public boolean refreshToken() {
        String rt = Session.getRefreshToken();
        if (rt == null || rt.isBlank()) return false;
        try {
            String body = "{" + Json.str("refresh_token", rt) + "}";
            var req = HttpRequest.newBuilder()
                    .uri(URI.create(SupabaseConfig.URL + "/auth/v1/token?grant_type=refresh_token"))
                    .header("apikey",       SupabaseConfig.ANON_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) return false;
            String newToken   = Json.get(res.body(), "access_token");
            String newRefresh = Json.get(res.body(), "refresh_token");
            if (newToken == null) return false;
            Session.set(newToken, Session.getEmail(), Session.getRole(), Session.getUserId());
            if (newRefresh != null) Session.setRefreshToken(newRefresh);
            return true;
        } catch (Exception e) { return false; }
    }

    public String signUp(String email, String password, String fullName) {
        try {
            String body = "{" + Json.str("email", email) + ","
                        + Json.str("password", password) + ","
                        + "\"data\":{" + Json.str("full_name", fullName) + "," + Json.str("role", "user") + "}}";
            var req = HttpRequest.newBuilder()
                    .uri(URI.create(SupabaseConfig.URL + "/auth/v1/signup"))
                    .header("apikey", SupabaseConfig.ANON_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200 || res.statusCode() == 201) {
                if (res.body().contains("\"error\"") && !res.body().contains("access_token"))
                    return errMsg(res.body());
                return null;
            }
            return errMsg(res.body());
        } catch (Exception e) { return "Ошибка сети: " + e.getMessage(); }
    }

    public void signOut() {
        try {
            String t = Session.getToken();
            if (t != null) {
                var req = HttpRequest.newBuilder()
                        .uri(URI.create(SupabaseConfig.URL + "/auth/v1/logout"))
                        .header("apikey",       SupabaseConfig.ANON_KEY)
                        .header("Authorization","Bearer " + t)
                        .POST(HttpRequest.BodyPublishers.noBody()).build();
                HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            }
        } catch (Exception ignored) {}
        Session.clear();
    }

    private String loadRole(String token, String uid) {
        try {
            var req = HttpRequest.newBuilder()
                    .uri(URI.create(SupabaseConfig.URL + "/rest/v1/profiles?id=eq." + uid + "&select=role,is_blocked"))
                    .header("apikey",        SupabaseConfig.ANON_KEY)
                    .header("Authorization", "Bearer " + token)
                    .GET().build();
            var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() == 200) {
                String isBlocked = Json.get(res.body(), "is_blocked");
                if ("true".equalsIgnoreCase(isBlocked)) return "blocked";
                String r = Json.get(res.body(), "role");
                return r != null ? r : "user";
            }
        } catch (Exception ignored) {}
        return "user";
    }

    private String errMsg(String json) {
        String m = Json.get(json, "error_description");
        if (m == null) m = Json.get(json, "message");
        if (m == null) m = Json.get(json, "msg");
        return m != null ? m : "Неизвестная ошибка";
    }
}
