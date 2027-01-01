package com.sharat.ghatakoss.toolbox;

import com.sharat.ghatakoss.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Phase 1 "Kali Toolbox" catalog: web application testing tools installed on demand
 * inside the Debian chroot / rootless VM. Every tool is a plain CLI program that runs
 * without root or extra hardware, so the whole Phase 1 set works on rooted and
 * rootless arm64 devices.
 */
public final class ToolCatalog {

    public static final String FIELD_TEXT = "text";
    public static final String FIELD_SPINNER = "spinner";
    public static final String FIELD_TOGGLE = "toggle";
    public static final String FIELD_WORDLIST = "wordlist";

    public static final class Field {
        public final String key;
        public final String label;
        public final String hint;
        public final String type;
        public final String def;
        public final String[] options;

        private Field(String key, String label, String hint, String type, String def, String[] options) {
            this.key = key;
            this.label = label;
            this.hint = hint;
            this.type = type;
            this.def = def;
            this.options = options;
        }
    }

    public static final class Tool {
        public final String id;
        public final String name;
        public final String tagline;
        public final String description;
        public final String category;
        public final String binary;
        public final int iconRes;
        public final int accent;
        public final String installLabel;
        public final String installCommand;
        public final String help;
        public final List<Field> fields;

        private Tool(String id, String name, String tagline, String description, String category,
                     String binary, int iconRes, int accent, String installLabel,
                     String installCommand, String help, List<Field> fields) {
            this.id = id;
            this.name = name;
            this.tagline = tagline;
            this.description = description;
            this.category = category;
            this.binary = binary;
            this.iconRes = iconRes;
            this.accent = accent;
            this.installLabel = installLabel;
            this.installCommand = installCommand;
            this.help = help;
            this.fields = fields;
        }
    }

    private static final String APT_ENV = "export DEBIAN_FRONTEND=noninteractive; ";

    private static final List<Tool> TOOLS = build();

    private ToolCatalog() {
    }

    public static List<Tool> all() {
        return TOOLS;
    }

    public static Tool byId(String id) {
        if (id == null) return null;
        for (Tool t : TOOLS) if (t.id.equals(id)) return t;
        return null;
    }

    public static List<String> allBinaries() {
        ArrayList<String> bins = new ArrayList<>();
        for (Tool t : TOOLS) bins.add(t.binary);
        return bins;
    }

    private static Field text(String key, String label, String hint, String def) {
        return new Field(key, label, hint, FIELD_TEXT, def, null);
    }

    private static Field wordlist(String key, String label, String hint, String def) {
        return new Field(key, label, hint, FIELD_WORDLIST, def, null);
    }

    private static Field spinner(String key, String label, String[] options, String def) {
        return new Field(key, label, null, FIELD_SPINNER, def, options);
    }

    private static Field toggle(String key, String label, boolean def) {
        return new Field(key, label, null, FIELD_TOGGLE, def ? "1" : "0", null);
    }

