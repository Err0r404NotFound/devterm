package io.github.devterm;

import android.service.notification.NotificationListenerService;

/**
 * Empty listener. It only exists so the screensaver may read the active media sessions
 * (title, artist, cover). No notification content is read or stored.
 */
public class MediaListener extends NotificationListenerService { }
