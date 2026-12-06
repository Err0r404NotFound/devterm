package io.github.devterm;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

/**
 * Full-screen preview of the screensaver, without waiting for the TV to go idle. Any key closes it.
 * Extras override the saved settings, handy for screenshots:
 * {@code adb shell am start -n io.github.devterm/.PreviewActivity --es mode vscode --es theme dracula --ez demo true}
 */
public class PreviewActivity extends Activity {
    private DreamView view;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        view = new DreamView(this, Prefs.load(this).withExtras(getIntent()));
        view.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        setContentView(view);
    }

    @Override protected void onResume() { super.onResume(); view.start(); }
    @Override protected void onPause() { view.stop(); super.onPause(); }

    @Override public boolean onKeyDown(int code, KeyEvent e) { finish(); return true; }
}
