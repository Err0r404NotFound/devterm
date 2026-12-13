package io.github.devterm.modes;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import io.github.devterm.DreamView;
import io.github.devterm.NowPlaying;
import io.github.devterm.Theme;

/**
 * Full-screen music visualiser: big cover, title/artist and a spectrum tinted with colours taken from the
 * cover. The spectrum is synthesised (no microphone / RECORD_AUDIO permission needed).
 */
public final class MusicMode extends Mode {
    private static final int BARS = 64;
    private final float[] level = new float[BARS], peak = new float[BARS];
    private final float[] phase = new float[BARS];
    private float beat;
    /** Shaders are rebuilt only when size or colours change, not every frame. */
    private Shader bgShade, glowShade, barShade;
    private String shadeKey = "";
    private RadialGradient artGlow;
    private float artGlowR;
    private final android.graphics.Matrix glowM = new android.graphics.Matrix();

    public MusicMode(DreamView v) {
        super(v);
        for (int i = 0; i < BARS; i++) phase[i] = v.rnd.nextFloat() * 6.28f;
    }

    @Override public int frameMs() { return 50; }

    @Override public void step() {
        NowPlaying np = v.np;
        boolean on = np.title != null && np.playing;
        int t = v.tick;
        // kick roughly every 10 frames (~120 bpm at 20 fps) with a little swing
        beat = Math.max(beat * 0.82f, (t % 10 == 0) ? 1f : 0f);
        for (int i = 0; i < BARS; i++) {
            float f = i / (float) BARS;
            float target;
            if (on) {
                float bass = (1 - f) * (1 - f) * beat * 0.9f;
                float body = 0.35f + 0.25f * (float) Math.sin(t * 0.21f + phase[i]) + 0.15f * (float) Math.sin(t * 0.53f + i * 0.7f);
                target = Math.max(0.04f, Math.min(1f, bass + body * (1.05f - f * 0.6f) + v.rnd.nextFloat() * 0.12f));
            } else {
                target = 0.05f + 0.04f * (float) Math.sin(t * 0.08f + i * 0.25f);
            }
            level[i] += (target - level[i]) * (target > level[i] ? 0.55f : 0.18f);
            peak[i] = Math.max(level[i], peak[i] - 0.012f);
        }
    }

