package org.gizlilikmerkezi;

import android.content.Context;

import org.gizlilikmerkezi.core.Checklists;
import org.gizlilikmerkezi.core.Diff;
import org.gizlilikmerkezi.core.ScoreCalc;
import org.gizlilikmerkezi.core.Status;

import java.util.ArrayList;
import java.util.List;

/** Tarama, güvenlik ve ağ kontrollerinin tek bakışta özeti ve genel gizlilik puanı. */
public final class Summary {
    public Scanner.ScanData data;
    public ScoreCalc.Result score;
    public List<SystemChecks.Check> sec, net;
    public SystemChecks.NetInfo ni;
    public int secFail, secWarn, netFail, netWarn, highUser, medUser, trackerApps, checklistDone, checklistTotal;
    public List<Diff.Event> recent = new ArrayList<Diff.Event>();

    public static Summary build(Context c, Store st, Scanner.ScanData d) {
        Summary s = new Summary();
        s.data = d;
        s.sec = SystemChecks.security(c, d);
        s.ni = SystemChecks.netInfo(c);
        s.net = SystemChecks.network(c, s.ni);
        for (SystemChecks.Check k : s.sec) {
            if (k.status == Status.FAIL) s.secFail++;
            else if (k.status == Status.WARN) s.secWarn++;
        }
        for (SystemChecks.Check k : s.net) {
            if (k.status == Status.FAIL) s.netFail++;
            else if (k.status == Status.WARN) s.netWarn++;
        }
        s.highUser = d.count(2, true);
        s.medUser = d.count(1, true);
        s.trackerApps = d.trackerApps();
        int done = 0;
        for (Checklists.Item it : Checklists.PRIVACY) if (st.checked(it.id)) done++;
        for (Checklists.Item it : Checklists.NETWORK) if (st.checked(it.id)) done++;
        s.checklistDone = done;
        s.checklistTotal = Checklists.total();
        ScoreCalc.Input in = new ScoreCalc.Input();
        in.secFail = s.secFail;
        in.secWarn = s.secWarn;
        in.netFail = s.netFail;
        in.netWarn = s.netWarn;
        in.highRiskApps = s.highUser;
        in.mediumRiskApps = s.medUser;
        in.trackerApps = s.trackerApps;
        in.checklistDone = done;
        in.checklistTotal = s.checklistTotal;
        s.score = ScoreCalc.compute(in);
        long since = System.currentTimeMillis() - 7L * 86400000L;
        for (Diff.Event e : st.events()) if (e.time >= since) s.recent.add(e);
        return s;
    }

    public int newAppsSince(long since) {
        int n = 0;
        for (Scanner.AppInfo a : data.apps) if (!a.system && a.firstInstall >= since) n++;
        return n;
    }

    public int secIssues() {
        return secFail + secWarn;
    }
}
