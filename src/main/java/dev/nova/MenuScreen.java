package dev.nova;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public final class MenuScreen extends Screen {
    private static final int W = 130, GAP = 11, H = 236, HEAD = 26, ROW = 20;
    private static final String[] COLUMNS = {"Visuals", "HUD", "Client"};
    private static final String[] COLORS = {"Violet", "Blue", "Green", "Pink", "Orange"};
    private static final String[] SIZE_NAMES = {"Small", "Normal", "Large"};

    private final int[] scroll = new int[3];
    private Object open;
    private String search = "";

    public MenuScreen() {
        super(Component.literal("Nova Client"));
    }

    /** One line in a column. key is a Module, or "Theme" / "Gui Size". */
    private record Row(Object key, String label, String value, boolean on, boolean sub) { }

    private List<Row> rows(int column) {
        List<Row> out = new ArrayList<>();
        if (column < 2) {
            for (Module m : Module.values()) {
                if (!m.category.equals(COLUMNS[column])) continue;
                add(out, m, m.title, m.options.length > 0 ? m.options[m.option] : null, m.enabled);
            }
        } else {
            add(out, "Gui Size", "Gui Size", SIZE_NAMES[Theme.sizeIndex], true);
            add(out, "Theme", "Theme", COLORS[Theme.accentIndex], true);
        }
        return out;
    }

    private void add(List<Row> out, Object key, String label, String value, boolean on) {
        if (!label.toLowerCase().contains(search.toLowerCase())) return;
        out.add(new Row(key, label, value, on, false));
        if (value != null && key.equals(open)) out.add(new Row(key, value, value, on, true));
    }

    private float scale() {
        float fit = Math.min(width / (float) (3 * W + 2 * GAP + 12), height / (float) (H + 40));
        return Math.min(Theme.SIZES[Theme.sizeIndex], fit);
    }

    private int left(int column) {
        return (int) (width / scale() - (3 * W + 2 * GAP)) / 2 + column * (W + GAP);
    }

    private int top() {
        return (int) (height / scale() - H) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        float s = scale();
        int mx = (int) (mouseX / s), my = (int) (mouseY / s), y = top();
        g.pose().pushMatrix();
        g.pose().scale(s, s);
        for (int c = 0; c < 3; c++) {
            int x = left(c);
            Theme.box(g, x - 1, y - 1, W + 2, H + 2, 0x40FFFFFF);
            Theme.box(g, x, y, W, H, 0xE0081418);
            g.drawString(font, COLUMNS[c], x + 10, y + 9, Theme.WHITE);
            g.fill(x, y + HEAD - 1, x + W, y + HEAD, 0x25FFFFFF);
            g.fill(x + W - 16, y + 10, x + W - 10, y + 16, Theme.accent());

            List<Row> rows = rows(c);
            scroll[c] = Math.max(0, Math.min(scroll[c], rows.size() * ROW - (H - HEAD - 6)));
            g.enableScissor(x, y + HEAD, x + W, y + H - 3);
            int ry = y + HEAD + 3 - scroll[c];
            for (Row r : rows) {
                if (mx >= x && mx < x + W && my >= ry && my < ry + ROW && my >= y + HEAD && my < y + H)
                    g.fill(x + 3, ry, x + W - 3, ry + ROW, 0x18FFFFFF);
                if (r.sub()) {
                    g.drawString(font, "Mode", x + 22, ry + 6, Theme.GREY);
                    g.drawString(font, r.value(), x + W - 10 - font.width(r.value()), ry + 6, Theme.accent());
                } else {
                    if (r.on()) g.drawString(font, "\u2713", x + 9, ry + 6, Theme.accent());
                    g.drawString(font, r.label(), x + (r.on() ? 20 : 10), ry + 6, r.on() ? Theme.WHITE : Theme.GREY);
                    if (r.value() != null)
                        g.drawString(font, r.key().equals(open) ? "\u02C5" : "\u203A", x + W - 14, ry + 6, Theme.GREY);
                }
                ry += ROW;
            }
            g.disableScissor();
        }
        String hint = search.isEmpty() ? "Type to search" : "Search: " + search + "_";
        g.drawCenteredString(font, hint, (int) (width / s / 2), y + H + 7, Theme.GREY);
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() / scale(), my = event.y() / scale();
        int y = top();
        if (my < y + HEAD || my >= y + H - 3) return false;
        for (int c = 0; c < 3; c++) {
            int x = left(c);
            if (mx < x || mx >= x + W) continue;
            int index = (int) Math.floor((my - (y + HEAD + 3 - scroll[c])) / ROW);
            List<Row> rows = rows(c);
            if (index < 0 || index >= rows.size()) return false;
            click(rows.get(index), mx >= x + W - 24 || event.button() == 1);
            return true;
        }
        return false;
    }

    private void click(Row r, boolean arrow) {
        if (r.sub() || !(r.key() instanceof Module m)) {
            if (!r.sub() && !r.key().equals(open)) {
                open = r.key();
                return;
            }
            if (!r.sub()) {
                open = null;
                return;
            }
            if (r.key() instanceof Module module) module.option = (module.option + 1) % module.options.length;
            else if (r.key().equals("Theme")) Theme.accentIndex = (Theme.accentIndex + 1) % Theme.ACCENTS.length;
            else Theme.sizeIndex = (Theme.sizeIndex + 1) % Theme.SIZES.length;
        } else if (arrow && m.options.length > 0) {
            open = m.equals(open) ? null : m;
            return;
        } else {
            m.enabled = !m.enabled;
        }
        Config.save();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double dx, double dy) {
        for (int c = 0; c < 3; c++) {
            double x = mouseX / scale() - left(c);
            if (x >= 0 && x < W) scroll[c] -= (int) (dy * ROW);
        }
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (search.length() < 20) search += event.codepointAsString();
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
