package nexus;

public class Module {
    public final String name;
    public boolean on;
    public int key = -1, x, y;
    public float scale = 1;
    public final boolean hud;
    public final String category;
    transient boolean held;
    final transient int startX, startY;

    Module(String name, String category, boolean hud, int x, int y) {
        this.name = name; this.category = category; this.hud = hud;
        this.x = startX = x; this.y = startY = y;
    }

    void reset() { on = false; key = -1; x = startX; y = startY; scale = 1; }
}
