package io.github.devterm;

import android.content.Context;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * One scripted scene, loaded from JSON. See docs/SCENES.md for the format.
 *
 * <pre>
 * { "id": "git-clone", "title": "git clone + npm install", "project": "orbit-api",
 *   "script": [ "$ git clone https://…", "> Cloning…", "% Receiving objects|28", "+ done" ] }
 * </pre>
 */
public final class Scene {
    public final String id, title, project;
    public final String[] lines;
    public final boolean builtIn;

    Scene(String id, String title, String project, String[] lines, boolean builtIn) {
        this.id = id; this.title = title; this.project = project; this.lines = lines; this.builtIn = builtIn;
    }

    static final Scene FALLBACK = new Scene("fallback", "hello", "devterm",
            new String[]{"$ echo \"no scenes enabled\"", "> no scenes enabled", "- enable some in Settings → Scenes"}, true);

    /** Built-in scenes from assets/scenes plus user scenes from Android/data/&lt;pkg&gt;/files/scenes. */
    public static List<Scene> loadAll(Context c) {
        List<Scene> out = new ArrayList<>();
        try {
            String[] names = c.getAssets().list("scenes");
            if (names != null) {
                List<String> sorted = new ArrayList<>();
                Collections.addAll(sorted, names);
                Collections.sort(sorted);
                for (String n : sorted) {
                    if (!n.endsWith(".json")) continue;
                    try (InputStream in = c.getAssets().open("scenes/" + n)) { add(out, read(in), n, true); }
                }
            }
        } catch (Exception e) { Log.w("DevTerm", "assets", e); }
        File dir = userDir(c);
        File[] files = dir == null ? null : dir.listFiles();
        if (files != null) for (File f : files) {
            if (!f.getName().endsWith(".json") || f.length() > 256 * 1024) continue;
            try (InputStream in = new FileInputStream(f)) { add(out, read(in), f.getName(), false); }
            catch (Exception e) { Log.w("DevTerm", "user scene " + f, e); }
        }
        return out;
    }

    public static File userDir(Context c) {
        File base = c.getExternalFilesDir(null);
        if (base == null) return null;
        File d = new File(base, "scenes");
        //noinspection ResultOfMethodCallIgnored
        d.mkdirs();
        return d;
    }

    public static List<Scene> enabled(List<Scene> all, Prefs p) {
        List<Scene> out = new ArrayList<>();
        for (Scene s : all) if (!p.disabledScenes.contains(s.id)) out.add(s);
        return out;
    }

    private static void add(List<Scene> out, String json, String file, boolean builtIn) {
        try {
            JSONObject o = new JSONObject(json);
            JSONArray a = o.getJSONArray("script");
            List<String> lines = new ArrayList<>();
            for (int i = 0; i < a.length(); i++) {
                String l = a.getString(i);
                if (!l.isEmpty()) lines.add(l);
            }
            if (lines.isEmpty()) return;
            String id = o.optString("id", file.replace(".json", ""));
            out.add(new Scene(id, o.optString("title", id), o.optString("project", "project"),
                    lines.toArray(new String[0]), builtIn));
        } catch (Exception e) { Log.w("DevTerm", "bad scene " + file + ": " + e.getMessage()); }
    }

    private static String read(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        for (int n; (n = in.read(buf)) > 0; ) b.write(buf, 0, n);
        return b.toString("UTF-8");
    }
}
