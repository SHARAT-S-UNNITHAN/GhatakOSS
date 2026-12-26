package com.sharat.ghatakoss.ui;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.StyleRes;

import com.sharat.ghatakoss.R;

/**
 * Concept G (Soft UI / Claymorphism) palette engine.
 *
 * <p>24 Material 3 colour palettes with light and dark (values / values-night) tonal roles.
 * The chosen palette is persisted in dedicated UI prefs and applied before
 * {@code super.onCreate()} in every GhatakOSS activity via {@link #apply(Activity)}.</p>
 */
public final class GhatakThemeManager {

    private static final String PREFS = "ghatak_ui";
    private static final String KEY_PALETTE = "soft_ui_palette";

    /** Immutable palette descriptor used by the theme picker and the theme engine. */
    public static final class Palette {
        @NonNull public final String id;
        @NonNull public final String name;
        @ColorInt public final int lightPrimary;
        @ColorInt public final int lightSurface;
        @ColorInt public final int lightBackground;
        @ColorInt public final int lightPrimaryContainer;
        @ColorInt public final int darkPrimary;
        @ColorInt public final int darkSurface;
        @ColorInt public final int darkBackground;
        @ColorInt public final int darkPrimaryContainer;
        @StyleRes public final int styleRes;
        @StyleRes public final int floatingStyleRes;

        Palette(@NonNull String id, @NonNull String name,
                @ColorInt int lightPrimary, @ColorInt int lightSurface, @ColorInt int lightBackground,
                @ColorInt int lightPrimaryContainer,
                @ColorInt int darkPrimary, @ColorInt int darkSurface, @ColorInt int darkBackground,
                @ColorInt int darkPrimaryContainer,
                @StyleRes int styleRes, @StyleRes int floatingStyleRes) {
            this.id = id;
            this.name = name;
            this.lightPrimary = lightPrimary;
            this.lightSurface = lightSurface;
            this.lightBackground = lightBackground;
            this.lightPrimaryContainer = lightPrimaryContainer;
            this.darkPrimary = darkPrimary;
            this.darkSurface = darkSurface;
            this.darkBackground = darkBackground;
            this.darkPrimaryContainer = darkPrimaryContainer;
            this.styleRes = styleRes;
            this.floatingStyleRes = floatingStyleRes;
        }
    }

