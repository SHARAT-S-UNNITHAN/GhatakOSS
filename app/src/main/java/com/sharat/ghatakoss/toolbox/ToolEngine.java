package com.sharat.ghatakoss.toolbox;

import android.app.Activity;
import android.content.Context;

import com.sharat.ghatakoss.engine.Apt;
import com.sharat.ghatakoss.utils.AdvancedProcess;
import com.sharat.ghatakoss.utils.Core;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runs one Phase 1 Toolbox tool inside the Debian chroot / rootless VM, streams its
 * output and parses interesting lines into findings.
 */
public final class ToolEngine {

    public static final int SEV_INFO = 0;
    public static final int SEV_LOW = 1;
    public static final int SEV_MEDIUM = 2;
    public static final int SEV_HIGH = 3;

    public static final class Finding {
        public final String title;
        public final String detail;
        public final int severity;

        public Finding(String title, String detail, int severity) {
            this.title = title;
            this.detail = detail == null ? "" : detail;
            this.severity = severity;
        }
    }

    public interface Listener {
        void onStarted(String command);
        void onLine(String line);
        void onFinding(Finding finding);
        void onFinished(boolean stopped, int findingCount, String transcriptPath);
    }

    private static final Pattern ANSI = Pattern.compile("\u001B\\[[0-9;?]*[ -/]*[@-~]");
    private static final Pattern SQLMAP_HINT = Pattern.compile(
            "(?i)(parameter:\\s|injectable|is vulnerable|back-end dbms|payload:|\\btype:\\s*\\S|\\btitle:\\s*\\S|\\btechnique:|\\bdbms:|\\[critical\\]|\\[error\\])");
    private static final Pattern WPS_HINT = Pattern.compile(
            "(?i)(wordpress version|xml-rpc|user\\(s\\) identified|plugin|theme|vulnerab|interesting|readme|license|upload|directory listing|registration|api token|\\[!\\]|\\[\\+\\]\\s*(found|version|the|xml|user|plugin|theme))");

    private final Activity activity;
    private final Context context;
    private final Core core;
    private final ToolCatalog.Tool tool;
    private final Listener listener;

    private AdvancedProcess process;
    private volatile boolean stopped;
    private boolean running;
    private final StringBuilder transcript = new StringBuilder();
    private final ArrayList<Finding> findings = new ArrayList<>();
    private final LinkedHashSet<String> seenFindings = new LinkedHashSet<>();
    private String ffufStatus = "";

    public ToolEngine(Activity activity, Context context, ToolCatalog.Tool tool, Listener listener) {
        this.activity = activity;
        this.context = context;
        this.core = new Core(context);
        this.tool = tool;
        this.listener = listener;
    }

    public List<Finding> findings() {
        return findings;
    }

    public boolean isRunning() {
        return running && process != null && process.isRunning();
    }

    public static String buildCommand(ToolCatalog.Tool tool, Map<String, String> values) {
        if (tool == null) return "";
        switch (tool.id) {
            case "sqlmap":
                return buildSqlmap(values);
            case "ffuf":
                return buildFfuf(values);
            case "nikto":
                return buildNikto(values);
            case "whatweb":
                return buildWhatweb(values);
            case "wpscan":
                return buildWpscan(values);
            default:
                return "";
        }
    }

    private static String val(Map<String, String> v, String key) {
        String s = v.get(key);
        return s == null ? "" : s.trim();
    }

    private static String opt(Map<String, String> v, String key) {
        String s = val(v, key);
        return s.isEmpty() ? "" : " " + s;
    }

    private static String buildSqlmap(Map<String, String> v) {
        String url = val(v, "url");
        StringBuilder c = new StringBuilder("sqlmap -u ").append(Apt.shellQuote(url));
        c.append(" --batch --output-dir=/tmp/sqlmap-out");
        c.append(" --level=").append(pick(val(v, "level"), "1"));
        c.append(" --risk=").append(pick(val(v, "risk"), "1"));
        if ("1".equals(val(v, "randomAgent"))) c.append(" --random-agent");
        String data = val(v, "data");
        if (!data.isEmpty()) c.append(" --data=").append(Apt.shellQuote(data));
        String cookie = val(v, "cookie");
        if (!cookie.isEmpty()) c.append(" --cookie=").append(Apt.shellQuote(cookie));
        c.append(opt(v, "extra"));
        return c.toString();
    }

