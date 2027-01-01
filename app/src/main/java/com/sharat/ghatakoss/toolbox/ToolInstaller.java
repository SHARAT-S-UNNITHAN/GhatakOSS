package com.sharat.ghatakoss.toolbox;

import android.app.Activity;
import android.content.Context;

import com.sharat.ghatakoss.utils.AdvancedProcess;
import com.sharat.ghatakoss.utils.Core;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Detects which Phase 1 tools exist inside the guest and installs missing tools on
 * demand using apt / GitHub binary / RubyGems (the same pattern as Nuclei and Cameradar).
 */
public final class ToolInstaller {

    private static final String MARK = "__GHATAK_TOOL_OK__";

    public interface InstallCallback {
        void onLine(String line);
        void onFinished(boolean success);
    }

    private ToolInstaller() {
    }

    /** Blocking guest probe — call from a background thread. */
    public static Set<String> detectInstalled(Context context) {
        LinkedHashSet<String> found = new LinkedHashSet<>();
        try {
            Core core = new Core(context);
            StringBuilder cmd = new StringBuilder();
            List<String> bins = ToolCatalog.allBinaries();
            for (int i = 0; i < bins.size(); i++) {
                if (i > 0) cmd.append("; ");
                String b = bins.get(i);
                cmd.append("command -v ").append(b).append(" >/dev/null 2>&1 && echo '")
                        .append(MARK).append(b).append("'");
            }
            cmd.append("; true");
            java.util.ArrayList<String> out = core.customChrootCommand(cmd.toString(), true);
            if (out != null) {
                for (String line : out) {
                    if (line == null) continue;
                    int idx = line.indexOf(MARK);
                    if (idx >= 0) {
                        String bin = line.substring(idx + MARK.length()).trim();
                        if (bins.contains(bin)) found.add(bin);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return found;
    }

    public static AdvancedProcess install(Activity activity, Context context, ToolCatalog.Tool tool,
                                          InstallCallback callback) {
        final Core core = new Core(context);
        final String binary = tool.binary;
        final String installCommand = tool.installCommand;
        return new AdvancedProcess(activity, context, installCommand, true) {
            @Override
            public void onFinished(java.util.ArrayList<String> outputList) {
                final boolean[] ok = {false};
                Thread check = new Thread(() -> {
                    boolean installed = false;
                    try {
                        installed = core.hasBinary(binary);
                    } catch (Exception ignored) {
                    }
                    ok[0] = installed;
                    if (activity != null && !activity.isFinishing()) {
                        activity.runOnUiThread(() -> callback.onFinished(ok[0]));
                    }
                }, "toolbox-install-check");
                check.start();
            }

            @Override
            public void onNewLine(String line) {
                callback.onLine(line);
            }

            @Override
            public void onEvent(String line) {
            }
        };
    }
}
