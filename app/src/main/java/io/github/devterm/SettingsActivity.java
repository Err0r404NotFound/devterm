package io.github.devterm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/**
 * Settings screen built for the remote: every row is focusable, ◀ ▶ change the value, OK edits or runs it.
 * A live preview on the right reflects each change instantly. No layouts/AppCompat to keep the APK tiny.
 */
public class SettingsActivity extends Activity {
    private Prefs p;
    private LinearLayout list;
    private DreamView preview;
    private final List<Runnable> refreshers = new ArrayList<>();
    private Theme th;

    private interface Change { void by(int dir); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        p = Prefs.load(this).withExtras(getIntent());
        build();
    }

    private void build() {
        refreshers.clear();
        th = Theme.get(p.theme);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(th.bg);
        root.setPadding(dp(40), dp(28), dp(40), dp(28));

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.44f));

        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setPadding(dp(32), dp(8), 0, 0);
        FrameLayout frame = new AspectFrame(this);
        GradientDrawable border = new GradientDrawable();
        border.setStroke(dp(1), th.border); border.setCornerRadius(dp(10));
        frame.setForeground(border);
        frame.setClipToOutline(true);
        preview = new DreamView(this, copy(p));
        frame.addView(preview, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        side.addView(frame, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView hint = text(I18n.get(p, "hint"), 13, th.dim, false);
        hint.setPadding(0, dp(14), 0, 0);
        side.addView(hint);
        if (Scene.userDir(this) != null) {
            TextView sc = text(I18n.get(p, "scenesHint") + "\n/sdcard/Android/data/" + getPackageName() + "/files/scenes/", 12, th.dim, false);
            sc.setTypeface(Typeface.MONOSPACE);
            sc.setPadding(0, dp(10), 0, 0);
            side.addView(sc);
        }
        root.addView(side, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 0.56f));

        TextView title = text("❯ devterm " + I18n.get(p, "settings").toLowerCase(java.util.Locale.ROOT), 26, th.bright, true);
        title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        title.setPadding(dp(12), 0, 0, dp(6));
        list.addView(title);

        section("sec.look");
        choice("mode", Prefs.MODES, () -> p.mode, v -> p.mode = v, "mode.");
        choice("theme", Prefs.THEMES, () -> p.theme, v -> { p.theme = v; rebuildLater(); }, null);
        choice("speed", Prefs.SPEEDS, () -> p.speed, v -> p.speed = v, "speed.");
        choice("font", Prefs.FONTS, () -> p.font, v -> p.font = v, "font.");
        row(I18n.get(p, "crt"), () -> I18n.get(p, p.crt ? "on" : "off"), d -> p.crt = !p.crt, null);
        row(I18n.get(p, "messages"), () -> {
            int n = 0;
            for (String l : p.messages.split("\n")) if (!l.trim().isEmpty()) n++;
            return n == 0 ? I18n.get(p, "msg.default") : n + " " + I18n.get(p, "msg.count");
        }, null, this::editMessages);
        section("sec.clock");
        row(I18n.get(p, "clock"), () -> p.clock24 ? "24 h" : "12 h", d -> p.clock24 = !p.clock24, null);
        row(I18n.get(p, "music"), () -> I18n.get(p, p.music ? "on" : "off"), d -> p.music = !p.music, null);
        section("sec.id");
        row(I18n.get(p, "user"), () -> p.user, null, () -> edit("user", p.user, v -> p.user = v));
        row(I18n.get(p, "host"), () -> p.host, null, () -> edit("host", p.host, v -> p.host = v));
        choice("lang", Prefs.LANGS, () -> p.lang, v -> { p.lang = v; rebuildLater(); }, "lang.");
        section("sec.scenes");
        for (Scene s : preview.scenes) {
            row((s.builtIn ? "" : "★ ") + s.title, () -> I18n.get(p, p.disabledScenes.contains(s.id) ? "off" : "on"), d -> {
                if (!p.disabledScenes.remove(s.id)) p.disabledScenes.add(s.id);
            }, null);
        }
        section("sec.actions");
        row(I18n.get(p, "preview"), () -> "", null, () -> {
            p.save(this);
            startActivity(new Intent(this, PreviewActivity.class));
        });
        row(I18n.get(p, "dream"), () -> "", null, () -> open(Settings.ACTION_DREAM_SETTINGS,
                "adb shell settings put secure screensaver_components " + getPackageName() + "/.TermDream"));
        row(I18n.get(p, "listener"), () -> "", null, () -> open("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS",
                "adb shell cmd notification allow_listener " + getPackageName() + "/" + MediaListener.class.getName()));
        row(I18n.get(p, "reset"), () -> "", null, () -> { p = new Prefs(); p.save(this); build(); });

        setContentView(root);
        if (list.getChildCount() > 2) list.getChildAt(2).requestFocus();
    }

    // ---------------------------------------------------------------- rows

    private interface Getter { String get(); }
    private interface Setter { void set(String v); }

    private void choice(String key, String[] all, Getter g, Setter set, String labelPrefix) {
        row(I18n.get(p, key), () -> {
            String v = g.get();
            if ("theme".equals(key)) return Theme.get(v).name;
            return labelPrefix == null ? v : I18n.get(p, labelPrefix + v);
        }, d -> set.set(Prefs.next(g.get(), all, d)), null);
    }

    private void section(String key) {
        TextView t = text(I18n.get(p, key), 12, th.acc, true);
        t.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        t.setPadding(dp(12), dp(18), 0, dp(6));
        list.addView(t);
    }

    private void row(String label, Getter value, Change change, Runnable click) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(14), dp(8), dp(14), dp(8));
        r.setFocusable(true);
        r.setClickable(true);
        r.setBackground(rowBg());
        TextView l = text(label, 15, th.txt, false);
        TextView v = text("", 15, th.bright, false);
        v.setTypeface(Typeface.MONOSPACE);
        v.setGravity(Gravity.END);
        r.addView(l, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        r.addView(v, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Runnable refresh = () -> {
            String val = value.get();
            boolean focused = r.isFocused();
            v.setText(change != null && focused ? "◀  " + val + "  ▶" : val);
            l.setTextColor(focused ? th.bright : th.txt);
        };
        refreshers.add(refresh);
        refresh.run();
        r.setOnFocusChangeListener((view, has) -> refresh.run());
        r.setOnKeyListener((view, code, ev) -> {
            if (ev.getAction() != KeyEvent.ACTION_DOWN || change == null) return false;
            if (code == KeyEvent.KEYCODE_DPAD_LEFT) { change.by(-1); changed(); return true; }
            if (code == KeyEvent.KEYCODE_DPAD_RIGHT) { change.by(1); changed(); return true; }
            return false;
        });
        r.setOnClickListener(view -> {
            if (click != null) click.run();
            else if (change != null) { change.by(1); changed(); }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(2);
        list.addView(r, lp);
    }

    private boolean rebuild;
    private void rebuildLater() { rebuild = true; }

    private void changed() {
        p.save(this);
        if (rebuild) {
            rebuild = false;
            View f = getCurrentFocus();
            int idx = f == null ? -1 : list.indexOfChild(f);
            build();
            if (idx >= 0 && idx < list.getChildCount()) list.getChildAt(idx).requestFocus();
            preview.start();
            return;
        }
        for (Runnable r : refreshers) r.run();
        preview.apply(copy(p));
        preview.start();
    }

    private void edit(String key, String cur, Setter set) {
        EditText e = new EditText(this);
        e.setText(cur);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        e.setSelection(cur.length());
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(I18n.get(p, key)).setView(e)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    String v = e.getText().toString().trim().replaceAll("[^A-Za-z0-9._-]", "");
                    if (!v.isEmpty()) { set.set(v.length() > 24 ? v.substring(0, 24) : v); changed(); }
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    /** Multi-line editor for Messages mode: one phrase per line, saved trimmed (max 30 × 160 chars). */
    private void editMessages() {
        EditText e = new EditText(this);
        e.setText(p.messages);
        e.setHint(I18n.get(p, "msg.defaults"));
        e.setSingleLine(false);
        e.setMinLines(4); e.setMaxLines(10);
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(I18n.get(p, "messages")).setMessage(I18n.get(p, "messagesHint")).setView(e)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    StringBuilder sb = new StringBuilder();
                    int n = 0;
                    for (String l : e.getText().toString().split("\n")) {
                        l = l.trim();
                        if (l.isEmpty() || n >= 30) continue;
                        sb.append(l.length() > 160 ? l.substring(0, 160) : l).append('\n'); n++;
                    }
                    p.messages = sb.toString().trim();
                    if (n > 0) p.mode = "messages";
                    changed();
                })
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    private void open(String action, String adb) {
        try { startActivity(new Intent(action)); }
        catch (ActivityNotFoundException | SecurityException e) {
            new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert)
                    .setMessage(I18n.get(p, "noSettings") + "\n\n" + adb)
                    .setPositiveButton(android.R.string.ok, null).show();
        }
    }

    // ---------------------------------------------------------------- lifecycle & helpers

    @Override protected void onResume() { super.onResume(); if (preview != null) preview.start(); }
    @Override protected void onPause() { if (preview != null) preview.stop(); super.onPause(); }

    private static Prefs copy(Prefs src) {
        Prefs c = new Prefs();
        c.mode = src.mode; c.theme = src.theme; c.speed = src.speed; c.font = src.font; c.lang = src.lang;
        c.user = src.user; c.host = src.host; c.clock24 = src.clock24; c.music = src.music; c.demo = src.demo;
        c.crt = src.crt; c.messages = src.messages;
        c.disabledScenes = new java.util.HashSet<>(src.disabledScenes);
        return c;
    }

    private StateListDrawable rowBg() {
        GradientDrawable on = new GradientDrawable();
        on.setColor(Theme.alpha(th.acc, 40)); on.setStroke(dp(2), th.acc); on.setCornerRadius(dp(8));
        GradientDrawable off = new GradientDrawable();
        off.setColor(Color.TRANSPARENT); off.setCornerRadius(dp(8));
        StateListDrawable d = new StateListDrawable();
        d.addState(new int[]{android.R.attr.state_focused}, on);
        d.addState(new int[]{android.R.attr.state_pressed}, on);
        d.addState(new int[0], off);
        return d;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    /** FrameLayout that keeps a 16:9 shape, like the TV. */
    private static final class AspectFrame extends FrameLayout {
        AspectFrame(android.content.Context c) { super(c); }
        @Override protected void onMeasure(int w, int h) {
            int width = MeasureSpec.getSize(w);
            int height = width * 9 / 16;
            super.onMeasure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
        }
    }
}
