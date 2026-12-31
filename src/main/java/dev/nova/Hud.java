package dev.nova;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

public final class Hud {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final String[] FACING = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean attackWasDown;

    static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        var p = mc.player;
        int y = 6;

        if (Module.WATERMARK.enabled) y = chip(g, "NOVA CLIENT", y);
        if (Module.INFO.enabled) {
            var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
            y = chip(g, mc.getFps() + " FPS   " + (info == null ? 0 : info.getLatency()) + " ms", y);
        }
        if (Module.COORDS.enabled) {
            int dir = Math.floorMod(Math.round(p.getYRot() / 45f), 8);
            y = chip(g, "XYZ " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ() + "   " + FACING[dir], y);
        }
        if (Module.CLOCK.enabled) y = chip(g, LocalTime.now().format(TIME), y);
        if (Module.SPEED.enabled) {
            double speed = Math.hypot(p.getX() - p.xOld, p.getZ() - p.zOld) * 20;
            chip(g, String.format("%.1f blocks/s", speed), y);
        }

        if (Module.ARRAY_LIST.enabled) {
            int row = 6;
            for (Module m : Module.values()) {
                if (!m.enabled || !m.category.equals("Visuals")) continue;
                int x = g.guiWidth() - mc.font.width(m.title) - 14;
                g.fill(x, row, g.guiWidth() - 4, row + 13, Theme.PANEL);
                g.fill(g.guiWidth() - 4, row, g.guiWidth() - 2, row + 13, Theme.accent());
                g.drawString(mc.font, m.title, x + 5, row + 3, Theme.WHITE);
                row += 13;
            }
        }

        if (Module.ARMOR.enabled) {
            ItemStack[] items = {
                p.getItemBySlot(EquipmentSlot.HEAD), p.getItemBySlot(EquipmentSlot.CHEST),
                p.getItemBySlot(EquipmentSlot.LEGS), p.getItemBySlot(EquipmentSlot.FEET), p.getMainHandItem()
            };
            int row = g.guiHeight() - 110;
            for (ItemStack item : items) {
                if (item.isEmpty()) continue;
                int x = g.guiWidth() - 24;
                Theme.box(g, x - 2, row - 2, 20, 20, Theme.PANEL);
                g.renderItem(item, x, row);
                g.renderItemDecorations(mc.font, item, x, row);
                row += 21;
            }
        }

        boolean attack = mc.options.keyAttack.isDown();
        long now = System.currentTimeMillis();
        if (attack && !attackWasDown) CLICKS.add(now);
        attackWasDown = attack;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();

        if (Module.KEYSTROKES.enabled) {
            int x = 6, top = g.guiHeight() - 92;
            key(g, x + 22, top, 20, "W", mc.options.keyUp.isDown());
            key(g, x, top + 22, 20, "A", mc.options.keyLeft.isDown());
            key(g, x + 22, top + 22, 20, "S", mc.options.keyDown.isDown());
            key(g, x + 44, top + 22, 20, "D", mc.options.keyRight.isDown());
            key(g, x, top + 44, 64, "SPACE", mc.options.keyJump.isDown());
            key(g, x, top + 66, 64, CLICKS.size() + " CPS", attack);
        }

        if (Module.CROSSHAIR.enabled && mc.screen == null) {
            int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
            int r = Module.CROSSHAIR.option + 1;
            g.fill(cx - r, cy - r, cx + r, cy + r, Theme.accent());
        }
    }

    private static int chip(GuiGraphics g, String text, int y) {
        var font = Minecraft.getInstance().font;
        Theme.box(g, 6, y, font.width(text) + 16, 16, Theme.PANEL);
        g.fill(6, y + 3, 8, y + 13, Theme.accent());
        g.drawString(font, text, 14, y + 4, Theme.WHITE);
        return y + 19;
    }

    private static void key(GuiGraphics g, int x, int y, int w, String label, boolean down) {
        Theme.box(g, x, y, w, 20, down ? Theme.accent() : Theme.PANEL);
        g.drawCenteredString(Minecraft.getInstance().font, label, x + w / 2, y + 6, Theme.WHITE);
    }
}
