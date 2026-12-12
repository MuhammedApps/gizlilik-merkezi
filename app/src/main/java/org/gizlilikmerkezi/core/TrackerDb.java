package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bilinen takip / reklam / analitik SDK'larının paket öneklerinden oluşan küçük, yerel imza listesi.
 * Uygulamaların manifest bileşen adları (activity, service, receiver, provider) ve meta-data anahtarları
 * bu öneklerle eşleştirilir. Hiçbir ağ isteği yapılmaz.
 *
 * SINIR: Yalnızca manifestte iz bırakan SDK'lar bulunur. Bulunamaması "takipçi yok" demek değildir.
 * Kapsamlı ve güncel imza veritabanı için Exodus Privacy kullanılmalıdır.
 */
public final class TrackerDb {
    public static final String ADS = "Reklam";
    public static final String ANALYTICS = "Analitik";
    public static final String CRASH = "Hata raporlama";
    public static final String ATTRIBUTION = "Atıf ve pazarlama";
    public static final String SOCIAL = "Sosyal ağ SDK'sı";
    public static final String ENGAGE = "Bildirim ve kullanıcı etkileşimi";

    public static final class Tracker {
        public final String name;
        public final String category;
        final String[] prefixes;
        final String[] metaKeys;

        Tracker(String name, String category, String[] prefixes, String[] metaKeys) {
            this.name = name;
            this.category = category;
            this.prefixes = prefixes;
            this.metaKeys = metaKeys;
        }
    }

    private static final List<Tracker> LIST = new ArrayList<Tracker>();

    private static void t(String name, String cat, String... prefixes) {
        LIST.add(new Tracker(name, cat, prefixes, new String[0]));
    }

    private static void tm(String name, String cat, String[] prefixes, String... metaKeys) {
        LIST.add(new Tracker(name, cat, prefixes, metaKeys));
    }

    static {
        tm("Google AdMob / Google Ads", ADS, new String[]{"com.google.android.gms.ads", "com.google.ads"},
                "com.google.android.gms.ads.APPLICATION_ID");
        t("Google Firebase Analytics", ANALYTICS, "com.google.firebase.analytics", "com.google.android.gms.measurement");
        t("Google Analytics", ANALYTICS, "com.google.android.gms.analytics");
        t("Google Tag Manager", ANALYTICS, "com.google.android.gms.tagmanager");
        tm("Firebase Crashlytics", CRASH, new String[]{"com.google.firebase.crashlytics", "com.crashlytics"},
                "com.crashlytics.ApiKey");
        tm("Facebook SDK", SOCIAL, new String[]{"com.facebook.ads", "com.facebook.appevents", "com.facebook.FacebookActivity",
                "com.facebook.CustomTabActivity", "com.facebook.internal.FacebookInitProvider"},
                "com.facebook.sdk.ApplicationId");
        t("AppsFlyer", ATTRIBUTION, "com.appsflyer");
        t("Adjust", ATTRIBUTION, "com.adjust.sdk");
        tm("Branch", ATTRIBUTION, new String[]{"io.branch"}, "io.branch.sdk.BranchKey");
        t("Kochava", ATTRIBUTION, "com.kochava");
        t("Singular", ATTRIBUTION, "com.singular.sdk");
        t("Mixpanel", ANALYTICS, "com.mixpanel");
        t("Amplitude", ANALYTICS, "com.amplitude");
        t("Segment", ANALYTICS, "com.segment.analytics");
        t("Flurry Analytics", ANALYTICS, "com.flurry");
        t("Heap", ANALYTICS, "com.heapanalytics");
        t("PostHog", ANALYTICS, "com.posthog");
        t("Matomo", ANALYTICS, "org.matomo");
        t("Countly", ANALYTICS, "ly.count.android");
        t("Adobe Analytics", ANALYTICS, "com.adobe.mobile");
        t("Yandex AppMetrica", ANALYTICS, "com.yandex.metrica", "io.appmetrica");
        t("Microsoft App Center", ANALYTICS, "com.microsoft.appcenter");
        t("UXCam", ANALYTICS, "com.uxcam");
        t("Smartlook", ANALYTICS, "com.smartlook");
        t("FullStory", ANALYTICS, "com.fullstory");
        t("Datadog", ANALYTICS, "com.datadog");
        t("Sentry", CRASH, "io.sentry");
        t("Bugsnag", CRASH, "com.bugsnag");
        t("New Relic", CRASH, "com.newrelic");
        t("Instabug", CRASH, "com.instabug");
        t("Unity Ads", ADS, "com.unity3d.ads", "com.unity3d.services");
        t("AppLovin", ADS, "com.applovin");
        t("ironSource", ADS, "com.ironsource");
        t("Vungle / Liftoff", ADS, "com.vungle");
        t("Chartboost", ADS, "com.chartboost");
        t("InMobi", ADS, "com.inmobi");
        t("MoPub", ADS, "com.mopub");
        t("Mintegral", ADS, "com.mbridge");
        t("Pangle (ByteDance)", ADS, "com.bytedance.sdk.openadsdk", "com.pangle");
        t("Yandex Mobile Ads", ADS, "com.yandex.mobile.ads");
        t("Tapjoy", ADS, "com.tapjoy");
        t("Fyber", ADS, "com.fyber");
        t("AdColony", ADS, "com.adcolony");
        t("StartApp", ADS, "com.startapp");
        t("Ogury", ADS, "com.ogury");
        t("Criteo", ADS, "com.criteo");
        t("Smaato", ADS, "com.smaato");
        t("Huawei Ads", ADS, "com.huawei.hms.ads");
        t("Huawei Analytics", ANALYTICS, "com.huawei.hms.analytics");
        t("OneSignal", ENGAGE, "com.onesignal");
        t("Braze (Appboy)", ENGAGE, "com.braze", "com.appboy");
        t("CleverTap", ENGAGE, "com.clevertap");
        t("MoEngage", ENGAGE, "com.moengage");
        t("Airship", ENGAGE, "com.urbanairship");
        t("Localytics", ENGAGE, "com.localytics");
        t("Salesforce Marketing Cloud", ENGAGE, "com.salesforce.marketingcloud");
    }

