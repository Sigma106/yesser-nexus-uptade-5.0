package nexus;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Draws over the vanilla "MINECRAFT / JAVA EDITION" logo on the title screen with our own
 * NEXUS wordmark, and tags a small watermark in the corner. Hooked from Nexus#onInitializeClient
 * via ScreenEvents so the vanilla button layout underneath (Singleplayer, Multiplayer, etc.) is
 * left completely untouched.
 *
 * logoLeft/logoTop/logoW/logoH below replicate vanilla's classic logo anchor (width/2 - 137, y 30).
 * That anchor has been stable across many versions; if this build moved the logo, nudge these four
 * numbers to match before anything else.
 */
public class TitleOverlay {
    static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var tr = mc.textRenderer;
        int cx = mc.getWindow().getScaledWidth() / 2;
        int sh = mc.getWindow().getScaledHeight();

        int logoLeft = cx - 137, logoTop = 30, logoW = 274, logoH = 50;
        ctx.fill(logoLeft, logoTop, logoLeft + logoW, logoTop + logoH, 0xFF0B0C12);
        ctx.fill(logoLeft, logoTop + logoH - 2, logoLeft + logoW, logoTop + logoH, Nexus.accent());

        String title = "NEXUS";
        int scale = 6;
        int tw = tr.getWidth(title) * scale;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) (cx - tw / 2.0), (float) (logoTop + 4));
        ctx.getMatrices().scale(scale, scale);
        ctx.drawText(tr, title, 0, 0, Nexus.accent(), true);
        ctx.getMatrices().popMatrix();

        String sub = "C L I E N T";
        int subW = tr.getWidth(sub);
        ctx.drawText(tr, sub, cx - subW / 2, logoTop + scale * 9 + 8, 0xFF8A8FA3, false);

        String tag = "NEXUS 0.3.0";
        ctx.drawText(tr, tag, 4, sh - 30, Nexus.accent(), true);
    }
}
