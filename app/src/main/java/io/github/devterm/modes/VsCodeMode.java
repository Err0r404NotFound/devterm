package io.github.devterm.modes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import io.github.devterm.DreamView;
import io.github.devterm.ScriptPlayer;
import io.github.devterm.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

/** An editor in the style of VS Code: activity bar, explorer, tabs, minimap, terminal panel, status bar. */
public final class VsCodeMode extends Mode {
    private final ScriptPlayer sp;

    public VsCodeMode(DreamView v) {
        super(v);
        sp = new ScriptPlayer(v.enabledScenes(), v.rnd);
    }

    @Override public void step() { sp.setSpeed(v.prefs.speedMul()); sp.step(); }

    @Override public void draw(Canvas c, int w, int h) {
        float s = v.s;
        Theme th = v.theme;
        float right = w - 90 * s;
        float y = v.drawClockColumn(c, right, 110 * s);
        v.drawNowCard(c, right, y + 30 * s);

        float L = 80 * s, T = 90 * s, R = w * 0.685f, B = h - 90 * s;
        String fileName = sp.file == null ? null : sp.file.substring(sp.file.lastIndexOf('/') + 1);
        float tb = v.drawWindow(c, L, T, R, B, (fileName == null ? "" : fileName + " — ") + sp.scene.project);

        float statusH = 32 * s, actW = 58 * s, sideW = 280 * s;
        float top = T + tb, bottom = B - statusH;
        // activity bar
        v.fill.setColor(th.bar); c.drawRect(L, top, L + actW, bottom, v.fill);
        activityIcons(c, L, top, actW);
        // explorer
        float sx = L + actW;
        v.fill.setColor(th.sidebar); c.drawRect(sx, top, sx + sideW, bottom, v.fill);
        explorer(c, sx, top, sideW, bottom);
        // editor column
        float ex = sx + sideW;
        v.fill.setColor(th.border); c.drawRect(ex, top, ex + 1.5f * s, bottom, v.fill);
        float tabsH = 44 * s;
        tabs(c, ex, top, R, tabsH);
        float crumbH = 30 * s;
        v.mono.setTextSize(17 * s); v.mono.setColor(th.dim); v.mono.setTextAlign(Paint.Align.LEFT);
        if (sp.file != null) c.drawText(sp.file.replace("/", "  ›  "), ex + 20 * s, top + tabsH + 21 * s, v.mono);
        float panelTop = bottom - (bottom - top) * 0.36f;
        editor(c, ex, top + tabsH + crumbH, R, panelTop);
        panel(c, ex, panelTop, R, bottom);
        status(c, L, bottom, R, B, statusH);
    }

    private void activityIcons(Canvas c, float L, float top, float actW) {
        float s = v.s; Theme th = v.theme;
        for (int i = 0; i < 5; i++) {
            float cx = L + actW / 2, cy = top + 40 * s + i * 62 * s;
            int col = i == 0 ? th.bright : th.dim;
            if (i == 0) { v.fill.setColor(th.acc); c.drawRect(L, cy - 24 * s, L + 3 * s, cy + 24 * s, v.fill); }
            v.stroke(col, 2.4f * s);
            switch (i) {
                case 0: c.drawRect(cx - 10 * s, cy - 13 * s, cx + 6 * s, cy + 9 * s, v.fill);
                        c.drawRect(cx - 5 * s, cy - 8 * s, cx + 11 * s, cy + 14 * s, v.fill); break;
                case 1: c.drawCircle(cx - 3 * s, cy - 3 * s, 9 * s, v.fill);
                        c.drawLine(cx + 4 * s, cy + 4 * s, cx + 12 * s, cy + 12 * s, v.fill); break;
                case 2: c.drawCircle(cx - 7 * s, cy - 10 * s, 4 * s, v.fill); c.drawCircle(cx - 7 * s, cy + 11 * s, 4 * s, v.fill);
                        c.drawCircle(cx + 8 * s, cy - 4 * s, 4 * s, v.fill); c.drawLine(cx - 7 * s, cy - 6 * s, cx - 7 * s, cy + 7 * s, v.fill);
                        c.drawLine(cx + 8 * s, cy, cx - 6 * s, cy + 8 * s, v.fill); break;
                case 3: c.drawLine(cx - 8 * s, cy - 12 * s, cx - 8 * s, cy + 12 * s, v.fill);
                        c.drawLine(cx - 8 * s, cy - 12 * s, cx + 11 * s, cy, v.fill); c.drawLine(cx - 8 * s, cy + 12 * s, cx + 11 * s, cy, v.fill); break;
                default: for (int k = 0; k < 4; k++) c.drawRect(cx - 11 * s + (k % 2) * 12 * s, cy - 11 * s + (k / 2) * 12 * s,
                        cx - 2 * s + (k % 2) * 12 * s, cy - 2 * s + (k / 2) * 12 * s, v.fill);
            }
            v.fill.setStyle(Paint.Style.FILL);
        }
    }

