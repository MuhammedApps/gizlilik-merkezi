package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** İki tarama arasındaki değişiklikleri (yeni uygulama, kaldırılan, izin değişimi) bulur (PDF 2 ve 8). */
public final class Diff {
    public static final int INSTALLED = 1, REMOVED = 2, GAINED = 3, LOST = 4;

    /** Bir uygulamanın anlık görüntüsü: etiket + verilmiş izin grubu kimlikleri. */
    public static final class AppSnap {
        public final String label;
        public final Set<String> groups;

        public AppSnap(String label, Set<String> groups) {
            this.label = label;
            this.groups = groups;
        }
    }

    public static final class Event {
        public final long time;
        public final int type;
        public final String pkg;
        public final String label;
        public final String detail; // izin grubu başlığı (GAINED/LOST)

        public Event(long time, int type, String pkg, String label, String detail) {
            this.time = time;
            this.type = type;
            this.pkg = pkg;
            this.label = label;
            this.detail = detail == null ? "" : detail;
        }

        public String describe() {
            switch (type) {
                case INSTALLED: return label + " yüklendi";
                case REMOVED: return label + " kaldırıldı";
                case GAINED: return label + " için yeni izin verildi: " + detail;
                default: return label + " için izin kaldırıldı: " + detail;
            }
        }

        public boolean isSensitive() {
            return type == GAINED || type == INSTALLED;
        }
    }

    private Diff() {
    }

    public static List<Event> compare(Map<String, AppSnap> old, Map<String, AppSnap> cur, long now) {
        List<Event> out = new ArrayList<Event>();
        for (Map.Entry<String, AppSnap> e : cur.entrySet()) {
            AppSnap n = e.getValue();
            AppSnap o = old.get(e.getKey());
            if (o == null) {
                out.add(new Event(now, INSTALLED, e.getKey(), n.label, ""));
                continue;
            }
            for (String g : n.groups) {
                if (!o.groups.contains(g)) out.add(new Event(now, GAINED, e.getKey(), n.label, title(g)));
            }
            for (String g : o.groups) {
                if (!n.groups.contains(g)) out.add(new Event(now, LOST, e.getKey(), n.label, title(g)));
            }
        }
        Set<String> gone = new HashSet<String>(old.keySet());
        gone.removeAll(cur.keySet());
        for (String p : gone) out.add(new Event(now, REMOVED, p, old.get(p).label, ""));
        return out;
    }

    private static String title(String groupId) {
        PermGroup g = PermGroup.byId(groupId);
        return g == null ? groupId : g.title;
    }
}
