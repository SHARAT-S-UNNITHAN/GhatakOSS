package com.sharat.ghatakoss.toolbox;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;
import com.sharat.ghatakoss.R;
import com.sharat.ghatakoss.wordlists.Wordlist;
import com.sharat.ghatakoss.wordlists.WordlistStore;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Generic runner screen for one Toolbox tool: inline help, on-demand install card,
 * dynamic configuration form, live output, parsed findings and report export.
 */
public class CliToolFragment extends Fragment implements ToolEngine.Listener {

    private static final String ARG_TOOL_ID = "tool_id";
    private static final String PREFS = "ghatak_toolbox_inputs";

    private ToolCatalog.Tool tool;
    private Activity activity;
    private Context context;
    private ToolEngine engine;
    private AdvancedProcessHandle installHandle;

    private MaterialTextView titleView, subtitleView, descriptionView, helpView;
    private MaterialTextView installTitle, installStatus, installLog;
    private MaterialTextView logText, logStatus, findingsCount, findingsEmpty;
    private MaterialCardView installCard;
    private MaterialButton installButton, runButton, stopButton, shareButton, clearButton;
    private LinearLayout formContainer, findingsContainer;
    private ScrollView logScroll;
    private ImageView backView;

    private final LinkedHashMap<String, View> fieldViews = new LinkedHashMap<>();
    private final HashMap<String, ToolCatalog.Field> fieldDefs = new HashMap<>();
    private boolean installed = false;
    private boolean installing = false;
    private boolean running = false;
    private String transcriptPath;
    private int findingTotal = 0;

    private static final class AdvancedProcessHandle {
        final com.sharat.ghatakoss.utils.AdvancedProcess process;
        AdvancedProcessHandle(com.sharat.ghatakoss.utils.AdvancedProcess p) { this.process = p; }
    }

