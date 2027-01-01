package nexus;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Config {
    public double zoom = 4;
    public boolean purple = false;
    public int playerOutline = 0xFF5555;
    public int mobOutline = 0x55FF55;

    static transient int profile = 1;

    static Path dir() { return FabricLoader.getInstance().getConfigDir(); }
    static Path path() { return dir().resolve("nexus-" + profile + ".json"); }

    static void nextProfile() {
        save();
        profile = profile % 3 + 1;
        try { Files.writeString(dir().resolve("nexus-profile.txt"), String.valueOf(profile)); }
        catch (Exception e) { System.err.println("NEXUS: " + e); }
        read();
        save();
    }

    static void load() {
        try { profile = Integer.parseInt(Files.readString(dir().resolve("nexus-profile.txt")).trim()); }
        catch (Exception e) { profile = 1; }
        read();
    }

    static void read() {
        try {
            if (!Files.exists(path())) return;
            JsonObject o = JsonParser.parseString(Files.readString(path())).getAsJsonObject();
            Nexus.config.zoom = o.get("zoom").getAsDouble();
            Nexus.config.purple = o.get("purple").getAsBoolean();
            if (o.has("playerOutline")) Nexus.config.playerOutline = o.get("playerOutline").getAsInt();
            if (o.has("mobOutline")) Nexus.config.mobOutline = o.get("mobOutline").getAsInt();
            for (Module m : Nexus.MODULES) {
                JsonObject j = o.getAsJsonObject(m.name);
                if (j == null) continue;
                m.on = j.get("on").getAsBoolean();
                m.key = j.get("key").getAsInt();
                m.x = j.get("x").getAsInt();
                m.y = j.get("y").getAsInt();
                m.scale = j.get("scale").getAsFloat();
            }
        } catch (Exception e) { System.err.println("NEXUS: config load failed: " + e); }
    }

    static void save() {
        try {
            Gson g = new GsonBuilder().setPrettyPrinting().create();
            JsonObject o = g.toJsonTree(Nexus.config).getAsJsonObject();
            for (Module m : Nexus.MODULES) o.add(m.name, g.toJsonTree(m));
            Files.writeString(path(), g.toJson(o));
        } catch (Exception e) { System.err.println("NEXUS: config save failed: " + e); }
    }
}
