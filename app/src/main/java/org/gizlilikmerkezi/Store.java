package org.gizlilikmerkezi;

import android.content.Context;
import android.content.SharedPreferences;

import org.gizlilikmerkezi.core.Codec;
import org.gizlilikmerkezi.core.Diff;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Tüm yerel veri tek bir SharedPreferences dosyasında tutulur. Hiçbir şey cihazdan çıkmaz. */
public final class Store {
    private static final String FILE = "gm_store";
    private final SharedPreferences sp;

    public Store(Context c) {
        sp = c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public int theme() {
        return sp.getInt("theme", 0);
    }

    public void setTheme(int t) {
        sp.edit().putInt("theme", t).apply();
    }

    public boolean onboarded() {
        return sp.getBoolean("onboarded", false);
    }

    public void setOnboarded() {
        sp.edit().putBoolean("onboarded", true).apply();
    }

    public boolean weekly() {
        return sp.getBoolean("n_weekly", false);
    }

    public void setWeekly(boolean v) {
        sp.edit().putBoolean("n_weekly", v).apply();
    }

    public boolean notifyNewApp() {
        return sp.getBoolean("n_newapp", true);
    }

    public void setNotifyNewApp(boolean v) {
        sp.edit().putBoolean("n_newapp", v).apply();
    }

    public boolean notifyPerm() {
        return sp.getBoolean("n_perm", true);
    }

    public void setNotifyPerm(boolean v) {
        sp.edit().putBoolean("n_perm", v).apply();
    }

    public boolean checked(String id) {
        return sp.getBoolean("chk:" + id, false);
    }

    public void setChecked(String id, boolean v) {
        sp.edit().putBoolean("chk:" + id, v).apply();
    }

    public int quiz(String lessonId) {
        return sp.getInt("quiz:" + lessonId, -1);
    }

    public void setQuiz(String lessonId, int score) {
        sp.edit().putInt("quiz:" + lessonId, score).apply();
    }

    public long lastRecord() {
        return sp.getLong("last_record", 0);
    }

    public void setLastRecord(long t) {
        sp.edit().putLong("last_record", t).apply();
    }

    public Map<String, Diff.AppSnap> snapshot() {
        return Codec.snapshotFromJson(sp.getString("snapshot", null));
    }

    public void saveSnapshot(Map<String, Diff.AppSnap> m) {
        sp.edit().putString("snapshot", Codec.snapshotToJson(m)).apply();
    }

    public List<Diff.Event> events() {
        return Codec.eventsFromJson(sp.getString("events", null));
    }

    public void addEvents(List<Diff.Event> add) {
        if (add.isEmpty()) return;
        List<Diff.Event> all = events();
        all.addAll(add);
        while (all.size() > 300) all.remove(0);
        sp.edit().putString("events", Codec.eventsToJson(all)).apply();
    }

    public List<Codec.Hist> history() {
        return Codec.historyFromJson(sp.getString("history", null));
    }

    public void addHistory(Codec.Hist h) {
        List<Codec.Hist> all = history();
        all.add(h);
        while (all.size() > 120) all.remove(0);
        sp.edit().putString("history", Codec.historyToJson(all)).apply();
    }

    /** Kullanıcının kendi yerel verisini JSON olarak verir (dışa aktarma). */
    public String exportJson() {
        try {
            JSONObject o = new JSONObject();
            o.put("uygulama", "Gizlilik Merkezi");
            o.put("disa_aktarma_zamani", System.currentTimeMillis());
            JSONObject prefs = new JSONObject();
            for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
                String k = e.getKey();
                if (k.equals("snapshot") || k.equals("events") || k.equals("history")) continue;
                prefs.put(k, e.getValue());
            }
            o.put("ayarlar_ve_isaretler", prefs);
            o.put("olaylar", new org.json.JSONArray(Codec.eventsToJson(events())));
            o.put("gecmis", new org.json.JSONArray(Codec.historyToJson(history())));
            Map<String, Diff.AppSnap> snap = snapshot();
            o.put("uygulama_izin_goruntusu", new JSONObject(Codec.snapshotToJson(snap == null ? new java.util.HashMap<String, Diff.AppSnap>() : snap)));
            return o.toString(2);
        } catch (Exception e) {
            return "{}";
        }
    }

    public void clearAll() {
        sp.edit().clear().apply();
    }

    public List<String> checkedIds() {
        List<String> l = new ArrayList<String>();
        for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
            if (e.getKey().startsWith("chk:") && Boolean.TRUE.equals(e.getValue())) l.add(e.getKey().substring(4));
        }
        return l;
    }
}
