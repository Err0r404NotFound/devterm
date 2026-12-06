package io.github.devterm.modes;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import io.github.devterm.DreamView;
import io.github.devterm.Theme;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * A dashboard in the style of htop. RAM and uptime are the TV's real values; CPU load and the process
 * list are simulated (Android does not let apps read other processes since 8.0).
 */
public final class HtopMode extends Mode {
    private static final String[] NAMES = {
            "system_server", "surfaceflinger", "node server.js", "cargo build --release", "python3 train.py",
            "dockerd", "postgres: writer", "redis-server *:6379", "nginx: worker process", "zygote64",
            "audioserver", "media.codec", "kworker/0:1H", "logd", "devterm-dream", "sshd: deploy", "go run ./cmd/worker",
            "webpack --watch", "tsc -w", "containerd"};

    private static final class Proc { int pid; String cmd; float cpu, mem; long time; char st; }

    private final List<Proc> procs = new ArrayList<>();
    private final float[] cores = new float[Math.max(4, Math.min(8, Runtime.getRuntime().availableProcessors()))];
    private final long totalMem;
    private long availMem;
    private int sel;
    private float load1 = 1.2f, load5 = 0.9f, load15 = 0.7f;

    public HtopMode(DreamView v) {
        super(v);
        ActivityManager am = (ActivityManager) v.getContext().getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        long total = 2L << 30;
        if (am != null) { am.getMemoryInfo(mi); total = mi.totalMem; availMem = mi.availMem; }
        if (total <= 0) { total = 2L << 30; availMem = total * 45 / 100; } // emulators / tests report 0
        totalMem = total;
        int pid = 312;
        for (String n : NAMES) {
            Proc p = new Proc();
            p.pid = pid += 17 + v.rnd.nextInt(400); p.cmd = n; p.cpu = v.rnd.nextFloat() * 20; p.mem = v.rnd.nextFloat() * 6;
            p.time = v.rnd.nextInt(90000); p.st = 'S';
            procs.add(p);
        }
    }

    @Override public int frameMs() { return 100; }

