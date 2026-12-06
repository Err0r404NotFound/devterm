package io.github.devterm.modes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import io.github.devterm.DreamView;
import io.github.devterm.ScriptPlayer;

/** The classic: a console window typing random scenes, with the clock column on the right. */
public final class TerminalMode extends Mode {
    private final ScriptPlayer sp;

    public TerminalMode(DreamView v) {
        super(v);
        sp = new ScriptPlayer(v.enabledScenes(), v.rnd);
    }

    @Override public void step() { sp.setSpeed(v.prefs.speedMul()); sp.step(); }

    @Override public void draw(Canvas c, int w, int h) {
        float s = v.s;
        float right = w - 100 * s;
        float y = v.drawClockColumn(c, right, 120 * s);
        v.drawNowCard(c, right, y + 30 * s);

        float L = 100 * s, T = 120 * s, R = w * 0.66f, B = h - 120 * s;
        float tb = v.drawWindow(c, L, T, R, B, null);
        v.sans.setTextAlign(Paint.Align.RIGHT); v.sans.setTextSize(18 * s); v.sans.setColor(v.theme.dim);
        c.drawText(v.prefs.user + "@" + v.prefs.host + ": ~/" + sp.scene.project, R - 24 * s, T + tb / 2 + 7 * s, v.sans);
        // tabs
        float tx = L + 120 * s;
        tab(c, tx, T, tb, "bash", sp.file == null);
        if (sp.file != null) tab(c, tx + 150 * s, T, tb, sp.file.substring(sp.file.lastIndexOf('/') + 1), true);

        renderTerminal(c, sp, sp.all, true, sp.scene.project,
                L + 30 * s, T + tb + 24 * s, R - 30 * s, B - 24 * s, 24 * v.fs);
    }

    private void tab(Canvas c, float x, float T, float tb, String name, boolean active) {
        float s = v.s;
        v.sans.setTextAlign(Paint.Align.LEFT); v.sans.setTextSize(19 * s);
        float tw = Math.max(110 * s, v.sans.measureText(name) + 36 * s);
        if (active) { v.fill.setColor(v.theme.win); c.drawRoundRect(new RectF(x, T + 8 * s, x + tw, T + tb + 6 * s), 8 * s, 8 * s, v.fill); }
        v.sans.setColor(active ? v.theme.bright : v.theme.dim);
        c.drawText(name, x + 18 * s, T + tb / 2 + 7 * s, v.sans);
    }
}
