package de.zyk1or.tweaks;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Nyki0r-inspired Minecraft pixel frame combined with the compact John's Tweaks settings layout. */
public final class ZykScreen extends Screen {
    private static final String[] TABS = {"D-Tap", "Allgemein", "Design", "Farben", "Über"};
    private String tab = "D-Tap";
    private boolean listeningHotkey;
    private boolean listeningMenuKey;

    public ZykScreen() {
        super(Text.literal("Zyk1or Tweaks"));
    }

    @Override
    protected void init() {
        clearChildren();
        int panelX = width / 2 - 270;
        int panelY = height / 2 - 165;
        int sideX = panelX + 16;
        int sideY = panelY + 68;

        for (int i = 0; i < TABS.length; i++) {
            String selected = TABS[i];
            addDrawableChild(ButtonWidget.builder(
                    Text.literal((tab.equals(selected) ? "◆  " : "   ") + selected),
                    button -> { tab = selected; init(); }
            ).dimensions(sideX, sideY + i * 31, 112, 25).build());
        }

        int x = panelX + 145;
        int y = panelY + 70;
        int w = 380;
        switch (tab) {
            case "D-Tap" -> {
                addButton("Hotkey: " + (listeningHotkey ? "Taste drücken ..." : keyName(ZykConfig.hotkey)), x, y, w,
                        () -> { listeningHotkey = true; init(); });
                addButton("Speed: " + String.format(java.util.Locale.ROOT, "%.2fx", ZykConfig.speed) + "  (klicken zum Ändern)", x, y + 29, w, () -> {
                    ZykConfig.speed = ZykConfig.speed >= 2.0f ? 0.5f : Math.round((ZykConfig.speed + 0.25f) * 100f) / 100f;
                    ZykConfig.save(); init();
                });
                addButton("Auto Obsidian: " + onOff(ZykConfig.autoObsidian), x, y + 58, w, () -> {
                    ZykConfig.autoObsidian = !ZykConfig.autoObsidian; ZykConfig.save(); init();
                });
                addButton("Auto Crystal: " + onOff(ZykConfig.autoCrystal), x, y + 87, w, () -> {
                    ZykConfig.autoCrystal = !ZykConfig.autoCrystal; ZykConfig.save(); init();
                });
                addButton("Zweiter Kristall: " + onOff(ZykConfig.secondCrystal), x, y + 116, w, () -> {
                    ZykConfig.secondCrystal = !ZykConfig.secondCrystal; ZykConfig.save(); init();
                });
                addButton("Delay nach Obsidian: " + ZykConfig.firstCrystalDelay + " Tick(s)", x, y + 145, w, () -> {
                    ZykConfig.firstCrystalDelay = ZykConfig.firstCrystalDelay >= 5 ? 1 : ZykConfig.firstCrystalDelay + 1;
                    ZykConfig.save(); init();
                });
                addButton("Abstand zwischen Kristallen: " + ZykConfig.secondCrystalDelay + " Tick(s)", x, y + 174, w, () -> {
                    ZykConfig.secondCrystalDelay = ZykConfig.secondCrystalDelay >= 12 ? 1 : ZykConfig.secondCrystalDelay + 1;
                    ZykConfig.save(); init();
                });
            }
            case "Allgemein" -> {
                addButton("Mod aktiviert: " + onOff(ZykConfig.enabled), x, y, w, () -> {
                    ZykConfig.enabled = !ZykConfig.enabled; ZykConfig.save(); init();
                });
                addButton("Menü-Hotkey: " + (listeningMenuKey ? "Taste drücken ..." : keyName(ZykConfig.menuKey)), x, y + 29, w,
                        () -> { listeningMenuKey = true; init(); });
                addButton("Server-Antwort abwarten: " + ZykConfig.serverRetryTicks + " Ticks", x, y + 58, w, () -> {
                    ZykConfig.serverRetryTicks = ZykConfig.serverRetryTicks >= 30 ? 3 : ZykConfig.serverRetryTicks + 3;
                    ZykConfig.save(); init();
                });
                addButton("Alle Einstellungen zurücksetzen", x, y + 87, w, () -> {
                    ZykConfig.resetAll(); ZykConfig.save(); init();
                });
            }
            case "Design" -> {
                addButton("Akzentfarbe: " + hex(ZykConfig.accent), x, y, w, () -> {
                    ZykConfig.accent = ZykConfig.nextColor(ZykConfig.accent); ZykConfig.save(); init();
                });
                addButton("Highlight: " + hex(ZykConfig.highlight), x, y + 29, w, () -> {
                    ZykConfig.highlight = ZykConfig.nextColor(ZykConfig.highlight); ZykConfig.save(); init();
                });
                addButton("Rahmenfarbe: " + hex(ZykConfig.border), x, y + 58, w, () -> {
                    ZykConfig.border = ZykConfig.nextColor(ZykConfig.border); ZykConfig.save(); init();
                });
            }
            case "Farben" -> {
                addButton("Akzentfarbe ändern  •  " + hex(ZykConfig.accent), x, y, w, () -> {
                    ZykConfig.accent = ZykConfig.nextColor(ZykConfig.accent); ZykConfig.save(); init();
                });
                addButton("Hintergrund ändern  •  " + hex(ZykConfig.background), x, y + 29, w, () -> {
                    ZykConfig.background = ZykConfig.nextColor(ZykConfig.background); ZykConfig.save(); init();
                });
                addButton("Rahmen ändern  •  " + hex(ZykConfig.border), x, y + 58, w, () -> {
                    ZykConfig.border = ZykConfig.nextColor(ZykConfig.border); ZykConfig.save(); init();
                });
                addButton("Textfarbe ändern  •  " + hex(ZykConfig.text), x, y + 87, w, () -> {
                    ZykConfig.text = ZykConfig.nextColor(ZykConfig.text); ZykConfig.save(); init();
                });
                addButton("Highlight ändern  •  " + hex(ZykConfig.highlight), x, y + 116, w, () -> {
                    ZykConfig.highlight = ZykConfig.nextColor(ZykConfig.highlight); ZykConfig.save(); init();
                });
                addButton("Standard-Lila wiederherstellen", x, y + 145, w, () -> {
                    ZykConfig.resetColors(); ZykConfig.save(); init();
                });
            }
            default -> {
                addButton("Zyk1or Tweaks  v1.0.0", x, y, w, () -> {});
                addButton("Minecraft Java 1.21.11  •  Fabric", x, y + 29, w, () -> {});
                addButton("Client-side PvP utility", x, y + 58, w, () -> {});
                addButton("Menü öffnen: " + keyName(ZykConfig.menuKey), x, y + 87, w, () -> {});
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Schließen"), button -> close())
                .dimensions(panelX + 432, panelY + 287, 92, 23).build());
    }

    private void addButton(String label, int x, int y, int width, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> action.run())
                .dimensions(x, y, width, 24).build());
    }

    private static String onOff(boolean enabled) { return enabled ? "AN" : "AUS"; }
    private static String hex(int color) { return String.format(java.util.Locale.ROOT, "#%06X", color & 0xFFFFFF); }

    private static String keyName(int code) {
        String name = GLFW.glfwGetKeyName(code, 0);
        if (name != null) return name.toUpperCase(java.util.Locale.ROOT);
        if (code == GLFW.GLFW_KEY_RIGHT_SHIFT) return "RIGHT SHIFT";
        if (code == GLFW.GLFW_KEY_LEFT_SHIFT) return "LEFT SHIFT";
        return "Taste " + code;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int code = input.key();
        if (listeningHotkey) {
            if (code != GLFW.GLFW_KEY_ESCAPE && code != GLFW.GLFW_KEY_UNKNOWN) {
                ZykConfig.hotkey = code;
                ZykConfig.save();
            }
            listeningHotkey = false;
            init();
            return true;
        }
        if (listeningMenuKey) {
            if (code != GLFW.GLFW_KEY_ESCAPE && code != GLFW.GLFW_KEY_UNKNOWN) {
                ZykConfig.menuKey = code;
                ZykConfig.save();
            }
            listeningMenuKey = false;
            init();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99050912);
        int x = width / 2 - 270;
        int y = height / 2 - 165;
        int right = x + 540;
        int bottom = y + 330;

        // Outer pixel-style frame and inner panels.
        context.fill(x, y, right, bottom, ZykConfig.background);
        context.fill(x, y, right, y + 2, ZykConfig.accent);
        context.fill(x, y, x + 2, bottom, ZykConfig.accent);
        context.fill(right - 2, y, right, bottom, ZykConfig.accent);
        context.fill(x, bottom - 2, right, bottom, ZykConfig.accent);
        context.fill(x + 5, y + 5, right - 5, y + 6, ZykConfig.border);
        context.fill(x + 5, bottom - 6, right - 5, bottom - 5, ZykConfig.border);
        context.fill(x + 136, y + 55, x + 138, bottom - 18, ZykConfig.border);
        context.fill(x + 12, y + 48, right - 12, y + 49, ZykConfig.border);

        // Small square corner details, matching the blocky Nyki0r framing without excessive glow.
        context.fill(x + 7, y + 7, x + 19, y + 9, ZykConfig.highlight);
        context.fill(x + 7, y + 7, x + 9, y + 19, ZykConfig.highlight);
        context.fill(right - 19, y + 7, right - 7, y + 9, ZykConfig.highlight);
        context.fill(right - 9, y + 7, right - 7, y + 19, ZykConfig.highlight);
        context.fill(x + 7, bottom - 9, x + 19, bottom - 7, ZykConfig.highlight);
        context.fill(x + 7, bottom - 19, x + 9, bottom - 7, ZykConfig.highlight);
        context.fill(right - 19, bottom - 9, right - 7, bottom - 7, ZykConfig.highlight);
        context.fill(right - 9, bottom - 19, right - 7, bottom - 7, ZykConfig.highlight);

        context.drawCenteredTextWithShadow(textRenderer, "Zyk1or Tweaks", width / 2, y + 15, ZykConfig.text);
        context.drawCenteredTextWithShadow(textRenderer, "D-Tap Mod  •  Settings", width / 2, y + 32, ZykConfig.highlight);
        context.drawTextWithShadow(textRenderer, tab, x + 153, y + 57, ZykConfig.accent);
        context.drawTextWithShadow(textRenderer, "Zyk1or Tweaks v1.0.0", x + 16, bottom - 19, 0xFFAAAAAA);

        if (tab.equals("D-Tap")) {
            context.drawTextWithShadow(textRenderer, "Scan: 36 Inventar-Slots", x + 150, bottom - 43, ZykConfig.text);
            context.drawTextWithShadow(textRenderer, "Status: " + Zyk1orTweaksClient.getStatus(), x + 150, bottom - 29, ZykConfig.highlight);
        } else if (tab.equals("Farben")) {
            context.drawTextWithShadow(textRenderer, "Klicke eine Farbe, um die Palette durchzuschalten.", x + 150, bottom - 35, ZykConfig.text);
        } else if (tab.equals("Design")) {
            context.drawTextWithShadow(textRenderer, "Kompaktes Pixel-Design mit frei wählbaren Presets.", x + 150, bottom - 35, ZykConfig.text);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }

    @Override
    public void close() {
        ZykConfig.save();
        if (client != null) client.setScreen(null);
    }
}
