package io.github.devterm.modes;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.Log;
import io.github.devterm.DreamView;
import io.github.devterm.Scene;
import io.github.devterm.Theme;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * A conversation with an AI assistant in the style of a desktop chat app (looks best with the "Ember" theme):
 * sidebar with recent chats, the user's message typed into the composer and sent as a bubble, a "thinking"
 * indicator, tool-use chips and an answer that streams in, with code blocks.
 *
 * Conversations are JSON files in {@code assets/chats/} (and the user folder {@code files/chats/}). It is a
 * scripted, offline simulation: nothing is sent anywhere.
 */
public final class ChatMode extends Mode {

    /** One message: role is "user", "assistant" or "tool". */
    private static final class Msg {
        final String role, text;
        Msg(String r, String t) { role = r; text = t; }
    }

    private static final class Chat {
        final String title, lang; final List<Msg> msgs;
        Chat(String t, String l, List<Msg> m) { title = t; lang = l; msgs = m; }
    }

    private enum Phase { COMPOSE, SEND, THINK, STREAM, TOOL, PAUSE, END }

    private final List<Chat> chats = new ArrayList<>();
    private final List<Chat> order = new ArrayList<>();
    private Chat chat;
    private int idx;          // current message
    private float chars;      // progress inside the current message
    private int wait;         // frames left in the current phase
    private Phase phase = Phase.END;
    private final Paint serif = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float scroll = -1;

    public ChatMode(DreamView v) {
        super(v);
        serif.setTypeface(Typeface.create(Typeface.SERIF, Typeface.NORMAL));
        load(v.getContext());
        next();
    }

    // ------------------------------------------------------------------------------------------ data

    private void load(Context c) {
        String want = v.prefs.spanish() ? "es" : "en";
        List<Chat> all = new ArrayList<>();
        try {
            String[] names = c.getAssets().list("chats");
            if (names != null) for (String n : names) if (n.endsWith(".json"))
                try (InputStream in = c.getAssets().open("chats/" + n)) { parse(all, read(in), n); }
        } catch (Exception e) { Log.w("DevTerm", "chats", e); }
        File base = Scene.userDir(c);
        File dir = base == null ? null : new File(base.getParentFile(), "chats");
        File[] files = dir == null ? null : dir.listFiles();
        if (files != null) for (File f : files) if (f.getName().endsWith(".json") && f.length() < 256 * 1024)
            try (InputStream in = new FileInputStream(f)) { parse(all, read(in), f.getName()); } catch (Exception ignored) { }
        for (Chat ch : all) if (ch.lang.equals(want) || ch.lang.equals("any")) chats.add(ch);
        if (chats.isEmpty()) chats.addAll(all);
        if (chats.isEmpty()) {
            List<Msg> m = new ArrayList<>();
            m.add(new Msg("user", "hello?"));
            m.add(new Msg("assistant", "No conversations found in assets/chats."));
            chats.add(new Chat("Empty", "any", m));
        }
    }

    private static void parse(List<Chat> out, String json, String file) {
        try {
            JSONObject o = new JSONObject(json);
            JSONArray a = o.getJSONArray("messages");
            List<Msg> m = new ArrayList<>();
            for (int i = 0; i < a.length(); i++) {
                JSONObject x = a.getJSONObject(i);
                m.add(new Msg(x.optString("role", "assistant"), x.optString("text", "")));
            }
            if (!m.isEmpty()) out.add(new Chat(o.optString("title", file), o.optString("lang", "any"), m));
        } catch (Exception e) { Log.w("DevTerm", "bad chat " + file + ": " + e.getMessage()); }
    }

    private static String read(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        for (int n; (n = in.read(buf)) > 0; ) b.write(buf, 0, n);
        return b.toString("UTF-8");
    }

    private void next() {
        if (order.isEmpty()) { order.addAll(chats); Collections.shuffle(order, v.rnd); }
        chat = order.remove(0);
        idx = 0; scroll = -1;
        begin();
    }

    private Msg cur() { return idx < chat.msgs.size() ? chat.msgs.get(idx) : null; }

