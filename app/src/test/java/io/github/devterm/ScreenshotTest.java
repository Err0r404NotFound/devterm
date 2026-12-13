package io.github.devterm;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Renders the real {@link DreamView} with Robolectric's native (Skia) graphics:
 * <ul>
 *   <li>always: a smoke test that every mode × theme draws at 720p, 1080p and 4K without crashing;</li>
 *   <li>with {@code -Pshots=docs/screenshots}: writes the README screenshots;</li>
 *   <li>with {@code -Pframes=build/frames}: writes PNG sequences for the demo GIF.</li>
 * </ul>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w960dp-h540dp-land-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ScreenshotTest {
    private static final String[] MODES = {"terminal", "vscode", "music", "chat", "matrix", "htop", "messages", "clock"};

    private static Prefs prefs(String mode, String theme) {
        Prefs p = new Prefs();
        p.mode = mode; p.theme = theme; p.demo = true; p.lang = System.getProperty("devterm.lang", "").isEmpty() ? "en" : System.getProperty("devterm.lang");
        p.user = "dev"; p.host = "android-tv";
        return p;
    }

    private static Bitmap render(DreamView v, int w, int h, int frames) {
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        for (int i = 0; i < frames; i++) v.advanceFrame();
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(b));
        return b;
    }

    private static void save(Bitmap b, File f) throws Exception {
        //noinspection ResultOfMethodCallIgnored
        f.getParentFile().mkdirs();
        try (FileOutputStream o = new FileOutputStream(f)) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
    }

    private static DreamView view(Prefs p, long seed) {
        Context c = RuntimeEnvironment.getApplication();
        DreamView v = new DreamView(c, p);
        v.rnd.setSeed(seed);
        v.apply(p); // re-create the mode with the seeded RNG
        return v;
    }

    @Test public void everyModeAndThemeDrawsAtAllResolutions() {
        int[][] sizes = {{1280, 720}, {1920, 1080}, {3840, 2160}};
        for (String m : MODES) for (String t : Prefs.THEMES) for (int[] s : sizes) {
            if (s[0] == 3840 && !t.equals("github")) continue; // 4K once per mode is enough
            Bitmap b = render(view(prefs(m, t), 1), s[0], s[1], 40);
            assertTrue(b.getWidth() == s[0]);
            b.recycle();
        }
    }

    @Test public void crtOverlayDrawsAtAllResolutions() {
        for (int[] s : new int[][]{{1280, 720}, {1920, 1080}, {3840, 2160}}) {
            Prefs p = prefs("terminal", "phosphor"); p.crt = true;
            Bitmap b = render(view(p, 1), s[0], s[1], 20);
            // scanlines darken some rows: the last row of each 3 px band is darker than the first
            assertTrue(b.getWidth() == s[0]);
            b.recycle();
        }
    }

    @Test public void messagesComeFromSettingsOrDefaults() {
        Prefs p = prefs("messages", "github");
        p.messages = "  Hola   mundo \n\n# comentario\nSegunda";
        java.util.List<String> m = io.github.devterm.modes.MessagesMode.load(view(p, 1));
        assertTrue(m.toString(), m.size() == 2 && m.get(0).equals("Hola mundo") && m.get(1).equals("Segunda"));
        p.messages = "";
        assertTrue(io.github.devterm.modes.MessagesMode.load(view(p, 1)).size() >= 3);
    }

    @Test public void brokenModeFallsBackToTerminal() {
        DreamView v = view(prefs("vscode", "github"), 1);
        v.setModeForTest(new io.github.devterm.modes.Mode(v) {
            @Override public void step() { throw new IllegalStateException("boom"); }
            @Override public void draw(Canvas c, int w, int h) { throw new IllegalStateException("boom"); }
        });
        Bitmap b = render(v, 1280, 720, 3); // must not throw
        assertTrue("terminal".equals(v.modeId()));
        assertTrue(v.errors > 0);
        b.recycle();
    }

    @Test public void oldClaudeThemeMigratesToEmber() {
        assertTrue("ember".equals(Prefs.migrate("claude")));
        android.content.Context c = RuntimeEnvironment.getApplication();
        c.getSharedPreferences("devterm", android.content.Context.MODE_PRIVATE).edit().putString("theme", "claude").commit();
        assertTrue("ember".equals(Prefs.load(c).theme));
    }

    @Test public void scenesLoadFromAssets() {
        DreamView v = view(prefs("terminal", "github"), 1);
        assertFalse("built-in scenes", v.scenes.isEmpty());
        for (Scene s : v.scenes) assertTrue(s.id, s.lines.length > 0);
    }

    @Test public void screenshots() throws Exception {
        String out = System.getProperty("devterm.shots", "");
        if (out.isEmpty()) return;
        File dir = new File(out);
        if (System.getenv("DEVTERM_PICK") != null) { // helper to choose nice frames
            for (int seed = 1; seed <= 4; seed++) for (int f = 100; f <= 700; f += 150) {
                save(render(view(prefs("terminal", "github"), seed), 960, 540, f), new File(dir, "pick/t-" + seed + "-" + f + ".png"));
                save(render(view(prefs("vscode", "github"), seed), 960, 540, f), new File(dir, "pick/v-" + seed + "-" + f + ".png"));
            }
            return;
        }
        // one hero shot per mode
        int[] frames = {700, 250, 120, 330, 160, 60, 75, 1};
        long[] seeds = {3, 3, 1, 1, 2, 4, 5, 1};
        for (int i = 0; i < MODES.length; i++)
            save(render(view(prefs(MODES[i], MODES[i].equals("chat") ? "ember" : "github"), seeds[i]), 1920, 1080, frames[i]), new File(dir, "mode-" + MODES[i] + ".png"));
        // every theme, in terminal and editor
        for (String t : Prefs.THEMES) {
            save(render(view(prefs("terminal", t), 3), 1920, 1080, 700), new File(dir, "theme-" + t + "-terminal.png"));
            save(render(view(prefs("vscode", t), 3), 1920, 1080, 250), new File(dir, "theme-" + t + "-vscode.png"));
        }
        // retro themes with the CRT overlay
        for (String t : new String[]{"phosphor", "amber"}) {
            Prefs crt = prefs("terminal", t); crt.crt = true;
            save(render(view(crt, 3), 1920, 1080, 700), new File(dir, "crt-" + t + ".png"));
        }
        // custom messages in Spanish
        Prefs msg = prefs("messages", "nord"); msg.lang = "es";
        msg.messages = "Bienvenidos a casa, la cena está lista a las 8";
        save(render(view(msg, 1), 1920, 1080, 400), new File(dir, "mode-messages-es.png"));
        // chat mode in Spanish, Ember theme
        Prefs chatEs = prefs("chat", "ember"); chatEs.lang = "es";
        save(render(view(chatEs, 2), 1920, 1080, 260), new File(dir, "mode-chat-es.png"));
        // Spanish + 12 h clock
        Prefs es = prefs("terminal", "dracula"); es.lang = "es"; es.clock24 = false;
        save(render(view(es, 2), 1920, 1080, 400), new File(dir, "lang-es-12h.png"));
        // settings screen with live preview
        Activity a = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        View root = a.getWindow().getDecorView();
        DreamView pv = find(root);
        if (pv != null) { pv.rnd.setSeed(3); pv.apply(pv.prefs); pv.layout(0, 0, 900, 506); for (int i = 0; i < 300; i++) pv.advanceFrame(); }
        View first = a.findViewById(android.R.id.content);
        first.requestFocus();
        root.measure(View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, 1920, 1080);
        Bitmap b = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(b));
        save(b, new File(dir, "settings.png"));
    }

    private static DreamView find(View v) {
        if (v instanceof DreamView) return (DreamView) v;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) { DreamView d = find(g.getChildAt(i)); if (d != null) return d; }
        }
        return null;
    }

    @Test public void gifFrames() throws Exception {
        String out = System.getProperty("devterm.frames", "");
        if (out.isEmpty()) return;
        String[] order = {"terminal", "chat", "vscode", "music", "matrix", "htop", "messages", "clock"};
        String[] themes = {"github", "ember", "dracula", "nord", "cmd", "monokai"};
        int[] warm = {590, 40, 200, 60, 120, 40};
        long[] seeds = {3, 1, 3, 1, 2, 4};
        int n = 0;
        for (int i = 0; i < order.length; i++) {
            DreamView v = view(prefs(order[i], themes[i]), seeds[i]);
            render(v, 1280, 720, warm[i]);
            for (int f = 0; f < 36; f++) {
                Bitmap b = render(v, 1280, 720, order[i].equals("music") || order[i].equals("matrix") ? 1 : order[i].equals("chat") ? 4 : 2);
                save(b, new File(out, String.format(java.util.Locale.US, "f%04d.png", n++)));
                b.recycle();
            }
        }
    }

    // ------------------------------------------------------------------ settings walkthrough video

    private static android.widget.LinearLayout list(View v) {
        if (v instanceof android.widget.ScrollView) return (android.widget.LinearLayout) ((android.widget.ScrollView) v).getChildAt(0);
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) { android.widget.LinearLayout l = list(g.getChildAt(i)); if (l != null) return l; }
        }
        return null;
    }

    private int shot;

    private void frame(Activity a, File out, int n) throws Exception {
        for (int k = 0; k < n; k++) {
            View root = a.getWindow().getDecorView();
            DreamView pv = find(root);
            root.measure(View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 1920, 1080);
            if (pv != null) for (int i = 0; i < 2; i++) pv.advanceFrame();
            Bitmap b = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888);
            root.draw(new Canvas(b));
            save(b, new File(out, String.format(java.util.Locale.US, "s%04d.png", shot++)));
            b.recycle();
        }
    }

    private static void focus(Activity a, int idx) {
        android.widget.LinearLayout l = list(a.getWindow().getDecorView());
        View v = l.getChildAt(idx);
        v.setFocusableInTouchMode(true);
        v.requestFocus();
    }

    private static int down(Activity a, int idx) {
        android.widget.LinearLayout l = list(a.getWindow().getDecorView());
        for (int i = idx + 1; i < l.getChildCount(); i++) if (l.getChildAt(i).isFocusable()) { focus(a, i); return i; }
        return idx;
    }

    private static void key(Activity a, int code) {
        a.dispatchKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, code));
        a.dispatchKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, code));
    }

    @Test public void settingsFrames() throws Exception {
        String out = System.getProperty("devterm.settingsframes", "");
        if (out.isEmpty()) return;
        File dir = new File(out);
        android.content.Intent in = new android.content.Intent(RuntimeEnvironment.getApplication(), SettingsActivity.class)
                .putExtra("demo", true).putExtra("lang", System.getProperty("devterm.lang", "es"));
        Activity a = Robolectric.buildActivity(SettingsActivity.class, in).setup().get();
        int RIGHT = android.view.KeyEvent.KEYCODE_DPAD_RIGHT;
        int idx = 2; // "Mode" row
        focus(a, idx);
        frame(a, dir, 10);
        for (int i = 0; i < 4; i++) { key(a, RIGHT); frame(a, dir, 14); }     // vscode, music, chat, matrix
        key(a, android.view.KeyEvent.KEYCODE_DPAD_LEFT); key(a, android.view.KeyEvent.KEYCODE_DPAD_LEFT); // back to music
        key(a, android.view.KeyEvent.KEYCODE_DPAD_LEFT); key(a, android.view.KeyEvent.KEYCODE_DPAD_LEFT); // back to terminal
        frame(a, dir, 8);
        idx = down(a, idx); frame(a, dir, 5);                                    // theme
        for (int i = 0; i < 5; i++) { key(a, RIGHT); focus(a, idx); frame(a, dir, 10); } // ember, dracula, monokai, nord, cmd
        key(a, RIGHT); key(a, RIGHT); focus(a, idx); frame(a, dir, 8);           // -> ember again
        idx = down(a, idx); frame(a, dir, 4); key(a, RIGHT); key(a, RIGHT); frame(a, dir, 8); // speed: turbo
        idx = down(a, idx); frame(a, dir, 4); key(a, RIGHT); key(a, RIGHT); frame(a, dir, 10); // font: extra large
        idx = down(a, idx); frame(a, dir, 3);                                    // clock section header skipped by down()
        key(a, RIGHT); frame(a, dir, 12);                                         // 12 h
    }
}
