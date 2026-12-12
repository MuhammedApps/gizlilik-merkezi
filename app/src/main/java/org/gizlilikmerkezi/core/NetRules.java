package org.gizlilikmerkezi.core;

/** Ölçülen ağ ve güvenlik değerlerini yorumlayan saf kurallar (PDF 5 ve 6). */
public final class NetRules {
    private NetRules() {
    }

    /** ScanResult.capabilities metninden Wi-Fi güvenlik türü. */
    public static String wifiSecurity(String caps) {
        if (caps == null) return null;
        String c = caps.toUpperCase(java.util.Locale.ROOT);
        if (c.contains("SAE")) return "WPA3";
        if (c.contains("OWE")) return "OWE";
        if (c.contains("WPA2") || c.contains("RSN")) return "WPA2";
        if (c.contains("WPA")) return "WPA";
        if (c.contains("WEP")) return "WEP";
        return "Açık";
    }

    public static Status wifiStatus(String sec) {
        if (sec == null) return Status.UNKNOWN;
        if (sec.equals("WPA3") || sec.equals("WPA2") || sec.equals("OWE")) return Status.OK;
        if (sec.equals("WPA")) return Status.WARN;
        return Status.FAIL; // WEP, Açık
    }

    public static String band(int mhz) {
        if (mhz >= 2400 && mhz < 2500) return "2,4 GHz";
        if (mhz >= 4900 && mhz < 5900) return "5 GHz";
        if (mhz >= 5925 && mhz <= 7125) return "6 GHz";
        return mhz > 0 ? mhz + " MHz" : "bilinmiyor";
    }

    /** Settings.Global private_dns_mode: off | opportunistic | hostname | null */
    public static Status privateDnsStatus(String mode) {
        if (mode == null) return Status.UNKNOWN;
        if (mode.equals("hostname")) return Status.OK;
        if (mode.equals("opportunistic")) return Status.INFO;
        if (mode.equals("off")) return Status.WARN;
        return Status.UNKNOWN;
    }

    public static String privateDnsLabel(String mode, String host) {
        if (mode == null) return "okunamadı";
        if (mode.equals("hostname")) return "Açık: " + (host == null ? "?" : host);
        if (mode.equals("opportunistic")) return "Otomatik (sunucu destekliyorsa şifreli)";
        if (mode.equals("off")) return "Kapalı";
        return mode;
    }

    public static Status patchStatus(long patchMs, long now) {
        if (patchMs <= 0) return Status.UNKNOWN;
        long days = (now - patchMs) / 86400000L;
        if (days <= 120) return Status.OK;
        if (days <= 240) return Status.WARN;
        return Status.FAIL;
    }

    public static long patchAgeDays(long patchMs, long now) {
        return patchMs <= 0 ? -1 : (now - patchMs) / 86400000L;
    }

    public static Status lockTimeoutStatus(long ms) {
        if (ms <= 0) return Status.UNKNOWN;
        if (ms <= 60000) return Status.OK;
        if (ms <= 300000) return Status.INFO;
        return Status.WARN;
    }

    public static Status androidVersionStatus(int sdk) {
        if (sdk < 30) return Status.FAIL;
        if (sdk < 34) return Status.WARN;
        return Status.OK;
    }

    public static String androidName(int sdk) {
        switch (sdk) {
            case 24: return "7.0";
            case 25: return "7.1";
            case 26: return "8.0";
            case 27: return "8.1";
            case 28: return "9";
            case 29: return "10";
            case 30: return "11";
            case 31: return "12";
            case 32: return "12L";
            case 33: return "13";
            case 34: return "14";
            case 35: return "15";
            case 36: return "16";
            default: return "API " + sdk;
        }
    }

    public static String ipv4(int little) {
        return (little & 0xff) + "." + ((little >> 8) & 0xff) + "." + ((little >> 16) & 0xff) + "." + ((little >>> 24) & 0xff);
    }

    public static String rssiLabel(int rssi) {
        if (rssi >= -55) return "çok iyi";
        if (rssi >= -67) return "iyi";
        if (rssi >= -80) return "orta";
        return "zayıf";
    }
}