    private static String buildFfuf(Map<String, String> v) {
        String url = val(v, "url");
        StringBuilder c = new StringBuilder("ffuf -noninteractive");
        c.append(" -u ").append(Apt.shellQuote(url));
        String wl = val(v, "wordlist");
        if (!wl.isEmpty()) c.append(" -w ").append(Apt.shellQuote(wl));
        String codes = val(v, "codes");
        if (!codes.isEmpty()) c.append(" -mc ").append(Apt.shellQuote(codes.replace(" ", "")));
        String ext = val(v, "extensions");
        if (!ext.isEmpty()) c.append(" -e ").append(Apt.shellQuote(ext));
        c.append(" -t ").append(pick(val(v, "threads"), "40"));
        if ("1".equals(val(v, "follow"))) c.append(" -r");
        if ("1".equals(val(v, "recursive"))) c.append(" -recursion");
        return c.toString();
    }

    private static String buildNikto(Map<String, String> v) {
        String host = val(v, "host");
        StringBuilder c = new StringBuilder("nikto -nointeractive -h ").append(Apt.shellQuote(host));
        String port = val(v, "port");
        if (!port.isEmpty()) c.append(" -p ").append(Apt.shellQuote(port));
        if ("1".equals(val(v, "ssl"))) c.append(" -ssl");
        String tuning = val(v, "tuning");
        if (!tuning.isEmpty()) c.append(" -Tuning ").append(Apt.shellQuote(tuning));
        c.append(opt(v, "extra"));
        return c.toString();
    }

    private static String buildWhatweb(Map<String, String> v) {
        String agg = pick(val(v, "aggression"), "1").split(" ")[0];
        StringBuilder c = new StringBuilder("whatweb --color=never -a ").append(agg);
        c.append(" ").append(Apt.shellQuote(val(v, "url")));
        c.append(opt(v, "extra"));
        return c.toString();
    }

    private static String buildWpscan(Map<String, String> v) {
        StringBuilder c = new StringBuilder("wpscan --no-banner --url ").append(Apt.shellQuote(val(v, "url")));
        String en = val(v, "enumerate");
        if (!en.isEmpty()) c.append(" --enumerate ").append(Apt.shellQuote(en));
        if ("1".equals(val(v, "randomAgent"))) c.append(" --random-user-agent");
        String api = val(v, "apiToken");
        if (!api.isEmpty()) c.append(" --api-token ").append(Apt.shellQuote(api));
        c.append(opt(v, "extra"));
        return c.toString();
    }

    private static String pick(String value, String def) {
        return value == null || value.trim().isEmpty() ? def : value.trim();
    }

    public void start(Map<String, String> values) {
        if (running) return;
        final String command = buildCommand(tool, values);
        if (command.trim().isEmpty()) return;
        stopped = false;
        running = true;
        findings.clear();
        seenFindings.clear();
        ffufStatus = "";
        transcript.setLength(0);
        transcript.append("$ ").append(command).append('\n');
        listener.onStarted(command);
        process = new AdvancedProcess(activity, context, command, true) {
            @Override
            public void onFinished(ArrayList<String> outputList) {
                running = false;
                String path = writeTranscript();
                listener.onFinished(stopped, findings.size(), path);
            }

            @Override
            public void onNewLine(String line) {
                handleLine(line);
            }

            @Override
            public void onEvent(String line) {
            }
        };
    }

    public void stop() {
        stopped = true;
        try {
            if (process != null) process.kill();
        } catch (Exception ignored) {
        }
    }

    private void handleLine(String raw) {
        if (raw == null) return;
        String line = ANSI.matcher(raw).replaceAll("").trim();
        if (line.isEmpty()) return;
        if (line.startsWith("$ ")) return;
        transcript.append(line).append('\n');
        listener.onLine(line);
        parseLine(line);
    }