    private void explorer(Canvas c, float x, float top, float wdt, float bottom) {
        float s = v.s; Theme th = v.theme;
        v.sans.setTextAlign(Paint.Align.LEFT);
        v.sans.setTextSize(15 * s); v.sans.setColor(th.dim);
        c.drawText("EXPLORER", x + 22 * s, top + 30 * s, v.sans);
        v.bold.setTextAlign(Paint.Align.LEFT); v.bold.setTextSize(15 * s); v.bold.setColor(th.txt);
        c.drawText("▾  " + sp.scene.project.toUpperCase(Locale.ROOT), x + 14 * s, top + 64 * s, v.bold);

        // tree from the files this scene opens plus a few usual suspects
        TreeSet<String> paths = new TreeSet<>();
        for (String l : sp.scene.lines) if (l.startsWith("# ")) paths.add(l.substring(2));
        for (String f : sp.openFiles) paths.add(f);
        paths.add("README.md"); paths.add(".gitignore"); paths.add("LICENSE");
        List<String[]> rows = new ArrayList<>(); // {indent, label, fullPath, isDir}
        TreeSet<String> dirs = new TreeSet<>();
        for (String p : paths) {
            String[] parts = p.split("/");
            String acc = "";
            for (int i = 0; i < parts.length - 1; i++) {
                acc += (i == 0 ? "" : "/") + parts[i];
                if (dirs.add(acc)) rows.add(new String[]{String.valueOf(i), parts[i], acc, "d"});
            }
        }
        // order: depth-first with folders before files
        List<String[]> ordered = new ArrayList<>();
        addLevel(ordered, rows, paths, "", 0);

        float y = top + 98 * s, lh = 32 * s;
        v.mono.setTextSize(17 * v.fs);
        for (String[] r : ordered) {
            if (y > bottom - 10 * s) break;
            int depth = Integer.parseInt(r[0]);
            boolean dir = "d".equals(r[3]);
            boolean sel = !dir && r[2].equals(sp.file);
            if (sel) {
                v.fill.setColor(Theme.alpha(th.acc, 45)); c.drawRect(x, y - lh * 0.68f, x + wdt, y + lh * 0.32f, v.fill);
                v.fill.setColor(th.acc); c.drawRect(x, y - lh * 0.68f, x + 2 * s, y + lh * 0.32f, v.fill);
            }
            float ix = x + 26 * s + depth * 18 * s;
            if (dir) { v.mono.setColor(th.dim); c.drawText("▾", ix, y, v.mono); }
            else { v.fill.setColor(extColor(r[1])); c.drawCircle(ix + 6 * s, y - 6 * s, 5 * s, v.fill); }
            v.mono.setColor(sel ? th.bright : dir ? th.txt : Theme.mix(th.txt, th.dim, 0.3f));
            c.drawText(r[1], ix + 22 * s, y, v.mono);
            y += lh;
        }
    }

    private static void addLevel(List<String[]> out, List<String[]> dirs, TreeSet<String> files, String parent, int depth) {
        for (String[] d : dirs) {
            String p = d[2];
            String par = p.contains("/") ? p.substring(0, p.lastIndexOf('/')) : "";
            if (par.equals(parent)) { out.add(d); addLevel(out, dirs, files, p, depth + 1); }
        }
        for (String f : files) {
            String par = f.contains("/") ? f.substring(0, f.lastIndexOf('/')) : "";
            if (par.equals(parent)) out.add(new String[]{String.valueOf(depth), f.substring(f.lastIndexOf('/') + 1), f, "f"});
        }
    }

    private int extColor(String name) {
        Theme th = v.theme;
        if (name.endsWith(".ts") || name.endsWith(".go")) return th.acc;
        if (name.endsWith(".py")) return th.warn;
        if (name.endsWith(".rs")) return th.key;
        if (name.endsWith(".sql")) return th.fn;
        if (name.endsWith(".md")) return th.num;
        return th.dim;
    }

    private static String lang(String f) {
        if (f == null) return "Plain Text";
        if (f.endsWith(".ts")) return "TypeScript";
        if (f.endsWith(".py")) return "Python";
        if (f.endsWith(".rs")) return "Rust";
        if (f.endsWith(".go")) return "Go";
        if (f.endsWith(".sql")) return "SQL";
        if (f.endsWith(".js")) return "JavaScript";
        if (f.endsWith(".java")) return "Java";
        if (f.endsWith(".kt")) return "Kotlin";
        return "Plain Text";
    }