    private static List<Tool> build() {
        ArrayList<Tool> list = new ArrayList<>();

        list.add(new Tool(
                "sqlmap",
                "SQL Injection",
                "Detect and exploit SQL injection with sqlmap",
                "sqlmap automates detection and exploitation of SQL injection flaws. Enter a target URL (and POST data or a cookie when needed); GhatakOSS runs sqlmap in non-interactive batch mode, streams the log, highlights confirmed injection points and lets you export the full transcript.",
                "Web",
                "sqlmap",
                R.drawable.webscan,
                0xFFC62828,
                "sqlmap — SQL injection engine",
                APT_ENV + "apt-get update; apt-get install -y --no-install-recommends sqlmap; command -v sqlmap",
                "1. Paste the full URL including query parameters, e.g. https://site/item.php?id=1\n"
                        + "2. Add POST data for login/API forms, or a Cookie for authenticated pages.\n"
                        + "3. Start at level 1 / risk 1. Raise them only on targets you own — higher levels send many more requests.\n"
                        + "4. Confirmed parameters appear under Findings; use Export to share the full sqlmap transcript.",
                Arrays.asList(
                        text("url", "Target URL", "https://target.com/item.php?id=1", ""),
                        text("data", "POST data (optional)", "user=admin&pass=test", ""),
                        text("cookie", "Cookie (optional)", "PHPSESSID=...", ""),
                        spinner("level", "Test level (1–5)", new String[]{"1", "2", "3", "4", "5"}, "1"),
                        spinner("risk", "Risk (1–3)", new String[]{"1", "2", "3"}, "1"),
                        toggle("randomAgent", "Random User-Agent", true),
                        text("extra", "Extra sqlmap options (optional)", "--dbms=mysql --technique=BEUST", "")
                )));

        list.add(new Tool(
                "ffuf",
                "Content Discovery",
                "Fast directory, file and vhost fuzzing with ffuf",
                "ffuf brute-forces hidden paths, files and virtual hosts using the FUZZ keyword. Pick a wordlist from the built-in Wordlists module (or type a guest path), set extensions and match codes, and every hit is listed as a finding with its HTTP status.",
                "Web",
                "ffuf",
                R.drawable.search,
                0xFF1565C0,
                "ffuf — web fuzzer",
                APT_ENV + "apt-get update; apt-get install -y --no-install-recommends ffuf || true; "
                        + "if ! command -v ffuf >/dev/null 2>&1; then "
                        + "apt-get install -y --no-install-recommends curl ca-certificates tar; "
                        + "U=$(curl -fsSL https://api.github.com/repos/ffuf/ffuf/releases/latest | tr ',' '\\n' | grep browser_download_url | grep -i 'linux_arm64' | grep -i 'tar.gz' | head -1 | cut -d'\"' -f4); "
                        + "if [ -n \"$U\" ]; then curl -fL --retry 3 -o /tmp/ffuf.tar.gz \"$U\" && mkdir -p /tmp/ffuf-x && "
                        + "tar -xzf /tmp/ffuf.tar.gz -C /tmp/ffuf-x && B=$(find /tmp/ffuf-x -type f -name ffuf | head -1) && "
                        + "install -m 0755 \"$B\" /usr/local/bin/ffuf; fi; fi; "
                        + "command -v ffuf && ffuf -V | head -2",
                "1. Put FUZZ where the word should go: https://target/FUZZ or https://FUZZ.target.com\n"
                        + "2. Tap Choose next to Wordlist to pick one from GhatakOSS Wordlists, or type a guest path.\n"
                        + "3. Extensions like .php,.html,.txt are tried automatically; Match codes decide which responses count as hits.\n"
                        + "4. Hits are grouped under Findings with their HTTP status; Export shares the run log.",
                Arrays.asList(
                        text("url", "Target URL with FUZZ", "https://target.com/FUZZ", ""),
                        wordlist("wordlist", "Wordlist", "/usr/share/wordlists/dirb/common.txt", "/usr/share/wordlists/dirb/common.txt"),
                        text("extensions", "Extensions (optional)", ".php,.html,.txt", ""),
                        text("codes", "Match HTTP codes", "200,204,301,302,307,401,403", "200,204,301,302,307,401,403"),
                        spinner("threads", "Threads", new String[]{"10", "20", "40", "80", "120"}, "40"),
                        toggle("follow", "Follow redirects", true),
                        toggle("recursive", "Recursive fuzzing", false)
                )));

        list.add(new Tool(
                "nikto",
                "Web Server Scan",
                "Misconfigurations, dangerous files and CVEs with Nikto",
                "Nikto checks a web server for thousands of potentially dangerous files, outdated server versions, missing security headers and known vulnerabilities. Findings are collected as the scan runs and can be exported as a report.",
                "Web",
                "nikto",
                R.drawable.scanner,
                0xFFEF6C00,
                "Nikto — web server scanner",
                APT_ENV + "apt-get update; apt-get install -y --no-install-recommends nikto; command -v nikto",
                "1. Enter a hostname/IP or full URL. Add a port when the service is not on 80/443.\n"
                        + "2. Enable Force SSL/TLS for HTTPS on non-standard ports.\n"
                        + "3. Tuning is optional: leave blank to run all tests, or use Nikto tuning codes (e.g. 123bde).\n"
                        + "4. Findings appear as Nikto reports them; Export shares the complete scan log.",
                Arrays.asList(
                        text("host", "Target host or URL", "https://target.com or 10.0.0.5", ""),
                        text("port", "Port (optional)", "80 / 443 / 8080", ""),
                        toggle("ssl", "Force SSL/TLS", false),
                        text("tuning", "Tuning (optional)", "123bde", ""),
                        text("extra", "Extra Nikto options (optional)", "-useragent \"Mozilla/5.0\"", "")
                )));

        list.add(new Tool(
                "whatweb",
                "Tech Fingerprint",
                "Identify CMS, frameworks, servers and versions",
                "WhatWeb recognises web technologies from headers, HTML, scripts and files: CMS, JavaScript libraries, web servers, analytics and more. Use it first to know what you are looking at before running deeper scans.",
                "Web",
                "whatweb",
                R.drawable.web,
                0xFF00897B,
                "WhatWeb — technology fingerprinter",
                APT_ENV + "apt-get update; apt-get install -y --no-install-recommends whatweb; command -v whatweb",
                "1. Enter the target URL.\n"
                        + "2. Aggression 1 is quiet and fast (recommended); 3/4 are noisier and more thorough.\n"
                        + "3. Each scanned URL is listed under Findings with the detected technologies.\n"
                        + "4. Export shares the full fingerprint log.",
                Arrays.asList(
                        text("url", "Target URL", "https://target.com", ""),
                        spinner("aggression", "Aggression level", new String[]{"1 - Stealthy", "3 - Aggressive", "4 - Heavy"}, "1 - Stealthy"),
                        text("extra", "Extra WhatWeb options (optional)", "--user-agent \"Mozilla/5.0\"", "")
                )));

        list.add(new Tool(
                "wpscan",
                "WordPress Scan",
                "Enumerate WordPress plugins, themes and users with WPScan",
                "WPScan fingerprints a WordPress installation and enumerates plugins, themes and users. Add a free WPScan API token to include vulnerability data for found components.",
                "Web",
                "wpscan",
                R.drawable.shield,
                0xFF5E35B1,
                "WPScan — WordPress scanner (Ruby gem, first install takes a few minutes)",
                APT_ENV + "apt-get update; apt-get install -y --no-install-recommends ruby ruby-dev build-essential zlib1g-dev libcurl4-openssl-dev libffi-dev libxml2-dev; "
                        + "gem install --no-document wpscan; command -v wpscan",
                "1. Enter the WordPress site URL (the blog root, not /wp-admin).\n"
                        + "2. Pick an enumeration preset. Plugins, themes and users works without an API token.\n"
                        + "3. Add a WPScan API token to reveal known vulnerabilities in plugins/themes.\n"
                        + "4. Result lines appear under Findings; Export shares the complete WPScan output.",
                Arrays.asList(
                        text("url", "WordPress site URL", "https://blog.example.com", ""),
                        spinner("enumerate", "Enumeration", new String[]{"vp,vt,u", "vp", "vt", "u", "vp,vt,u,cb,dbe"}, "vp,vt,u"),
                        text("apiToken", "WPScan API token (optional)", "free token from wpscan.com", ""),
                        toggle("randomAgent", "Random User-Agent", true),
                        text("extra", "Extra WPScan options (optional)", "--passwords /sdcard/GhatakOSS/wordlists/passwords.txt", "")
                )));

        return list;
    }
}