    private void parseLine(String line) {
        switch (tool.id) {
            case "sqlmap":
                if (SQLMAP_HINT.matcher(line).find()) {
                    int sev = line.toLowerCase(Locale.US).contains("injectable")
                            || line.toLowerCase(Locale.US).contains("vulnerable") ? SEV_HIGH : SEV_MEDIUM;
                    addFinding(cleanPrefix(line), "", sev);
                }
                break;
            case "ffuf":
                parseFfuf(line);
                break;
            case "nikto":
                if (line.startsWith("+ ")) {
                    String low = line.toLowerCase(Locale.US);
                    boolean meta = low.startsWith("+ target ip") || low.startsWith("+ target hostname")
                            || low.startsWith("+ target port") || low.startsWith("+ start time")
                            || low.startsWith("+ end time") || low.startsWith("+ server:")
                            || low.startsWith("+ number of hosts") || low.startsWith("+ ssl info")
                            || low.startsWith("+ multiple ips") || low.startsWith("+ root page")
                            || low.startsWith("+ no web server") || low.startsWith("+ error:");
                    if (!meta) addFinding(line, "", SEV_MEDIUM);
                } else if (line.toLowerCase(Locale.US).contains("+ osvdb") || line.contains("OSVDB-")) {
                    addFinding(line, "", SEV_MEDIUM);
                }
                break;
            case "whatweb":
                if (line.startsWith("http://") || line.startsWith("https://")) {
                    addFinding(line, "", SEV_INFO);
                }
                break;
            case "wpscan":
                if (line.contains("[+]") || line.contains("[!]")) {
                    if (WPS_HINT.matcher(line).find()) {
                        int sev = line.contains("[!]") ? SEV_MEDIUM : SEV_LOW;
                        addFinding(line, "", sev);
                    }
                }
                break;
            default:
                break;
        }
        if (line.contains("[CRITICAL]") || line.contains("[ERROR]")) {
            String low = line.toLowerCase(Locale.US);
            if (low.contains("critical") || low.contains("error")) {
                addFinding(line, "", SEV_INFO);
            }
        }
    }

    private void parseFfuf(String line) {
        int statusIdx = line.indexOf("Status:");
        if (statusIdx >= 0 && line.contains("[")) {
            int end = line.indexOf(']', statusIdx);
            ffufStatus = line.substring(statusIdx, end > statusIdx ? end : line.length()).trim();
            return;
        }
        if ((line.startsWith("http://") || line.startsWith("https://")) && !ffufStatus.isEmpty()) {
            int code = 0;
            try {
                String s = ffufStatus.replace("Status:", "").trim();
                int sp = s.indexOf(' ');
                if (sp > 0) s = s.substring(0, sp);
                code = Integer.parseInt(s.replaceAll("[^0-9]", ""));
            } catch (Exception ignored) {
            }
            int sev = code == 200 || code == 204 || code == 301 || code == 302 || code == 307
                    ? SEV_MEDIUM : (code == 401 || code == 403 ? SEV_LOW : SEV_INFO);
            addFinding(line, ffufStatus, sev);
            ffufStatus = "";
        }
    }

    private static String cleanPrefix(String line) {
        return line.replaceFirst("^\\[INFO\\]\\s*", "").trim();
    }

    private void addFinding(String title, String detail, int severity) {
        String t = title == null ? "" : title.trim();
        if (t.isEmpty()) return;
        String key = t + "|" + detail;
        if (!seenFindings.add(key)) return;
        if (findings.size() >= 400) return;
        Finding f = new Finding(t, detail, severity);
        findings.add(f);
        listener.onFinding(f);
    }

    private String writeTranscript() {
        try {
            File dir = new File(context.getCacheDir(), "toolbox");
            if (!dir.exists()) dir.mkdirs();
            String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
            File out = new File(dir, tool.id + "-" + stamp + ".txt");
            StringBuilder body = new StringBuilder();
            body.append("GhatakOSS Toolbox — ").append(tool.name).append('\n');
            body.append("Date: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())).append('\n');
            body.append("Tool: ").append(tool.binary).append("\n\n");
            if (!findings.isEmpty()) {
                body.append("== Findings (").append(findings.size()).append(") ==\n");
                for (Finding f : findings) {
                    body.append("- ").append(f.title);
                    if (!f.detail.isEmpty()) body.append("  [").append(f.detail).append(']');
                    body.append('\n');
                }
                body.append('\n');
            }
            body.append("== Output ==\n").append(transcript).append('\n');
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(out), StandardCharsets.UTF_8)) {
                w.write(body.toString());
            }
            return out.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }
}
