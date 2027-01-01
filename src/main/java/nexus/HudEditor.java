package nexus;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditor extends Screen {
    private Module drag;
    private double dx, dy;

    HudEditor() { super(Text.literal("NEXUS HUD")); }

    private Module at(double x, double y) {
        for (Module m : Nexus.MODULES)
            if (m.hud && m.on && x >= m.x && y >= m.y && x <= m.x + Nexus.width(m) * m.scale
                    && y <= m.y + Nexus.height(m) * m.scale) return m;
        return null;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x60000000);
        for (Module m : Nexus.MODULES) if (m.hud && m.on) {
            Nexus.draw(c, m);
            if (Nexus.lines(m).isEmpty() && m != Nexus.KEYS) c.drawTextWithShadow(textRenderer, m.name, m.x, m.y, 0xFF8A8FA3);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Drag to move, scroll to resize, R to reset, Esc to save", width / 2, height / 2, Nexus.accent());
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double x = click.x(), y = click.y();
        drag = at(x, y);
        if (drag != null) { dx = x - drag.x; dy = y - drag.y; }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double ox, double oy) {
        double x = click.x(), y = click.y();
        if (drag != null) {
            drag.x = (int) Math.max(0, Math.min(width - 20, x - dx));
            drag.y = (int) Math.max(0, Math.min(height - 16, y - dy));
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) { drag = null; return true; }

    @Override
    public boolean mouseScrolled(double x, double y, double h, double v) {
        Module m = at(x, y);
        if (m != null) m.scale = (float) Math.max(0.5, Math.min(3, m.scale + v * 0.1));
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 82) {
            for (Module m : Nexus.MODULES) { m.x = m.startX; m.y = m.startY; m.scale = 1; }
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() { Config.save(); Nexus.notify("Configuration saved"); }

    @Override
    public boolean shouldPause() { return false; }
}
