package io.github.devterm.modes;

import android.graphics.Canvas;
import android.graphics.Paint;
import io.github.devterm.DreamView;
import io.github.devterm.Theme;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * Types your own phrases, one at a time, in big letters: a welcome note, a reminder, a quote. They come
 * from Settings → "My messages", or from {@code files/messages.txt} (one per line) pushed with ADB.
 */
public final class MessagesMode extends Mode {
    private static final int TYPE = 0, HOLD = 1, ERASE = 2, GAP = 3;
    private final List<String> msgs;
    private int idx = -1, phase = GAP, frames;
    private float shown;
    private float ox, oy;

    public MessagesMode(DreamView v) {
        super(v);
        msgs = load(v);
        next();
    }

    /** Settings text first, then messages.txt; built-in examples if both are empty. */
    public static List<String> load(DreamView v) {
        List<String> out = new ArrayList<>();
        add(out, v.prefs.messages);
        File base = v.getContext().getExternalFilesDir(null);
        File f = base == null ? null : new File(base, "messages.txt");
        if (f != null && f.isFile() && f.length() < 64 * 1024) {
            try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), Charset.forName("UTF-8")))) {
                StringBuilder sb = new StringBuilder();
                for (String l; (l = r.readLine()) != null; ) sb.append(l).append('\n');
                add(out, sb.toString());
            } catch (Exception ignored) { }
        }
        if (out.isEmpty()) add(out, v.t("msg.defaults"));
        return out;
    }

    private static void add(List<String> out, String text) {
        if (text == null) return;
        for (String l : text.split("\n")) {
            l = l.trim().replaceAll("\\s+", " ");
            if (!l.isEmpty() && !l.startsWith("#")) out.add(l.length() > 160 ? l.substring(0, 160) : l);
        }
    }

    private String cur() { return msgs.get(idx); }

    private void next() {
        if (msgs.size() > 1) { int n; do n = v.rnd.nextInt(msgs.size()); while (n == idx); idx = n; }
        else idx = 0;
        // each message lands somewhere slightly different, so nothing burns in
        ox = (v.rnd.nextFloat() - 0.5f) * 140; oy = (v.rnd.nextFloat() - 0.5f) * 160;
        phase = TYPE; shown = 0; frames = 0;
    }

    @Override public int frameMs() { return 50; }

    @Override public void step() {
        frames++;
        int len = cur().length();
        switch (phase) {
            case TYPE:
                // a little irregular, like a person typing
                shown += v.prefs.speedMul() * (0.35f + v.rnd.nextFloat() * 0.5f);
                if (shown >= len) { shown = len; phase = HOLD; frames = 0; }
                break;
            case HOLD:
                if (frames > 90 + len * 2) { phase = ERASE; frames = 0; }
                break;
            case ERASE:
                shown -= 2.5f * v.prefs.speedMul();
                if (shown <= 0) { shown = 0; phase = GAP; frames = 0; }
                break;
            default:
                if (frames > 12) next();
        }
    }

    @Override public void draw(Canvas c, int w, int h) {
        float s = v.s, fs = v.fs;
        Theme th = v.theme;
        String text = cur().substring(0, Math.min(cur().length(), (int) shown));

        float size = 76 * fs, lh = size * 1.32f, maxW = 1480 * s;
        v.mono.setTextAlign(Paint.Align.LEFT);
        v.mono.setTextSize(size);
        float promptW = v.mono.measureText("❯ ");
        List<String> lines = wrap(cur(), maxW - promptW); // wrap the full text so lines don't jump while typing
        float blockH = lines.size() * lh;
        float L = (w - maxW) / 2f + ox * s, top = (h - blockH) / 2f + oy * s;

        // header, like a shell reading the file
        v.mono.setTextSize(26 * s); v.mono.setColor(th.dim);
        c.drawText(v.prefs.user + "@" + v.prefs.host + " ~ $ cat " + v.t("msg.file"), L, top - 40 * s, v.mono);

        v.mono.setTextSize(size);
        v.mono.setColor(th.acc);
        c.drawText("❯", L, top + size, v.mono);
        int left = text.length();
        float y = top + size, x = L + promptW;
        float cx = x, cy = y;
        v.mono.setColor(th.bright);
        for (String ln : lines) {
            if (left <= 0) break;
            String part = ln.substring(0, Math.min(ln.length(), left));
            c.drawText(part, x, y, v.mono);
            cx = x + v.mono.measureText(part); cy = y;
            left -= ln.length();
            if (left > 0) { left--; y += lh; cx = x; cy = y; } // the space eaten by the wrap
        }
        // block cursor: solid while typing, blinking while holding
        boolean on = phase == TYPE || phase == ERASE || (v.tick / 10) % 2 == 0;
        if (on) {
            v.fill.setColor(Theme.alpha(th.acc, 220));
            c.drawRect(cx + 4 * s, cy - size * 0.82f, cx + 4 * s + size * 0.55f, cy + size * 0.12f, v.fill);
        }

        // small clock, bottom right
        v.mono.setTextAlign(Paint.Align.RIGHT);
        v.mono.setTextSize(30 * s); v.mono.setColor(th.txt);
        String ap = v.ampm();
        c.drawText(v.time() + (ap.isEmpty() ? "" : " " + ap) + "  ·  " + v.date(), w - 100 * s, h - 90 * s, v.mono);
        v.mono.setTextAlign(Paint.Align.LEFT);
    }

    private List<String> wrap(String t, float max) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : t.split(" ")) {
            String tryL = line.length() == 0 ? word : line + " " + word;
            if (v.mono.measureText(tryL) <= max || line.length() == 0) { line.setLength(0); line.append(tryL); }
            else { out.add(line.toString()); line.setLength(0); line.append(word); }
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }
}
