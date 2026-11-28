package dev.applelauncher.client.theme;

/** Extra colour themes: four seasons plus a few extras. All use real accent colours. */
public final class Themes {

    private Themes() {
    }

    private static Theme make(String id, String name, boolean dark,
                              String base, String sidebar, String raised, String overlay,
                              String stroke, String glass,
                              String text, String textSecondary, String textDisabled,
                              String accent, String accentSoft, String accentContrast) {
        Theme t = new Theme(id, name, dark)
                .set("surface.base", Color.hex(base))
                .set("surface.sidebar", Color.hex(sidebar))
                .set("surface.raised", Color.hex(raised))
                .set("surface.overlay", Color.hex(overlay))
                .set("surface.stroke", Color.hex(stroke))
                .set("surface.glass", Color.hex(glass))
                .set("text.primary", Color.hex(text))
                .set("text.secondary", Color.hex(textSecondary))
                .set("text.disabled", Color.hex(textDisabled))
                .set("accent.primary", Color.hex(accent))
                .set("accent.soft", Color.hex(accentSoft))
                .set("accent.contrast", Color.hex(accentContrast));
        if (dark) {
            t.set("state.success", Color.hex("#30D158"))
                    .set("state.warning", Color.hex("#FFD60A"))
                    .set("state.danger", Color.hex("#FF453A"))
                    .set("shadow", Color.rgba(0, 0, 0, 150));
        } else {
            t.set("state.success", Color.hex("#248A3D"))
                    .set("state.warning", Color.hex("#B25000"))
                    .set("state.danger", Color.hex("#D70015"))
                    .set("shadow", Color.rgba(0, 0, 0, 46));
        }
        return t;
    }

    public static Theme winter() {
        return make("winter", "Winter", true,
                "#0A1220", "#0D1727", "#121D30", "#1A2740", "#243553", "#C7121D30",
                "#F2F7FF", "#8FA6C4", "#55677F", "#7CC4FF", "#1B3350", "#06101C");
    }

    public static Theme spring() {
        return make("spring", "Spring", false,
                "#FFF8FA", "#FDEFF3", "#FFF1F5", "#FBE4EB", "#F3CFDA", "#B8FFF8FA",
                "#3A2230", "#8A6676", "#BFA3AE", "#E8628F", "#FADCE6", "#FFFFFF");
    }

    public static Theme summer() {
        return make("summer", "Summer", false,
                "#FFFDF3", "#FFF6D9", "#FFF9E6", "#FFEFB8", "#F5E1A0", "#B8FFFDF3",
                "#2B2410", "#7A6A30", "#BDB07A", "#F59E0B", "#FFE9A8", "#2B1A00");
    }

    public static Theme autumn() {
        return make("autumn", "Autumn", true,
                "#140D08", "#1A110B", "#20150D", "#2C1D12", "#3B281A", "#C720150D",
                "#FFF1E4", "#B39580", "#6E5646", "#FF8A2B", "#3A2312", "#1A0E05");
    }

    public static Theme midnight() {
        return make("midnight", "Midnight", true,
                "#070816", "#0A0B1E", "#0F1128", "#171A38", "#23284D", "#C70F1128",
                "#EEF0FF", "#8B90C0", "#555A85", "#7C83FF", "#1D2150", "#070816");
    }

    public static Theme ocean() {
        return make("ocean", "Ocean", true,
                "#06151A", "#08191F", "#0C2229", "#12303A", "#1B4350", "#C70C2229",
                "#E8FBFF", "#7FB2BF", "#4B7782", "#2DD4BF", "#12414A", "#04201C");
    }

    public static Theme sunset() {
        return make("sunset", "Sunset", true,
                "#170A12", "#1D0D16", "#25101C", "#331828", "#4A2338", "#C725101C",
                "#FFF0F4", "#C79AAB", "#7D5A68", "#FF5E7E", "#44182A", "#1A060B");
    }

    public static Theme forest() {
        return make("forest", "Forest", true,
                "#08130C", "#0A1810", "#0F2015", "#172E1F", "#214030", "#C70F2015",
                "#EAFBEF", "#86B596", "#4E7259", "#4ADE80", "#163D26", "#04170C");
    }

    public static Theme lavender() {
        return make("lavender", "Lavender", false,
                "#FBF9FF", "#F3EFFC", "#F7F3FE", "#ECE5FA", "#DDD2F3", "#B8FBF9FF",
                "#241B38", "#7A6C99", "#B4A9CC", "#8B5CF6", "#E6DCFB", "#FFFFFF");
    }
}
