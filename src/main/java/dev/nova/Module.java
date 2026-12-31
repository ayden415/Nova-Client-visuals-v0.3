package dev.nova;

public enum Module {
    WATERMARK("Watermark", "HUD", true),
    INFO("FPS & Ping", "HUD", true),
    COORDS("Coords & Compass", "HUD", true),
    CLOCK("Clock", "HUD", false),
    SPEED("Speed", "HUD", false),
    ARMOR("Armor Status", "HUD", true),
    KEYSTROKES("Keystrokes & CPS", "HUD", true),
    ARRAY_LIST("Active List", "HUD", true),
    FULLBRIGHT("Fullbright", "Visuals", false),
    LOW_FIRE("Low Fire", "Visuals", true, "Low", "Lower", "Lowest"),
    CROSSHAIR("Crosshair Dot", "Visuals", false, "Small", "Medium", "Large"),
    TRAILS("Trails", "Visuals", false, "Sparkle", "Flame", "Hearts"),
    ZOOM("Zoom (hold C)", "Visuals", true, "2x", "4x", "8x");

    public final String title, category;
    public boolean enabled;
    public final String[] options;
    public int option;

    Module(String title, String category, boolean enabled, String... options) {
        this.options = options;
        this.title = title;
        this.category = category;
        this.enabled = enabled;
    }
}
