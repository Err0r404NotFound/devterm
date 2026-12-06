package io.github.devterm;

import android.service.dreams.DreamService;

/** The screensaver itself. All drawing lives in {@link DreamView}. */
public class TermDream extends DreamService {
    private DreamView view;

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false); // a dimmed screen is gentler on OLED / burn-in
        view = new DreamView(this, Prefs.load(this));
        setContentView(view);
    }

    @Override public void onDreamingStarted() { super.onDreamingStarted(); view.start(); }
    @Override public void onDreamingStopped() { view.stop(); super.onDreamingStopped(); }
}