    /** 24 Soft UI palettes. Order is stable: do not reorder (prefs store the index). */
    public static final Palette[] PALETTES = new Palette[] {
        new Palette("P01", "Mint Clay", 0xFF2F7D6B, 0xFFE8F3EE, 0xFFF1F8F5, 0xFFC8EEE0, 0xFF7FDBC5, 0xFF111D19, 0xFF0C1512, 0xFF1E5045, R.style.Theme_Ghatak_Palette_P01, R.style.Theme_GhatakFloatingDialog_Palette_P01),
        new Palette("P02", "Peach Clay", 0xFFD26A4E, 0xFFFAEAE2, 0xFFFDF4EF, 0xFFFFDCCF, 0xFFFFB4A2, 0xFF241713, 0xFF1A100D, 0xFF5C2D22, R.style.Theme_Ghatak_Palette_P02, R.style.Theme_GhatakFloatingDialog_Palette_P02),
        new Palette("P03", "Lavender Cloud", 0xFF7458B8, 0xFFF0EAF9, 0xFFF7F3FC, 0xFFE8DDFB, 0xFFCBB6FF, 0xFF1B1728, 0xFF13101C, 0xFF3D2E69, R.style.Theme_Ghatak_Palette_P03, R.style.Theme_GhatakFloatingDialog_Palette_P03),
        new Palette("P04", "Sky Putty", 0xFF2E72B8, 0xFFE7F1FA, 0xFFF1F7FD, 0xFFCFE5FA, 0xFF9CCAFF, 0xFF111C2B, 0xFF0B1420, 0xFF1E3C5A, R.style.Theme_Ghatak_Palette_P04, R.style.Theme_GhatakFloatingDialog_Palette_P04),
        new Palette("P05", "Rose Quartz", 0xFFB84A70, 0xFFF9E9F0, 0xFFFCF2F6, 0xFFFAD3E2, 0xFFFFB1CB, 0xFF26161D, 0xFF1B0F14, 0xFF5B2438, R.style.Theme_Ghatak_Palette_P05, R.style.Theme_GhatakFloatingDialog_Palette_P05),
        new Palette("P06", "Butter Cream", 0xFFA8771B, 0xFFFAF3E0, 0xFFFDF9EC, 0xFFFBE7B4, 0xFFF2CF6B, 0xFF221C10, 0xFF17130A, 0xFF4A3A10, R.style.Theme_Ghatak_Palette_P06, R.style.Theme_GhatakFloatingDialog_Palette_P06),
        new Palette("P07", "Sage Garden", 0xFF567A4B, 0xFFEAF3E6, 0xFFF3F8F0, 0xFFD5EACD, 0xFFA8D49A, 0xFF172117, 0xFF0F160D, 0xFF2D4A27, R.style.Theme_Ghatak_Palette_P07, R.style.Theme_GhatakFloatingDialog_Palette_P07),
        new Palette("P08", "Coral Reef", 0xFFD14B5E, 0xFFFAE8EA, 0xFFFDF2F3, 0xFFFFD3D9, 0xFFFFB1BA, 0xFF261619, 0xFF1A0F11, 0xFF5C2530, R.style.Theme_Ghatak_Palette_P08, R.style.Theme_GhatakFloatingDialog_Palette_P08),
        new Palette("P09", "Ocean Foam", 0xFF1F7F8C, 0xFFE4F2F4, 0xFFEFF8F9, 0xFFC5E9EC, 0xFF7AD6DF, 0xFF101E21, 0xFF0A1517, 0xFF164A52, R.style.Theme_Ghatak_Palette_P09, R.style.Theme_GhatakFloatingDialog_Palette_P09),
        new Palette("P10", "Lilac Mist", 0xFF8A5FA8, 0xFFF2EAF7, 0xFFF8F3FB, 0xFFEAD9F5, 0xFFDAB6F5, 0xFF1F1726, 0xFF16101B, 0xFF4A2F5E, R.style.Theme_Ghatak_Palette_P10, R.style.Theme_GhatakFloatingDialog_Palette_P10),
        new Palette("P11", "Apricot Sand", 0xFFC17A3A, 0xFFFAEFE2, 0xFFFDF6EE, 0xFFFADCB9, 0xFFF7BA7D, 0xFF241B12, 0xFF1A130C, 0xFF573A1C, R.style.Theme_Ghatak_Palette_P11, R.style.Theme_GhatakFloatingDialog_Palette_P11),
        new Palette("P12", "Matcha Latte", 0xFF5F7D3A, 0xFFEEF4E2, 0xFFF5F8EE, 0xFFDDEBC2, 0xFFB7D487, 0xFF1A2012, 0xFF12160B, 0xFF36461D, R.style.Theme_Ghatak_Palette_P12, R.style.Theme_GhatakFloatingDialog_Palette_P12),
        new Palette("P13", "Blueberry Milk", 0xFF4A5CB8, 0xFFE9ECFA, 0xFFF3F4FD, 0xFFD5DAFA, 0xFFB4BFFF, 0xFF171A2B, 0xFF0F111F, 0xFF2B3366, R.style.Theme_Ghatak_Palette_P13, R.style.Theme_GhatakFloatingDialog_Palette_P13),
        new Palette("P14", "Strawberry Mochi", 0xFFC24C7C, 0xFFFAE8F0, 0xFFFDF2F7, 0xFFFBD0E0, 0xFFFFB1D0, 0xFF26151F, 0xFF1B0E15, 0xFF5C2540, R.style.Theme_Ghatak_Palette_P14, R.style.Theme_GhatakFloatingDialog_Palette_P14),
        new Palette("P15", "Pistachio", 0xFF7A9A45, 0xFFEFF5E3, 0xFFF6F9EF, 0xFFE2EEC5, 0xFFC9E08F, 0xFF1B2113, 0xFF13170C, 0xFF3A4A1D, R.style.Theme_Ghatak_Palette_P15, R.style.Theme_GhatakFloatingDialog_Palette_P15),
        new Palette("P16", "Cotton Candy", 0xFF6C63D9, 0xFFEAE9FB, 0xFFF4F3FD, 0xFFDCDAFB, 0xFFC3BEFF, 0xFF19172B, 0xFF11101E, 0xFF38336B, R.style.Theme_Ghatak_Palette_P16, R.style.Theme_GhatakFloatingDialog_Palette_P16),
        new Palette("P17", "Terracotta", 0xFFA8573A, 0xFFF8EBE3, 0xFFFCF4EF, 0xFFF5D8C8, 0xFFF0B195, 0xFF241A15, 0xFF1A120E, 0xFF573422, R.style.Theme_Ghatak_Palette_P17, R.style.Theme_GhatakFloatingDialog_Palette_P17),
        new Palette("P18", "Glacier", 0xFF2E8B9E, 0xFFE6F1F4, 0xFFF0F7F9, 0xFFCBE6EC, 0xFF86DDEA, 0xFF101D21, 0xFF0A1417, 0xFF1D4652, R.style.Theme_Ghatak_Palette_P18, R.style.Theme_GhatakFloatingDialog_Palette_P18),
        new Palette("P19", "Honeycomb", 0xFFC77A12, 0xFFFAF2DE, 0xFFFDF8EC, 0xFFF8E3AF, 0xFFFFB95C, 0xFF221C11, 0xFF18130A, 0xFF4E3A13, R.style.Theme_Ghatak_Palette_P19, R.style.Theme_GhatakFloatingDialog_Palette_P19),
        new Palette("P20", "Orchid", 0xFFA64BA0, 0xFFF6E8F5, 0xFFFBF2FA, 0xFFF2D3F0, 0xFFF3A9EC, 0xFF241721, 0xFF190F18, 0xFF582755, R.style.Theme_Ghatak_Palette_P20, R.style.Theme_GhatakFloatingDialog_Palette_P20),
        new Palette("P21", "Sea Salt", 0xFF507A76, 0xFFE7F0EF, 0xFFF1F7F6, 0xFFCDE6E2, 0xFF9ACFC8, 0xFF121D1C, 0xFF0C1414, 0xFF244641, R.style.Theme_Ghatak_Palette_P21, R.style.Theme_GhatakFloatingDialog_Palette_P21),
        new Palette("P22", "Ember", 0xFFC24A2E, 0xFFF9EAE4, 0xFFFCF3EF, 0xFFF8D3C6, 0xFFFFAE94, 0xFF241713, 0xFF1A100C, 0xFF5A2C1F, R.style.Theme_Ghatak_Palette_P22, R.style.Theme_GhatakFloatingDialog_Palette_P22),
        new Palette("P23", "Graphite", 0xFF4A545C, 0xFFECEEF0, 0xFFF5F6F7, 0xFFDCE0E3, 0xFFBFC8D0, 0xFF181B1E, 0xFF101214, 0xFF33393F, R.style.Theme_Ghatak_Palette_P23, R.style.Theme_GhatakFloatingDialog_Palette_P23),
        new Palette("P24", "Midnight Neon", 0xFF0E8A66, 0xFFE6F1EC, 0xFFF0F7F4, 0xFFC7EEE0, 0xFF5CF2B8, 0xFF0B1512, 0xFF060D0B, 0xFF0E4A37, R.style.Theme_Ghatak_Palette_P24, R.style.Theme_GhatakFloatingDialog_Palette_P24)
    };