    private void begin() {
        chars = 0;
        Msg m = cur();
        if (m == null) { phase = Phase.END; wait = 110; return; }
        switch (m.role) {
            case "user": phase = Phase.COMPOSE; break;
            case "tool": phase = Phase.TOOL; wait = 16 + v.rnd.nextInt(10); break;
            default: phase = Phase.THINK; wait = 14 + v.rnd.nextInt(12);
        }
    }

    // ------------------------------------------------------------------------------------------ animation

    @Override public void step() {
        float sp = v.prefs.speedMul();
        Msg m = cur();
        switch (phase) {
            case COMPOSE:
                chars += sp * (1.2f + v.rnd.nextInt(2));
                if (chars >= m.text.length()) { phase = Phase.SEND; wait = 8; }
                break;
            case SEND:
            case PAUSE:
                if (--wait <= 0) { idx++; begin(); }
                break;
            case THINK:
                if (--wait <= 0) phase = Phase.STREAM;
                break;
            case STREAM:
                // tokens arrive in small bursts, like a real stream
                chars += sp * (v.rnd.nextInt(4) == 0 ? 1 : 3 + v.rnd.nextInt(5));
                if (chars >= m.text.length()) { phase = Phase.PAUSE; wait = Math.round(26 / Math.min(sp, 1.5f)); }
                break;
            case TOOL:
                if (--wait <= 0) { phase = Phase.PAUSE; wait = 6; }
                break;
            case END:
                if (--wait <= 0) next();
                break;
        }
    }

    // ------------------------------------------------------------------------------------------ drawing

    @Override public void draw(Canvas c, int w, int h) {
        float s = v.s;
        Theme th = v.theme;
        float sideW = 380 * s;
        sidebar(c, sideW, h);

        float right = w - 80 * s;
        float y = v.drawClockColumn(c, right, 90 * s);
        v.drawNowCard(c, right, y + 30 * s);

        float colL = sideW + 90 * s, colR = w - 600 * s;
        // header
        v.sans.setTextAlign(Paint.Align.CENTER); v.sans.setTextSize(21 * s); v.sans.setColor(th.txt);
        c.drawText(DreamView.ellipsize(v.sans, chat.title, colR - colL), (colL + colR) / 2, 62 * s, v.sans);
        v.sans.setTextAlign(Paint.Align.LEFT);
        v.fill.setColor(th.border); c.drawRect(colL - 40 * s, 92 * s, colR + 40 * s, 93.5f * s, v.fill);

        float composerH = 150 * s, top = 112 * s, bottom = h - composerH - 50 * s;
        messages(c, colL, colR, top, bottom);
        composer(c, colL - 20 * s, colR + 20 * s, h - composerH - 30 * s, h - 40 * s);
    }

