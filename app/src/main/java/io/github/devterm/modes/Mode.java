package io.github.devterm.modes;

import android.graphics.Canvas;
import android.graphics.RectF;
import io.github.devterm.DreamView;
import io.github.devterm.ScriptPlayer;
import io.github.devterm.Theme;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A full-screen screensaver mode. To add one: extend this class, then register it in
 * {@code DreamView.pickMode()} and in {@code Prefs.MODES} / {@code I18n}.
 */
public abstract class Mode {
    protected final DreamView v;

    protected Mode(DreamView v) { this.v = v; }

    /** Advance the animation by one frame. */
    public abstract void step();

    /** Draw the whole frame. Use {@code v.s} to scale from the virtual 1920×1080 canvas. */
    public abstract void draw(Canvas c, int w, int h);

    /** Delay between frames. ~12 fps is plenty for text and keeps weak TV chips cool. */
    public int frameMs() { return 80; }

    // ---------------------------------------------------------------- terminal text renderer

    private static final class Row {
        final char kind; final String text; final boolean first, live; final int no;
        Row(char k, String t, boolean f, boolean l, int n) { kind = k; text = t; first = f; live = l; no = n; }
    }

    /**
     * Renders script lines as a shell session (prompt, output, progress bars, cursor) clipped to the given
     * area; newest lines stay at the bottom. {@code liveCode} decides whether "@" lines being typed are shown.
     */
    protected void renderTerminal(Canvas c, ScriptPlayer sp, List<ScriptPlayer.Line> lines, boolean liveCode,
                                  String project, float left, float top, float right, float bottom, float size) {
        Theme th = v.theme;
        v.mono.setTextSize(size);
        float cw = v.mono.measureText("M"), lh = size * 1.5f;
        String prompt = v.prefs.user + "@" + v.prefs.host;
        String dir = ":~/" + project;
        int promptLen = prompt.length() + dir.length() + 3;
        int cols = Math.max(12, (int) ((right - left) / cw) - 1);
        int rows = Math.max(1, (int) ((bottom - top) / lh));

        List<Row> vis = new ArrayList<>();
        int no = 0;
        for (ScriptPlayer.Line ln : lines) {
            if (ln.kind == '@') no++;
            wrap(vis, ln.kind, ln.text, cols, promptLen, false, ln.kind == '@' ? no : 0);
        }
        String partial = sp.partial();
        char k = sp.kind();
        boolean showLive = partial != null && (liveCode || k != '@');
        if (showLive) wrap(vis, k, partial, cols, promptLen, true, k == '@' ? no + 1 : 0);

        c.save();
        c.clipRect(left - cw, top - lh * 0.2f, right + cw, bottom);
        int from = Math.max(0, vis.size() - rows);
        float y = top + lh * 0.75f, endX = left, lastY = y;
        for (int i = from; i < vis.size(); i++) {
            Row r = vis.get(i);
            endX = drawRow(c, sp, r, prompt, dir, left, y, cw, promptLen);
            lastY = y;
            y += lh;
        }
        if (showLive && k != '%' && (v.tick / 6) % 2 == 0) {
            v.fill.setColor(th.txt);
            c.drawRect(endX + 2 * v.s, lastY - size * 0.8f, endX + 2 * v.s + cw * 0.9f, lastY + size * 0.2f, v.fill);
        }
        c.restore();
    }

    private static void wrap(List<Row> out, char kind, String text, int cols, int promptLen, boolean live, int no) {
        if (kind == '%' || text.isEmpty()) { out.add(new Row(kind, text, true, live, no)); return; }
        int indent = kind == '$' ? promptLen : kind == '@' ? 5 : 0;
        int avail = Math.max(8, cols - indent);
        boolean first = true;
        for (int i = 0; i < text.length(); i += avail) {
            out.add(new Row(kind, text.substring(i, Math.min(text.length(), i + avail)), first, live, first ? no : 0));
            first = false;
        }
    }

    private float drawRow(Canvas c, ScriptPlayer sp, Row r, String prompt, String dir, float x, float y, float cw, int promptLen) {
        Theme th = v.theme;
        switch (r.kind) {
            case '$': {
                if (r.first) {
                    v.mono.setColor(th.ok); c.drawText(prompt, x, y, v.mono);
                    float px = x + v.mono.measureText(prompt);
                    v.mono.setColor(th.acc); c.drawText(dir, px, y, v.mono);
                    px += v.mono.measureText(dir);
                    v.mono.setColor(th.dim); c.drawText(" $", px, y, v.mono);
                }
                float tx = x + cw * promptLen;
                v.mono.setColor(th.bright); c.drawText(r.text, tx, y, v.mono);
                return tx + v.mono.measureText(r.text);
            }
            case '@':
                if (r.no > 0) {
                    v.mono.setColor(Theme.mix(th.win, th.dim, 0.55f));
                    c.drawText(String.format(Locale.US, "%3d", r.no), x, y, v.mono);
                }
                return v.colour(c, r.text, x + cw * 5, y);
            case '%': {
                float pct = r.live ? sp.progress() : 1f;
                v.mono.setColor(th.txt); c.drawText(r.text, x, y, v.mono);
                float bx = x + v.mono.measureText(r.text) + cw * 2, bw = cw * 22, hh = v.mono.getTextSize();
                v.fill.setColor(Theme.mix(th.win, th.border, 0.6f));
                c.drawRoundRect(new RectF(bx, y - hh * 0.66f, bx + bw, y + hh * 0.08f), 4 * v.s, 4 * v.s, v.fill);
                v.fill.setColor(pct >= 1f ? th.ok : th.acc);
                c.drawRoundRect(new RectF(bx, y - hh * 0.66f, bx + bw * pct, y + hh * 0.08f), 4 * v.s, 4 * v.s, v.fill);
                v.mono.setColor(pct >= 1f ? th.ok : th.dim);
                String p = String.format(Locale.US, "%3d%%", (int) (pct * 100));
                c.drawText(p, bx + bw + cw, y, v.mono);
                return bx + bw + cw + v.mono.measureText(p);
            }
            case '+': v.mono.setColor(th.ok); break;
            case '-': v.mono.setColor(th.warn); break;
            default: v.mono.setColor(Theme.mix(th.txt, th.dim, 0.35f));
        }
        c.drawText(r.text, x, y, v.mono);
        return x + v.mono.measureText(r.text);
    }
}
