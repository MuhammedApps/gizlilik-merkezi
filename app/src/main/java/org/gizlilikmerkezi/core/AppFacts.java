package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bir uygulama hakkında ölçülmüş gerçekler (Android katmanı doldurur, RiskEngine yorumlar). */
public final class AppFacts {
    // Android ApplicationInfo.CATEGORY_* değerleri; -1 tanımsız
    public static final int CAT_GAME = 0, CAT_AUDIO = 1, CAT_VIDEO = 2, CAT_IMAGE = 3, CAT_SOCIAL = 4,
            CAT_NEWS = 5, CAT_MAPS = 6, CAT_PRODUCTIVITY = 7;

    public String pkg = "";
    public String label = "";
    public boolean system;
    public int category = -1;
    public final Set<String> requested = new HashSet<String>();
    public final Set<String> granted = new HashSet<String>();
    public boolean accessibilityOn, notifListenerOn, deviceAdmin, overlayAllowed, installUnknownAllowed, usageAccessAllowed;
    public final List<TrackerDb.Tracker> trackers = new ArrayList<TrackerDb.Tracker>();

    public boolean has(String perm) {
        return granted.contains(perm);
    }

    public boolean hasGroup(String groupId) {
        PermGroup g = PermGroup.byId(groupId);
        if (g == null) return false;
        for (String p : g.perms) if (granted.contains(p)) return true;
        return false;
    }

    public boolean requestedGroup(String groupId) {
        PermGroup g = PermGroup.byId(groupId);
        if (g == null) return false;
        for (String p : g.perms) if (requested.contains(p)) return true;
        return false;
    }

    public boolean hasAds() {
        for (TrackerDb.Tracker t : trackers) if (TrackerDb.ADS.equals(t.category)) return true;
        return false;
    }
}