    private void tabs(Canvas c, float x, float top, float R, float tabsH) {
        float s = v.s; Theme th = v.theme;
        v.fill.setColor(th.bar); c.drawRect(x + 1.5f * s, top, R, top + tabsH, v.fill);
        v.sans.setTextAlign(Paint.Align.LEFT); v.sans.setTextSize(18 * s);
        float tx = x + 1.5f * s;
        List<String> files = sp.openFiles.isEmpty() ? java.util.Collections.singletonList("Welcome") : sp.openFiles;
        for (String f : files) {
            String name = f.substring(f.lastIndexOf('/') + 1);
            boolean active = f.equals(sp.file) || (sp.file == null && f.equals(files.get(files.size() - 1)));
            float tw = v.sans.measureText(name) + 70 * s;
            if (tx + tw > R) break;
            if (active) {
                v.fill.setColor(th.win); c.drawRect(tx, top, tx + tw, top + tabsH, v.fill);
                v.fill.setColor(th.acc); c.drawRect(tx, top, tx + tw, top + 2.5f * s, v.fill);
            }
            v.fill.setColor(extColor(name)); c.drawCircle(tx + 20 * s, top + tabsH / 2, 5 * s, v.fill);
            v.sans.setColor(active ? th.bright : th.dim);
            c.drawText(name, tx + 34 * s, top + tabsH / 2 + 6 * s, v.sans);
            if (active) { v.sans.setColor(th.dim); c.drawText("×", tx + tw - 24 * s, top + tabsH / 2 + 6 * s, v.sans); }
            v.fill.setColor(th.border); c.drawRect(tx + tw, top, tx + tw + 1, top + tabsH, v.fill);
            tx += tw + 1;
        }
    }

    private int curLine = 1, curCol = 1;

    private void editor(Canvas c, float x, float top, float R, float bottom) {
        float s = v.s; Theme th = v.theme;
        float miniW = 110 * s;
        float size = 22 * v.fs, lh = size * 1.55f;
        v.mono.setTextSize(size); v.mono.setTextAlign(Paint.Align.LEFT);
        float cw = v.mono.measureText("M");
        List<String> lines = new ArrayList<>();
        for (ScriptPlayer.Line l : sp.code) lines.add(l.text);
        String live = sp.kind() == '@' ? sp.partial() : null;
        if (live != null) lines.add(live);

        if (lines.isEmpty()) { welcome(c, x, top, R - miniW, bottom); return; }

        int rows = Math.max(1, (int) ((bottom - top - 10 * s) / lh));
        int from = Math.max(0, lines.size() - rows);
        float gut = 74 * s, codeX = x + gut + 16 * s;
        c.save();
        c.clipRect(x, top, R - miniW, bottom);
        float y = top + lh * 0.8f;
        for (int i = from; i < lines.size(); i++) {
            boolean last = i == lines.size() - 1;
            if (last) { v.fill.setColor(Theme.alpha(th.bright, 12)); c.drawRect(x, y - lh * 0.72f, R - miniW, y + lh * 0.28f, v.fill); }
            v.mono.setTextAlign(Paint.Align.RIGHT);
            v.mono.setColor(last ? th.txt : Theme.mix(th.win, th.dim, 0.6f));
            c.drawText(String.valueOf(i + 1), x + gut, y, v.mono);
            v.mono.setTextAlign(Paint.Align.LEFT);
            // indent guides
            int ind = 0; String ln = lines.get(i);
            while (ind < ln.length() && ln.charAt(ind) == ' ') ind++;
            v.fill.setColor(Theme.alpha(th.dim, 50));
            int stepG = ind % 4 == 0 ? 4 : 2;
            for (int g = 0; g < ind; g += stepG) c.drawRect(codeX + g * cw, y - lh * 0.72f, codeX + g * cw + 1.2f * s, y + lh * 0.28f, v.fill);
            float end = v.colour(c, ln, codeX, y);
            if (last) {
                curLine = i + 1; curCol = ln.length() + 1;
                if (live != null && (v.tick / 5) % 2 == 0) { v.fill.setColor(th.acc); c.drawRect(end + 1, y - size * 0.85f, end + 1 + 2.5f * s, y + size * 0.25f, v.fill); }
            }
            y += lh;
        }
        c.restore();
        minimap(c, lines, from, rows, R - miniW, top, R, bottom);
    }

