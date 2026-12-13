package io.github.devterm.modes;

import android.graphics.Canvas;
import android.graphics.Paint;
import io.github.devterm.DreamView;
import io.github.devterm.Theme;
import java.util.Calendar;

/**
 * Calm, minimal clock: big time, date, a thin seconds line and what's playing. The whole block drifts
 * slowly around the screen, which keeps OLED panels safe without looking like it moves.
 */
public final class ClockMode extends Mode {
    public ClockMode(DreamView v) { super(v); }

    @Override public int frameMs() { return 250; }

    @Override public void step() { }

    @Override public void draw(Canvas c, int w, int h) {
        float s = v.s, fs = v.fs;
        Theme th = v.theme;
        long now = System.currentTimeMillis();
        // two slow, unrelated periods (≈ 11 and 7 min) so the path never repeats exactly
        float dx = (float) Math.sin(now / 105_000.0) * 260 * s, dy = (float) Math.cos(now / 67_000.0) * 140 * s;
        float cx = w / 2f + dx, cy = h / 2f + dy;

        String time = v.time(), ap = v.ampm();
        v.thin.setTextAlign(Paint.Align.CENTER);
        v.thin.setTextSize(260 * fs); v.thin.setColor(th.bright);
        float tw = v.thin.measureText(time);
        float base = cy + 40 * s;
        c.drawText(time, cx, base, v.thin);
        if (!ap.isEmpty()) {
            v.sans.setTextAlign(Paint.Align.LEFT); v.sans.setTextSize(48 * fs); v.sans.setColor(th.dim);
            c.drawText(ap, cx + tw / 2 + 18 * s, base, v.sans);
        }

        // seconds: a hairline that fills during the minute
        Calendar cal = Calendar.getInstance();
        float sec = (cal.get(Calendar.SECOND) + cal.get(Calendar.MILLISECOND) / 1000f) / 60f;
        float lw = Math.max(tw, 600 * s), ly = base + 54 * s;
        v.fill.setColor(Theme.alpha(th.dim, 70)); c.drawRect(cx - lw / 2, ly, cx + lw / 2, ly + 3 * s, v.fill);
        v.fill.setColor(th.acc); c.drawRect(cx - lw / 2, ly, cx - lw / 2 + lw * sec, ly + 3 * s, v.fill);

        v.sans.setTextAlign(Paint.Align.CENTER); v.sans.setTextSize(44 * fs); v.sans.setColor(th.txt);
        String d = v.date();
        c.drawText(d.substring(0, 1).toUpperCase(v.prefs.locale()) + d.substring(1), cx, ly + 84 * s, v.sans);

        if (v.showCard()) {
            String np = (v.np.playing ? "♪  " : "❚❚  ") + v.np.title + (v.np.artist != null ? "  ·  " + v.np.artist : "");
            v.sans.setTextSize(30 * fs); v.sans.setColor(v.np.playing ? v.np.vibrant : th.dim);
            c.drawText(DreamView.ellipsize(v.sans, np, 1100 * s), cx, ly + 150 * s, v.sans);
        }
        v.sans.setTextAlign(Paint.Align.LEFT);
        v.thin.setTextAlign(Paint.Align.LEFT);
    }
}
