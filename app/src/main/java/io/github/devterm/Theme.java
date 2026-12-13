package io.github.devterm;

/** A colour palette. Every mode draws only with these colours, so a new theme is one constructor call. */
public final class Theme {
    public final String id, name;
    public final int bg, win, bar, border, sidebar, txt, bright, dim, key, str, fn, cmt, num, ok, warn, err, acc;

    private Theme(String id, String name, int bg, int win, int bar, int border, int sidebar, int txt, int bright,
                  int dim, int key, int str, int fn, int cmt, int num, int ok, int warn, int err, int acc) {
        this.id = id; this.name = name; this.bg = bg; this.win = win; this.bar = bar; this.border = border;
        this.sidebar = sidebar; this.txt = txt; this.bright = bright; this.dim = dim; this.key = key; this.str = str;
        this.fn = fn; this.cmt = cmt; this.num = num; this.ok = ok; this.warn = warn; this.err = err; this.acc = acc;
    }

    public static Theme get(String id) {
        switch (id) {
            case "dracula": return new Theme("dracula", "Dracula",
                    0xFF191A21, 0xFF282A36, 0xFF21222C, 0xFF44475A, 0xFF21222C, 0xFFF8F8F2, 0xFFFFFFFF,
                    0xFF6272A4, 0xFFFF79C6, 0xFFF1FA8C, 0xFF50FA7B, 0xFF6272A4, 0xFFBD93F9,
                    0xFF50FA7B, 0xFFFFB86C, 0xFFFF5555, 0xFFBD93F9);
            case "monokai": return new Theme("monokai", "Monokai",
                    0xFF161613, 0xFF272822, 0xFF1E1F1C, 0xFF3E3D32, 0xFF1E1F1C, 0xFFF8F8F2, 0xFFFFFFFF,
                    0xFF75715E, 0xFFF92672, 0xFFE6DB74, 0xFFA6E22E, 0xFF75715E, 0xFFAE81FF,
                    0xFFA6E22E, 0xFFFD971F, 0xFFF92672, 0xFF66D9EF);
            case "nord": return new Theme("nord", "Nord",
                    0xFF20242C, 0xFF2E3440, 0xFF292E39, 0xFF434C5E, 0xFF292E39, 0xFFD8DEE9, 0xFFECEFF4,
                    0xFF616E88, 0xFF81A1C1, 0xFFA3BE8C, 0xFF88C0D0, 0xFF616E88, 0xFFB48EAD,
                    0xFFA3BE8C, 0xFFEBCB8B, 0xFFBF616A, 0xFF88C0D0);
            case "ember": return new Theme("ember", "Ember",
                    0xFF1F1E1D, 0xFF262624, 0xFF30302E, 0xFF3E3D39, 0xFF1A1918, 0xFFE8E6DC, 0xFFFAF9F5,
                    0xFF9C9A92, 0xFFD97757, 0xFFB5C99A, 0xFFE5B170, 0xFF7A776F, 0xFFC4A3D9,
                    0xFF8FB573, 0xFFE3B341, 0xFFE5735E, 0xFFD97757);
            case "phosphor": return new Theme("phosphor", "Phosphor",
                    0xFF020A04, 0xFF04120A, 0xFF071A0E, 0xFF0F3A1C, 0xFF030D06, 0xFF33FF66, 0xFFB6FFC8,
                    0xFF1E8A3C, 0xFF7CFF9B, 0xFF5CE07A, 0xFFA8FFBE, 0xFF1B6E33, 0xFF8CFFA8,
                    0xFF33FF66, 0xFFC8FF5C, 0xFFFF6B5C, 0xFF33FF66);
            case "amber": return new Theme("amber", "Amber",
                    0xFF0A0600, 0xFF140C02, 0xFF1C1104, 0xFF4A2E08, 0xFF0E0801, 0xFFFFB000, 0xFFFFD98A,
                    0xFF9A6A10, 0xFFFFC94D, 0xFFFFA733, 0xFFFFE0A3, 0xFF7A5410, 0xFFFFCC66,
                    0xFFFFC94D, 0xFFFF8A1F, 0xFFFF5A3C, 0xFFFFB000);
            case "cmd": return new Theme("cmd", "CMD",
                    0xFF000000, 0xFF0A0A0A, 0xFF141414, 0xFF1F1F1F, 0xFF0F0F0F, 0xFFCCCCCC, 0xFFFFFFFF,
                    0xFF6A6A6A, 0xFFFF7B72, 0xFFA5D6FF, 0xFFD2A8FF, 0xFF5C6370, 0xFF79C0FF,
                    0xFF3FB950, 0xFFE3B341, 0xFFFF5F56, 0xFF58A6FF);
            default: return new Theme("github", "GitHub Dark",
                    0xFF010409, 0xFF0D1117, 0xFF161B22, 0xFF30363D, 0xFF010409, 0xFFC9D1D9, 0xFFF0F6FC,
                    0xFF8B949E, 0xFFFF7B72, 0xFFA5D6FF, 0xFFD2A8FF, 0xFF6E7681, 0xFF79C0FF,
                    0xFF3FB950, 0xFFD29922, 0xFFF85149, 0xFF58A6FF);
        }
    }

    /** Same colour with a new alpha (0..255). */
    public static int alpha(int color, int a) { return (color & 0x00FFFFFF) | (a << 24); }

    /** Linear blend of two colours, t in 0..1. */
    public static int mix(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return 0xFF000000 | ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }
}
