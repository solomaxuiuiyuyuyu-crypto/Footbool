package com.football.util;

import java.util.ArrayList;
import java.util.List;

public final class Json {

    private Json() {}

    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r");
    }

    public static String str(String key, String val) {
        return "\"" + esc(key) + "\":\"" + esc(val) + "\"";
    }

    public static String num(String key, String val) {
        return "\"" + esc(key) + "\":" + (val == null || val.isBlank() ? "null" : val);
    }





    public static String bool(String key, boolean val) {
        return "\"" + esc(key) + "\":" + val;
    }

    public static String get(String json, String key) {
        if (json == null) return null;
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        while (idx >= 0) {
            int after = idx + search.length();
            while (after < json.length() && json.charAt(after) == ' ') after++;
            if (after >= json.length() || json.charAt(after) != ':') {
                idx = json.indexOf(search, idx + 1); continue;
            }
            after++;
            while (after < json.length() && json.charAt(after) == ' ') after++;
            if (after >= json.length()) return null;
            char first = json.charAt(after);
            if (first == '"') {
                int start = after + 1, end = start;
                while (end < json.length()) {
                    if (json.charAt(end) == '"' && (end == 0 || json.charAt(end-1) != '\\')) break;
                    end++;
                }
                return json.substring(start, end);
            } else if (first == 'n') {
                return null;
            } else {
                int end = after;
                while (end < json.length() && ",}] \n\r".indexOf(json.charAt(end)) < 0) end++;
                return json.substring(after, end).trim();
            }
        }
        return null;
    }

    public static List<String[]> array(String json, String... keys) {
        List<String[]> result = new ArrayList<>();
        if (json == null || json.isBlank() || json.equals("null")) return result;
        int i = 0;
        while (i < json.length()) {
            int start = json.indexOf('{', i);
            if (start < 0) break;
            int depth = 0, end = start;
            while (end < json.length()) {
                char c = json.charAt(end);
                if (c == '{') depth++;
                else if (c == '}') { depth--; if (depth == 0) break; }
                end++;
            }
            String obj = json.substring(start, end + 1);
            String[] row = new String[keys.length];
            for (int k = 0; k < keys.length; k++) {
                String v = get(obj, keys[k]);
                row[k] = v != null ? v : "";
            }
            result.add(row);
            i = end + 1;
        }
        return result;
    }

    public static String block(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx < 0) return "{}";
        int start = json.indexOf('{', idx + search.length());
        if (start < 0) return "{}";
        int depth = 0, end = start;
        while (end < json.length()) {
            char c = json.charAt(end);
            if (c == '{') depth++;
            else if (c == '}') { depth--; if (depth == 0) break; }
            end++;
        }
        return json.substring(start, end + 1);
    }
}
