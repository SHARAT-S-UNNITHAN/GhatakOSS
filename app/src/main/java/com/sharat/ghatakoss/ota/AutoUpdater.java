package com.sharat.ghatakoss.ota;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.NotificationCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sharat.ghatakoss.BuildConfig;
import com.sharat.ghatakoss.R;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.util.concurrent.TimeUnit;

/**
 * Automatic self-update pipeline for GhatakOSS.
 *
 * <p>A WorkManager job checks the OTA manifest every 15 minutes (and immediately at app start).
 * When a newer {@code app} entry is published, the APK is downloaded in the background,
 * verified against the manifest SHA-256, and installed. On rooted devices the install is fully
 * silent via {@code su} + {@code pm install -r}; otherwise Android requires the system package
 * installer confirmation, so a notification and the foreground installer are used.</p>
 */
public final class AutoUpdater {

    public static final String KEY_AUTO_UPDATE = "ota_auto_update";
    static final String KEY_PENDING_VERSION = "ota_pending_version";
    static final String KEY_PERMISSION_PROMPTED = "ota_permission_prompted_version";
    private static final String KEY_INSTALL_NOTIFIED = "ota_install_notified_version";
    private static final String APK_NAME = "ghatak-update.apk";
    private static final String ROOT_STAGING_PATH = "/data/local/tmp/ghatak-update.apk";

    /** Serializes the "download -> install" decision so the worker and UI never race. */
    private static final Object APPLY_LOCK = new Object();
    /** Serializes file writes to the shared .part/.apk files. */
    private static final Object DOWNLOAD_LOCK = new Object();

    private AutoUpdater() {
    }

