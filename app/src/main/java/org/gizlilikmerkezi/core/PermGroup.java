package org.gizlilikmerkezi.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** İzin grupları kataloğu (PDF 1. bölüm). Saf Java, Android'e bağımlı değil. */
public final class PermGroup {
    public final String id;
    public final String title;
    public final String icon;
    public final String summary;
    public final int weight;
    public final String[] perms;

    private PermGroup(String id, String title, String icon, int weight, String summary, String... perms) {
        this.id = id;
        this.title = title;
        this.icon = icon;
        this.weight = weight;
        this.summary = summary;
        this.perms = perms;
    }

    public static final String BG_LOCATION = "android.permission.ACCESS_BACKGROUND_LOCATION";
    public static final String ALL_FILES = "android.permission.MANAGE_EXTERNAL_STORAGE";
    public static final String OVERLAY = "android.permission.SYSTEM_ALERT_WINDOW";
    public static final String INSTALL = "android.permission.REQUEST_INSTALL_PACKAGES";
    public static final String USAGE = "android.permission.PACKAGE_USAGE_STATS";
    public static final String INTERNET = "android.permission.INTERNET";

    private static String a(String s) {
        return "android.permission." + s;
    }

    public static final List<PermGroup> ALL;
    private static final Map<String, PermGroup> BY_ID = new HashMap<String, PermGroup>();
    private static final Map<String, PermGroup> BY_PERM = new HashMap<String, PermGroup>();
    private static final Map<String, String> LABELS = new HashMap<String, String>();

