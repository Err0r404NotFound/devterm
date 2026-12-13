package io.github.devterm;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** All user settings. Stored in SharedPreferences; a preview can override them through Intent extras. */
public final class Prefs {
    public static final String[] MODES = {"terminal", "vscode", "music", "chat", "matrix", "htop", "messages", "clock", "random"};
    public static final String[] THEMES = {"github", "ember", "dracula", "monokai", "nord", "phosphor", "amber", "cmd"};
    public static final String[] SPEEDS = {"slow", "normal", "fast", "turbo"};
    public static final String[] FONTS = {"s", "m", "l", "xl"};
    public static final String[] LANGS = {"auto", "es", "en"};

    public String mode = "terminal", theme = "github", speed = "normal", font = "m", lang = "auto";
    public String user = "dev", host = "android-tv";
    public boolean clock24 = true, music = true, demo = false, crt = false;
    /** Messages mode text, one phrase per line (empty = built-in examples). */
    public String messages = "";
    public Set<String> disabledScenes = new HashSet<>();

    private static final String FILE = "devterm";

    public static Prefs load(Context c) {
        SharedPreferences sp = c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        Prefs p = new Prefs();
        p.mode = pick(sp.getString("mode", p.mode), MODES, p.mode);
        p.theme = pick(migrate(sp.getString("theme", p.theme)), THEMES, p.theme);
        p.speed = pick(sp.getString("speed", p.speed), SPEEDS, p.speed);
        p.font = pick(sp.getString("font", p.font), FONTS, p.font);
        p.lang = pick(sp.getString("lang", p.lang), LANGS, p.lang);
        p.user = sp.getString("user", p.user);
        p.host = sp.getString("host", p.host);
        p.clock24 = sp.getBoolean("clock24", p.clock24);
        p.music = sp.getBoolean("music", p.music);
        p.crt = sp.getBoolean("crt", p.crt);
        p.messages = sp.getString("messages", p.messages);
        p.disabledScenes = new HashSet<>(sp.getStringSet("disabledScenes", new HashSet<String>()));
        return p;
    }

    public void save(Context c) {
        c.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
                .putString("mode", mode).putString("theme", theme).putString("speed", speed)
                .putString("font", font).putString("lang", lang).putString("user", user)
                .putString("host", host).putBoolean("clock24", clock24).putBoolean("music", music)
                .putBoolean("crt", crt).putString("messages", messages)
                .putStringSet("disabledScenes", new HashSet<>(disabledScenes)).apply();
    }

    /** Lets {@code adb shell am start ... --es mode vscode --es theme nord --ez demo true} override settings. */
    public Prefs withExtras(Intent i) {
        if (i == null) return this;
        if (i.hasExtra("mode")) mode = pick(i.getStringExtra("mode"), MODES, mode);
        if (i.hasExtra("theme")) theme = pick(migrate(i.getStringExtra("theme")), THEMES, theme);
        if (i.hasExtra("speed")) speed = pick(i.getStringExtra("speed"), SPEEDS, speed);
        if (i.hasExtra("font")) font = pick(i.getStringExtra("font"), FONTS, font);
        if (i.hasExtra("lang")) lang = pick(i.getStringExtra("lang"), LANGS, lang);
        if (i.hasExtra("user")) user = i.getStringExtra("user");
        if (i.hasExtra("host")) host = i.getStringExtra("host");
        if (i.hasExtra("clock24")) clock24 = i.getBooleanExtra("clock24", clock24);
        if (i.hasExtra("crt")) crt = i.getBooleanExtra("crt", crt);
        if (i.hasExtra("messages")) messages = i.getStringExtra("messages").replace("|", "\n");
        demo = i.getBooleanExtra("demo", demo);
        return this;
    }

    public float speedMul() {
        switch (speed) { case "slow": return 0.6f; case "fast": return 1.7f; case "turbo": return 3f; default: return 1f; }
    }

    public float fontMul() {
        switch (font) { case "s": return 0.85f; case "l": return 1.15f; case "xl": return 1.32f; default: return 1f; }
    }

    public Locale locale() {
        if ("es".equals(lang)) return new Locale("es");
        if ("en".equals(lang)) return Locale.ENGLISH;
        return Locale.getDefault();
    }

    public boolean spanish() { return "es".equals(locale().getLanguage()); }

    static String next(String cur, String[] all, int dir) {
        int i = 0;
        for (int k = 0; k < all.length; k++) if (all[k].equals(cur)) i = k;
        return all[(i + dir + all.length) % all.length];
    }

    /** Theme ids renamed in later versions (1.0.0 "claude" became "ember" in 1.0.1). */
    static String migrate(String theme) { return "claude".equals(theme) ? "ember" : theme; }

    private static String pick(String v, String[] all, String def) {
        if (v != null) for (String a : all) if (a.equals(v)) return v;
        return def;
    }
}