    public static boolean isEnabled(Context context) {
        return ManifestService.prefs(context).getBoolean(KEY_AUTO_UPDATE, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        ManifestService.prefs(context).edit().putBoolean(KEY_AUTO_UPDATE, enabled).apply();
        if (enabled) {
            UpdateScheduler.runNow(context);
        }
    }

    /**
     * Clears every cached piece of update state: the downloaded APK and any partial download,
     * pending/permission/notification flags, the cached OTA manifest and update notifications.
     * The automatic-updates toggle itself is kept; when it is enabled a fresh check is queued
     * immediately. Safe to call from a background thread.
     *
     * @return true when a downloaded file or stored update flag was present and cleared.
     */
    public static boolean clearUpdateData(Context context) {
        final Context app = context.getApplicationContext();
        UpdateScheduler.cancelNow(app);
        NotificationCenter.cancelUpdate(app);
        boolean cleared = false;
        synchronized (APPLY_LOCK) {
            synchronized (DOWNLOAD_LOCK) {
                File apk = apkFile(app);
                File part = new File(apk.getAbsolutePath() + ".part");
                if (apk.exists()) {
                    cleared = true;
                    //noinspection ResultOfMethodCallIgnored
                    apk.delete();
                }
                if (part.exists()) {
                    cleared = true;
                    //noinspection ResultOfMethodCallIgnored
                    part.delete();
                }
                SharedPreferences prefs = ManifestService.prefs(app);
                if (prefs.contains(KEY_PENDING_VERSION)
                        || prefs.contains(KEY_PERMISSION_PROMPTED)
                        || prefs.contains(KEY_INSTALL_NOTIFIED)) {
                    cleared = true;
                }
                // Commit so the cleared state is visible before a fresh check starts.
                prefs.edit()
                        .remove(KEY_PENDING_VERSION)
                        .remove(KEY_PERMISSION_PROMPTED)
                        .remove(KEY_INSTALL_NOTIFIED)
                        .commit();
                ManifestService.clearCache(app);
            }
        }
        // Dismiss anything a just-finished download may have posted.
        NotificationCenter.cancelUpdate(app);
        if (isEnabled(app)) {
            UpdateScheduler.runNow(app);
        }
        return cleared;
    }

    public static File apkFile(Context context) {
        return new File(context.getApplicationContext().getFilesDir(), APK_NAME);
    }

    /** A manifest app entry is actionable only when it is newer, HTTPS and hash-pinned. */
    public static boolean isValidUpdate(RemoteManifest.AppUpdate app) {
        return app != null
                && app.versionCode > BuildConfig.VERSION_CODE
                && app.url != null && app.url.startsWith("https://")
                && app.sha256 != null && !app.sha256.isEmpty();
    }

    public static boolean hasVerifiedApk(Context context, RemoteManifest.AppUpdate app) {
        if (app == null) return false;
        File apk = apkFile(context);
        if (!apk.isFile()) return false;
        if (app.size > 0 && apk.length() != app.size) return false;
        try {
            return sha256(apk).equalsIgnoreCase(app.sha256);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean canInstall(Context context) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                || context.getPackageManager().canRequestPackageInstalls();
    }

    /**
     * Background entry point used by {@link UpdateWorker}. Downloads and installs the newest
     * release when auto-update is enabled. Never throws.
     */
    public static void checkBackground(Context context, RemoteManifest manifest) {
        final Context app = context.getApplicationContext();
        if (!isEnabled(app)) return;
        try {
            if (manifest == null) {
                manifest = ManifestService.fetch(app);
            }
            if (manifest == null || !isValidUpdate(manifest.app)) return;
            final RemoteManifest.AppUpdate update = manifest.app;
            synchronized (APPLY_LOCK) {
                File apk = ensureDownloaded(app, update, true);
                if (apk == null) return;
                if (tryRootInstall(app, apk)) {
                    // Package manager replaces the app and kills this process; nothing else to do.
                    return;
                }
                notifyInstallReady(app, update);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Foreground entry point used when the app opens (or the update notification is tapped).
     * With auto-update on it downloads/installs automatically; with it off the caller shows the
     * manual prompt instead.
     */
    public static void handleForeground(final Activity activity,
                                        final RemoteManifest.AppUpdate update,
                                        final boolean force) {
        if (activity == null || !isValidUpdate(update)) return;
        final Context appContext = activity.getApplicationContext();

        // Already downloaded and verified on an earlier run: install right away.
        if (hasVerifiedApk(appContext, update)) {
            activity.runOnUiThread(() -> installForeground(activity, update, force));
            return;
        }

        Thread t = new Thread(() -> {
            File apk;
            boolean rootInstalled;
            synchronized (APPLY_LOCK) {
                if (hasVerifiedApk(appContext, update)) {
                    apk = apkFile(appContext);
                } else {
                    apk = ensureDownloaded(appContext, update, true);
                    if (apk == null) return;
                }
                rootInstalled = tryRootInstall(appContext, apk);
            }
            if (rootInstalled) {
                return; // process is being replaced by the new version
            }
            notifyInstallReady(appContext, update);
            activity.runOnUiThread(() -> {
                if (isResumed(activity)) {
                    installForeground(activity, update, force);
                }
            });
        }, "ghatak-update-apply");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Manual path (auto-update turned off): download with progress notification, then launch the
     * system installer. Must be called from a background thread.
     */
    public static boolean downloadForManualInstall(Context context, RemoteManifest.AppUpdate update) {
        if (!isValidUpdate(update)) return false;
        File apk = ensureDownloaded(context, update, true);
        return apk != null && hasVerifiedApk(context, update);
    }

    public static void launchInstaller(Activity activity, File apk) {
        try {
            Uri uri = FileProvider.getUriForFile(activity,
                    BuildConfig.APPLICATION_ID + ".provider", apk);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(activity, R.string.ota_install_launch_failed, Toast.LENGTH_LONG).show();
        }
    }

    /** Returns the verified APK file, downloading it if needed, or null on failure. */
    static File ensureDownloaded(final Context context, final RemoteManifest.AppUpdate app,
                                 boolean showProgress) {
        synchronized (DOWNLOAD_LOCK) {
            if (!isValidUpdate(app)) return null;
            final File apk = apkFile(context);
            if (hasVerifiedApk(context, app)) return apk;
            if (apk.exists()) {
                //noinspection ResultOfMethodCallIgnored
                apk.delete();
            }

            NotificationCenter.ensureChannel(context);
            final NotificationManager nm =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            final NotificationCompat.Builder builder;
            if (showProgress && nm != null) {
                builder = new NotificationCompat.Builder(context, NotificationCenter.CHANNEL_ID)
                        .setSmallIcon(R.drawable.bolt)
                        .setContentTitle(context.getString(R.string.ota_download_progress_title))
                        .setContentText(context.getString(R.string.ota_download_progress_body,
                                app.versionName))
                        .setOngoing(true)
                        .setOnlyAlertOnce(true)
                        .setProgress(100, 0, true);
                notifyQuietly(nm, NotificationCenter.OTA_PROGRESS_ID, builder);
            } else {
                builder = null;
            }

            VerifiedDownloader.Result result = VerifiedDownloader.download(
                    app.url, apk, app.sha256, app.size,
                    (downloaded, total) -> {
                        if (builder != null && total > 0) {
                            int percent = (int) Math.min(100L, (downloaded * 100L) / total);
                            builder.setProgress(100, percent, false);
                            notifyQuietly(nm, NotificationCenter.OTA_PROGRESS_ID, builder);
                        }
                    });

            if (nm != null) {
                try {
                    nm.cancel(NotificationCenter.OTA_PROGRESS_ID);
                } catch (Exception ignored) {
                }
            }

            SharedPreferences prefs = ManifestService.prefs(context);
            if (!result.ok) {
                if (apk.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    apk.delete();
                }
                prefs.edit().remove(KEY_PENDING_VERSION).apply();
                toastOnMain(context, R.string.ota_download_failed);
                return null;
            }
            prefs.edit().putInt(KEY_PENDING_VERSION, app.versionCode).apply();
            return apk;
        }
    }

    private static void installForeground(Activity activity, RemoteManifest.AppUpdate update,
                                          boolean force) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (!canInstall(activity)) {
            if (force || markPermissionPrompted(activity, update.versionCode)) {
                showPermissionDialog(activity);
            } else {
                notifyInstallReady(activity.getApplicationContext(), update);
            }
            return;
        }
        NotificationCenter.cancelUpdate(activity);
        launchInstaller(activity, apkFile(activity));
    }

    /** @return true if this is the first permission prompt for this version. */
    private static boolean markPermissionPrompted(Context context, int versionCode) {
        SharedPreferences prefs = ManifestService.prefs(context);
        if (prefs.getInt(KEY_PERMISSION_PROMPTED, 0) == versionCode) {
            return false;
        }
        prefs.edit().putInt(KEY_PERMISSION_PROMPTED, versionCode).apply();
        return true;
    }

    private static void showPermissionDialog(Activity activity) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.ota_install_permission_title)
                .setMessage(R.string.ota_install_permission_body)
                .setPositiveButton(R.string.ota_install_permission_open,
                        (d, w) -> openUnknownSourcesSettings(activity))
                .setNegativeButton(R.string.ota_dialog_later, null)
                .show();
        dialog.setCanceledOnTouchOutside(true);
    }

    private static void openUnknownSourcesSettings(Activity activity) {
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

    private static void notifyInstallReady(Context context, RemoteManifest.AppUpdate update) {
        SharedPreferences prefs = ManifestService.prefs(context);
        if (prefs.getInt(KEY_INSTALL_NOTIFIED, 0) == update.versionCode) {
            return;
        }
        NotificationCenter.postInstallReady(context, update.versionName);
        prefs.edit().putInt(KEY_INSTALL_NOTIFIED, update.versionCode).apply();
    }

    private static boolean isResumed(Activity activity) {
        if (activity.isFinishing() || activity.isDestroyed()) return false;
        if (activity instanceof LifecycleOwner) {
            return ((LifecycleOwner) activity).getLifecycle().getCurrentState()
                    .isAtLeast(Lifecycle.State.RESUMED);
        }
        return true;
    }

    /**
     * Silent install through root ({@code su} + {@code pm install -r}). The APK is staged to
     * /data/local/tmp first so the package manager can always read it regardless of SELinux
     * app-data restrictions. Returns true only when the package manager reports Success.
     */
    private static boolean tryRootInstall(Context context, File apk) {
        Process process = null;
        try {
            process = new ProcessBuilder("su").redirectErrorStream(true).start();
            final Process p = process;
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            Thread reader = new Thread(() -> {
                byte[] buf = new byte[4096];
                int n;
                try (InputStream in = p.getInputStream()) {
                    while ((n = in.read(buf)) != -1) {
                        synchronized (out) {
                            out.write(buf, 0, n);
                        }
                    }
                } catch (IOException ignored) {
                }
            }, "ghatak-su-reader");
            reader.setDaemon(true);
            reader.start();

            String script = "cp " + shellQuote(apk.getAbsolutePath()) + " " + ROOT_STAGING_PATH + "\n"
                    + "chmod 644 " + ROOT_STAGING_PATH + "\n"
                    + "pm install -r -d " + ROOT_STAGING_PATH + "\n"
                    + "echo GHATAK_PM_EXIT=$?\n"
                    + "rm -f " + ROOT_STAGING_PATH + "\n"
                    + "exit\n";
            try (OutputStream stdin = process.getOutputStream()) {
                stdin.write(script.getBytes("UTF-8"));
                stdin.flush();
            }

            long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(180L);
            int exit = Integer.MIN_VALUE;
            while (true) {
                try {
                    exit = process.exitValue();
                    break;
                } catch (IllegalThreadStateException running) {
                    if (System.currentTimeMillis() > deadline) {
                        process.destroy();
                        return false;
                    }
                    try {
                        Thread.sleep(200L);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        process.destroy();
                        return false;
                    }
                }
            }
            reader.join(2000L);

            String output;
            synchronized (out) {
                output = out.toString("UTF-8");
            }
            if (output.contains("Success") && output.contains("GHATAK_PM_EXIT=0")) {
                clearPending(context);
                return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        } finally {
            if (process != null) {
                try {
                    process.destroy();
                } catch (Exception ignored) {
                }
            }
        }
    }

    private static void clearPending(Context context) {
        try {
            ManifestService.prefs(context).edit().remove(KEY_PENDING_VERSION).apply();
        } catch (Exception ignored) {
        }
    }

    private static String shellQuote(String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }

    private static String sha256(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new FileInputStream(file)) {
            byte[] buffer = new byte[256 * 1024];
            int n;
            while ((n = in.read(buffer)) != -1) {
                digest.update(buffer, 0, n);
            }
        }
        byte[] bytes = digest.digest();
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    private static void notifyQuietly(NotificationManager nm, int id,
                                      NotificationCompat.Builder builder) {
        if (nm == null) return;
        try {
            nm.notify(id, builder.build());
        } catch (SecurityException ignored) {
        }
    }

    private static void toastOnMain(Context context, int resId) {
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(context, resId, Toast.LENGTH_LONG).show());
    }
}
