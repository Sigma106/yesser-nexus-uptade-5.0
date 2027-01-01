package nexus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class Nexus implements ClientModInitializer {
    static final Module BRIGHT = new Module("Fullbright", "VISUALS", false, 0, 0);
    static final Module ZOOM = new Module("Zoom (hold C)", "VISUALS", false, 0, 0);
    static final Module SPRINT = new Module("Toggle Sprint", "PLAYER", false, 0, 0);
    static final Module SNEAK = new Module("Toggle Sneak", "PLAYER", false, 0, 0);
    static final Module ESP_PLAYERS = new Module("Player ESP", "PLAYER", false, 0, 0);
    static final Module ANTIAFK = new Module("Anti AFK", "PLAYER", false, 0, 0);
    static final Module AUTORESPAWN = new Module("Auto Respawn", "PLAYER", false, 0, 0);
    static final Module FPS = new Module("FPS", "HUD", true, 6, 6);
    static final Module COORDS = new Module("Coordinates", "HUD", true, 6, 24);
    static final Module CPS = new Module("CPS", "HUD", true, 6, 60);
    static final Module KEYS = new Module("Keystrokes", "HUD", true, 6, 80);
    static final Module ARMOR = new Module("Armor HUD", "HUD", true, 6, 126);
    static final Module POTION = new Module("Potion HUD", "HUD", true, 140, 6);
    static final Module PING = new Module("Ping", "HUD", true, 140, 80);
    static final Module DURA = new Module("Durability Warning", "HUD", false, 0, 0);
    static final Module DIR = new Module("Direction", "WORLD", true, 6, 42);
    static final Module BIOME = new Module("Biome", "WORLD", true, 140, 98);
    static final Module TIME = new Module("World Time", "WORLD", true, 140, 116);
    static final Module ESP_MOBS = new Module("Mob ESP", "WORLD", false, 0, 0);
    static final List<Module> MODULES = List.of(BRIGHT, ZOOM, SPRINT, SNEAK, ESP_PLAYERS, ANTIAFK, AUTORESPAWN,
            FPS, COORDS, CPS, KEYS, ARMOR, POTION, PING, DURA, DIR, BIOME, TIME, ESP_MOBS);
    public static final Config config = new Config();

    private static KeyBinding gui, zoomKey;
    private static String note = "";
    private static long noteTime;
    private static final Deque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean leftHeld, rightHeld, sneaking, warned;
    private static long afkTimer;
    private static long deathSeenAt = -1;

    /** Used by EntityEspMixin: should this entity be force-glowed (outlined through walls)? */
    public static boolean shouldOutline(Entity e) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || e == mc.player) return false;
        if (e instanceof PlayerEntity) return ESP_PLAYERS.on;
        return e instanceof LivingEntity && ESP_MOBS.on;
    }

    /** Used by EntityEspMixin: the ARGB colour to draw that outline in. Only called when shouldOutline(e) is true. */
    public static int outlineColor(Entity e) {
        int rgb = e instanceof PlayerEntity ? config.playerOutline : config.mobOutline;
        return 0xFF000000 | rgb;
    }

    public static boolean zooming() { return ZOOM.on && zoomKey.isPressed(); }
    static int accent() { return config.purple ? 0xFFA66BFF : 0xFF32E0FF; }
    static void notify(String s) { note = s; noteTime = System.currentTimeMillis(); }

    static void toggle(Module m) {
        m.on = !m.on;
        notify(m.name + (m.on ? " enabled" : " disabled"));
        Config.save();
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        var category = KeyBinding.Category.create(Identifier.of("nexus", "main"));
        gui = KeyBindingHelper.registerKeyBinding(new KeyBinding("Open NEXUS", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("NEXUS Zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen)
                ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> TitleOverlay.render(ctx));
        });
        HudElementRegistry.addLast(Identifier.of("nexus", "hud"), (ctx, counter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            countClicks(mc);
            if (mc.options.hudHidden || mc.player == null) return;
            if (!(mc.currentScreen instanceof HudEditor))
                for (Module m : MODULES) if (m.hud && m.on) draw(ctx, m);
            long age = System.currentTimeMillis() - noteTime;
            if (age < 2500) {
                int w = mc.textRenderer.getWidth(note) + 20;
                int slide = (int) (w * Math.max(0, 1 - age / 200.0));
                int x = ctx.getScaledWindowWidth() - w - 6 + slide, y = ctx.getScaledWindowHeight() - 30;
                ctx.fill(x, y, x + w, y + 20, 0xE0141620);
                ctx.fill(x, y, x + 2, y + 20, accent());
                ctx.drawText(mc.textRenderer, note, x + 10, y + 6, 0xFFFFFFFF, false);
            }
        });
    }

    private void tick(MinecraftClient mc) {
        while (gui.wasPressed()) mc.setScreen(new ClickGui());
        var p = mc.player;
        if (p == null) return;

        if (mc.currentScreen instanceof DeathScreen) {
            if (deathSeenAt < 0) deathSeenAt = System.currentTimeMillis();
            // small delay so it reads as a deliberate respawn rather than an instant reflex
            if (AUTORESPAWN.on && System.currentTimeMillis() - deathSeenAt > 800) {
                p.requestRespawn();
                mc.setScreen(null);
                deathSeenAt = -1;
            }
        } else deathSeenAt = -1;

        if (ANTIAFK.on && mc.currentScreen == null && !SNEAK.on) {
            long now = System.currentTimeMillis();
            if (now - afkTimer > 30000) { mc.options.sneakKey.setPressed(true); afkTimer = now; }
            else if (now - afkTimer > 150) mc.options.sneakKey.setPressed(false);
        }
        for (Module m : MODULES) {
            boolean down = m.key >= 0 && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow(), m.key);
            if (down && !m.held) toggle(m);
            m.held = down;
        }
        var nv = p.getStatusEffect(StatusEffects.NIGHT_VISION);
        boolean ours = nv != null && !nv.shouldShowIcon() && nv.getDuration() >= 0 && nv.getDuration() <= 400;
        if (BRIGHT.on && (nv == null || ours))
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        else if (!BRIGHT.on && ours) p.removeStatusEffect(StatusEffects.NIGHT_VISION);
        if (SPRINT.on && mc.options.forwardKey.isPressed() && !p.isSneaking() && !p.isUsingItem()
                && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6)
            p.setSprinting(true);
        boolean sneak = SNEAK.on && mc.currentScreen == null && !mc.options.getSneakToggled().getValue();
        if (sneak) mc.options.sneakKey.setPressed(true);
        else if (sneaking) mc.options.sneakKey.setPressed(false);
        sneaking = sneak;
        var held = p.getMainHandStack();
        boolean low = DURA.on && held.isDamageable() && held.getMaxDamage() - held.getDamage() <= held.getMaxDamage() / 10;
        if (low && !warned) notify("Low durability: " + held.getName().getString());
        warned = low;
    }

    private static void countClicks(MinecraftClient mc) {
        long now = System.currentTimeMillis(), window = mc.getWindow().getHandle();
        boolean l = mc.currentScreen == null && GLFW.glfwGetMouseButton(window, 0) == 1;
        boolean r = mc.currentScreen == null && GLFW.glfwGetMouseButton(window, 1) == 1;
        if (l && !leftHeld) LEFT.add(now);
        if (r && !rightHeld) RIGHT.add(now);
        leftHeld = l; rightHeld = r;
        LEFT.removeIf(t -> now - t > 1000);
        RIGHT.removeIf(t -> now - t > 1000);
    }

    static List<String> lines(Module m) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        List<String> out = new ArrayList<>();
        if (m == FPS) out.add("FPS " + mc.getCurrentFps());
        else if (m == CPS) out.add("CPS " + LEFT.size() + " | " + RIGHT.size());
        else if (m == COORDS) out.add("XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ());
        else if (m == DIR) out.add("Facing " + p.getHorizontalFacing().asString());
        else if (m == BIOME) out.add("Biome " + mc.world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("unknown"));
        else if (m == TIME) {
            long t = mc.world.getTimeOfDay() % 24000;
            out.add(String.format("Time %02d:%02d", (t / 1000 + 6) % 24, t % 1000 * 60 / 1000));
        } else if (m == PING) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            out.add("Ping " + (entry == null ? 0 : entry.getLatency()) + " ms");
        } else if (m == ARMOR) {
            for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                var item = p.getEquippedStack(slot);
                if (!item.isEmpty()) out.add(item.getName().getString()
                        + (item.isDamageable() ? " " + (item.getMaxDamage() - item.getDamage()) : ""));
            }
        } else if (m == POTION) {
            for (var e : p.getStatusEffects())
                if (e.shouldShowIcon()) out.add(e.getEffectType().value().getName().getString()
                        + (e.isInfinite() ? "" : " " + e.getDuration() / 20 + "s"));
        }
        return out;
    }

    static int width(Module m) {
        if (m == KEYS) return 62;
        var tr = MinecraftClient.getInstance().textRenderer;
        int w = tr.getWidth(m.name);
        for (String s : lines(m)) w = Math.max(w, tr.getWidth(s));
        return w + 12;
    }

    static int height(Module m) { return m == KEYS ? 38 : Math.max(1, lines(m).size()) * 10 + 6; }

    static void draw(DrawContext ctx, Module m) {
        var mc = MinecraftClient.getInstance();
        var tr = mc.textRenderer;
        var lines = lines(m);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(m.x, m.y);
        ctx.getMatrices().scale(m.scale, m.scale);
        if (m == KEYS) {
            var o = mc.options;
            key(ctx, "W", 22, 0, o.forwardKey.isPressed());
            key(ctx, "A", 0, 20, o.leftKey.isPressed());
            key(ctx, "S", 22, 20, o.backKey.isPressed());
            key(ctx, "D", 44, 20, o.rightKey.isPressed());
        } else if (!lines.isEmpty()) {
            ctx.fill(0, 0, width(m), height(m), 0xC0141620);
            ctx.fill(0, 0, 2, height(m), accent());
            for (int i = 0; i < lines.size(); i++) ctx.drawText(tr, lines.get(i), 7, 4 + i * 10, 0xFFFFFFFF, false);
        }
        ctx.getMatrices().popMatrix();
    }

    private static void key(DrawContext ctx, String label, int x, int y, boolean down) {
        ctx.fill(x, y, x + 18, y + 18, down ? accent() : 0xC0141620);
        ctx.drawText(MinecraftClient.getInstance().textRenderer, label, x + 6, y + 5, down ? 0xFF111219 : 0xFFFFFFFF, false);
    }
}