    private void sidebar(Canvas c, float sideW, int h) {
        float s = v.s; Theme th = v.theme;
        v.fill.setColor(th.sidebar); c.drawRect(-20 * s, -20 * s, sideW, h + 20 * s, v.fill);
        v.fill.setColor(th.border); c.drawRect(sideW, -20 * s, sideW + 1.5f * s, h + 20 * s, v.fill);
        logo(c, 52 * s, 62 * s, 16 * s, th.acc, v.tick * 0.02f);
        serif.setTextSize(30 * s); serif.setColor(th.bright); serif.setTextAlign(Paint.Align.LEFT);
        c.drawText(NAME, 80 * s, 72 * s, serif);

        // "new chat" button
        RectF b = new RectF(28 * s, 112 * s, sideW - 28 * s, 164 * s);
        v.fill.setColor(Theme.alpha(th.acc, 38)); c.drawRoundRect(b, 12 * s, 12 * s, v.fill);
        v.fill.setColor(th.acc); c.drawCircle(b.left + 30 * s, b.centerY(), 13 * s, v.fill);
        v.stroke(th.bg, 2.6f * s);
        c.drawLine(b.left + 23 * s, b.centerY(), b.left + 37 * s, b.centerY(), v.fill);
        c.drawLine(b.left + 30 * s, b.centerY() - 7 * s, b.left + 30 * s, b.centerY() + 7 * s, v.fill);
        v.fill.setStyle(Paint.Style.FILL);
        v.sans.setTextSize(20 * s); v.sans.setColor(th.acc);
        c.drawText(v.t("chat.new"), b.left + 56 * s, b.centerY() + 7 * s, v.sans);

        v.sans.setTextSize(16 * s); v.sans.setColor(th.dim);
        c.drawText(v.t("chat.recent"), 32 * s, 214 * s, v.sans);
        float y = 258 * s;
        v.sans.setTextSize(19 * s);
        for (Chat ch : chats) {
            if (y > h - 140 * s) break;
            boolean active = ch == chat;
            if (active) { v.fill.setColor(th.bar); c.drawRoundRect(new RectF(20 * s, y - 30 * s, sideW - 20 * s, y + 14 * s), 10 * s, 10 * s, v.fill); }
            v.sans.setColor(active ? th.bright : Theme.mix(th.txt, th.dim, 0.35f));
            c.drawText(DreamView.ellipsize(v.sans, ch.title, sideW - 72 * s), 36 * s, y, v.sans);
            y += 50 * s;
        }

        // profile
        float py = h - 70 * s;
        v.fill.setColor(th.border); c.drawRect(20 * s, py - 46 * s, sideW - 20 * s, py - 44.5f * s, v.fill);
        v.fill.setColor(Theme.mix(th.acc, th.bg, 0.45f)); c.drawCircle(52 * s, py, 22 * s, v.fill);
        v.bold.setTextAlign(Paint.Align.CENTER); v.bold.setTextSize(20 * s); v.bold.setColor(th.bright);
        String initial = v.prefs.user.isEmpty() ? "?" : v.prefs.user.substring(0, 1).toUpperCase(java.util.Locale.ROOT);
        c.drawText(initial, 52 * s, py + 7 * s, v.bold);
        v.bold.setTextAlign(Paint.Align.LEFT);
        v.sans.setTextSize(19 * s); v.sans.setColor(th.txt);
        c.drawText(v.prefs.user, 88 * s, py - 2 * s, v.sans);
        v.sans.setTextSize(15 * s); v.sans.setColor(th.dim);
        c.drawText(v.t("chat.disclaimer"), 88 * s, py + 20 * s, v.sans);
    }

    /** Name of the fictional assistant. */
    private static final String NAME = "Nova";

    /** Neutral assistant icon: a hexagon outline with a dot that pulses (rot drives the pulse). */
    private void logo(Canvas c, float cx, float cy, float r, int color, float rot) {
        v.stroke(color, r * 0.2f);
        Path p = new Path();
        for (int i = 0; i < 6; i++) {
            double a = Math.PI / 6 + i * Math.PI / 3;
            float x = cx + (float) Math.cos(a) * r, y = cy + (float) Math.sin(a) * r;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.close();
        c.drawPath(p, v.fill);
        v.fill.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, r * (0.28f + 0.08f * (float) Math.sin(rot * 3)), v.fill);
    }

    // a laid-out piece of the conversation
    private static final class Block {
        int kind; // 0 user bubble, 1 assistant text, 2 code, 3 tool chip, 4 thinking, 5 spark row
        List<String> lines = new ArrayList<>(); String extra; boolean live, first; float h;
    }