    private GhatakThemeManager() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int selectedIndex(Context context) {
        int index = prefs(context).getInt(KEY_PALETTE, 0);
        if (index < 0 || index >= PALETTES.length) index = 0;
        return index;
    }

    @NonNull
    public static Palette selected(Context context) {
        return PALETTES[selectedIndex(context)];
    }

    public static void setSelected(Context context, int index) {
        if (index < 0 || index >= PALETTES.length) return;
        prefs(context).edit().putInt(KEY_PALETTE, index).apply();
    }

    /**
     * Applies the persisted Soft UI palette to an activity. Call this immediately before
     * {@code super.onCreate(...)}. Floating dialog activities keep their translucent window theme.
     */
    public static void apply(@NonNull Activity activity) {
        int index = selectedIndex(activity);
        boolean floating = isFloatingDialog(activity);
        activity.setTheme(floating ? PALETTES[index].floatingStyleRes : PALETTES[index].styleRes);
    }

    private static boolean isFloatingDialog(@NonNull Activity activity) {
        try {
            int manifestTheme = activity.getPackageManager()
                    .getActivityInfo(activity.getComponentName(), 0).theme;
            return manifestTheme == R.style.Theme_GhatakFloatingDialog;
        } catch (Exception ignored) {
            return false;
        }
    }
}
