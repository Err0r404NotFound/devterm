package io.github.devterm;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import java.util.List;

/**
 * Reads what is playing (Spotify, YouTube Music…) from the active media session. Needs notification
 * access for {@link MediaListener}; without it {@link #permission} is false and nothing is shown.
 * No audio is recorded: the spectrum in Music mode is synthesised.
 */
public final class NowPlaying {
    public String title, artist, app;
    public Bitmap art;
    public boolean playing, permission = true;
    /** Track length and last reported position in ms (0 when the app doesn't report them). */
    public long duration, position;
    private long posAt;
    private float speed = 1f;
    /** Colours sampled from the cover: a vivid accent and a deep background tone. */
    public int vibrant = 0xFF1DB954, deep = 0xFF0B1A12;

    private final MediaSessionManager msm;
    private final ComponentName me;
    private MediaController ctl;
    private Bitmap sampled;
    private boolean demo;

    private final MediaController.Callback cb = new MediaController.Callback() {
        @Override public void onMetadataChanged(MediaMetadata m) { read(); }
        @Override public void onPlaybackStateChanged(PlaybackState s) { read(); }
        @Override public void onSessionDestroyed() { refresh(); }
    };
    private final MediaSessionManager.OnActiveSessionsChangedListener changed = l -> refresh();

    public NowPlaying(Context c) {
        msm = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
        me = new ComponentName(c, MediaListener.class);
    }

    public void start() {
        if (demo) return;
        try { msm.addOnActiveSessionsChangedListener(changed, me); permission = true; }
        catch (SecurityException e) { permission = false; return; }
        refresh();
    }

    public void stop() {
        if (demo) return;
        try { msm.removeOnActiveSessionsChangedListener(changed); } catch (Exception ignored) { }
        if (ctl != null) ctl.unregisterCallback(cb);
        ctl = null; art = null; sampled = null;
    }

    /** Fake track with a generated cover, used by previews and screenshots (no real media needed). */
    public void demo() {
        demo = true; permission = true; playing = true;
        title = "Midnight Compile"; artist = "The Null Pointers"; app = "Spotify";
        Bitmap b = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 256, 256, 0xFFFF3D7F, 0xFF4527A0, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 256, 256, p);
        p.setShader(null); p.setColor(0x33FFFFFF);
        for (int i = 0; i < 6; i++) c.drawCircle(190, 70, 20 + i * 26, p);
        p.setColor(0xFFFFE082); c.drawCircle(190, 70, 30, p);
        p.setColor(0xCC0D0221);
        c.drawRect(0, 170, 256, 256, p);
        p.setColor(0xFF00E5FF); p.setStrokeWidth(3);
        for (int x = 0; x <= 256; x += 32) c.drawLine(128, 170, x * 2 - 128, 256, p);
        for (int y = 180; y < 256; y += 14) c.drawLine(0, y, 256, y, p);
        art = b; sample();
        duration = 214_000; position = 83_000; posAt = android.os.SystemClock.elapsedRealtime();
    }

    /** Current playback position, extrapolated from the last update (apps only report it on changes). */
    public long positionNow() {
        if (duration <= 0) return 0;
        long p = position + (playing ? (long) ((android.os.SystemClock.elapsedRealtime() - posAt) * speed) : 0);
        if (demo) p %= duration;
        return Math.max(0, Math.min(duration, p));
    }

    public static String mmss(long ms) {
        long sec = ms / 1000;
        return (sec / 60) + ":" + (sec % 60 < 10 ? "0" : "") + (sec % 60);
    }

    private void refresh() {
        if (ctl != null) ctl.unregisterCallback(cb);
        ctl = null;
        try {
            List<MediaController> list = msm.getActiveSessions(me);
            for (MediaController m : list) {
                MediaMetadata md = m.getMetadata();
                if (md == null || md.getString(MediaMetadata.METADATA_KEY_TITLE) == null) continue; // HDMI / tuner sessions
                PlaybackState s = m.getPlaybackState();
                if (ctl == null || (s != null && s.getState() == PlaybackState.STATE_PLAYING)) ctl = m;
            }
        } catch (SecurityException e) { permission = false; }
        if (ctl != null) ctl.registerCallback(cb);
        read();
    }

    private void read() {
        if (ctl == null) { title = null; art = null; playing = false; duration = 0; return; }
        MediaMetadata m = ctl.getMetadata();
        PlaybackState s = ctl.getPlaybackState();
        playing = s != null && s.getState() == PlaybackState.STATE_PLAYING;
        duration = m == null ? 0 : Math.max(0, m.getLong(MediaMetadata.METADATA_KEY_DURATION));
        if (s != null && s.getPosition() >= 0) {
            position = s.getPosition(); speed = s.getPlaybackSpeed() > 0 ? s.getPlaybackSpeed() : 1f;
            posAt = s.getLastPositionUpdateTime() > 0 ? s.getLastPositionUpdateTime() : android.os.SystemClock.elapsedRealtime();
        } else { position = 0; posAt = android.os.SystemClock.elapsedRealtime(); }
        title = m == null ? null : m.getString(MediaMetadata.METADATA_KEY_TITLE);
        artist = m == null ? null : m.getString(MediaMetadata.METADATA_KEY_ARTIST);
        Bitmap b = m == null ? null : m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (b == null && m != null) b = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
        art = b;
        if (art != sampled) sample();
        String p = ctl.getPackageName();
        app = p.contains("spotify") ? "Spotify" : p.contains("youtube") ? "YouTube" : p.contains("netflix") ? "Netflix"
                : p.contains("deezer") ? "Deezer" : p.contains("tidal") ? "Tidal" : p.contains("amazon") ? "Amazon Music" : "Media";
    }

    /** Picks the most vivid colour of a 24×24 thumbnail and a dark tone of the average colour. */
    private void sample() {
        sampled = art;
        if (art == null) { vibrant = 0xFF1DB954; deep = 0xFF0B1A12; return; }
        try {
            Bitmap src = art;
            if (Build.VERSION.SDK_INT >= 26 && src.getConfig() == Bitmap.Config.HARDWARE)
                src = src.copy(Bitmap.Config.ARGB_8888, false);
            Bitmap t = Bitmap.createScaledBitmap(src, 24, 24, true);
            float best = -1; int bestC = vibrant; long r = 0, g = 0, b = 0;
            float[] hsv = new float[3];
            for (int y = 0; y < 24; y++) for (int x = 0; x < 24; x++) {
                int c = t.getPixel(x, y);
                r += Color.red(c); g += Color.green(c); b += Color.blue(c);
                Color.colorToHSV(c, hsv);
                float score = hsv[1] * (hsv[2] > 0.3f ? hsv[2] : hsv[2] * 0.3f);
                if (score > best) { best = score; bestC = c; }
            }
            Color.colorToHSV(bestC, hsv);
            hsv[1] = Math.max(hsv[1], 0.45f); hsv[2] = Math.max(hsv[2], 0.85f);
            vibrant = Color.HSVToColor(hsv);
            Color.colorToHSV(Color.rgb((int) (r / 576), (int) (g / 576), (int) (b / 576)), hsv);
            hsv[2] = Math.min(hsv[2], 0.16f); hsv[1] = Math.min(hsv[1], 0.6f);
            deep = Color.HSVToColor(hsv);
        } catch (Exception ignored) { }
    }
}
