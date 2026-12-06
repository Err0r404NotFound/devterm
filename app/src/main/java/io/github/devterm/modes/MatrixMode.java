package io.github.devterm.modes;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import io.github.devterm.DreamView;
import io.github.devterm.Theme;

/**
 * Falling code rain with a clock in the middle. Trails are drawn into a reusable half-resolution bitmap that
 * fades a little every frame, so only one glyph per column is drawn per frame: cheap on weak TV chips.
 */
public final class MatrixMode extends Mode {
    private static final String GLYPHS = "ｱｲｳｴｵｶｷｸｹｺｻｼｽｾｿﾀﾁﾂﾃﾄﾅﾆﾇﾈﾉ0123456789{}[]<>=+*/;:$#&|";
    private Bitmap buf;
    private Canvas bc;
    private float[] drop, speed;
    private float cell;
    private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG), fade = new Paint();

    public MatrixMode(DreamView v) {
        super(v);
        glyph.setTypeface(android.graphics.Typeface.MONOSPACE);
    }

    @Override public int frameMs() { return 60; }

    @Override public void step() {
        int w = v.getWidth(), h = v.getHeight();
        if (w == 0 || h == 0) return;
        ensure(w, h);
        rain();
    }

    private void ensure(int w, int h) {
        int bw = Math.max(320, w / 2), bh = Math.max(180, h / 2); // half resolution: 4 MB at 1080p, 8 MB at 4K
        if (buf != null && buf.getWidth() == bw && buf.getHeight() == bh) return;
        if (buf != null) buf.recycle();
        buf = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        bc = new Canvas(buf);
        bc.drawColor(v.theme.bg);
        cell = 15 * (bh / 540f) * v.prefs.fontMul();
        int cols = (int) (bw / cell) + 1;
        drop = new float[cols]; speed = new float[cols];
        for (int i = 0; i < cols; i++) { drop[i] = -v.rnd.nextInt(60); speed[i] = 0.5f + v.rnd.nextFloat() * 0.8f; }
    }

    private void rain() {
        Theme th = v.theme;
        float sp = Math.min(2f, v.prefs.speedMul());
        fade.setColor(Theme.alpha(th.bg, 34));
        bc.drawRect(0, 0, buf.getWidth(), buf.getHeight(), fade);
        glyph.setTextSize(cell);
        int rowsMax = (int) (buf.getHeight() / cell) + 2;
        for (int i = 0; i < drop.length; i++) {
            int row = (int) drop[i];
            if (row >= 0) {
                char ch = GLYPHS.charAt(v.rnd.nextInt(GLYPHS.length()));
                float x = i * cell, y = row * cell;
                // previous head turns into the theme colour, new head is bright
                glyph.setColor(th.ok);
                bc.drawText(String.valueOf(GLYPHS.charAt((i * 7 + row) % GLYPHS.length())), x, y - cell, glyph);
                glyph.setColor(Theme.mix(th.ok, 0xFFFFFFFF, 0.75f));
                bc.drawText(String.valueOf(ch), x, y, glyph);
            }
            drop[i] += speed[i] * sp;
            if (row > rowsMax && v.rnd.nextInt(30) == 0) { drop[i] = -v.rnd.nextInt(20); speed[i] = 0.5f + v.rnd.nextFloat() * 0.8f; }
        }
    }

    @Override public void draw(Canvas c, int w, int h) {
        ensure(w, h);
        Theme th = v.theme;
        c.drawBitmap(buf, null, new RectF(0, 0, w, h), v.bmp);

        // clock box
        float s = v.s, bwid = 720 * s, bh = 300 * s, cx = w / 2f, cy = h / 2f;
        RectF box = new RectF(cx - bwid / 2, cy - bh / 2, cx + bwid / 2, cy + bh / 2);
        v.fill.setColor(Theme.alpha(th.bg, 225)); c.drawRoundRect(box, 18 * s, 18 * s, v.fill);
        v.stroke(Theme.alpha(th.ok, 160), 2 * s); c.drawRoundRect(box, 18 * s, 18 * s, v.fill);
        v.fill.setStyle(Paint.Style.FILL);
        v.thin.setTextAlign(Paint.Align.CENTER); v.thin.setTextSize(150 * s); v.thin.setColor(th.bright);
        c.drawText(v.time() + (v.ampm().isEmpty() ? "" : " " + v.ampm()), cx, cy + 30 * s, v.thin);
        v.mono.setTextAlign(Paint.Align.CENTER); v.mono.setTextSize(24 * s); v.mono.setColor(th.ok);
        c.drawText(v.date(), cx, cy + 90 * s, v.mono);
        v.mono.setTextSize(19 * s); v.mono.setColor(th.dim);
        c.drawText("wake up, " + v.prefs.user + "…", cx, cy - 92 * s, v.mono);
        v.mono.setTextAlign(Paint.Align.LEFT);

        v.drawNowCard(c, w - 80 * v.s, h - 220 * v.s);
    }
}
