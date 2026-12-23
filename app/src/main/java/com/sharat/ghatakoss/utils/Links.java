package com.sharat.ghatakoss.utils;

/**
 * GhatakOSS fork links. Everything user-facing points at the fork's own GitHub repository
 * (releases, issues, docs) so users get the fork's APK and support, not upstream's.
 */
public final class Links {

    /** Canonical GhatakOSS repository. */
    public static final String GITHUB = "https://github.com/SHARAT-S-UNNITHAN/GhatakOSS";

    /** Project docs / README (shown as "Fork & docs"). */
    public static final String SITE = GITHUB + "#readme";

    /** Fork releases page (APK downloads, runtime assets, changelog). */
    public static final String RELEASES = GITHUB + "/releases";

    /** Fork issue tracker. */
    public static final String ISSUES = GITHUB + "/issues";

    /** Upstream project GhatakOSS is forked from (kept for GPL-3.0 attribution). */
    public static final String UPSTREAM = "https://github.com/zalexdev/strykerapp";

    /** Legacy aliases: About screen "channel" / "chat" slots now open fork releases / issues. */
    public static final String BLOG = RELEASES;

    public static final String CHAT = ISSUES;

    private Links() {
    }
}