    private void messages(Canvas c, float L, float R, float top, float bottom) {
        float s = v.s, fs = v.fs; Theme th = v.theme;
        float body = 25 * fs, lh = body * 1.55f, gap = 34 * s;
        List<Block> blocks = new ArrayList<>();

        int last = Math.min(idx, chat.msgs.size() - 1);
        for (int i = 0; i <= last; i++) {
            Msg m = chat.msgs.get(i);
            boolean isCur = i == idx;
            if (m.role.equals("user")) {
                if (isCur && (phase == Phase.COMPOSE)) continue; // still in the composer
                Block b = new Block(); b.kind = 0;
                v.sans.setTextSize(body);
                wrap(v.sans, m.text.replace("`", ""), (R - L) * 0.72f - 48 * s, b.lines);
                b.h = b.lines.size() * lh + 34 * s;
                blocks.add(b);
            } else if (m.role.equals("tool")) {
                Block b = new Block(); b.kind = 3; b.extra = m.text; b.live = isCur && phase == Phase.TOOL; b.h = 56 * s;
                blocks.add(b);
            } else {
                if (isCur && phase == Phase.THINK) { Block b = new Block(); b.kind = 4; b.h = 60 * s; blocks.add(b); continue; }
                String text = isCur && phase == Phase.STREAM ? m.text.substring(0, Math.min(m.text.length(), (int) chars)) : m.text;
                boolean first = i == 0 || !"assistant".equals(chat.msgs.get(i - 1).role) && !"tool".equals(chat.msgs.get(i - 1).role);
                if (first) { Block sp = new Block(); sp.kind = 5; sp.h = 44 * s; blocks.add(sp); }
                assistant(blocks, text, L + 0 * s, R, body, lh, isCur && phase == Phase.STREAM);
            }
        }

        float total = 0;
        for (Block b : blocks) total += b.h + gap;
        float target = Math.max(0, total - (bottom - top));
        scroll = scroll < 0 ? target : scroll + (target - scroll) * 0.35f; // smooth auto-scroll
        c.save();
        c.clipRect(L - 60 * s, top, R + 60 * s, bottom);
        float y = top + 10 * s - scroll;
        for (Block b : blocks) {
            if (y + b.h > top - 40 * s && y < bottom + 40 * s) drawBlock(c, b, L, R, y, body, lh);
            y += b.h + gap;
        }
        c.restore();
    }

    /** Splits an assistant answer into paragraphs and ``` code blocks. */
    private void assistant(List<Block> out, String text, float L, float R, float body, float lh, boolean live) {
        float s = v.s;
        String[] parts = text.split("```", -1);
        for (int p = 0; p < parts.length; p++) {
            String part = parts[p];
            boolean code = p % 2 == 1;
            boolean lastPart = p == parts.length - 1;
            if (code) {
                Block b = new Block(); b.kind = 2;
                int nl = part.indexOf('\n');
                b.extra = nl < 0 ? part.trim() : part.substring(0, nl).trim();
                String src = nl < 0 ? "" : part.substring(nl + 1);
                if (src.endsWith("\n")) src = src.substring(0, src.length() - 1);
                for (String l : src.split("\n", -1)) b.lines.add(l);
                if (b.lines.size() == 1 && b.lines.get(0).isEmpty() && !lastPart) b.lines.clear();
                b.live = live && lastPart;
                b.h = 52 * s + Math.max(1, b.lines.size()) * body * 1.45f + 24 * s;
                out.add(b);
            } else {
                String t = part.replace("**", "").replace("`", "");
                for (String para : t.split("\n")) {
                    if (para.trim().isEmpty()) continue;
                    Block b = new Block(); b.kind = 1;
                    boolean bullet = para.startsWith("- ") || para.startsWith("• ");
                    serif.setTextSize(body * 1.04f);
                    wrap(serif, bullet ? para.substring(2) : para, (R - L) - (bullet ? 34 * s : 0), b.lines);
                    b.first = bullet;
                    b.h = b.lines.size() * lh - 6 * s;
                    out.add(b);
                }
                if (live && lastPart && !out.isEmpty()) out.get(out.size() - 1).live = true;
            }
        }
    }

