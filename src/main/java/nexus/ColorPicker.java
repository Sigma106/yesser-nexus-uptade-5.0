package nexus;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ColorPicker extends Screen {
    private final boolean player;
    private int dragBar = -1;

    ColorPicker(boolean player) {
        super(Text.literal(player ? "NEXUS Player Outline" : "NEXUS Mob Outline"));
        this.player = player;
    }

    private int left() { return width / 2 - 120; }
    private int top() { return height / 2 - 70; }

    private int color() { return player ? Nexus.config.playerOutline : Nexus.config.mobOutline; }
    private void setColor(int c) { if (player) Nexus.config.playerOutline = c; else Nexus.config.mobOutline = c; }
    private static int channel(int c, int shift) { return (c >> shift) & 0xFF; }

    private int barAt(double mx, double my) {
        for (int i = 0; i < 3; i++) {
            int y = top() + 38 + i * 24;
            if (mx >= left() + 10 && mx <= left() + 230 && my >= y && my <= y + 16) return i;
        }
        return -1;
    }

    private void setFromDrag(int bar, double mx) {
        int v = (int) Math.max(0, Math.min(255, (mx - (left() + 10)) / 220.0 * 255));
        int c = color();
        int r = channel(c, 16), g = channel(c, 8), b = channel(c, 0);
        if (bar == 0) r = v; else if (bar == 1) g = v; else b = v;
        setColor((r << 16) | (g << 8) | b);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
        c.fill(left(), top(), left() + 240, top() + 150, 0xF0111219);
        c.drawText(textRenderer, title.getString(), left() + 10, top() + 10, Nexus.accent(), false);

        int col = color();
        String[] labels = {"R", "G", "B"};
        int[] shifts = {16, 8, 0};
        int[] barColor = {0xFFFF6B6B, 0xFF6BFF8F, 0xFF6BB0FF};
        for (int i = 0; i < 3; i++) {
            int y = top() + 38 + i * 24;
            int v = channel(col, shifts[i]);
            c.fill(left() + 10, y, left() + 230, y + 16, 0xFF1D2030);
            c.fill(left() + 10, y, left() + 10 + (int) (v / 255.0 * 220), y + 16, barColor[i]);
            c.drawText(textRenderer, labels[i] + " " + v, left() + 16, y + 4, 0xFFFFFFFF, true);
        }

        c.fill(left() + 10, top() + 116, left() + 50, top() + 140, 0xFF000000 | col);
        c.drawText(textRenderer, "#" + String.format("%06X", col), left() + 58, top() + 124, 0xFF8A8FA3, false);
        c.drawText(textRenderer, "Esc to save", left() + 10, top() + 134, 0xFF8A8FA3, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int bar = barAt(click.x(), click.y());
        if (bar >= 0) { dragBar = bar; setFromDrag(bar, click.x()); }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double ox, double oy) {
        if (dragBar >= 0) setFromDrag(dragBar, click.x());
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) { dragBar = -1; return true; }

    @Override
    public void removed() { Config.save(); Nexus.notify((player ? "Player" : "Mob") + " outline colour saved"); }

    @Override
    public boolean shouldPause() { return false; }
}