    private TrackerDb() {
    }

    public static int size() {
        return LIST.size();
    }

    public static List<Tracker> all() {
        return LIST;
    }

    private static boolean matchesPrefix(String cls, String p) {
        return cls.equals(p) || cls.startsWith(p + ".");
    }

    /** Bileşen sınıf adları ve meta-data anahtarlarıyla eşleşen takipçileri döndürür (tekrarsız). */
    public static List<Tracker> match(Collection<String> componentNames, Collection<String> metaKeys) {
        Map<String, Tracker> found = new LinkedHashMap<String, Tracker>();
        for (Tracker tr : LIST) {
            boolean hit = false;
            if (componentNames != null) {
                outer:
                for (String cls : componentNames) {
                    if (cls == null) continue;
                    for (String p : tr.prefixes) {
                        if (matchesPrefix(cls, p)) {
                            hit = true;
                            break outer;
                        }
                    }
                }
            }
            if (!hit && metaKeys != null && tr.metaKeys.length > 0) {
                for (String k : metaKeys) {
                    for (String mk : tr.metaKeys) {
                        if (mk.equals(k)) hit = true;
                    }
                }
            }
            if (hit) found.put(tr.name, tr);
        }
        return new ArrayList<Tracker>(found.values());
    }

    public static String categoryInfo(String cat) {
        if (ADS.equals(cat)) return "Sana reklam göstermek ve reklam profili oluşturmak için kullanılır; çoğunlukla reklam kimliğini ve cihaz bilgilerini işler.";
        if (ANALYTICS.equals(cat)) return "Uygulamayı nasıl kullandığını (ekranlar, tıklamalar, süre) ölçer. Kimlikle eşleştirilirse davranış profili çıkarabilir.";
        if (CRASH.equals(cat)) return "Çökme ve hata raporlarını geliştiriciye gönderir. Genellikle düşük risklidir ama cihaz bilgisi içerir.";
        if (ATTRIBUTION.equals(cat)) return "Uygulamayı hangi reklamdan yüklediğini ölçer; reklam kimliği ve cihaz bilgisini ağlar arasında eşleştirebilir.";
        if (SOCIAL.equals(cat)) return "Sosyal ağ girişi ve olay ölçümü sağlar; oturum açmasan bile olay verisi gönderebilir.";
        return "Bildirim gönderimi ve kullanıcı segmentasyonu için kullanılır; kullanıcı profili tutabilir.";
    }
}
