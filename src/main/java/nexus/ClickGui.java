package nexus;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import java.util.List;

public class ClickGui extends Screen {
    private static final String[] TABS = {"VISUALS", "HUD", "PLAYER", "WORLD", "SETTINGS"};
    private static String tab = "VISUALS";
    private String search = "";
    private Module binding;
    private long boundAt;

    ClickGui() { super(Text.literal("NEXUS")); }

    private int left() { return width / 2 - 165; }
    private int top() { return height / 2 - 115; }

    private List<Module> shown() {
        return Nexus.MODULES.stream().filter(m -> search.isEmpty() ? m.category.equals(tab)
                : m.name.toLowerCase().contains(search.toLowerCase())).limit(9).toList();
    }

    private boolean settings() { return search.isEmpty() && tab.equals("SETTINGS"); }

    private void row(DrawContext c, int i, String label, String value, boolean active) {
        int x = left() + 96, y = top() + 28 + i * 22;
        c.fill(x, y, x + 228, y + 19, 0xFF1D2030);
        c.fill(x, y, x + 2, y + 19, active ? Nexus.accent() : 0xFF444858);
        c.drawText(textRenderer, label, x + 10, y + 6, 0xFFFFFFFF, false);
        c.drawText(textRenderer, value, x + 220 - textRenderer.getWidth(value), y + 6, active ? Nexus.accent() : 0xFF8A8FA3, false);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x90000000);
        c.fill(left(), top(), left() + 330, top() + 230, 0xF0111219);
        c.drawText(textRenderer, "NEXUS 0.3.0", left() + 10, top() + 10, Nexus.accent(), false);
        c.drawText(textRenderer, search.isEmpty() ? "Type to search" : "Search: " + search, left() + 106, top() + 10, 0xFF8A8FA3, false);
        for (int t = 0; t < TABS.length; t++)
            c.drawText(textRenderer, TABS[t], left() + 12, top() + 34 + t * 22,
                    TABS[t].equals(tab) && search.isEmpty() ? Nexus.accent() : 0xFF8A8FA3, false);
        if (settings()) {
            row(c, 0, "Edit HUD", ">", false);
            row(c, 1, "Accent colour", Nexus.config.purple ? "Purple" : "Cyan", true);
            row(c, 2, "Player outline colour", "#" + String.format("%06X", Nexus.config.playerOutline) + " >", true);
            row(c, 3, "Mob outline colour", "#" + String.format("%06X", Nexus.config.mobOutline) + " >", true);
            row(c, 4, "Profile", String.valueOf(Config.profile), true);
            row(c, 5, "Reset profile", "Shift-click", false);
            return;
        }
        int i = 0;
        for (Module m : shown()) {
            String key = binding == m ? "press a key " : m.key < 0 ? "" : "[" + InputUtil.Type.KEYSYM.createFromCode(m.key).getLocalizedText().getString() + "] ";
            String zoom = m == Nexus.ZOOM ? (int) Nexus.config.zoom + "x " : "";
            row(c, i++, m.name, zoom + key + (m.on ? "ON" : "OFF"), m.on);
        }
    }

    private int rowAt(double mx, double my) {
        double dy = my - top() - 28;
        return mx < left() + 96 || mx > left() + 324 || dy < 0 ? -1 : (int) (dy / 22);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int button = click.button();
        int t = (int) Math.floor((my - top() - 28) / 22);
        if (mx >= left() && mx < left() + 90 && t >= 0 && t < TABS.length) { tab = TABS[t]; search = ""; return true; }
        int i = rowAt(mx, my);
        if (settings()) {
            if (i == 0) client.setScreen(new HudEditor());
            if (i == 1) { Nexus.config.purple = !Nexus.config.purple; Config.save(); }
            if (i == 2) client.setScreen(new ColorPicker(true));
            if (i == 3) client.setScreen(new ColorPicker(false));
            if (i == 4) { Config.nextProfile(); Nexus.notify("Loaded profile " + Config.profile); }
            if (i == 5 && click.hasShift()) {
                Nexus.MODULES.forEach(Module::reset);
                Nexus.config.zoom = 4;
                Nexus.config.purple = false;
                Config.save();
                Nexus.notify("Profile reset");
            }
        } else if (i >= 0 && i < shown().size()) {
            if (button == 1) binding = shown().get(i);
            else Nexus.toggle(shown().get(i));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        int i = rowAt(mx, my);
        if (!settings() && i >= 0 && i < shown().size() && shown().get(i) == Nexus.ZOOM) {
            Nexus.config.zoom = Math.max(2, Math.min(10, Nexus.config.zoom + Math.signum(v)));
            Config.save();
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (binding != null) {
            binding.key = key == 256 || key == 261 ? -1 : key;
            binding = null;
            boundAt = System.currentTimeMillis();
            Config.save();
            return true;
        }
        if (key == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (binding == null && System.currentTimeMillis() - boundAt > 100 && search.length() < 20) search += new String(Character.toChars(input.codepoint()));
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
