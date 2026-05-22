package com.football.config;

public final class Session {
    private static String token;
    private static String refreshToken;
    private static String email;
    private static String role;
    private static String userId;
    private static long   tokenExpiresAt;



    public static void set(String t, String e, String r, String uid) {
        token    = t;
        email    = e;
        role     = (r != null ? r : "user");
        userId   = uid;
        tokenExpiresAt = System.currentTimeMillis() + 55 * 60 * 1000L;
    }

    public static void setRefreshToken(String rt) {
        refreshToken = rt;
    }

    public static void clear() {
        token = null; refreshToken = null;
        email = null; role = null; userId = null;
        tokenExpiresAt = 0;
    }

    public static String getToken()        { return token; }
    public static String getRefreshToken() { return refreshToken; }
    public static String getEmail()        { return email; }
    public static String getRole()         { return role; }
    public static String getUserId()       { return userId; }
    public static boolean isLoggedIn()     { return token != null; }

    public static boolean isTokenExpiringSoon() {
        return System.currentTimeMillis() >= tokenExpiresAt - 2 * 60 * 1000L;
    }

    private Session() {}
}
