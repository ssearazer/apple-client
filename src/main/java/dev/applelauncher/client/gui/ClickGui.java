package dev.applelauncher.client.gui;

import dev.applelauncher.client.anim.AnimatedValue;
import dev.applelauncher.client.Branding;
import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.anim.Easing;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.ModuleManager;
import dev.applelauncher.client.module.impl.AppearanceModule;
import dev.applelauncher.client.module.impl.SeasonsModule;
import dev.applelauncher.client.module.setting.BoolSetting;
import dev.applelauncher.client.module.setting.EnumSetting;
import dev.applelauncher.client.module.setting.FloatSetting;
import dev.applelauncher.client.module.setting.IntSetting;
import dev.applelauncher.client.module.setting.KeybindSetting;
import dev.applelauncher.client.module.setting.Setting;
import dev.applelauncher.client.module.setting.TextSetting;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.theme.ThemeManager;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import dev.applelauncher.client.ui.UIRoot;
import dev.applelauncher.client.ui.widget.Button;
import dev.applelauncher.client.ui.widget.Cycler;
import dev.applelauncher.client.ui.widget.KeybindButton;
import dev.applelauncher.client.ui.widget.Label;
import dev.applelauncher.client.ui.widget.ScrollView;
import dev.applelauncher.client.ui.widget.Slider;
import dev.applelauncher.client.ui.widget.Switch;
import dev.applelauncher.client.ui.widget.TextField;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The Apple Client menu: one compact floating window with two tabs.
 *
 * <ul>
 *   <li><b>Mods</b> — category rail + module cards + settings pane.</li>
 *   <li><b>Widgets</b> — the SAME card layout for HUD widgets, plus an
 *   "Edit Layout" button that opens the drag editor.</li>
 * </ul>
 */
public final class ClickGui extends UIRoot {

    private final ModuleManager modules;
    private final dev.applelauncher.client.hud.HudManager hud;
    private final GuiService gui;
    private final AnimatedValue entrance = new AnimatedValue(0f);

    private String activeTab;
    private Category activeCategory; // null = All (Mods tab)
    private Module openModule;
    private String searchQuery = "";

    private ScrollView content;

    private final GuiService.MenuState state;
    private float savedScroll;

    // Bottom-left corner of the window: language switch, season pill + its settings popup.
    private SeasonPill seasonPill;
    private UIComponent seasonPopup;

    // Window geometry, computed in rebuild.
    private float winX;
    private float winY;
    private float winW;
    private float winH;

    private static final float RAIL_W = 104;
    private static final float HEADER_H = 46;
    /** Footer strip inside the window: language switch + season pill live here. */
    private static final float FOOTER_H = 34;
    private static final float CARD_H = 40;

    public ClickGui(Renderer renderer, ThemeManager themes, AnimationEngine animations,
                    ModuleManager modules, dev.applelauncher.client.hud.HudManager hud,
                    GuiService gui, GuiService.MenuState state) {
        super("Apple Client Menu", renderer, themes, animations);
        this.modules = modules;
        this.hud = hud;
        this.gui = gui;
        this.state = state;
        this.activeTab = state.tab;
        this.searchQuery = state.search == null ? "" : state.search;
        this.savedScroll = state.scroll;
        if (state.category != null) {
            for (Category c : Category.values()) {
                if (c.name().equals(state.category)) {
                    this.activeCategory = c;
                }
            }
        }
        if (state.openModuleId != null) {
            this.openModule = modules.byId(state.openModuleId).orElse(null);
        }
        entrance.animateTo(1f, 0.28f, Easing.CUBIC_OUT);
    }

    @Override
    public void close() {
        gui.saveNow();
        super.close();
    }

    /** Called on any exit from this screen (Esc, hotkey, HUD editor): remember where we were. */
    @Override
    public void removed() {
        saveState();
        super.removed();
    }

    private void saveState() {
        state.tab = activeTab;
        state.category = activeCategory == null ? null : activeCategory.name();
        state.openModuleId = openModule == null ? null : openModule.id();
        state.search = searchQuery;
        state.scroll = content == null ? savedScroll : content.offset();
    }

