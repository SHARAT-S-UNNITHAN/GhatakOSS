package com.sharat.ghatakoss.ota;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;

public final class ManifestService {

    private static final int MAX_MANIFEST_BYTES = 512 * 1024;
    private static final String KEY_CACHE = "manifest_cache";

    private ManifestService() {
    }

    public static RemoteManifest fetch(Context context) {
        SharedPreferences prefs = prefs(context);
        try {
            String json = Net.getString(GhatakEndpoints.MANIFEST_URL, MAX_MANIFEST_BYTES);
            RemoteManifest manifest = RemoteManifest.fromJson(json);
            prefs.edit().putString(KEY_CACHE, json).apply();
            return manifest;
        } catch (Exception e) {
            return cached(context);
        }
    }

    public static RemoteManifest cached(Context context) {
        String json = prefs(context).getString(KEY_CACHE, null);
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            return RemoteManifest.fromJson(json);
        } catch (JSONException e) {
            return null;
        }
    }

    /** Removes the cached manifest JSON so the next check fetches a fresh copy. */
    public static void clearCache(Context context) {
        prefs(context).edit().remove(KEY_CACHE).commit();
    }

    static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(GhatakEndpoints.PREFS, Context.MODE_PRIVATE);
    }
}
