package dev.imba.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ImbaVisualsScreen extends Screen {
    private static final int PANEL = 0xF0181C28;
    private static final int PANEL_LIGHT = 0xFF252D3D;
    private static final int ACCENT = 0xFF80CBC4;
    private static final int TEXT = 0xFFF2F4F8;
    private static final int MUTED = 0xFF9AA6B8;

    private int selectedTab = 0;
    private int animationTicks = 0;
    private final boolean[][] enabled = new boolean[4][4];

    public ImbaVisualsScreen() {
        super(Component.literal("IMBA Visuals"));
    }

    @Override
    protected void init() {
        animationTicks = 0;
    }

    @Override
    public void tick() {
        if (animationTicks < 12) animationTicks++;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        this.renderBackground(g, mouseX, mouseY, delta);
        int panelW = Math.min(520, this.width - 28);
        int panelH = Math.min(330, this.height - 28);
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;
        int sidebarW = 132;

        g.fill(x, y, x + panelW, y + panelH, PANEL);
        g.fill(x, y, x + sidebarW, y + panelH, 0xFF111722);
        g.fill(x + 18, y + 20, x + 42, y + 44, ACCENT);
        g.drawString(this.font, "I", x + 27, y + 27, 0xFF14202A, false);
        g.drawString(this.font, "IMBA", x + 50, y + 21, TEXT, false);
        g.drawString(this.font, "VISUALS", x + 50, y + 33, MUTED, false);

        String[] tabs = {"Visuals", "Combat", "Performance", "Settings"};
        for (int i = 0; i < tabs.length; i++) {
            int ty = y + 72 + i * 34;
            if (selectedTab == i) {
                g.fill(x + 10, ty - 5, x + sidebarW - 10, ty + 21, 0xFF33434C);
                g.fill(x + 10, ty - 5, x + 13, ty + 21, ACCENT);
            }
            g.drawString(this.font, tabs[i], x + 22, ty + 3, selectedTab == i ? TEXT : MUTED, false);
        }
        g.drawString(this.font, "26.2  •  Fabric", x + 15, y + panelH - 23, MUTED, false);

        String heading = tabs[selectedTab];
        g.drawString(this.font, heading, x + sidebarW + 22, y + 22, TEXT, false);
        g.drawString(this.font, "Client settings", x + sidebarW + 22, y + 36, MUTED, false);

        String[][] names = {
                {"Target ESP", "Name tags", "Box outline", "Glow"},
                {"Auto Swap", "Smart slot", "Tool priority", "Safe switch"},
                {"FPS Boost", "Low particles", "Fast HUD", "Reduce animations"},
                {"Menu animation", "Show module hints", "Save configuration", "Reset defaults"}
        };
        for (int i = 0; i < names[selectedTab].length; i++) {
            int rowY = y + 66 + i * 52;
            g.fill(x + sidebarW + 18, rowY, x + panelW - 18, rowY + 40, PANEL_LIGHT);
            g.drawString(this.font, names[selectedTab][i], x + sidebarW + 30, rowY + 8, TEXT, false);
            g.drawString(this.font, enabled[selectedTab][i] ? "ON" : "OFF",
                    x + panelW - 61, rowY + 8, enabled[selectedTab][i] ? ACCENT : MUTED, false);
            g.fill(x + panelW - 59, rowY + 25, x + panelW - 35, rowY + 29,
                    enabled[selectedTab][i] ? ACCENT : 0xFF596273);
        }
        g.drawString(this.font, "Right Shift  •  Close", x + sidebarW + 22, y + panelH - 23, MUTED, false);
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int panelW = Math.min(520, this.width - 28);
        int panelH = Math.min(330, this.height - 28);
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;
        int sidebarW = 132;
        if (mouseX >= x && mouseX <= x + sidebarW && mouseY >= y + 67 && mouseY < y + 67 + 4 * 34) {
            selectedTab = Math.min(3, Math.max(0, (int) ((mouseY - (y + 67)) / 34)));
            return true;
        }
        if (mouseX >= x + sidebarW + 18 && mouseX <= x + panelW - 18) {
            int index = (int) ((mouseY - (y + 66)) / 52);
            if (index >= 0 && index < 4) {
                enabled[selectedTab][index] = !enabled[selectedTab][index];
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