    public static CliToolFragment newInstance(String toolId) {
        CliToolFragment f = new CliToolFragment();
        Bundle b = new Bundle();
        b.putString(ARG_TOOL_ID, toolId);
        f.setArguments(b);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String id = getArguments() == null ? null : getArguments().getString(ARG_TOOL_ID);
        tool = ToolCatalog.byId(id);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cli_tool, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        activity = getActivity();
        context = getContext();
        if (activity == null || context == null || tool == null) return;

        titleView = view.findViewById(R.id.cli_title);
        subtitleView = view.findViewById(R.id.cli_subtitle);
        descriptionView = view.findViewById(R.id.cli_description);
        helpView = view.findViewById(R.id.cli_help_text);
        installCard = view.findViewById(R.id.cli_install_card);
        installTitle = view.findViewById(R.id.cli_install_title);
        installStatus = view.findViewById(R.id.cli_install_status);
        installLog = view.findViewById(R.id.cli_install_log);
        installButton = view.findViewById(R.id.cli_install_button);
        formContainer = view.findViewById(R.id.cli_form_container);
        runButton = view.findViewById(R.id.cli_run_button);
        stopButton = view.findViewById(R.id.cli_stop_button);
        logScroll = view.findViewById(R.id.cli_log_scroll);
        logText = view.findViewById(R.id.cli_log_text);
        logStatus = view.findViewById(R.id.cli_log_status);
        findingsCount = view.findViewById(R.id.cli_findings_count);
        findingsEmpty = view.findViewById(R.id.cli_findings_empty);
        findingsContainer = view.findViewById(R.id.cli_findings_container);
        shareButton = view.findViewById(R.id.cli_share_button);
        clearButton = view.findViewById(R.id.cli_clear_button);
        backView = view.findViewById(R.id.cli_back);

        titleView.setText(tool.name);
        subtitleView.setText(tool.category + " · " + tool.tagline);
        descriptionView.setText(tool.description);
        helpView.setText(tool.help);
        installTitle.setText(tool.installLabel);
        installStatus.setText(R.string.toolbox_checking);

        backView.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) getParentFragmentManager().popBackStack();
        });
        installButton.setOnClickListener(v -> startInstall());
        runButton.setOnClickListener(v -> startRun());
        stopButton.setOnClickListener(v -> stopRun());
        shareButton.setOnClickListener(v -> shareReport());
        clearButton.setOnClickListener(v -> clearOutput());

        buildForm();

        final Context app = context.getApplicationContext();
        new Thread(() -> {
            Set<String> found = ToolInstaller.detectInstalled(app);
            if (activity == null) return;
            activity.runOnUiThread(() -> applyInstalled(found.contains(tool.binary)));
        }, "toolbox-check-" + tool.id).start();
    }

    private void buildForm() {
        LayoutInflater inflater = LayoutInflater.from(context);
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        fieldViews.clear();
        fieldDefs.clear();
        formContainer.removeAllViews();

        for (ToolCatalog.Field f : tool.fields) {
            fieldDefs.put(f.key, f);
            String saved = prefs.getString("v_" + tool.id + "_" + f.key, f.def);
            if (ToolCatalog.FIELD_TOGGLE.equals(f.type)) {
                View row = inflater.inflate(R.layout.item_tool_field_switch, formContainer, false);
                SwitchCompat sw = row.findViewById(R.id.field_switch);
                sw.setText(f.label);
                sw.setChecked("1".equals(saved));
                fieldViews.put(f.key, sw);
                formContainer.addView(row);
            } else if (ToolCatalog.FIELD_SPINNER.equals(f.type)) {
                View row = inflater.inflate(R.layout.item_tool_field_spinner, formContainer, false);
                MaterialTextView label = row.findViewById(R.id.field_label);
                Spinner sp = row.findViewById(R.id.field_spinner);
                label.setText(f.label);
                String[] opts = f.options == null ? new String[]{""} : f.options;
                ArrayAdapter<String> ad = new ArrayAdapter<>(context, R.layout.item_spinner_text, opts);
                ad.setDropDownViewResource(R.layout.item_spinner_text);
                sp.setAdapter(ad);
                int sel = 0;
                for (int i = 0; i < opts.length; i++) {
                    if (opts[i].equals(saved)) { sel = i; break; }
                    if (opts[i].startsWith(saved) && !saved.isEmpty()) { sel = i; break; }
                }
                sp.setSelection(sel);
                fieldViews.put(f.key, sp);
                formContainer.addView(row);
            } else {
                View row = inflater.inflate(R.layout.item_tool_field_text, formContainer, false);
                TextInputLayout layout = row.findViewById(R.id.field_layout);
                TextInputEditText input = row.findViewById(R.id.field_input);
                MaterialButton pick = row.findViewById(R.id.field_pick);
                layout.setHint(f.label);
                if (f.hint != null && !f.hint.isEmpty()) {
                    layout.setHelperText(f.hint);
                    layout.setHelperTextEnabled(true);
                }
                input.setText(saved == null ? "" : saved);
                if (f.type.equals(ToolCatalog.FIELD_WORDLIST)) {
                    pick.setVisibility(View.VISIBLE);
                    pick.setOnClickListener(v -> pickWordlist(input));
                }
                fieldViews.put(f.key, input);
                formContainer.addView(row);
            }
        }
    }

    private void pickWordlist(TextInputEditText input) {
        try {
            WordlistStore store = new WordlistStore(context);
            List<Wordlist> all = store.list();
            if (all == null || all.isEmpty()) {
                Toast.makeText(context, R.string.toolbox_no_wordlists, Toast.LENGTH_LONG).show();
                return;
            }
            final String[] labels = new String[all.size()];
            for (int i = 0; i < all.size(); i++) {
                Wordlist w = all.get(i);
                labels[i] = w.getDisplayName() + " · " + w.describeSize();
            }
            new MaterialAlertDialogBuilder(context)
                    .setTitle(R.string.toolbox_choose_wordlist)
                    .setItems(labels, (d, which) -> input.setText(store.guestPath(all.get(which))))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(context, R.string.toolbox_no_wordlists, Toast.LENGTH_LONG).show();
        }
    }

    private void applyInstalled(boolean ok) {
        installed = ok;
        if (getView() == null) return;
        if (ok) {
            installStatus.setText(R.string.toolbox_installed);
            installStatus.setTextColor(0xFF2E7D32);
            installButton.setVisibility(View.GONE);
            installLog.setVisibility(View.GONE);
        } else {
            installStatus.setText(R.string.toolbox_not_installed);
            installStatus.setTextColor(context.getColor(R.color.grey));
            installButton.setVisibility(View.VISIBLE);
            installButton.setEnabled(true);
            installButton.setText(R.string.toolbox_install);
        }
    }

    private void startInstall() {
        if (installing || installed) return;
        installing = true;
        installButton.setEnabled(false);
        installButton.setText(R.string.toolbox_installing);
        installStatus.setText(R.string.toolbox_installing);
        installLog.setVisibility(View.VISIBLE);
        installLog.setText("Preparing " + tool.binary + " inside the Debian chroot…\n");
        installHandle = new AdvancedProcessHandle(ToolInstaller.install(activity, context, tool,
                new ToolInstaller.InstallCallback() {
                    @Override
                    public void onLine(String line) {
                        if (line == null || getView() == null) return;
                        String cur = installLog.getText() == null ? "" : installLog.getText().toString();
                        cur = cur + line + "\n";
                        if (cur.length() > 2600) cur = cur.substring(cur.length() - 2600);
                        installLog.setText(cur);
                    }

                    @Override
                    public void onFinished(boolean success) {
                        installing = false;
                        if (getView() == null) return;
                        installStatus.setText(success ? R.string.toolbox_installed : R.string.toolbox_not_installed);
                        installStatus.setTextColor(success ? 0xFF2E7D32 : 0xFFC62828);
                        installButton.setEnabled(true);
                        installButton.setText(R.string.toolbox_install);
                        installed = success;
                        if (success) {
                            installButton.setVisibility(View.GONE);
                            Toast.makeText(context, tool.name + " installed", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Install did not finish — check the log above", Toast.LENGTH_LONG).show();
                        }
                    }
                }));
    }

    private Map<String, String> collectValues() {
        LinkedHashMap<String, String> values = new LinkedHashMap<>();
        for (Map.Entry<String, View> e : fieldViews.entrySet()) {
            View v = e.getValue();
            if (v instanceof TextInputEditText) {
                CharSequence cs = ((TextInputEditText) v).getText();
                values.put(e.getKey(), cs == null ? "" : cs.toString().trim());
            } else if (v instanceof Spinner) {
                Object sel = ((Spinner) v).getSelectedItem();
                values.put(e.getKey(), sel == null ? "" : sel.toString());
            } else if (v instanceof SwitchCompat) {
                values.put(e.getKey(), ((SwitchCompat) v).isChecked() ? "1" : "0");
            }
        }
        return values;
    }

    private boolean validate(Map<String, String> values) {
        String[] required;
        switch (tool.id) {
            case "sqlmap": required = new String[]{"url"}; break;
            case "ffuf": required = new String[]{"url", "wordlist"}; break;
            case "nikto": required = new String[]{"host"}; break;
            case "whatweb": required = new String[]{"url"}; break;
            case "wpscan": required = new String[]{"url"}; break;
            default: required = new String[0];
        }
        for (String key : required) {
            String v = values.get(key);
            if (v == null || v.trim().isEmpty()) {
                ToolCatalog.Field def = fieldDefs.get(key);
                String label = def == null ? key : def.label;
                Toast.makeText(context, getString(R.string.toolbox_required, label), Toast.LENGTH_SHORT).show();
                View fv = fieldViews.get(key);
                if (fv instanceof TextInputEditText) {
                    View parent = (View) fv.getParent();
                    if (parent instanceof TextInputLayout) {
                        ((TextInputLayout) parent).setError(getString(R.string.toolbox_required, label));
                        fv.requestFocus();
                    }
                }
                return false;
            }
        }
        for (Map.Entry<String, View> e : fieldViews.entrySet()) {
            View fv = e.getValue();
            if (fv instanceof TextInputEditText) {
                View parent = (View) fv.getParent();
                if (parent instanceof TextInputLayout) ((TextInputLayout) parent).setError(null);
            }
        }
        return true;
    }

    private void saveValues(Map<String, String> values) {
        SharedPreferences.Editor ed = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        for (Map.Entry<String, String> e : values.entrySet()) {
            ed.putString("v_" + tool.id + "_" + e.getKey(), e.getValue());
        }
        ed.apply();
    }

    private void startRun() {
        if (running || installing) return;
        if (!installed) {
            Toast.makeText(context, "Install " + tool.name + " first (tap Install tool above).", Toast.LENGTH_LONG).show();
            installCard.requestFocus();
            return;
        }
        Map<String, String> values = collectValues();
        if (!validate(values)) return;
        saveValues(values);

        running = true;
        findingTotal = 0;
        transcriptPath = null;
        findingsContainer.removeAllViews();
        findingsEmpty.setVisibility(View.VISIBLE);
        findingsCount.setText("0");
        shareButton.setEnabled(false);
        logText.setText("");
        runButton.setEnabled(false);
        runButton.setText(R.string.toolbox_running);
        stopButton.setVisibility(View.VISIBLE);
        logStatus.setText("running");

        engine = new ToolEngine(activity, context, tool, this);
        engine.start(values);
    }

    private void stopRun() {
        if (!running || engine == null) return;
        engine.stop();
    }

    private void clearOutput() {
        if (running) return;
        logText.setText("Ready. Configure the options above and tap Run scan.");
        logStatus.setText("idle");
        findingsContainer.removeAllViews();
        findingsEmpty.setVisibility(View.VISIBLE);
        findingsCount.setText("0");
        findingTotal = 0;
        transcriptPath = null;
        shareButton.setEnabled(false);
    }

    private void appendLog(String line) {
        if (line == null || logText == null) return;
        String cur = logText.getText() == null ? "" : logText.getText().toString();
        cur = cur + line + "\n";
        if (cur.length() > 18000) cur = cur.substring(cur.length() - 18000);
        logText.setText(cur);
        if (logScroll != null) logScroll.post(() -> logScroll.fullScroll(View.FOCUS_DOWN));
    }

    private void addFindingView(ToolEngine.Finding f) {
        if (getView() == null || context == null) return;
        View row = LayoutInflater.from(context).inflate(R.layout.item_finding, findingsContainer, false);
        MaterialTextView t = row.findViewById(R.id.finding_title);
        MaterialTextView d = row.findViewById(R.id.finding_detail);
        View dot = row.findViewById(R.id.finding_dot);
        t.setText(f.title);
        if (f.detail != null && !f.detail.isEmpty()) {
            d.setText(f.detail);
            d.setVisibility(View.VISIBLE);
        }
        int color;
        switch (f.severity) {
            case ToolEngine.SEV_HIGH: color = 0xFFC62828; break;
            case ToolEngine.SEV_MEDIUM: color = 0xFFEF6C00; break;
            case ToolEngine.SEV_LOW: color = 0xFF1565C0; break;
            default: color = 0xFF757575; break;
        }
        dot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        findingsContainer.addView(row);
        findingsEmpty.setVisibility(View.GONE);
        findingTotal++;
        findingsCount.setText(String.valueOf(findingTotal));
    }

    @Override
    public void onStarted(String command) {
        appendLog("$ " + command);
        logStatus.setText("running");
    }

    @Override
    public void onLine(String line) {
        appendLog(line);
    }

    @Override
    public void onFinding(ToolEngine.Finding finding) {
        addFindingView(finding);
    }

    @Override
    public void onFinished(boolean stopped, int findingCount, String path) {
        running = false;
        transcriptPath = path;
        if (getView() == null) return;
        runButton.setEnabled(true);
        runButton.setText(R.string.toolbox_run);
        stopButton.setVisibility(View.GONE);
        int count = Math.max(findingCount, findingTotal);
        logStatus.setText(stopped ? getString(R.string.toolbox_stopped, count)
                : getString(R.string.toolbox_finished, count));
        shareButton.setEnabled(path != null && new File(path).exists());
        appendLog("");
        appendLog(stopped ? "— stopped —" : "— finished — " + count + " finding(s) —");
    }

    private void shareReport() {
        if (transcriptPath == null) {
            Toast.makeText(context, "Run a scan first.", Toast.LENGTH_SHORT).show();
            return;
        }
        File f = new File(transcriptPath);
        if (!f.exists()) {
            Toast.makeText(context, "Report file is missing.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".provider", f);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "GhatakOSS Toolbox — " + tool.name);
            String text = logText.getText() == null ? "" : logText.getText().toString();
            if (text.length() > 1500) text = text.substring(0, 1500) + "\n…";
            intent.putExtra(Intent.EXTRA_TEXT, "GhatakOSS Toolbox · " + tool.name + "\n" + text);
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, getString(R.string.toolbox_share)));
        } catch (Exception e) {
            Toast.makeText(context, "Could not share report: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        if (engine != null && engine.isRunning()) engine.stop();
        super.onDestroyView();
    }
}
