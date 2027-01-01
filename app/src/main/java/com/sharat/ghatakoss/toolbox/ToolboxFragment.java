package com.sharat.ghatakoss.toolbox;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textview.MaterialTextView;
import com.sharat.ghatakoss.R;

import java.util.HashMap;
import java.util.Set;

/**
 * Toolbox hub — Phase 1 (Web app testing). Lists the Kali web tools that can be
 * installed on demand and opens each tool's runner screen.
 */
public class ToolboxFragment extends Fragment {

    private Activity activity;
    private Context context;
    private LinearLayout list;
    private MaterialTextView summary;
    private final HashMap<String, MaterialTextView> statusViews = new HashMap<>();
    private final HashMap<String, Integer> accents = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_toolbox, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        activity = getActivity();
        context = getContext();
        list = view.findViewById(R.id.toolbox_list);
        summary = view.findViewById(R.id.toolbox_tools_summary);
        if (context == null || activity == null) return;

        LayoutInflater inflater = LayoutInflater.from(context);
        statusViews.clear();
        accents.clear();
        list.removeAllViews();

        for (ToolCatalog.Tool tool : ToolCatalog.all()) {
            View card = inflater.inflate(R.layout.item_tool_card, list, false);
            ImageView icon = card.findViewById(R.id.tool_icon);
            MaterialTextView title = card.findViewById(R.id.tool_title);
            MaterialTextView tagline = card.findViewById(R.id.tool_tagline);
            MaterialTextView category = card.findViewById(R.id.tool_category);
            MaterialTextView status = card.findViewById(R.id.tool_status);
            MaterialTextView rootless = card.findViewById(R.id.tool_rootless);

            icon.setImageResource(tool.iconRes);
            icon.setImageTintList(ColorStateList.valueOf(tool.accent));
            title.setText(tool.name);
            tagline.setText(tool.tagline);
            category.setText(tool.category.toUpperCase(java.util.Locale.US));
            status.setText(R.string.toolbox_checking);
            rootless.setVisibility(View.VISIBLE);

            if (card instanceof MaterialCardView) {
                ((MaterialCardView) card).setOnClickListener(v -> openTool(tool));
            } else {
                card.setOnClickListener(v -> openTool(tool));
            }

            list.addView(card);
            statusViews.put(tool.binary, status);
            accents.put(tool.binary, tool.accent);
        }
        summary.setText(ToolCatalog.all().size() + " tools · no root needed");

        final Context app = context.getApplicationContext();
        new Thread(() -> {
            Set<String> installed = ToolInstaller.detectInstalled(app);
            if (activity == null) return;
            activity.runOnUiThread(() -> applyInstalled(installed));
        }, "toolbox-detect").start();
    }

    private void applyInstalled(Set<String> installed) {
        if (getView() == null) return;
        for (ToolCatalog.Tool tool : ToolCatalog.all()) {
            MaterialTextView status = statusViews.get(tool.binary);
            if (status == null) continue;
            boolean ok = installed.contains(tool.binary);
            status.setText(ok ? R.string.toolbox_installed : R.string.toolbox_not_installed);
            int color = ok ? 0xFF2E7D32 : (accents.containsKey(tool.binary) ? accents.get(tool.binary) : 0xFF1565C0);
            status.setTextColor(color);
        }
    }

    private void openTool(ToolCatalog.Tool tool) {
        if (getParentFragmentManager() == null) return;
        getParentFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.nav_fade_enter, R.anim.nav_fade_exit,
                        R.anim.nav_fade_enter, R.anim.nav_fade_exit)
                .replace(R.id.flContent, CliToolFragment.newInstance(tool.id))
                .addToBackStack("toolbox-" + tool.id)
                .commit();
    }
}