    private boolean hasRail() {
        return TabBar.TAB_MODS.equals(activeTab);
    }

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        entrance.update(lastDt);
        float in = entrance.get();
        // Dim wash over the (already blurred) game.
        ctx.renderer().rect(draw, 0, 0, width, height,
                ctx.theme().color("surface.base").fade(0.45f * in));

        // Window chrome behind the components.
        // shadow-pop, then the glass window (translucent page colour), then the hairline.
        ctx.renderer().shadow(draw, winX, winY + 6, winW, winH, 10f, 18,
                ctx.theme().color("shadow").fade(in));
        ctx.renderer().roundedRect(draw, winX, winY, winW, winH, 10f,
                ctx.theme().color("surface.glass").lerp(ctx.theme().color("surface.base"), 0.5f).fade(in));
        ctx.renderer().roundedOutline(draw, winX, winY, winW, winH, 10f, 1f,
                ctx.theme().color("surface.stroke").fade(in));
        // Header separator; rail separator only on the Mods tab.
        ctx.renderer().rect(draw, winX + 1, winY + HEADER_H, winW - 2, 1,
                ctx.theme().color("surface.stroke").fade(0.7f * in));
        // Footer separator (bottom-left corner controls sit below it).
        ctx.renderer().rect(draw, winX + 1, winY + winH - FOOTER_H, winW - 2, 1,
                ctx.theme().color("surface.stroke").fade(0.7f * in));
        if (hasRail()) {
            ctx.renderer().rect(draw, winX + RAIL_W, winY + HEADER_H + 1, 1,
                    winH - HEADER_H - FOOTER_H - 1, ctx.theme().color("surface.stroke").fade(0.5f * in));
        }
    }

    @Override
    protected void rebuild(int width, int height) {
        if (content != null) {
            savedScroll = content.offset(); // keep scroll across resize
        }
        root().clearChildren();
        seasonPill = null;
        seasonPopup = null;

        // Compact floating window — content, not takeover.
        winW = Math.min(560, width - 80);
        winH = Math.min(360, height - 70);
        winX = (width - winW) / 2f;
        winY = (height - winH) / 2f;

        // --- header ------------------------------------------------------
        UIComponent brand = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                ctx.renderer().texture(draw, Branding.LOGO, x, y + 1, 18, 18,
                        ctx.theme().color("text.primary"));
                float bw = ctx.renderer().brand(draw, Branding.WORD_1, x + 23, y + 4, 11f,
                        ctx.theme().color("text.primary"));
                ctx.renderer().brand(draw, Branding.WORD_2, x + 23 + bw + 3, y + 4, 11f,
                        ctx.theme().color("text.primary").fade(0.72f));
            }
        };
        brand.setBounds(winX + 14, winY + 13, 130, 20);
        root().addChild(brand);

        TabBar tabs = new TabBar(activeTab, tab -> {
            activeTab = tab;
            openModule = null;
            searchQuery = "";
            content = null; // fresh scroll on tab switch
            savedScroll = 0f;
            rebuild(ClickGui.this.width, ClickGui.this.height);
        });
        // Between brand and search; centered in the remaining space.
        tabs.setBounds(winX + (winW - TabBar.W) / 2f + 10, winY + (HEADER_H - TabBar.H) / 2f,
                TabBar.W, TabBar.H);
        root().addChild(tabs);

        {
            // Tabs end at winW/2 + 88; the search box takes whatever room is left.
            float searchW = Math.min(110, winW / 2f - 110);
            if (searchW >= 50) {
                TextField search = new TextField("Search...", q -> {
                    searchQuery = q;
                    openModule = null;
                    refresh();
                });
                search.setBounds(winX + winW - 16 - searchW, winY + (HEADER_H - 22) / 2f, searchW, 22);
                search.setText(searchQuery);
                root().addChild(search);
            }
        }

        // --- rail (Mods tab only) ---------------------------------------
        if (hasRail()) {
            buildRail();
        }

        // --- content ----------------------------------------------------
        float contentX = hasRail() ? winX + RAIL_W + 12 : winX + 14;
        content = new ScrollView();
        content.setBounds(contentX, winY + HEADER_H + 12,
                winX + winW - contentX - 12, winH - HEADER_H - FOOTER_H - 20);
        root().addChild(content);
        refresh();
        content.restoreOffset(savedScroll);
        savedScroll = 0f;

        buildCornerControls(width, height);
    }

    // --- bottom-left corner: language + season ----------------------------

    private void buildCornerControls(int width, int height) {
        // Bottom-left corner of the menu window (always on screen, unlike the screen edge).
        float cy = winY + winH - FOOTER_H + (FOOTER_H - LangSwitch.H) / 2f + 0.5f;
        float cx = winX + 12;

        if (modules.byId("appearance").orElse(null) instanceof AppearanceModule appearance) {
            LangSwitch lang = new LangSwitch(appearance);
            lang.setBounds(cx, cy, LangSwitch.W, LangSwitch.H);
            root().addChild(lang);
            cx += LangSwitch.W + 6;
        }
        if (modules.byId("seasons").orElse(null) instanceof SeasonsModule seasons) {
            seasonPill = new SeasonPill(seasons, this::toggleSeasonPopup);
            seasonPill.setBounds(cx, cy, SeasonPill.W, SeasonPill.H);
            root().addChild(seasonPill);
        }
    }

    private void toggleSeasonPopup() {
        if (seasonPopup != null) {
            closeSeasonPopup();
        } else {
            openSeasonPopup();
        }
    }

    private void closeSeasonPopup() {
        if (seasonPopup != null) {
            root().removeChild(seasonPopup);
            seasonPopup = null;
        }
    }

    /** Right click on the season pill: the extra season settings in a small popup above it. */
    private void openSeasonPopup() {
        if (seasonPill == null || !(modules.byId("seasons").orElse(null) instanceof SeasonsModule seasons)) {
            return;
        }
        final float pw = 220;
        final float ph = 118;
        final float px = seasonPill.x();
        final float py = Math.max(4, seasonPill.y() - ph - 6);

        UIComponent panel = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                ctx.renderer().shadow(draw, x, y + 4, width, height, 8f, 14,
                        ctx.theme().color("shadow"));
                ctx.renderer().roundedRect(draw, x, y, width, height, 8f,
                        ctx.theme().color("surface.raised"));
                ctx.renderer().roundedOutline(draw, x, y, width, height, 8f, 1f,
                        ctx.theme().color("surface.stroke"));
                ctx.renderer().text(draw, "Seasons", x + 12, y + 9,
                        ctx.theme().color("text.secondary"));
            }

            // Swallow clicks inside the popup so they never reach the window behind it.
            @Override
            protected boolean onMouseDown(UIContext ctx, double mx, double my, int button) {
                return true;
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                return true;
            }
        };
        panel.setBounds(px, py, pw, ph);

        float rowY = py + 28;
        var intensity = seasons.intensitySetting();
        Label intensityLabel = new Label("Intensity");
        intensityLabel.setBounds(px + 12, rowY, 100, 20);
        panel.addChild(intensityLabel);
        Slider slider = new Slider(intensity.min(), intensity.max(), 1, "",
                () -> (float) intensity.get(), v -> intensity.set(Math.round(v)));
        slider.setBounds(px + pw - 12 - 92, rowY, 92, 20);
        panel.addChild(slider);
        rowY += 28;

        var menuFx = seasons.menuEffectsSetting();
        Label menuLabel = new Label("Menu effects");
        menuLabel.setBounds(px + 12, rowY, 140, 20);
        panel.addChild(menuLabel);
        Switch menuSwitch = new Switch(menuFx::get, menuFx::set);
        menuSwitch.setBounds(px + pw - 12 - 28, rowY + 3, 28, 14);
        panel.addChild(menuSwitch);
        rowY += 28;

        var matchTheme = seasons.matchThemeSetting();
        Label themeLabel = new Label("Match theme");
        themeLabel.setBounds(px + 12, rowY, 140, 20);
        panel.addChild(themeLabel);
        Switch themeSwitch = new Switch(matchTheme::get, matchTheme::set);
        themeSwitch.setBounds(px + pw - 12 - 28, rowY + 3, 28, 14);
        panel.addChild(themeSwitch);

        root().addChild(panel); // added last = drawn on top, gets clicks first
        seasonPopup = panel;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        // A click anywhere outside the popup (and its pill) closes it.
        if (seasonPopup != null && !seasonPopup.contains(click.x(), click.y())
                && !(seasonPill != null && seasonPill.contains(click.x(), click.y()))) {
            closeSeasonPopup();
        }
        return super.mouseClicked(click, doubled);
    }

    private void buildRail() {
        float itemY = winY + HEADER_H + 12;
        for (int i = -1; i < Category.values().length; i++) {
            final Category cat = i < 0 ? null : Category.values()[i];
            if (cat == Category.HUD) {
                continue; // widgets live in their own tab now
            }
            final String label = cat == null ? "All" : cat.displayName();
            UIComponent item = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    boolean isActive = activeCategory == cat && searchQuery.isEmpty();
                    if (isActive) {
                        ctx.renderer().roundedRect(draw, x, y, width, height, 5f,
                                ctx.theme().color("accent.soft"));
                    } else if (hover.get() > 0.01f) {
                        ctx.renderer().roundedRect(draw, x, y, width, height, 5f,
                                ctx.theme().color("surface.overlay").fade(hover.get()));
                    }
                    Color text = isActive ? ctx.theme().color("text.primary")
                            : ctx.theme().color("text.secondary")
                            .lerp(ctx.theme().color("text.primary"), hover.get());
                    ctx.renderer().text(draw, label, x + 10,
                            y + (height - ctx.renderer().textHeight()) / 2f, text);
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    activeCategory = cat;
                    openModule = null;
                    searchQuery = "";
                    content = null; // fresh scroll on category switch
                    savedScroll = 0f;
                    rebuild(ClickGui.this.width, ClickGui.this.height);
                    return true;
                }
            };
            item.setBounds(winX + 10, itemY, RAIL_W - 20, 22);
            root().addChild(item);
            itemY += 25;
        }
    }

    private void refresh() {
        if (content == null) {
            return; // rebuild() not finished yet
        }
        content.clearChildren();
        if (openModule != null) {
            buildSettings();
        } else if (TabBar.TAB_WIDGETS.equals(activeTab)) {
            buildWidgetCards();
        } else {
            buildModuleCards();
        }
    }

    // --- shared card builder ---------------------------------------------

    private interface Toggleable {
        String cardName();

        String cardDescription();

        boolean isOn();

        void setOn(boolean on);

        float glow();

        Module settingsModule(); // null = no settings
    }

    private void buildCardGrid(List<Toggleable> shown, float startY) {
        float areaW = content.width() - 6;
        int cols = areaW > 330 ? 2 : 1;
        float gap = 8;
        float cardW = (areaW - gap * (cols - 1)) / cols;
        float baseX = content.x();

        for (int i = 0; i < shown.size(); i++) {
            final Toggleable entry = shown.get(i);
            float cx = baseX + (i % cols) * (cardW + gap);
            float cy = startY + (float) (i / cols) * (CARD_H + gap);

            UIComponent card = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    float on = entry.glow();
                    Color bg = ctx.theme().color("surface.raised")
                            .lerp(ctx.theme().color("surface.overlay"), Math.max(hover.get(), 0.6f * on));
                    ctx.renderer().roundedRect(draw, x, y, width, height, 6f, bg);
                    ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f,
                            ctx.theme().color("surface.stroke")
                                    .lerp(ctx.theme().color("accent.primary"), 0.5f * on));
                    ctx.renderer().text(draw, entry.cardName(), x + 11, y + 8,
                            ctx.theme().color("text.primary"));
                    ctx.renderer().text(draw, entry.cardDescription(), x + 11, y + 21,
                            ctx.theme().color("text.secondary"));
                    if (entry.settingsModule() != null && !entry.settingsModule().settings().isEmpty()) {
                        Color dot = ctx.theme().color("text.disabled")
                                .lerp(ctx.theme().color("accent.primary"), hover.get());
                        float dy = y + height / 2f - 1;
                        for (int d = 0; d < 3; d++) {
                            ctx.renderer().rect(draw, x + width - 52 + d * 5, dy, 2, 2, dot);
                        }
                    }
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    Module settings = entry.settingsModule();
                    boolean hasSettings = settings != null && !settings.settings().isEmpty();
                    boolean inSettings = hasSettings && mx > x + width - 62 && mx < x + width - 40;
                    if ((button == 1 || inSettings) && hasSettings) {
                        openModule = settings;
                        refresh();
                    } else if (button == 0) {
                        entry.setOn(!entry.isOn());
                    }
                    return true;
                }
            };
            card.setBounds(cx, cy, cardW, CARD_H);
            content.addChild(card);

            Switch toggle = new Switch(entry::isOn, entry::setOn);
            toggle.setBounds(cx + cardW - 36, cy + (CARD_H - 14) / 2f, 28, 14);
            content.addChild(toggle);
        }
        int rows = (shown.size() + cols - 1) / cols;
        content.setContentHeight(startY - content.y() + rows * (CARD_H + gap));
    }

    private void emptyLabel(String message) {
        Label empty = new Label(message).color("text.disabled");
        empty.setBounds(content.x(), content.y() + 6, content.width() - 6, 18);
        content.addChild(empty);
        content.setContentHeight(36);
    }

    // --- Mods tab --------------------------------------------------------

    private void buildModuleCards() {
        List<Module> mods = modules.all().stream()
                .filter(m -> m.category() != Category.HUD)
                .filter(m -> matchesSearch(m.displayName(), m.description()))
                .filter(m -> searchQuery.isEmpty()
                        ? (activeCategory == null || m.category() == activeCategory) : true)
                .toList();
        if (mods.isEmpty()) {
            emptyLabel(searchQuery.isEmpty() ? "Nothing here yet." : "No matches.");
            return;
        }
        buildCardGrid(mods.stream().<Toggleable>map(m -> new Toggleable() {
            public String cardName() {
                return m.displayName();
            }

            public String cardDescription() {
                return m.description();
            }

            public boolean isOn() {
                return m.isEnabled();
            }

            public void setOn(boolean on) {
                m.setEnabled(on);
            }

            public float glow() {
                return m.activation().get();
            }

            public Module settingsModule() {
                return m;
            }
        }).toList(), content.y());
    }

    // --- Widgets tab -----------------------------------------------------

    private void buildWidgetCards() {
        // "Edit Layout" action card pinned at the top.
        Button edit = new Button("Edit Layout", () ->
                gui.openHudEditor(MinecraftClient.getInstance())).accent();
        edit.setBounds(content.x(), content.y(), content.width() - 6, 24);
        content.addChild(edit);

        List<dev.applelauncher.client.hud.HudWidget> widgets = hud.all().stream()
                .filter(w -> matchesSearch(w.displayName(), ""))
                .toList();
        if (widgets.isEmpty()) {
            emptyLabel("No matches.");
            return;
        }
        buildCardGrid(widgets.stream().<Toggleable>map(w -> new Toggleable() {
            public String cardName() {
                return w.displayName();
            }

            public String cardDescription() {
                return w.isEnabled() ? "Visible on your HUD" : "Hidden";
            }

            public boolean isOn() {
                return w.isEnabled();
            }

            public void setOn(boolean on) {
                w.setEnabled(on);
            }

            public float glow() {
                return w.isEnabled() ? 1f : 0f;
            }

            public Module settingsModule() {
                return null;
            }
        }).toList(), content.y() + 32);
    }

    private boolean matchesSearch(String name, String description) {
        if (searchQuery.isEmpty()) {
            return true;
        }
        String q = searchQuery.toLowerCase(Locale.ROOT).trim();
        return name.toLowerCase(Locale.ROOT).contains(q)
                || description.toLowerCase(Locale.ROOT).contains(q);
    }

    // --- settings pane ---------------------------------------------------

    private void buildSettings() {
        Module mod = openModule;
        float baseX = content.x();
        float areaW = content.width() - 6;
        float rowY = content.y();

        UIComponent back = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                Color c = ctx.theme().color("text.secondary")
                        .lerp(ctx.theme().color("accent.primary"), hover.get());
                ctx.renderer().text(draw, "<  " + mod.displayName(), x, y + 3, c);
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                openModule = null;
                refresh();
                return true;
            }
        };
        back.setBounds(baseX, rowY, 180, 18);
        content.addChild(back);
        rowY += 28;

        // Toggle keybind — every module has one.
        Label bindLabel = new Label("Toggle Bind");
        bindLabel.setBounds(baseX, rowY, areaW / 2f, 20);
        content.addChild(bindLabel);
        KeybindButton bindButton = new KeybindButton(mod.keybind());
        bindButton.setBounds(baseX + areaW - 150, rowY, 150, 20);
        content.addChild(bindButton);
        rowY += 28;

        for (Setting<?> setting : mod.settings()) {
            if (!setting.isVisible()) {
                continue;
            }
            Label label = new Label(setting.settingName());
            label.setBounds(baseX, rowY, areaW / 2f, 20);
            content.addChild(label);

            float ctrlW = 150;
            float ctrlX = baseX + areaW - ctrlW;
            if (setting instanceof BoolSetting bool) {
                Switch sw = new Switch(bool::get, bool::set);
                sw.setBounds(baseX + areaW - 32, rowY + 3, 28, 14);
                content.addChild(sw);
            } else if (setting instanceof FloatSetting f) {
                Slider slider = new Slider(f.min(), f.max(), f.step(), "", f::get, f::set);
                slider.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(slider);
            } else if (setting instanceof IntSetting i) {
                Slider slider = new Slider(i.min(), i.max(), 1, "",
                        () -> (float) i.get(), v -> i.set(Math.round(v)));
                slider.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(slider);
            } else if (setting instanceof EnumSetting<?> e) {
                List<String> names = Arrays.stream(e.options()).map(Enum::name).toList();
                Cycler cycler = new Cycler(names, () -> e.get().name(), name -> setEnum(e, name));
                cycler.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(cycler);
            } else if (setting instanceof TextSetting t) {
                TextField field = new TextField("", t::set);
                field.setText(t.get());
                field.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(field);
            } else if (setting instanceof KeybindSetting k) {
                KeybindButton kb = new KeybindButton(k);
                kb.setBounds(ctrlX, rowY, ctrlW, 20);
                content.addChild(kb);
            } else if (setting instanceof dev.applelauncher.client.module.setting.ColorSetting c) {
                // Preset swatch row: click a swatch to pick that color.
                Color[] presets = {
                        Color.rgb(255, 255, 255), Color.hex("#FFD60A"), Color.hex("#30D158"),
                        Color.hex("#0A84FF"), Color.hex("#FF453A"), Color.hex("#BF5AF2"),
                };
                float sw = 18;
                float sx = ctrlX + ctrlW - presets.length * (sw + 4) + 4;
                for (Color preset : presets) {
                    final Color pc = preset;
                    UIComponent swatch = new UIComponent() {
                        @Override
                        protected void renderSelf(UIContext ctx, DrawContext draw) {
                            ctx.renderer().roundedRect(draw, x, y, width, height, 4f, pc);
                            boolean selected = c.get().argb() == pc.argb();
                            if (selected || hover.get() > 0.01f) {
                                ctx.renderer().roundedOutline(draw, x - 1.5f, y - 1.5f,
                                        width + 3, height + 3, 5f, 1.2f,
                                        selected ? ctx.theme().color("accent.primary")
                                                : ctx.theme().color("text.secondary").fade(hover.get()));
                            }
                        }

                        @Override
                        protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                            c.set(pc);
                            return true;
                        }
                    };
                    swatch.setBounds(sx, rowY + 1, sw, sw);
                    content.addChild(swatch);
                    sx += sw + 4;
                }
            }
            rowY += 28;
        }
        content.setContentHeight(56 + (int) mod.settings().stream().filter(Setting::isVisible).count() * 28);
    }

    private static <E extends Enum<E>> void setEnum(EnumSetting<E> setting, String name) {
        setting.set(Enum.valueOf(setting.get().getDeclaringClass(), name));
    }
}
