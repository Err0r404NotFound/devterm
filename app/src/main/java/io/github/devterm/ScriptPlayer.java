package io.github.devterm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Plays scenes line by line, at one step per frame. Line prefixes:
 * <pre>
 *   "$ " command, typed slowly        "> " output, appears at once
 *   "@ " code, typed fast             "% " progress bar  ("label|steps")
 *   "+ " success (green)              "- " warning (yellow)
 *   "# " opens a file in the editor   "~"  short pause
 * </pre>
 */
public final class ScriptPlayer {
    public static final class Line {
        public final char kind; public final String text;
        Line(char k, String t) { kind = k; text = t; }
    }

    /** Everything since the last file header (terminal mode). */
    public final List<Line> all = new ArrayList<>();
    /** Code of the open file (editor) and everything else (integrated terminal). */
    public final List<Line> code = new ArrayList<>(), term = new ArrayList<>();
    /** Recently opened files, most recent last. */
    public final List<String> openFiles = new ArrayList<>();
    public String file;
    public Scene scene;
    public int step, prog, progMax = 1;

    private float chars;
    private int pause;
    private final List<Scene> order = new ArrayList<>();
    private final Random rnd;
    private List<Scene> pool;
    private float speed = 1f;

    public ScriptPlayer(List<Scene> pool, Random rnd) { this.rnd = rnd; setPool(pool); }

    public void setPool(List<Scene> pool) { this.pool = pool; order.clear(); next(); }
    public void setSpeed(float s) { speed = s; }

    private void next() {
        if (order.isEmpty()) { order.addAll(pool); Collections.shuffle(order, rnd); }
        scene = order.isEmpty() ? Scene.FALLBACK : order.remove(0);
        step = 0; chars = 0; prog = 0;
        all.clear(); code.clear(); term.clear(); openFiles.clear(); file = null;
    }

    public boolean done() { return step >= scene.lines.length; }
    public char kind() { return done() ? 0 : scene.lines[step].charAt(0); }
    private String text() { String r = scene.lines[step]; return r.length() > 2 ? r.substring(2) : ""; }

    public void step() {
        if (pause > 0) { pause--; return; }
        if (done()) { next(); return; }
        char k = kind();
        String t = text();
        switch (k) {
            case '$':
                chars += speed * (rnd.nextInt(10) == 0 ? 1 : 2);
                if (chars >= t.length()) commit(k, t, 9);
                break;
            case '@':
                chars += speed * (2 + rnd.nextInt(3));
                if (chars >= t.length()) commit(k, t, 1);
                break;
            case '%': {
                String[] p = t.split("\\|");
                try { progMax = p.length > 1 ? Integer.parseInt(p[1].trim()) : 20; } catch (NumberFormatException e) { progMax = 20; }
                prog += Math.max(1, Math.round(speed));
                if (prog >= progMax) { commit(k, p[0], 2); prog = 0; }
                break;
            }
            case '#':
                file = t; all.clear(); code.clear();
                openFiles.remove(t); openFiles.add(t);
                while (openFiles.size() > 4) openFiles.remove(0);
                commit(k, t, 4);
                break;
            case '~':
                step++; pause = Math.round(12 / speed);
                break;
            default:
                commit(k, t, k == '+' ? 6 : 2);
        }
        if (done()) pause = Math.round(45 / Math.min(speed, 1.5f));
    }

    private void commit(char k, String t, int p) {
        Line l = new Line(k, t);
        if (k != '#') {
            all.add(l);
            if (k == '@') code.add(l); else term.add(l);
            trim(all); trim(code); trim(term);
        }
        step++; chars = 0; pause = Math.round(p / speed);
    }

    private static void trim(List<Line> l) { while (l.size() > 400) l.remove(0); }

    /** Text being typed right now, the label of a running progress bar, or null. */
    public String partial() {
        if (done()) return null;
        char k = kind(); String t = text();
        if (k == '$' || k == '@') return t.substring(0, Math.min((int) chars, t.length()));
        if (k == '%') return t.split("\\|")[0];
        return null;
    }

    public float progress() { return Math.min(1f, prog / (float) Math.max(1, progMax)); }
}
