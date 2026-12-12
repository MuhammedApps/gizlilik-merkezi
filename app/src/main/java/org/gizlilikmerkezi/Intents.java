package org.gizlilikmerkezi;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;

/**
 * Android sistem ayarlarına yönlendirme. Her ekran için birden çok aday verilir;
 * ilk çözülebilen açılır (üretici arayüzleri farklı olabilir).
 */
public final class Intents {
    private Intents() {
    }

    private static Intent[] chain(Intent... i) {
        return i;
    }

    public static Intent[] privacyDashboard() {
        return chain(new Intent("android.intent.action.REVIEW_PERMISSION_USAGE"),
                new Intent("android.settings.PRIVACY_SETTINGS"), new Intent(Settings.ACTION_SETTINGS));
    }

    public static Intent[] permissionManager() {
        return chain(new Intent("android.intent.action.MANAGE_PERMISSIONS"),
                new Intent("android.settings.PRIVACY_SETTINGS"), new Intent(Settings.ACTION_SETTINGS));
    }

    public static Intent[] appDetails(String pkg) {
        return chain(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null)));
    }

    public static Intent[] appPermissions(String pkg) {
        return chain(new Intent("android.intent.action.MANAGE_APP_PERMISSIONS").putExtra("android.intent.extra.PACKAGE_NAME", pkg),
                new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null)));
    }

    public static Intent[] adsSettings() {
        return chain(new Intent("com.google.android.gms.settings.ADS_PRIVACY"),
                new Intent("android.settings.PRIVACY_SETTINGS"), new Intent(Settings.ACTION_SETTINGS));
    }

    public static Intent[] security() {
        return chain(new Intent(Settings.ACTION_SECURITY_SETTINGS), new Intent(Settings.ACTION_SETTINGS));
    }

    public static Intent[] setLock() {
        return chain(new Intent(DevicePolicyManager.ACTION_SET_NEW_PASSWORD), new Intent(Settings.ACTION_SECURITY_SETTINGS));
    }

    public static Intent[] wifi() {
        return chain(new Intent(Settings.ACTION_WIFI_SETTINGS), new Intent(Settings.ACTION_WIRELESS_SETTINGS));
    }

    public static Intent[] vpn() {
        return chain(new Intent("android.net.vpn.SETTINGS"), new Intent(Settings.ACTION_WIRELESS_SETTINGS));
    }

    public static Intent[] privateDns() {
        return chain(new Intent(Settings.ACTION_WIRELESS_SETTINGS), new Intent(Settings.ACTION_SETTINGS));
    }

    public static Intent[] unknownSources() {
        return chain(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES"), new Intent(Settings.ACTION_SECURITY_SETTINGS));
    }

    public static Intent[] playProtect() {
        Intent a = new Intent().setComponent(new ComponentName("com.google.android.gms",
                "com.google.android.gms.security.settings.VerifyAppsSettingsActivity"));
        Intent store = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage("com.android.vending");
        return chain(a, store, new Intent(Settings.ACTION_SECURITY_SETTINGS));
    }

    public static Intent[] usageAccess() {
        return chain(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS), new Intent(Settings.ACTION_SECURITY_SETTINGS));
    }

    public static Intent[] notificationListeners() {
        return chain(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"), new Intent(Settings.ACTION_SECURITY_SETTINGS));
    }

    public static Intent[] accessibility() {
        return chain(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS), new Intent(Settings.ACTION_SETTINGS));
    }

    public static Intent[] overlay() {
        return chain(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION"), new Intent(Settings.ACTION_SECURITY_SETTINGS));
    }

    public static Intent[] developer() {
        return chain(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS), new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS));
    }

    public static Intent[] systemUpdate() {
        return chain(new Intent("android.settings.SYSTEM_UPDATE_SETTINGS"), new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS));
    }

    public static Intent[] notificationSettings() {
        return chain(new Intent("android.settings.NOTIFICATION_SETTINGS"), new Intent(Settings.ACTION_SETTINGS));
    }

    public static Intent[] location() {
        return chain(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
    }

    public static Intent[] ownNotifications(String pkg) {
        return chain(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", pkg),
                new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null)));
    }

    public static Intent[] web(String url) {
        return chain(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
    }
}
