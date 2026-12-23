package com.sharat.ghatakoss.ota;

public final class StrykerEndpoints {

    /** GhatakOSS fork: runtime assets are mirrored into this fork's own GitHub releases. */
    public static final String GITHUB_REPO = "https://github.com/SHARAT-S-UNNITHAN/GhatakOSS";

    public static final String MANIFEST_URL =
            "https://raw.githubusercontent.com/SHARAT-S-UNNITHAN/GhatakOSS/main/stryker_manifest.json";

    private static final String RELEASES =
            "https://github.com/SHARAT-S-UNNITHAN/GhatakOSS/releases/download/";

    public static final String FALLBACK_CHROOT_64 = RELEASES + "chroot-650/chroot64-debian.tar.gz";

    private static final String ROOTLESS_MAIN = RELEASES + "rootless-main/";
    private static final String ROOTLESS_650 = RELEASES + "rootless-650/";
    public static final String FALLBACK_ROOTLESS_QEMU     = ROOTLESS_MAIN + "qemu-system-aarch64";
    public static final String FALLBACK_ROOTLESS_KERNEL   = ROOTLESS_650 + "Image";
    public static final String FALLBACK_ROOTLESS_LIBSLIRP = ROOTLESS_MAIN + "libslirp.so";
    public static final String FALLBACK_ROOTLESS_INITRD   = ROOTLESS_650 + "initrd.img";
    public static final String FALLBACK_ROOTLESS_ROOTFS   = ROOTLESS_650 + "rootfs.imgz";

    public static final String PREFS = "stryker_ota";

    private StrykerEndpoints() {
    }
}
