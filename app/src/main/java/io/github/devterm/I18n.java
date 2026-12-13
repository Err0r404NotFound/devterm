package io.github.devterm;

import java.util.HashMap;
import java.util.Map;

/** Tiny in-code translation table (es / en), so the language can be switched from the settings screen. */
public final class I18n {
    private static final Map<String, String[]> T = new HashMap<>();
    private static void t(String k, String es, String en) { T.put(k, new String[]{es, en}); }

    static {
        t("settings", "Ajustes", "Settings");
        t("sec.look", "APARIENCIA", "APPEARANCE");
        t("sec.clock", "RELOJ Y MÚSICA", "CLOCK & MUSIC");
        t("sec.id", "IDENTIDAD", "IDENTITY");
        t("sec.scenes", "ESCENAS", "SCENES");
        t("sec.actions", "ACCIONES", "ACTIONS");
        t("mode", "Modo", "Mode");
        t("theme", "Tema de color", "Color theme");
        t("speed", "Velocidad de escritura", "Typing speed");
        t("font", "Tamaño de fuente", "Font size");
        t("clock", "Formato de reloj", "Clock format");
        t("music", "Tarjeta de música", "Music card");
        t("user", "Usuario", "User");
        t("host", "Host", "Host");
        t("lang", "Idioma", "Language");
        t("on", "Sí", "On");
        t("off", "No", "Off");
        t("mode.terminal", "Terminal", "Terminal");
        t("mode.vscode", "Editor (VS Code)", "Editor (VS Code)");
        t("mode.music", "Visualizador de música", "Music visualizer");
        t("mode.chat", "Chat con IA", "AI chat");
        t("chat.new", "Nuevo chat", "New chat");
        t("chat.recent", "Recientes", "Recents");
        t("chat.reply", "Responder…", "Reply…");
        t("chat.thinking", "Pensando", "Thinking");
        t("chat.copy", "Copiar", "Copy");
        t("chat.disclaimer", "Simulación offline · sin internet", "Offline simulation · no internet");
        t("mode.messages", "Mensajes", "Messages");
        t("mode.clock", "Reloj minimalista", "Minimal clock");
        t("crt", "Efecto CRT (monitor retro)", "CRT effect (retro monitor)");
        t("messages", "Mis mensajes", "My messages");
        t("messagesHint", "Una frase por línea. También puedes copiar messages.txt a la carpeta de la app.",
                "One phrase per line. You can also copy messages.txt to the app folder.");
        t("msg.default", "Ejemplos", "Examples");
        t("msg.count", "frases", "phrases");
        t("msg.file", "mensajes.txt", "messages.txt");
        t("msg.defaults", "Hola, bienvenido a casa\nHoy es un buen día para crear algo\nRecuerda tomar agua\n"
                + "El café no se va a tomar solo\nTodo bug tiene solución, menos los lunes\n"
                + "Escribe tus frases en Ajustes → Mis mensajes",
                "Hi, welcome home\nToday is a good day to build something\nRemember to drink water\n"
                + "The coffee won't drink itself\nEvery bug has a fix, except Mondays\n"
                + "Write your own phrases in Settings → My messages");
        t("mode.matrix", "Lluvia de código", "Code rain");
        t("mode.htop", "Monitor (htop)", "Monitor (htop)");
        t("mode.random", "Aleatorio (rota cada 10 min)", "Random (rotates every 10 min)");
        t("speed.slow", "Lenta", "Slow");
        t("speed.normal", "Normal", "Normal");
        t("speed.fast", "Rápida", "Fast");
        t("speed.turbo", "Turbo", "Turbo");
        t("font.s", "Pequeña", "Small");
        t("font.m", "Mediana", "Medium");
        t("font.l", "Grande", "Large");
        t("font.xl", "Muy grande", "Extra large");
        t("lang.auto", "Automático (sistema)", "Automatic (system)");
        t("lang.es", "Español", "Spanish");
        t("lang.en", "Inglés", "English");
        t("preview", "▶  Vista previa a pantalla completa", "▶  Full-screen preview");
        t("dream", "Elegir como protector de pantalla", "Set as screensaver");
        t("listener", "Permitir leer la música (notificaciones)", "Allow reading music (notifications)");
        t("reset", "Restablecer ajustes", "Reset settings");
        t("hint", "D-pad: ◀ ▶ cambia el valor · OK edita o activa · Atrás sale",
                "D-pad: ◀ ▶ change value · OK edit or activate · Back exits");
        t("noSettings", "Esta TV esconde ese menú. Usa ADB (ver README):",
                "This TV hides that menu. Use ADB (see README):");
        t("np", "REPRODUCIENDO", "NOW PLAYING");
        t("paused", "EN PAUSA", "PAUSED");
        t("nothing", "Nada reproduciéndose", "Nothing playing");
        t("nothingHint", "Pon música en Spotify, YouTube Music o cualquier app",
                "Play music in Spotify, YouTube Music or any app");
        t("noPerm", "Falta el permiso de notificaciones · ver README → Música",
                "Notification access missing · see README → Music");
        t("uptime", "tv uptime", "tv uptime");
        t("online", "● en línea", "● online");
        t("scenesHint", "Escenas extra: copia .json a", "Extra scenes: copy .json to");
    }

    public static String get(Prefs p, String key) {
        String[] v = T.get(key);
        if (v == null) return key;
        return p.spanish() ? v[0] : v[1];
    }
}
