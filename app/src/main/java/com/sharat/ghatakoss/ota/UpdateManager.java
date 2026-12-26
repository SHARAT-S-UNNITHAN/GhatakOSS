package com.sharat.ghatakoss.ota;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sharat.ghatakoss.R;

public final class UpdateManager {

    private static final String KEY_SKIP = "ota_skip_version";

    private UpdateManager() {
    }

    public static void checkAndPrompt(Activity activity) {
        checkAndPrompt(activity, false);
    }

    /**
     * Checks the OTA manifest. When automatic updates are enabled (default) the update is
     * downloaded and applied automatically; otherwise the original manual update dialog is shown.
     */
    public static void checkAndPrompt(Activity activity, boolean force) {
        if (activity == null) {
            return;
        }
        final Context appContext = activity.getApplicationContext();
        Thread t = new Thread(() -> {
            RemoteManifest manifest = ManifestService.fetch(appContext);
            if (manifest == null || !AutoUpdater.isValidUpdate(manifest.app)) {
                return;
            }
            final RemoteManifest.AppUpdate app = manifest.app;
            if (AutoUpdater.isEnabled(appContext)) {
                AutoUpdater.handleForeground(activity, app, force);
                return;
            }
            final SharedPreferences prefs = ManifestService.prefs(appContext);
            if (!force && !app.mandatory && prefs.getInt(KEY_SKIP, 0) == app.versionCode) {
                return;
            }
            activity.runOnUiThread(() -> showDialog(activity, app, prefs));
        }, "ghatak-update-check");
        t.setDaemon(true);
        t.start();
    }

    private static void showDialog(Activity activity, RemoteManifest.AppUpdate app,
                                   SharedPreferences prefs) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String message = activity.getString(R.string.ota_dialog_body, app.versionName);
        if (app.changelog != null && !app.changelog.isEmpty()) {
            message = message + "\n\n" + app.changelog;
        }
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.ota_dialog_title)
                .setMessage(message)
                .setCancelable(!app.mandatory)
                .setPositiveButton(R.string.ota_dialog_update, (dialog, which) -> downloadAndInstall(activity, app));
        if (!app.mandatory) {
            builder.setNegativeButton(R.string.ota_dialog_later, null);
            builder.setNeutralButton(R.string.ota_dialog_skip,
                    (dialog, which) -> prefs.edit().putInt(KEY_SKIP, app.versionCode).apply());
        }
        builder.show();
    }

    /** Manual update path used when automatic updates are turned off. */
    public static void downloadAndInstall(Activity activity, RemoteManifest.AppUpdate app) {
        final Context appContext = activity.getApplicationContext();
        if (!AutoUpdater.canInstall(activity)) {
            requestUnknownSources(activity);
            return;
        }
        Toast.makeText(appContext, R.string.ota_downloading, Toast.LENGTH_SHORT).show();
        Thread t = new Thread(() -> {
            if (!AutoUpdater.downloadForManualInstall(appContext, app)) {
                return;
            }
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                AutoUpdater.launchInstaller(activity, AutoUpdater.apkFile(activity));
            });
        }, "ghatak-update-download");
        t.setDaemon(true);
        t.start();
    }

    private static void requestUnknownSources(Activity activity) {
        Toast.makeText(activity, R.string.ota_enable_unknown_sources, Toast.LENGTH_LONG).show();
        try {
            activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName())));
        } catch (Exception e) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES));
            } catch (Exception ignored) {
            }
        }
    }
}
