package com.football.dao;

import com.football.config.Session;
import com.football.config.SupabaseConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public abstract class BaseDao {

    protected static final HttpClient HTTP = HttpClient.newHttpClient();

    private static synchronized void ensureFreshToken() {
        if (Session.isLoggedIn() && Session.isTokenExpiringSoon()) {
            AuthDao.get().refreshToken();
        }
    }

    protected HttpRequest.Builder base(String url) {
        ensureFreshToken();
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("apikey",        SupabaseConfig.ANON_KEY)
                .header("Authorization", "Bearer " + Session.getToken());
    }

    protected String rest(String table) {
        return SupabaseConfig.URL + "/rest/v1/" + table;
    }

    protected String rest(String table, String q) {
        return rest(table) + (q != null && !q.isBlank() ? "?" + q : "");
    }

    protected String rpcUrl(String fn) {
        return SupabaseConfig.URL + "/rest/v1/rpc/" + fn;
    }

    protected String GET(String table, String q) throws Exception {
        var res = HTTP.send(base(rest(table, q)).GET().build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 401) {
            boolean refreshed = AuthDao.get().refreshToken();
            if (refreshed) {
                res = HTTP.send(base(rest(table, q)).GET().build(), HttpResponse.BodyHandlers.ofString());
            }







        }
        if (res.statusCode() != 200) throw new Exception(res.body());
        return res.body();
    }



    protected String POST(String table, String body) throws Exception {
        var req = base(rest(table))
                .header("Content-Type", "application/json")
                .header("Prefer", "return=representation")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 401) {
            boolean refreshed = AuthDao.get().refreshToken();
            if (refreshed) {
                req = base(rest(table))
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=representation")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build();
                res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            }
        }
        if (res.statusCode() != 200 && res.statusCode() != 201) throw new Exception(res.body());
        return res.body();
    }

    protected String PATCH(String table, String q, String body) throws Exception {
        var req = base(rest(table, q))
                .header("Content-Type", "application/json")
                .header("Prefer", "return=representation")
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body)).build();
        var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 401) {
            boolean refreshed = AuthDao.get().refreshToken();
            if (refreshed) {
                req = base(rest(table, q))
                        .header("Content-Type", "application/json")
                        .header("Prefer", "return=representation")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString(body)).build();
                res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            }
        }
        if (res.statusCode() != 200 && res.statusCode() != 204) throw new Exception(res.body());
        return res.body();
    }

    protected void DELETE(String table, String q) throws Exception {
        var res = HTTP.send(base(rest(table, q)).DELETE().build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 401) {
            boolean refreshed = AuthDao.get().refreshToken();
            if (refreshed) {
                res = HTTP.send(base(rest(table, q)).DELETE().build(), HttpResponse.BodyHandlers.ofString());
            }
        }
        if (res.statusCode() != 200 && res.statusCode() != 204) throw new Exception(res.body());
    }

    protected String RPC(String fn, String body) throws Exception {
        var req = base(rpcUrl(fn))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body != null ? body : "{}")).build();
        var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() == 401) {
            boolean refreshed = AuthDao.get().refreshToken();
            if (refreshed) {
                req = base(rpcUrl(fn))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body != null ? body : "{}")).build();
                res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            }
        }

        if (res.statusCode() != 200 && res.statusCode() != 204) throw new Exception("HTTP " + res.statusCode() + ": " + res.body());
        return res.body();
    }

    protected String UPSERT(String table, String body) throws Exception {
        var req = base(rest(table))
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=representation")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200 && res.statusCode() != 201) throw new Exception(res.body());
        return res.body();
    }
}