    @Override public void draw(Canvas c, int w, int h) {
        float s = v.s;
        NowPlaying np = v.np;
        Theme th = v.theme;
        int accent = np.title != null ? np.vibrant : th.acc;
        int deep = np.title != null ? np.deep : th.bg;

        // background: deep tone from the cover fading to the theme background, plus a soft glow
        String key = w + "x" + h + ":" + deep + ":" + accent + ":" + th.bg;
        if (!key.equals(shadeKey)) {
            shadeKey = key; artGlow = null;
            bgShade = new LinearGradient(0, 0, 0, h, deep, th.bg, Shader.TileMode.CLAMP);
            glowShade = new RadialGradient(w * 0.28f, h * 0.42f, 700 * s, Theme.alpha(accent, 60), 0, Shader.TileMode.CLAMP);
            float base = h - 110 * s, maxH = 280 * s;
            barShade = new LinearGradient(0, base - maxH, 0, base, Theme.mix(accent, 0xFFFFFFFF, 0.35f), Theme.alpha(accent, 200), Shader.TileMode.CLAMP);
        }
        v.fill.setShader(bgShade);
        c.drawRect(-20 * s, -20 * s, w + 20 * s, h + 20 * s, v.fill);
        v.fill.setShader(glowShade);
        c.drawRect(0, 0, w, h, v.fill);
        v.fill.setShader(null);

        // clock, top right
        v.thin.setTextAlign(Paint.Align.RIGHT); v.thin.setTextSize(96 * s); v.thin.setColor(th.bright);
        c.drawText(v.time() + (v.ampm().isEmpty() ? "" : " " + v.ampm()), w - 110 * s, 170 * s, v.thin);
        v.mono.setTextAlign(Paint.Align.RIGHT); v.mono.setTextSize(24 * s); v.mono.setColor(th.dim);
        c.drawText(v.date(), w - 110 * s, 214 * s, v.mono);
        v.mono.setTextAlign(Paint.Align.LEFT);

        if (np.title == null) { idle(c, w, h, accent); spectrum(c, w, h, accent); return; }

        // slow orbit of the cover keeps pixels moving (burn-in) without looking jittery
        double a = v.tick * 0.004;
        float art = 470 * s, ax = 170 * s + (float) Math.cos(a) * 10 * s, ay = 150 * s + (float) Math.sin(a) * 8 * s;
        // glow built once around the origin and moved with a matrix, so the orbit costs no allocation
        if (artGlow == null || artGlowR != art) {
            artGlowR = art;
            artGlow = new RadialGradient(0, 0, art * 0.85f, Theme.alpha(accent, 110), 0, Shader.TileMode.CLAMP);
        }
        glowM.setTranslate(ax + art / 2, ay + art / 2); artGlow.setLocalMatrix(glowM);
        v.fill.setShader(artGlow);
        c.drawCircle(ax + art / 2, ay + art / 2, art * 0.85f, v.fill);
        v.fill.setShader(null);
        v.drawArt(c, ax, ay, art, 22 * s);

        float tx = ax + art + 80 * s, maxW = w - tx - 120 * s;
        v.mono.setTextSize(22 * s); v.mono.setColor(accent);
        c.drawText((np.playing ? "▶  " + v.t("np") : "❚❚  " + v.t("paused")) + "  ·  " + np.app, tx, ay + 150 * s, v.mono);
        v.bold.setTextAlign(Paint.Align.LEFT); v.bold.setTextSize(76 * s); v.bold.setColor(th.bright);
        c.drawText(DreamView.ellipsize(v.bold, np.title, maxW), tx, ay + 245 * s, v.bold);
        v.sans.setTextAlign(Paint.Align.LEFT); v.sans.setTextSize(40 * s); v.sans.setColor(Theme.mix(th.bright, th.dim, 0.4f));
        c.drawText(DreamView.ellipsize(v.sans, np.artist, maxW), tx, ay + 305 * s, v.sans);
        // real position when the app reports it; otherwise a slow decorative sweep
        float py = ay + 370 * s, pw = Math.min(maxW, 760 * s);
        long dur = np.duration, pos = np.positionNow();
        float prog = dur > 0 ? pos / (float) dur : (v.tick % 3600) / 3600f;
        v.fill.setColor(Theme.alpha(th.bright, 40)); c.drawRoundRect(v.rect(tx, py, tx + pw, py + 6 * s), 3 * s, 3 * s, v.fill);
        v.fill.setColor(accent); c.drawRoundRect(v.rect(tx, py, tx + pw * prog, py + 6 * s), 3 * s, 3 * s, v.fill);
        c.drawCircle(tx + pw * prog, py + 3 * s, 9 * s, v.fill);
        v.mono.setColor(th.dim); v.mono.setTextSize(20 * s);
        if (dur > 0) {
            c.drawText(NowPlaying.mmss(pos), tx, py + 40 * s, v.mono);
            v.mono.setTextAlign(Paint.Align.RIGHT);
            c.drawText(NowPlaying.mmss(dur), tx + pw, py + 40 * s, v.mono);
            v.mono.setTextAlign(Paint.Align.LEFT);
        }
        c.drawText("$ now-playing --visualize --bars " + BARS, tx, py + (dur > 0 ? 86 : 56) * s, v.mono);

        spectrum(c, w, h, accent);
    }

    private void idle(Canvas c, int w, int h, int accent) {
        float s = v.s; Theme th = v.theme;
        v.bold.setTextAlign(Paint.Align.CENTER); v.bold.setTextSize(56 * s); v.bold.setColor(th.bright);
        c.drawText(v.t("nothing"), w / 2f, h * 0.42f, v.bold);
        v.mono.setTextAlign(Paint.Align.CENTER); v.mono.setTextSize(24 * s);
        v.mono.setColor(v.np.permission ? th.dim : th.warn);
        c.drawText(v.np.permission ? v.t("nothingHint") : v.t("noPerm"), w / 2f, h * 0.42f + 60 * s, v.mono);
        v.mono.setTextAlign(Paint.Align.LEFT);
        v.bold.setTextAlign(Paint.Align.LEFT);
    }

    private void spectrum(Canvas c, int w, int h, int accent) {
        float s = v.s;
        float left = 120 * s, right = w - 120 * s, base = h - 110 * s, maxH = 280 * s;
        float slot = (right - left) / BARS, bw = slot * 0.62f;
        v.fill.setShader(barShade);
        for (int i = 0; i < BARS; i++) {
            float x = left + i * slot + (slot - bw) / 2;
            float bh = Math.max(4 * s, level[i] * maxH);
            c.drawRoundRect(v.rect(x, base - bh, x + bw, base), bw / 2, bw / 2, v.fill);
        }
        v.fill.setShader(null);
        // reflection + peaks
        v.fill.setColor(Theme.alpha(accent, 40));
        for (int i = 0; i < BARS; i++) {
            float x = left + i * slot + (slot - bw) / 2;
            c.drawRect(x, base + 8 * s, x + bw, base + 8 * s + level[i] * maxH * 0.18f, v.fill);
        }
        v.fill.setColor(Theme.alpha(0xFFFFFFFF, 170));
        for (int i = 0; i < BARS; i++) {
            float x = left + i * slot + (slot - bw) / 2;
            float py = base - peak[i] * maxH - 10 * s;
            c.drawRect(x, py, x + bw, py + 3 * s, v.fill);
        }
    }
}