    private void minimap(Canvas c, List<String> lines, int from, int rows, float x, float top, float R, float bottom) {
        float s = v.s; Theme th = v.theme;
        float lh = 5 * s, ch = 1.9f * s;
        v.fill.setColor(Theme.alpha(th.bright, 10));
        c.drawRect(x + 8 * s, top + from * lh, R - 10 * s, Math.min(bottom, top + (from + rows) * lh + 4 * s), v.fill);
        for (int i = 0; i < lines.size(); i++) {
            float y = top + 4 * s + i * lh;
            if (y > bottom) break;
            String l = lines.get(i);
            int j = 0;
            while (j < l.length()) {
                while (j < l.length() && l.charAt(j) == ' ') j++;
                int k = j;
                while (k < l.length() && l.charAt(k) != ' ') k++;
                if (k > j && x + 12 * s + j * ch < R - 12 * s) {
                    String word = l.substring(j, k);
                    int col = word.startsWith("'") || word.startsWith("\"") ? th.str : word.startsWith("//") || word.startsWith("#") || word.startsWith("--") ? th.cmt
                            : (word.hashCode() & 3) == 0 ? th.key : (word.hashCode() & 3) == 1 ? th.fn : th.txt;
                    v.fill.setColor(Theme.alpha(col, 150));
                    c.drawRect(x + 12 * s + j * ch, y, Math.min(R - 12 * s, x + 12 * s + k * ch), y + lh * 0.6f, v.fill);
                }
                j = k;
            }
        }
    }

    private void welcome(Canvas c, float x, float top, float R, float bottom) {
        float s = v.s; Theme th = v.theme;
        float cx = (x + R) / 2, cy = (top + bottom) / 2;
        v.thin.setTextAlign(Paint.Align.CENTER); v.thin.setTextSize(150 * s); v.thin.setColor(Theme.alpha(th.dim, 70));
        c.drawText("</>", cx, cy, v.thin);
        v.mono.setTextAlign(Paint.Align.CENTER); v.mono.setTextSize(20 * s); v.mono.setColor(th.dim);
        c.drawText("Ctrl+P  Go to File     Ctrl+`  Toggle Terminal", cx, cy + 60 * s, v.mono);
        v.mono.setTextAlign(Paint.Align.LEFT);
    }

    private void panel(Canvas c, float x, float top, float R, float bottom) {
        float s = v.s; Theme th = v.theme;
        v.fill.setColor(th.border); c.drawRect(x, top, R, top + 1.5f * s, v.fill);
        v.sans.setTextAlign(Paint.Align.LEFT); v.sans.setTextSize(15 * s);
        String[] heads = {"PROBLEMS", "OUTPUT", "DEBUG CONSOLE", "TERMINAL"};
        float hx = x + 22 * s;
        for (String hd : heads) {
            boolean act = hd.equals("TERMINAL");
            v.sans.setColor(act ? th.bright : th.dim);
            c.drawText(hd, hx, top + 30 * s, v.sans);
            float tw = v.sans.measureText(hd);
            if (act) { v.fill.setColor(th.acc); c.drawRect(hx, top + 38 * s, hx + tw, top + 40 * s, v.fill); }
            hx += tw + 30 * s;
        }
        renderTerminal(c, sp, sp.term, false, sp.scene.project, x + 22 * s, top + 54 * s, R - 22 * s, bottom - 8 * s, 19 * v.fs);
    }

    private void status(Canvas c, float L, float top, float R, float B, float h) {
        float s = v.s; Theme th = v.theme;
        float r = 12 * s;
        v.fill.setColor(th.acc);
        c.drawRoundRect(new RectF(L, top, R, B), r, r, v.fill);
        c.drawRect(L, top, R, top + r, v.fill);
        int fg = luminance(th.acc) > 0.55f ? 0xFF101010 : 0xFFFFFFFF;
        v.sans.setTextSize(16 * s); v.sans.setColor(fg); v.sans.setTextAlign(Paint.Align.LEFT);
        c.drawText("⎇ main*   ⟳   ⊗ 0  ⚠ 1", L + 18 * s, top + h / 2 + 6 * s, v.sans);
        v.sans.setTextAlign(Paint.Align.RIGHT);
        c.drawText("Ln " + curLine + ", Col " + curCol + "    Spaces: 2    UTF-8    LF    " + lang(sp.file) + "    " + v.time() + " ",
                R - 18 * s, top + h / 2 + 6 * s, v.sans);
        v.sans.setTextAlign(Paint.Align.LEFT);
    }

    private static float luminance(int c) {
        return (0.299f * ((c >> 16) & 255) + 0.587f * ((c >> 8) & 255) + 0.114f * (c & 255)) / 255f;
    }
}