    private void drawBlock(Canvas c, Block b, float L, float R, float y, float body, float lh) {
        float s = v.s; Theme th = v.theme;
        switch (b.kind) {
            case 0: { // user bubble, right aligned
                v.sans.setTextSize(body);
                float wmax = 0;
                for (String l : b.lines) wmax = Math.max(wmax, v.sans.measureText(l));
                RectF r = new RectF(R - wmax - 48 * s, y, R, y + b.h);
                v.fill.setColor(th.bar); c.drawRoundRect(r, 22 * s, 22 * s, v.fill);
                v.sans.setColor(th.bright);
                float ty = y + 17 * s + lh * 0.72f;
                for (String l : b.lines) { c.drawText(l, r.left + 24 * s, ty, v.sans); ty += lh; }
                break;
            }
            case 5: { // assistant avatar row
                logo(c, L + 14 * s, y + 18 * s, 15 * s, th.acc, phase == Phase.STREAM ? v.tick * 0.12f : 0.3f);
                break;
            }
            case 1: { // assistant paragraph (serif)
                serif.setTextSize(body * 1.04f); serif.setColor(th.txt); serif.setTextAlign(Paint.Align.LEFT);
                float x = L, ty = y + lh * 0.72f;
                if (b.first) { v.fill.setColor(th.acc); c.drawCircle(L + 10 * s, ty - body * 0.32f, 4.5f * s, v.fill); x += 34 * s; }
                float end = x;
                for (String l : b.lines) { c.drawText(l, x, ty, serif); end = x + serif.measureText(l); ty += lh; }
                if (b.live) caret(c, end + 6 * s, ty - lh, body);
                break;
            }
            case 2: { // code block
                RectF r = new RectF(L, y, R, y + b.h);
                v.fill.setColor(Theme.mix(th.bg, 0xFF000000, 0.35f)); c.drawRoundRect(r, 14 * s, 14 * s, v.fill);
                v.stroke(th.border, 1.4f * s); c.drawRoundRect(r, 14 * s, 14 * s, v.fill); v.fill.setStyle(Paint.Style.FILL);
                v.sans.setTextSize(16 * s); v.sans.setColor(th.dim);
                c.drawText(b.extra == null || b.extra.isEmpty() ? "code" : b.extra, L + 22 * s, y + 32 * s, v.sans);
                v.sans.setTextAlign(Paint.Align.RIGHT);
                c.drawText("⧉ " + v.t("chat.copy"), R - 22 * s, y + 32 * s, v.sans);
                v.sans.setTextAlign(Paint.Align.LEFT);
                v.fill.setColor(th.border); c.drawRect(L, y + 48 * s, R, y + 49.4f * s, v.fill);
                float size = body * 0.84f, clh = body * 1.45f;
                v.mono.setTextSize(size); v.mono.setTextAlign(Paint.Align.LEFT);
                float ty = y + 52 * s + 12 * s + clh * 0.72f, end = L + 26 * s;
                c.save(); c.clipRect(r);
                for (String l : b.lines) { end = v.colour(c, l, L + 26 * s, ty); ty += clh; }
                c.restore();
                if (b.live) caret(c, end + 4 * s, ty - clh, size);
                break;
            }
            case 3: { // tool chip
                v.sans.setTextSize(18 * s);
                String label = b.extra;
                float tw = v.sans.measureText(label);
                RectF r = new RectF(L, y + 6 * s, L + tw + 90 * s, y + 50 * s);
                v.stroke(th.border, 1.5f * s); c.drawRoundRect(r, 22 * s, 22 * s, v.fill); v.fill.setStyle(Paint.Style.FILL);
                float cx = r.left + 26 * s, cy = r.centerY();
                if (b.live) { // spinner
                    v.stroke(th.acc, 2.6f * s);
                    float a = (v.tick * 30) % 360;
                    c.drawArc(new RectF(cx - 9 * s, cy - 9 * s, cx + 9 * s, cy + 9 * s), a, 260, false, v.fill);
                    v.fill.setStyle(Paint.Style.FILL);
                } else {
                    v.stroke(th.ok, 2.8f * s);
                    Path p = new Path(); p.moveTo(cx - 8 * s, cy); p.lineTo(cx - 2 * s, cy + 6 * s); p.lineTo(cx + 9 * s, cy - 7 * s);
                    c.drawPath(p, v.fill); v.fill.setStyle(Paint.Style.FILL);
                }
                v.sans.setColor(b.live ? th.txt : th.dim);
                c.drawText(label, r.left + 52 * s, cy + 6.5f * s, v.sans);
                break;
            }
            case 4: { // thinking
                logo(c, L + 14 * s, y + 24 * s, 15 * s, th.acc, v.tick * 0.18f);
                serif.setTextSize(body); serif.setColor(th.dim);
                String dots = "...".substring(0, 1 + (v.tick / 4) % 3);
                c.drawText(v.t("chat.thinking") + dots, L + 46 * s, y + 33 * s, serif);
                break;
            }
        }
    }

    private void caret(Canvas c, float x, float baseline, float size) {
        if ((v.tick / 4) % 2 != 0) return;
        v.fill.setColor(v.theme.acc);
        c.drawCircle(x + size * 0.3f, baseline - size * 0.32f, size * 0.26f, v.fill);
    }

