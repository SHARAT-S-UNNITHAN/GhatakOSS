package com.sharat.ghatakoss.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.sharat.ghatakoss.R;

/**
 * Concept G — Soft UI / Claymorphism theme gallery.
 *
 * <p>Shows all 24 built-in palettes as light + dark clay preview cards. Selecting a card
 * persists it through {@link GhatakThemeManager} and recreates the activity so the whole
 * app picks up the new Material 3 tonal roles.</p>
 */
public class AppearanceFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context ctx = requireContext();
        ScrollView scroll = new ScrollView(ctx);
        scroll.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(themeColor(ctx, android.R.attr.colorBackground));

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(ctx, 16), dp(ctx, 20), dp(ctx, 16), dp(ctx, 32));
        scroll.addView(root);

        root.addView(buildHeader(ctx));
        root.addView(buildIntro(ctx));

        GhatakThemeManager.Palette[] palettes = GhatakThemeManager.PALETTES;
        int selected = GhatakThemeManager.selectedIndex(ctx);
        for (int i = 0; i < palettes.length; i += 2) {
            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBaselineAligned(false);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(ctx, 5);
            rowLp.bottomMargin = dp(ctx, 5);
            root.addView(row, rowLp);

            row.addView(buildPaletteCard(ctx, palettes[i], i == selected, i), cellParams(ctx, i % 2 == 0));
            if (i + 1 < palettes.length) {
                row.addView(buildPaletteCard(ctx, palettes[i + 1], i + 1 == selected, i + 1),
                        cellParams(ctx, false));
            } else {
                View spacer = new View(ctx);
                row.addView(spacer, cellParams(ctx, false));
            }
        }

        TextView footer = new TextView(ctx);
        footer.setText("Every palette follows the device light/dark mode and recolours Material 3 surfaces, accents, switches, dialogs and the Soft UI controls. Concept G · Claymorphism.");
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        footer.setTextColor(themeColor(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant));
        footer.setPadding(dp(ctx, 6), dp(ctx, 18), dp(ctx, 6), 0);
        footer.setLineSpacing(dp(ctx, 2), 1f);
        root.addView(footer);

        return scroll;
    }

    private View buildHeader(Context ctx) {
        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(ctx, 4), 0, dp(ctx, 4), dp(ctx, 12));

        ImageView emblem = new ImageView(ctx);
        emblem.setImageResource(R.drawable.ghatak_logo);
        emblem.setScaleType(ImageView.ScaleType.CENTER_CROP);
        emblem.setContentDescription(getString(R.string.app_name));
        header.addView(emblem, new LinearLayout.LayoutParams(dp(ctx, 56), dp(ctx, 56)));

        LinearLayout texts = new LinearLayout(ctx);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textsLp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        textsLp.leftMargin = dp(ctx, 14);
        header.addView(texts, textsLp);

        TextView title = new TextView(ctx);
        title.setText("Soft UI themes");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(themeColor(ctx, com.google.android.material.R.attr.colorOnSurface));
        texts.addView(title);

        TextView sub = new TextView(ctx);
        sub.setText("Concept G · Claymorphism · " + GhatakThemeManager.PALETTES.length + " palettes");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setTextColor(themeColor(ctx, com.google.android.material.R.attr.colorPrimary));
        sub.setPadding(0, dp(ctx, 2), 0, 0);
        texts.addView(sub);
        return header;
    }

    private View buildIntro(Context ctx) {
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        GhatakThemeManager.Palette current = GhatakThemeManager.selected(ctx);

        MaterialCardView card = new MaterialCardView(ctx);
        card.setRadius(dp(ctx, 26));
        card.setCardElevation(0f);
        card.setCardBackgroundColor(themeColor(ctx, com.google.android.material.R.attr.colorPrimaryContainer));
        card.setStrokeWidth(0);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(ctx, 10);
        card.setLayoutParams(lp);

        TextView tv = new TextView(ctx);
        tv.setText("Active: " + current.name + " (" + (night ? "dark" : "light") + ")\n"
                + "Tap any clay card to apply that palette instantly. All 24 palettes include both light and dark tonal roles.");
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tv.setTextColor(themeColor(ctx, com.google.android.material.R.attr.colorOnPrimaryContainer));
        tv.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14));
        tv.setLineSpacing(dp(ctx, 2), 1f);
        card.addView(tv);
        return card;
    }

    private MaterialCardView buildPaletteCard(Context ctx, GhatakThemeManager.Palette p,
                                              boolean selected, int index) {
        int onSurface = themeColor(ctx, com.google.android.material.R.attr.colorOnSurface);
        int onSurfaceVariant = themeColor(ctx, com.google.android.material.R.attr.colorOnSurfaceVariant);
        int primary = themeColor(ctx, com.google.android.material.R.attr.colorPrimary);
        int outlineVariant = themeColor(ctx, com.google.android.material.R.attr.colorOutlineVariant);
        int surfaceLow = themeColor(ctx, com.google.android.material.R.attr.colorSurfaceContainerLow);

        MaterialCardView card = new MaterialCardView(ctx);
        card.setRadius(dp(ctx, 26));
        card.setCardElevation(0f);
        card.setCardBackgroundColor(surfaceLow);
        card.setStrokeWidth(dp(ctx, selected ? 2 : 1));
        card.setStrokeColor(selected ? primary : outlineVariant);
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(p.name + (selected ? " selected" : ""));

        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        card.addView(body);

        // Light clay preview half
        LinearLayout lightHalf = new LinearLayout(ctx);
        lightHalf.setOrientation(LinearLayout.HORIZONTAL);
        lightHalf.setGravity(Gravity.CENTER_VERTICAL);
        lightHalf.setPadding(dp(ctx, 13), dp(ctx, 12), dp(ctx, 13), dp(ctx, 12));
        lightHalf.setBackground(rounded(ctx, p.lightBackground, true));
        body.addView(lightHalf);

        lightHalf.addView(dot(ctx, p.lightPrimary, 30));
        LinearLayout lightText = new LinearLayout(ctx);
        lightText.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams ltp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        ltp.leftMargin = dp(ctx, 10);
        lightHalf.addView(lightText, ltp);
        lightText.addView(label(ctx, p.name, contrastOn(p.lightBackground), 14.5f, true));
        lightText.addView(label(ctx, p.id + " · Light", withAlpha(contrastOn(p.lightBackground), 0.72f), 10.5f, false));

        // Dark clay preview half
        LinearLayout darkHalf = new LinearLayout(ctx);
        darkHalf.setOrientation(LinearLayout.HORIZONTAL);
        darkHalf.setGravity(Gravity.CENTER_VERTICAL);
        darkHalf.setPadding(dp(ctx, 13), dp(ctx, 10), dp(ctx, 13), dp(ctx, 11));
        darkHalf.setBackground(rounded(ctx, p.darkBackground, false));
        body.addView(darkHalf);

        darkHalf.addView(dot(ctx, p.darkPrimaryContainer, 22));
        LinearLayout darkText = new LinearLayout(ctx);
        darkText.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams dtp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        dtp.leftMargin = dp(ctx, 10);
        darkHalf.addView(darkText, dtp);
        darkText.addView(label(ctx, p.id + " · Dark", contrastOn(p.darkBackground), 11f, false));
        darkText.addView(label(ctx, "accent preview", withAlpha(contrastOn(p.darkBackground), 0.7f), 10f, false));

        if (selected) {
            LinearLayout selRow = new LinearLayout(ctx);
            selRow.setOrientation(LinearLayout.HORIZONTAL);
            selRow.setGravity(Gravity.CENTER_VERTICAL);
            selRow.setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 9));
            selRow.setBackgroundColor(surfaceLow);
            View check = dot(ctx, primary, 10);
            selRow.addView(check);
            TextView sel = label(ctx, "Selected · active palette", onSurface, 10.5f, true);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            slp.leftMargin = dp(ctx, 7);
            selRow.addView(sel, slp);
            body.addView(selRow);
        }

        if (!selected) {
            card.setOnClickListener(v -> {
                GhatakThemeManager.setSelected(ctx, index);
                Activity activity = getActivity();
                if (activity != null) {
                    Toast.makeText(activity, p.name + " applied", Toast.LENGTH_SHORT).show();
                    activity.recreate();
                }
            });
        }
        return card;
    }

    private static LinearLayout.LayoutParams cellParams(Context ctx, boolean left) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = left ? 0 : dp(ctx, 5);
        lp.rightMargin = left ? dp(ctx, 5) : 0;
        return lp;
    }

    private static GradientDrawable rounded(Context ctx, int color, boolean top) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        float r = dp(ctx, 25);
        if (top) {
            d.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        } else {
            d.setCornerRadii(new float[]{0, 0, 0, 0, r, r, r, r});
        }
        return d;
    }

    private static View dot(Context ctx, int color, int sizeDp) {
        View v = new View(ctx);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        v.setBackground(d);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(ctx, sizeDp), dp(ctx, sizeDp)));
        return v;
    }

    private static TextView label(Context ctx, String text, int color, float sp, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setMaxLines(2);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private static int contrastOn(int background) {
        return isLight(background) ? 0xFF10201A : 0xFFF2F8F5;
    }

    private static boolean isLight(int color) {
        double r = Color.red(color) / 255.0;
        double g = Color.green(color) / 255.0;
        double b = Color.blue(color) / 255.0;
        double lum = 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
        return lum > 0.42;
    }

    private static double lin(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int withAlpha(int color, float alpha) {
        return (color & 0x00FFFFFF) | (((int) (alpha * 255f)) << 24);
    }

    static int themeColor(Context ctx, int attr) {
        TypedValue tv = new TypedValue();
        if (ctx.getTheme().resolveAttribute(attr, tv, true)) {
            if (tv.resourceId != 0) {
                return androidx.core.content.ContextCompat.getColor(ctx, tv.resourceId);
            }
            return tv.data;
        }
        return 0xFF3B7A6A;
    }

    private static int dp(Context ctx, float value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}
