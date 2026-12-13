package io.github.devterm;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;
import io.github.devterm.modes.ChatMode;
import io.github.devterm.modes.ClockMode;
import io.github.devterm.modes.MessagesMode;
import io.github.devterm.modes.HtopMode;
import io.github.devterm.modes.MatrixMode;
import io.github.devterm.modes.Mode;
import io.github.devterm.modes.MusicMode;
import io.github.devterm.modes.TerminalMode;
import io.github.devterm.modes.VsCodeMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Hosts the active {@link Mode}: runs the frame loop, applies anti burn-in drift and offers the drawing
 * helpers every mode shares (clock, music card, window chrome, syntax colouring).
 *
 * Everything is laid out on a virtual 1920×1080 canvas and scaled by {@link #s}, so it looks the same on
 * 720p, 1080p and 4K panels.
 */
public final class DreamView extends View {
    public static final long ROTATE_MS = 10 * 60_000L;

    public Prefs prefs;
    public Theme theme;
    public final NowPlaying np;
    public final List<Scene> scenes;
    public final Random rnd = new Random();
    /** Frame counter, and the scale factors for layout ({@code s}) and text ({@code fs}). */
    public int tick;
    public float s = 1f, fs = 1f;
    public final Paint mono = paint(Typeface.MONOSPACE), sans = paint(Typeface.create("sans-serif", Typeface.NORMAL)),
            thin = paint(Typeface.create("sans-serif-thin", Typeface.NORMAL)),
            bold = paint(Typeface.create("sans-serif-medium", Typeface.NORMAL)),
            fill = paint(null), bmp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    /** Reusable rect for draw calls, so frames don't allocate. Valid until the next {@link #rect} call. */
    private final RectF tmp = new RectF();
    private final Path clip = new Path();
    private final java.util.HashMap<String, SimpleDateFormat> fmts = new java.util.HashMap<>();
    /** Errors caught by {@link #safe}; a mode that keeps failing is swapped for the terminal. */
    public int errors;

    private Mode mode;
    private String modeId;
    private int rotation;
    private long modeSince;
    private boolean running;
    private final Runnable loop = new Runnable() {
        @Override public void run() {
            advanceFrame();
            invalidate();
            if (running) postDelayed(this, mode.frameMs());
        }
    };

    public DreamView(Context c) { this(c, Prefs.load(c)); }

    public DreamView(Context c, Prefs p) {
        super(c);
        np = new NowPlaying(c);
        if (p.demo) np.demo();
        scenes = Scene.loadAll(c);
        apply(p);
    }

    /** Applies new settings immediately (used by the live preview on the settings screen). */
    public void apply(Prefs p) {
        prefs = p;
        theme = Theme.get(p.theme);
        modeId = null;
        pickMode();
        invalidate();
    }

    /** One animation step. Public so screenshot tests can drive frames without a looper. */
    public void advanceFrame() {
        tick++;
        if ("random".equals(prefs.mode) && SystemClock.elapsedRealtime() - modeSince > ROTATE_MS) pickMode();
        try { mode.step(); } catch (RuntimeException e) { fail(e); }
    }

    /**
     * A screensaver must never crash the TV's idle screen: if a mode throws (a broken custom scene, an odd
     * media session…) we log it and fall back to the terminal, and if even that fails we just draw the clock.
     */
    private void fail(RuntimeException e) {
        errors++;
        android.util.Log.w("DevTerm", "mode " + modeId + " failed, falling back", e);
        if (!"terminal".equals(modeId)) { modeId = "terminal"; mode = new TerminalMode(this); }
    }

    /** Test hook: forces a given mode instance (used to check the crash fallback). */
    void setModeForTest(Mode m) { mode = m; modeId = "test"; }

    public String modeId() { return modeId; }

    public List<Scene> enabledScenes() { return Scene.enabled(scenes, prefs); }

    private void pickMode() {
        String id = prefs.mode;
        if ("random".equals(id)) {
            List<String> pool = new ArrayList<>(Arrays.asList("terminal", "vscode", "chat", "matrix", "htop"));
            if (np.title != null && np.playing) pool.add("music");
            if (!prefs.messages.trim().isEmpty()) pool.add("messages");
            id = pool.get(rotation++ % pool.size());
        }
        modeSince = SystemClock.elapsedRealtime();
        if (id.equals(modeId) && mode != null) return;
        modeId = id;
        switch (id) {
            case "vscode": mode = new VsCodeMode(this); break;
            case "music": mode = new MusicMode(this); break;
            case "chat": mode = new ChatMode(this); break;
            case "matrix": mode = new MatrixMode(this); break;
            case "htop": mode = new HtopMode(this); break;
            case "messages": mode = new MessagesMode(this); break;
            case "clock": mode = new ClockMode(this); break;
            default: mode = new TerminalMode(this);
        }
    }

    public void start() {
        if (prefs.music || "music".equals(prefs.mode)) np.start();
        running = true; removeCallbacks(loop); post(loop);
    }

    public void stop() { running = false; removeCallbacks(loop); np.stop(); }

    @Override protected void onDetachedFromWindow() { stop(); super.onDetachedFromWindow(); }

    @Override protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        s = Math.min(w / 1920f, h / 1080f);
        fs = s * prefs.fontMul();
        c.drawColor(theme.bg);
        // Anti burn-in: the whole picture drifts up to ±6 px on a 7×7 grid, one step per minute.
        long m = System.currentTimeMillis() / 60_000;
        int save = c.save();
        c.translate(((m % 7) - 3) * 2 * s, (((m / 7) % 7) - 3) * 2 * s);
        try { mode.draw(c, w, h); }
        catch (RuntimeException e) {
            c.restoreToCount(save); c.drawColor(theme.bg);
            fail(e);
            if (errors < 50) drawClockColumn(c, w - 110 * s, h / 2f - 150 * s);
            return;
        }
        c.restoreToCount(save);
        if (prefs.crt) drawCrt(c, w, h);
    }

    // ------------------------------------------------------------------ CRT overlay

    private android.graphics.Shader scan, vignette;
    private String crtKey = "";

    /**
     * Retro monitor look: dark scanlines every ~3 px plus a soft vignette. Both shaders are built once per
     * size, so the overlay is two rect fills per frame.
     */
    private void drawCrt(Canvas c, int w, int h) {
        String k = w + "x" + h;
        if (!k.equals(crtKey)) {
            crtKey = k;
            int px = Math.max(3, Math.round(3 * h / 1080f));
            android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(1, px, android.graphics.Bitmap.Config.ARGB_8888);
            for (int y = 0; y < px; y++) b.setPixel(0, y, y >= px - Math.max(1, px / 3) ? 0x59000000 : 0);
            scan = new android.graphics.BitmapShader(b, android.graphics.Shader.TileMode.REPEAT, android.graphics.Shader.TileMode.REPEAT);
            vignette = new android.graphics.RadialGradient(w / 2f, h / 2f, (float) Math.hypot(w, h) * 0.56f,
                    new int[]{0, 0, 0x8C000000}, new float[]{0f, 0.62f, 1f}, android.graphics.Shader.TileMode.CLAMP);
        }
        fill.setShader(scan); c.drawRect(0, 0, w, h, fill);
        fill.setShader(vignette); c.drawRect(0, 0, w, h, fill);
        fill.setShader(null);
    }

    // ------------------------------------------------------------------ shared helpers

    private static Paint paint(Typeface t) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (t != null) p.setTypeface(t);
        return p;
    }

    /** Formats "now" with a cached formatter (creating SimpleDateFormat every frame is slow on TV chips). */
    public String fmt(String pattern, Locale loc) {
        String k = pattern + '|' + loc;
        SimpleDateFormat f = fmts.get(k);
        if (f == null) { f = new SimpleDateFormat(pattern, loc); fmts.put(k, f); }
        return f.format(new Date());
    }

    public String time() { return fmt(prefs.clock24 ? "HH:mm" : "h:mm", prefs.locale()); }

    public String ampm() { return prefs.clock24 ? "" : fmt("a", Locale.US); }

    public String date() { return fmt(prefs.spanish() ? "EEEE d 'de' MMMM" : "EEEE, MMMM d", prefs.locale()); }

    /** Shared scratch rect; use it straight away in a draw call (the next call overwrites it). */
    public RectF rect(float l, float t, float r, float b) { tmp.set(l, t, r, b); return tmp; }

    public String uptime() {
        long t = SystemClock.elapsedRealtime();
        return (t / 3_600_000) + "h " + (t / 60_000 % 60) + "m";
    }

    public String t(String key) { return I18n.get(prefs, key); }

    /** Big clock + date + status, right-aligned at {@code right}. Returns the y below it. */
    public float drawClockColumn(Canvas c, float right, float top) {
        thin.setTextAlign(Paint.Align.RIGHT);
        thin.setColor(theme.bright);
        thin.setTextSize(150 * s);
        float base = top + 130 * s;
        String ap = ampm();
        float apW = 0;
        if (!ap.isEmpty()) {
            sans.setTextAlign(Paint.Align.RIGHT); sans.setTextSize(34 * s); sans.setColor(theme.dim);
            c.drawText(ap, right, base, sans);
            apW = sans.measureText(ap) + 12 * s;
        }
        c.drawText(time(), right - apW, base, thin);
        mono.setTextAlign(Paint.Align.RIGHT);
        mono.setTextSize(26 * s); mono.setColor(theme.txt);
        c.drawText(date(), right, base + 52 * s, mono);
        mono.setTextSize(22 * s); mono.setColor(theme.ok);
        c.drawText(t("online") + "  ·  " + prefs.user + "@" + prefs.host, right, base + 96 * s, mono);
        mono.setColor(theme.dim);
        c.drawText(t("uptime") + " · " + uptime(), right, base + 130 * s, mono);
        mono.setTextAlign(Paint.Align.LEFT);
        return base + 170 * s;
    }

    public boolean showCard() { return prefs.music && np.title != null; }

    /** "Now playing" card (cover, app, title, artist, mini equaliser), right-aligned at {@code right}. */
    public void drawNowCard(Canvas c, float right, float top) {
        if (!showCard()) return;
        float cw = 430 * s, ch = 140 * s, x0 = right - cw, r = 14 * s;
        fill.setColor(Theme.mix(theme.win, np.deep, 0.35f)); c.drawRoundRect(rect(x0, top, right, top + ch), r, r, fill);
        stroke(theme.border, 1.5f * s);
        c.drawRoundRect(rect(x0, top, right, top + ch), r, r, fill);
        fill.setStyle(Paint.Style.FILL);
        float a = ch - 28 * s, ax = x0 + 14 * s, ay = top + 14 * s;
        drawArt(c, ax, ay, a, 8 * s);
        float tx = ax + a + 18 * s, maxW = right - tx - 18 * s;
        sans.setTextAlign(Paint.Align.LEFT);
        sans.setTextSize(17 * s); sans.setColor(np.playing ? np.vibrant : theme.dim);
        c.drawText((np.playing ? "▶  " : "❚❚  ") + np.app.toUpperCase(Locale.ROOT), tx, ay + 18 * s, sans);
        bold.setTextAlign(Paint.Align.LEFT); bold.setTextSize(26 * s); bold.setColor(theme.bright);
        c.drawText(ellipsize(bold, np.title, maxW), tx, ay + 56 * s, bold);
        sans.setTextSize(21 * s); sans.setColor(theme.dim);
        if (np.artist != null) c.drawText(ellipsize(sans, np.artist, maxW), tx, ay + 88 * s, sans);
        fill.setColor(np.vibrant);
        for (int i = 0; i < 4; i++) {
            float hgt = np.playing ? (6 + (float) Math.abs(Math.sin((tick + i * 3) * 0.45)) * 14) * s : 4 * s;
            float bx = right - 18 * s - (4 - i) * 8 * s;
            c.drawRect(bx, ay + 20 * s - hgt, bx + 5 * s, ay + 20 * s, fill);
        }
    }

    public void drawArt(Canvas c, float x, float y, float size, float radius) {
        RectF r = rect(x, y, x + size, y + size);
        if (np.art != null) {
            c.save();
            clip.rewind(); clip.addRoundRect(r, radius, radius, Path.Direction.CW);
            c.clipPath(clip); c.drawBitmap(np.art, null, r, bmp); c.restore();
        } else {
            fill.setColor(np.vibrant); c.drawRoundRect(r, radius, radius, fill);
            sans.setTextAlign(Paint.Align.CENTER); sans.setTextSize(size * 0.5f); sans.setColor(theme.bg);
            c.drawText("♪", x + size / 2, y + size * 0.68f, sans);
            sans.setTextAlign(Paint.Align.LEFT);
        }
    }

    /** Rounded window with border and title bar (traffic-light dots). Returns the title bar height. */
    public float drawWindow(Canvas c, float L, float T, float R, float B, String title) {
        float rad = 12 * s, tb = 46 * s;
        fill.setColor(theme.border); c.drawRoundRect(rect(L - 1.5f * s, T - 1.5f * s, R + 1.5f * s, B + 1.5f * s), rad, rad, fill);
        fill.setColor(theme.win); c.drawRoundRect(rect(L, T, R, B), rad, rad, fill);
        fill.setColor(theme.bar); c.drawRoundRect(rect(L, T, R, T + tb), rad, rad, fill);
        c.drawRect(L, T + tb - rad, R, T + tb, fill);
        int[] dots = {0xFFFF5F56, 0xFFFFBD2E, 0xFF27C93F};
        for (int i = 0; i < 3; i++) { fill.setColor(dots[i]); c.drawCircle(L + (26 + i * 24) * s, T + tb / 2, 7 * s, fill); }
        if (title != null) {
            sans.setTextAlign(Paint.Align.CENTER); sans.setTextSize(19 * s); sans.setColor(theme.dim);
            c.drawText(title, (L + R) / 2, T + tb / 2 + 7 * s, sans);
            sans.setTextAlign(Paint.Align.LEFT);
        }
        return tb;
    }

    public void stroke(int color, float width) {
        fill.setColor(color); fill.setStyle(Paint.Style.STROKE); fill.setStrokeWidth(width);
    }

    private static final Set<String> KW = new HashSet<>(Arrays.asList(
            "const", "let", "var", "function", "return", "async", "await", "import", "from", "if", "else",
            "for", "of", "new", "class", "public", "private", "void", "while", "try", "catch", "export",
            "default", "def", "in", "true", "false", "null", "None", "self", "fn", "pub", "use", "mut",
            "struct", "impl", "package", "func", "go", "type", "interface", "extends", "static", "int",
            "range", "defer", "make", "chan", "CREATE", "TABLE", "INDEX", "ON", "NOT", "NULL", "PRIMARY",
            "KEY", "REFERENCES", "DEFAULT", "SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "let"));

    /** Minimal syntax colouring of one line with the {@link #mono} paint. Returns the x after the text. */
    public float colour(Canvas c, String line, float x, float y) {
        int i = 0, n = line.length();
        while (i < n) {
            char ch = line.charAt(i); int j = i + 1; int col = theme.txt;
            if (ch == '\'' || ch == '"' || ch == '`') {
                while (j < n && line.charAt(j) != ch) j++;
                if (j < n) j++;
                col = theme.str;
            } else if ((ch == '/' && j < n && line.charAt(j) == '/') || ch == '#' || (ch == '-' && j < n && line.charAt(j) == '-')) {
                j = n; col = theme.cmt;
            } else if (Character.isLetter(ch) || ch == '_') {
                while (j < n && (Character.isLetterOrDigit(line.charAt(j)) || line.charAt(j) == '_')) j++;
                String word = line.substring(i, j);
                col = KW.contains(word) ? theme.key : (j < n && line.charAt(j) == '(') ? theme.fn
                        : Character.isUpperCase(word.charAt(0)) ? theme.num : theme.txt;
            } else if (Character.isDigit(ch)) {
                while (j < n && (Character.isLetterOrDigit(line.charAt(j)) || line.charAt(j) == '.')) j++;
                col = theme.num;
            }
            String tok = line.substring(i, j);
            mono.setColor(col); c.drawText(tok, x, y, mono); x += mono.measureText(tok); i = j;
        }
        return x;
    }

    public static String ellipsize(Paint p, String t, float max) {
        if (t == null) return "";
        if (p.measureText(t) <= max) return t;
        while (t.length() > 1 && p.measureText(t + "…") > max) t = t.substring(0, t.length() - 1);
        return t + "…";
    }
}