    private void composer(Canvas c, float L, float R, float T, float B) {
        float s = v.s; Theme th = v.theme;
        RectF r = new RectF(L, T, R, B);
        v.fill.setColor(th.win); c.drawRoundRect(r, 22 * s, 22 * s, v.fill);
        boolean typing = phase == Phase.COMPOSE || phase == Phase.SEND;
        v.stroke(typing ? Theme.mix(th.border, th.acc, 0.5f) : th.border, 1.6f * s);
        c.drawRoundRect(r, 22 * s, 22 * s, v.fill); v.fill.setStyle(Paint.Style.FILL);
        float body = 24 * v.fs;
        v.sans.setTextSize(body);
        Msg m = cur();
        float tx = L + 28 * s, ty = T + 48 * s;
        if (typing && m != null) {
            String t = phase == Phase.SEND ? m.text : m.text.substring(0, Math.min(m.text.length(), (int) chars));
            List<String> lines = new ArrayList<>();
            wrap(v.sans, t, R - L - 140 * s, lines);
            int from = Math.max(0, lines.size() - 2);
            v.sans.setColor(th.bright);
            float end = tx;
            for (int i = from; i < lines.size(); i++) { c.drawText(lines.get(i), tx, ty, v.sans); end = tx + v.sans.measureText(lines.get(i)); ty += body * 1.4f; }
            if ((v.tick / 5) % 2 == 0) { v.fill.setColor(th.bright); c.drawRect(end + 3 * s, ty - body * 1.4f - body * 0.8f, end + 5.5f * s, ty - body * 1.4f + body * 0.2f, v.fill); }
        } else {
            v.sans.setColor(th.dim);
            c.drawText(v.t("chat.reply"), tx, ty, v.sans);
        }
        // toolbar: "+" and model chip, send button
        float by = B - 34 * s;
        v.stroke(th.dim, 2.2f * s);
        c.drawCircle(L + 40 * s, by, 15 * s, v.fill);
        c.drawLine(L + 33 * s, by, L + 47 * s, by, v.fill); c.drawLine(L + 40 * s, by - 7 * s, L + 40 * s, by + 7 * s, v.fill);
        v.fill.setStyle(Paint.Style.FILL);
        v.sans.setTextSize(17 * s); v.sans.setColor(th.dim); v.sans.setTextAlign(Paint.Align.RIGHT);
        c.drawText(NAME + "  ⌄", R - 86 * s, by + 6 * s, v.sans);
        v.sans.setTextAlign(Paint.Align.LEFT);
        boolean hot = typing && m != null && chars > 0;
        v.fill.setColor(hot ? th.acc : Theme.mix(th.win, th.dim, 0.35f));
        RectF send = new RectF(R - 64 * s, by - 20 * s, R - 22 * s, by + 20 * s);
        c.drawRoundRect(send, 12 * s, 12 * s, v.fill);
        v.stroke(hot ? 0xFFFFFFFF : th.dim, 2.6f * s);
        c.drawLine(send.centerX(), send.centerY() + 9 * s, send.centerX(), send.centerY() - 9 * s, v.fill);
        c.drawLine(send.centerX() - 7 * s, send.centerY() - 2 * s, send.centerX(), send.centerY() - 9 * s, v.fill);
        c.drawLine(send.centerX() + 7 * s, send.centerY() - 2 * s, send.centerX(), send.centerY() - 9 * s, v.fill);
        v.fill.setStyle(Paint.Style.FILL);
    }

    /** Greedy word wrap with the given paint. */
    private static void wrap(Paint p, String text, float max, List<String> out) {
        for (String para : text.split("\n", -1)) {
            String[] words = para.split(" ");
            StringBuilder line = new StringBuilder();
            for (String w : words) {
                String tryL = line.length() == 0 ? w : line + " " + w;
                if (p.measureText(tryL) <= max || line.length() == 0) { line.setLength(0); line.append(tryL); }
                else { out.add(line.toString()); line.setLength(0); line.append(w); }
            }
            out.add(line.toString());
        }
    }
}
