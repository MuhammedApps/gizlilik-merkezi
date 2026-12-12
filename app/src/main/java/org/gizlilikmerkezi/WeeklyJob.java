package org.gizlilikmerkezi;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.gizlilikmerkezi.core.Codec;
import org.gizlilikmerkezi.core.Diff;

import java.util.List;

/** Haftalık yerel kontrol ve bildirim. Ağ erişimi yoktur; yalnızca cihaz içi tarama yapar. */
public class WeeklyJob extends JobService {
    private static final int JOB_ID = 4711;
    private static final String CHANNEL = "gm_weekly";

    public static void schedule(Context c, boolean on) {
        try {
            JobScheduler js = (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (js == null) return;
            if (!on) {
                js.cancel(JOB_ID);
                return;
            }
            for (JobInfo ji : js.getAllPendingJobs()) if (ji.getId() == JOB_ID) return;
            JobInfo.Builder b = new JobInfo.Builder(JOB_ID, new ComponentName(c, WeeklyJob.class));
            b.setPeriodic(7L * 24 * 3600 * 1000L);
            b.setPersisted(true);
            js.schedule(b.build());
        } catch (Throwable t) {
            // zamanlanamadı: sessizce vazgeçilir
        }
    }

    @Override
    public boolean onStartJob(final JobParameters params) {
        final Context app = getApplicationContext();
        new Thread(new Runnable() {
            public void run() {
                try {
                    Store st = new Store(app);
                    if (!st.weekly()) return;
                    Scanner.ScanData d = Scanner.scan(app);
                    List<Diff.Event> ev = Scanner.record(st, d);
                    Summary s = Summary.build(app, st, d);
                    int newApps = 0, gained = 0;
                    for (Diff.Event e : ev) {
                        if (e.type == Diff.INSTALLED) newApps++;
                        else if (e.type == Diff.GAINED) gained++;
                    }
                    long now = System.currentTimeMillis();
                    st.addHistory(new Codec.Hist(now, s.score.score, s.highUser, s.trackerApps, s.secIssues(), newApps));
                    st.setLastRecord(now);
                    StringBuilder sb = new StringBuilder("Gizlilik puanın " + s.score.score + " / 100 (" + s.score.band + ").");
                    if (st.notifyNewApp() && newApps > 0) sb.append(" ").append(newApps).append(" yeni uygulama.");
                    if (st.notifyPerm() && gained > 0) sb.append(" ").append(gained).append(" yeni izin verildi.");
                    if (s.secIssues() > 0) sb.append(" ").append(s.secIssues()).append(" güvenlik uyarısı.");
                    post(app, "Haftalık gizlilik özeti", sb.toString());
                } catch (Throwable t) {
                    // arka plan işi sessizce biter
                } finally {
                    jobFinished(params, false);
                }
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true;
    }

    static void post(Context c, String title, String text) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 26) {
                Class<?> ch = Class.forName("android.app.NotificationChannel");
                Object channel = ch.getConstructor(String.class, CharSequence.class, int.class).newInstance(CHANNEL, "Haftalık özet", 3);
                nm.getClass().getMethod("createNotificationChannel", ch).invoke(nm, channel);
            }
            Intent open = new Intent(c, MainActivity.class);
            PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
            Notification.Builder b = new Notification.Builder(c);
            if (Build.VERSION.SDK_INT >= 26) {
                try {
                    Notification.Builder.class.getMethod("setChannelId", String.class).invoke(b, CHANNEL);
                } catch (Throwable t) {
                    // kanalsız gösterilir
                }
            }
            b.setSmallIcon(R.drawable.ic_stat);
            b.setContentTitle(title);
            b.setContentText(text);
            b.setStyle(new Notification.BigTextStyle().bigText(text));
            b.setContentIntent(pi);
            b.setAutoCancel(true);
            nm.notify(1, b.build());
        } catch (Throwable t) {
            // bildirim izni yok veya gösterilemedi
        }
    }
}