    @Override public void step() {
        if (v.tick % 5 != 0) return; // htop refreshes ~2×/s
        for (int i = 0; i < cores.length; i++)
            cores[i] = clamp(cores[i] + (v.rnd.nextFloat() - 0.48f) * 22f, 3, 98);
        for (Proc p : procs) {
            p.cpu = clamp(p.cpu + (v.rnd.nextFloat() - 0.5f) * 8f, 0, 99);
            p.mem = clamp(p.mem + (v.rnd.nextFloat() - 0.5f) * 0.2f, 0.1f, 12);
            p.time += (long) (p.cpu * 5);
            p.st = p.cpu > 30 ? 'R' : 'S';
        }
        Collections.sort(procs, (a, b) -> Float.compare(b.cpu, a.cpu));
        float avg = 0; for (float f : cores) avg += f; avg /= cores.length;
        load1 += (avg / 25f - load1) * 0.3f; load5 += (load1 - load5) * 0.08f; load15 += (load5 - load15) * 0.03f;
        if (v.tick % 40 == 0) sel = v.rnd.nextInt(8);
        if (v.tick % 50 == 0) {
            ActivityManager am = (ActivityManager) v.getContext().getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) { ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi); if (mi.totalMem > 0) availMem = mi.availMem; }
        }
    }

    private static float clamp(float x, float a, float b) { return Math.max(a, Math.min(b, x)); }

    @Override public void draw(Canvas c, int w, int h) {
        float s = v.s, fs = v.fs; Theme th = v.theme;
        float size = 24 * fs, lh = size * 1.45f;
        v.mono.setTextSize(size); v.mono.setTextAlign(Paint.Align.LEFT);
        float cw = v.mono.measureText("M");
        float L = 90 * s, y = 110 * s;

        // clock on the right of the header
        float right = w - 90 * s;
        v.drawClockColumn(c, right, 70 * s);

        // CPU meters, two columns
        float colW = (w * 0.62f - L) / 2;
        int half = (cores.length + 1) / 2;
        for (int i = 0; i < cores.length; i++) {
            float x = L + (i / half) * colW, yy = y + (i % half) * lh;
            meter(c, x, yy, colW - 30 * s, cw, String.format(Locale.US, "%2d", i), cores[i] / 100f, cores[i] < 50 ? th.ok : cores[i] < 80 ? th.warn : th.err,
                    String.format(Locale.US, "%.1f%%", cores[i]));
        }
        y += half * lh + 6 * s;
        float used = (totalMem - availMem) / (float) totalMem;
        meter(c, L, y, colW - 30 * s, cw, "Mem", used, th.acc,
                String.format(Locale.US, "%.2fG/%.2fG", (totalMem - availMem) / 1073741824f, totalMem / 1073741824f));
        txt(c, L + colW, y, th.dim, "Tasks: ", th.bright, procs.size() + 74 + ", 812 thr; " + (1 + v.tick % 3) + " running");
        y += lh;
        meter(c, L, y, colW - 30 * s, cw, "Swp", 0.04f, th.fn, "82.0M/1.00G");
        txt(c, L + colW, y, th.dim, "Load average: ", th.bright, String.format(Locale.US, "%.2f %.2f %.2f", load1, load5, load15));
        y += lh;
        txt(c, L + colW, y, th.dim, "Uptime: ", th.bright, v.uptime());
        y += lh * 1.4f;

        // process table
        float tw = w - L - 90 * s;
        v.fill.setColor(th.ok); c.drawRect(L, y - size, L + tw, y + size * 0.4f, v.fill);
        v.mono.setColor(th.bg);
        c.drawText("    PID USER       PRI  NI  VIRT   RES S  CPU% MEM%   TIME+  Command", L + cw * 0.5f, y, v.mono);
        y += lh;
        float bottom = h - 110 * s;
        String user = v.prefs.user.length() > 9 ? v.prefs.user.substring(0, 9) : v.prefs.user;
        for (int i = 0; i < procs.size() && y < bottom; i++) {
            Proc p = procs.get(i);
            boolean hi = i == sel;
            if (hi) { v.fill.setColor(Theme.alpha(th.acc, 90)); c.drawRect(L, y - size, L + tw, y + size * 0.4f, v.fill); }
            boolean sys = p.cmd.startsWith("system") || p.cmd.startsWith("surface") || p.cmd.startsWith("zygote") || p.cmd.startsWith("k") || p.cmd.startsWith("logd");
            String row = String.format(Locale.US, "%7d %-9s %4d %3d %5s %5s %c %5.1f %4.1f %8s  ",
                    p.pid, sys ? "system" : user, 20, 0, (int) (p.mem * 180 + 200) + "M", (int) (p.mem * 40 + 20) + "M", p.st, p.cpu, p.mem, time(p.time));
            v.mono.setColor(hi ? th.bright : th.txt);
            c.drawText(row, L + cw * 0.5f, y, v.mono);
            v.mono.setColor(hi ? th.bright : p.st == 'R' ? th.ok : sys ? th.dim : th.acc);
            c.drawText(p.cmd, L + cw * 0.5f + v.mono.measureText(row), y, v.mono);
            y += lh;
        }

        // footer
        float fy = h - 70 * s;
        String[] keys = {"F1", "Help", "F2", "Setup", "F3", "Search", "F4", "Filter", "F5", "Tree", "F6", "SortBy", "F9", "Kill", "F10", "Quit"};
        float fx = L;
        for (int i = 0; i < keys.length; i += 2) {
            v.mono.setColor(th.bright); c.drawText(keys[i], fx, fy, v.mono);
            fx += v.mono.measureText(keys[i]);
            float lw = cw * 7;
            v.fill.setColor(Theme.alpha(th.acc, 110)); c.drawRect(fx, fy - size, fx + lw, fy + size * 0.35f, v.fill);
            v.mono.setColor(th.bright); c.drawText(keys[i + 1], fx + 4 * s, fy, v.mono);
            fx += lw + cw;
        }
        v.drawNowCard(c, right, h - 260 * s);
    }

    private void meter(Canvas c, float x, float y, float wdt, float cw, String label, float pct, int col, String val) {
        Theme th = v.theme;
        v.mono.setColor(th.acc); c.drawText(label, x, y, v.mono);
        float bx = x + cw * 4;
        v.mono.setColor(th.bright); c.drawText("[", bx, y, v.mono);
        float inner = wdt - cw * 6;
        int n = Math.max(1, (int) (inner / cw));
        int filled = Math.round(n * Math.max(0, Math.min(1, pct)));
        StringBuilder bars = new StringBuilder();
        for (int i = 0; i < filled; i++) bars.append('|');
        v.mono.setColor(col); c.drawText(bars.toString(), bx + cw, y, v.mono);
        v.mono.setColor(th.dim); v.mono.setTextAlign(Paint.Align.RIGHT);
        c.drawText(val, bx + cw + inner - cw * 0.3f, y, v.mono);
        v.mono.setTextAlign(Paint.Align.LEFT);
        v.mono.setColor(th.bright); c.drawText("]", bx + cw + inner, y, v.mono);
    }

    private void txt(Canvas c, float x, float y, int c1, String a, int c2, String b) {
        v.mono.setColor(c1); c.drawText(a, x, y, v.mono);
        v.mono.setColor(c2); c.drawText(b, x + v.mono.measureText(a), y, v.mono);
    }

    private static String time(long cs) {
        long sec = cs / 100;
        return String.format(Locale.US, "%d:%02d.%02d", sec / 60, sec % 60, cs % 100);
    }
}