    static {
        List<PermGroup> l = new ArrayList<PermGroup>();
        l.add(new PermGroup("camera", "Kamera", "camera", 10,
                "Fotoğraf ve video çekebilir, kamera görüntüsüne erişebilir.", a("CAMERA")));
        l.add(new PermGroup("mic", "Mikrofon", "mic", 10,
                "Ortam seslerini ve konuşmaları kaydedebilir.", a("RECORD_AUDIO")));
        l.add(new PermGroup("location", "Konum", "pin", 12,
                "Yaklaşık veya kesin konumunu öğrenebilir. Arka plan konumu verilmişse uygulama kapalıyken de izleyebilir.",
                a("ACCESS_FINE_LOCATION"), a("ACCESS_COARSE_LOCATION"), BG_LOCATION));
        l.add(new PermGroup("contacts", "Kişiler", "user", 8,
                "Rehberindeki kişileri ve hesap adlarını okuyabilir veya değiştirebilir.",
                a("READ_CONTACTS"), a("WRITE_CONTACTS"), a("GET_ACCOUNTS")));
        l.add(new PermGroup("sms", "SMS", "chat", 12,
                "Mesajlarını okuyabilir, gönderebilir; doğrulama kodlarını görebilir.",
                a("READ_SMS"), a("SEND_SMS"), a("RECEIVE_SMS"), a("RECEIVE_MMS"), a("RECEIVE_WAP_PUSH")));
        l.add(new PermGroup("phone", "Telefon ve arama kayıtları", "call", 8,
                "Telefon durumunu, numaranı ve arama geçmişini okuyabilir; arama yapabilir.",
                a("READ_PHONE_STATE"), a("READ_PHONE_NUMBERS"), a("CALL_PHONE"), a("READ_CALL_LOG"),
                a("WRITE_CALL_LOG"), a("ANSWER_PHONE_CALLS"), a("PROCESS_OUTGOING_CALLS"),
                a("USE_SIP"), "com.android.voicemail.permission.ADD_VOICEMAIL"));
        l.add(new PermGroup("calendar", "Takvim", "calendar", 5,
                "Takvim etkinliklerini okuyabilir veya ekleyebilir.",
                a("READ_CALENDAR"), a("WRITE_CALENDAR")));
        l.add(new PermGroup("media", "Fotoğraf ve video", "image", 6,
                "Galerindeki fotoğraf ve videolara (ve çekildikleri konuma) erişebilir.",
                a("READ_MEDIA_IMAGES"), a("READ_MEDIA_VIDEO"), a("READ_MEDIA_VISUAL_USER_SELECTED"),
                a("ACCESS_MEDIA_LOCATION")));
        l.add(new PermGroup("files", "Dosyalar ve ses", "folder", 5,
                "Depolamadaki dosyalara ve ses kayıtlarına erişebilir. Eski Android sürümlerinde fotoğraflar da bu izne bağlıdır.",
                a("READ_EXTERNAL_STORAGE"), a("WRITE_EXTERNAL_STORAGE"), ALL_FILES, a("READ_MEDIA_AUDIO")));
        l.add(new PermGroup("notif", "Bildirim", "bell", 1,
                "Sana bildirim gönderebilir.", a("POST_NOTIFICATIONS")));
        l.add(new PermGroup("nearby", "Bluetooth ve yakındaki cihazlar", "radar", 3,
                "Yakındaki cihazları tarayabilir, eşleşmiş cihazlara bağlanabilir.",
                a("BLUETOOTH_CONNECT"), a("BLUETOOTH_SCAN"), a("BLUETOOTH_ADVERTISE"),
                a("NEARBY_WIFI_DEVICES"), a("UWB_RANGING")));
        l.add(new PermGroup("body", "Vücut sensörleri ve aktivite", "heart", 4,
                "Nabız gibi sensör verilerine ve adım/aktivite tanımaya erişebilir.",
                a("BODY_SENSORS"), a("BODY_SENSORS_BACKGROUND"), a("ACTIVITY_RECOGNITION")));
        ALL = Collections.unmodifiableList(l);
        for (PermGroup g : l) {
            BY_ID.put(g.id, g);
            for (String p : g.perms) BY_PERM.put(p, g);
        }
        LABELS.put(a("CAMERA"), "Kamera");
        LABELS.put(a("RECORD_AUDIO"), "Mikrofon");
        LABELS.put(a("ACCESS_FINE_LOCATION"), "Kesin konum");
        LABELS.put(a("ACCESS_COARSE_LOCATION"), "Yaklaşık konum");
        LABELS.put(BG_LOCATION, "Arka planda konum");
        LABELS.put(a("READ_CONTACTS"), "Kişileri okuma");
        LABELS.put(a("WRITE_CONTACTS"), "Kişileri değiştirme");
        LABELS.put(a("GET_ACCOUNTS"), "Hesap listesi");
        LABELS.put(a("READ_SMS"), "SMS okuma");
        LABELS.put(a("SEND_SMS"), "SMS gönderme");
        LABELS.put(a("RECEIVE_SMS"), "SMS alma");
        LABELS.put(a("RECEIVE_MMS"), "MMS alma");
        LABELS.put(a("RECEIVE_WAP_PUSH"), "WAP push alma");
        LABELS.put(a("READ_PHONE_STATE"), "Telefon durumu");
        LABELS.put(a("READ_PHONE_NUMBERS"), "Telefon numarası");
        LABELS.put(a("CALL_PHONE"), "Arama yapma");
        LABELS.put(a("READ_CALL_LOG"), "Arama kaydını okuma");
        LABELS.put(a("WRITE_CALL_LOG"), "Arama kaydını değiştirme");
        LABELS.put(a("ANSWER_PHONE_CALLS"), "Aramayı yanıtlama");
        LABELS.put(a("PROCESS_OUTGOING_CALLS"), "Giden aramaları izleme");
        LABELS.put(a("USE_SIP"), "SIP araması");
        LABELS.put("com.android.voicemail.permission.ADD_VOICEMAIL", "Sesli mesaj ekleme");
        LABELS.put(a("READ_CALENDAR"), "Takvimi okuma");
        LABELS.put(a("WRITE_CALENDAR"), "Takvimi değiştirme");
        LABELS.put(a("READ_MEDIA_IMAGES"), "Fotoğraflar");
        LABELS.put(a("READ_MEDIA_VIDEO"), "Videolar");
        LABELS.put(a("READ_MEDIA_VISUAL_USER_SELECTED"), "Seçili fotoğraf/video");
        LABELS.put(a("ACCESS_MEDIA_LOCATION"), "Fotoğraf konum bilgisi");
        LABELS.put(a("READ_EXTERNAL_STORAGE"), "Depolamayı okuma");
        LABELS.put(a("WRITE_EXTERNAL_STORAGE"), "Depolamaya yazma");
        LABELS.put(ALL_FILES, "Tüm dosyalara erişim");
        LABELS.put(a("READ_MEDIA_AUDIO"), "Ses dosyaları");
        LABELS.put(a("POST_NOTIFICATIONS"), "Bildirim gönderme");
        LABELS.put(a("BLUETOOTH_CONNECT"), "Bluetooth bağlantısı");
        LABELS.put(a("BLUETOOTH_SCAN"), "Bluetooth tarama");
        LABELS.put(a("BLUETOOTH_ADVERTISE"), "Bluetooth yayını");
        LABELS.put(a("NEARBY_WIFI_DEVICES"), "Yakındaki Wi-Fi cihazları");
        LABELS.put(a("UWB_RANGING"), "UWB mesafe ölçümü");
        LABELS.put(a("BODY_SENSORS"), "Vücut sensörleri");
        LABELS.put(a("BODY_SENSORS_BACKGROUND"), "Arka planda vücut sensörleri");
        LABELS.put(a("ACTIVITY_RECOGNITION"), "Fiziksel aktivite");
    }

    public static PermGroup byId(String id) {
        return BY_ID.get(id);
    }

    public static PermGroup forPermission(String perm) {
        return BY_PERM.get(perm);
    }

    public static String label(String perm) {
        String s = LABELS.get(perm);
        if (s != null) return s;
        int i = perm.lastIndexOf('.');
        return i >= 0 ? perm.substring(i + 1) : perm;
    }
}
