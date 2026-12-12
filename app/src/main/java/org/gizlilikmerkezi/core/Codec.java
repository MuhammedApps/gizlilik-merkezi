package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

/** Yerel saklama için JSON kodlayıcılar (Android'in org.json'ı; testlerde aynı API'li kütüphane). */
public final class Codec {
    private Codec() {
    }

    public static final class Hist {
        public long time;
        public int score, highRisk, trackerApps, secIssues, newApps;

        public Hist() {
        }

        public Hist(long time, int score, int highRisk, int trackerApps, int secIssues, int newApps) {
            this.time = time;
            this.score = score;
            this.highRisk = highRisk;
            this.trackerApps = trackerApps;
            this.secIssues = secIssues;
            this.newApps = newApps;
        }
    }

    public static String snapshotToJson(Map<String, Diff.AppSnap> m) {
        try {
            JSONObject o = new JSONObject();
            for (Map.Entry<String, Diff.AppSnap> e : m.entrySet()) {
                JSONObject a = new JSONObject();
                a.put("l", e.getValue().label);
                JSONArray g = new JSONArray();
                for (String s : e.getValue().groups) g.put(s);
                a.put("g", g);
                o.put(e.getKey(), a);
            }
            return o.toString();
        } catch (Exception ex) {
            return "{}";
        }
    }

    /** Bozuk veya boş girişte null (taban çizgisi yok) döner. */
    public static Map<String, Diff.AppSnap> snapshotFromJson(String s) {
        if (s == null || s.length() == 0) return null;
        try {
            JSONObject o = new JSONObject(s);
            Map<String, Diff.AppSnap> m = new HashMap<String, Diff.AppSnap>();
            java.util.Iterator<?> it = o.keys();
            while (it.hasNext()) {
                String k = (String) it.next();
                JSONObject a = o.getJSONObject(k);
                JSONArray g = a.getJSONArray("g");
                java.util.Set<String> set = new HashSet<String>();
                for (int i = 0; i < g.length(); i++) set.add(g.getString(i));
                m.put(k, new Diff.AppSnap(a.getString("l"), set));
            }
            return m;
        } catch (Exception ex) {
            return null;
        }
    }

    public static String eventsToJson(List<Diff.Event> l) {
        try {
            JSONArray a = new JSONArray();
            for (Diff.Event e : l) {
                JSONObject o = new JSONObject();
                o.put("t", e.time);
                o.put("y", e.type);
                o.put("p", e.pkg);
                o.put("l", e.label);
                o.put("d", e.detail);
                a.put(o);
            }
            return a.toString();
        } catch (Exception ex) {
            return "[]";
        }
    }

    public static List<Diff.Event> eventsFromJson(String s) {
        List<Diff.Event> out = new ArrayList<Diff.Event>();
        if (s == null || s.length() == 0) return out;
        try {
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                out.add(new Diff.Event(o.getLong("t"), o.getInt("y"), o.getString("p"), o.getString("l"), o.optString("d", "")));
            }
        } catch (Exception ex) {
            // bozuk veri yok sayılır
        }
        return out;
    }

    public static String historyToJson(List<Hist> l) {
        try {
            JSONArray a = new JSONArray();
            for (Hist h : l) {
                JSONObject o = new JSONObject();
                o.put("t", h.time);
                o.put("s", h.score);
                o.put("h", h.highRisk);
                o.put("k", h.trackerApps);
                o.put("c", h.secIssues);
                o.put("n", h.newApps);
                a.put(o);
            }
            return a.toString();
        } catch (Exception ex) {
            return "[]";
        }
    }

    public static List<Hist> historyFromJson(String s) {
        List<Hist> out = new ArrayList<Hist>();
        if (s == null || s.length() == 0) return out;
        try {
            JSONArray a = new JSONArray(s);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                out.add(new Hist(o.getLong("t"), o.getInt("s"), o.optInt("h"), o.optInt("k"), o.optInt("c"), o.optInt("n")));
            }
        } catch (Exception ex) {
            // bozuk veri yok sayılır
        }
        return out;
    }
}
