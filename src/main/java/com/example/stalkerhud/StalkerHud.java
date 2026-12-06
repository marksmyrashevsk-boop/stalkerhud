package com.example.stalkerhud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

public class StalkerHud {
    // ===== Налаштування (міняй під себе) =====
    // Мінікарта Xaero: форма "Коло", розмір і позицію постав так само
    static final int MAP_CX = 62;   // центр кола по X
    static final int MAP_CY = 62;   // центр кола по Y
    static final int MAP_R  = 50;   // радіус

    static final int BAR_W = 140, BAR_H = 7;

    static final int FRAME   = 0xFF0E1620;
    static final int METAL   = 0xFF555B61;
    static final int PANEL   = 0xCC101820;
    static final int RED     = 0xFFFF2A10;
    static final int RED_HI  = 0xFFFF8A70;
    static final int BLUE    = 0xFF8070E0;
    static final int BLUE_HI = 0xFFB8B0FF;
    static final int ORANGE  = 0xFFE0A030;
    static final int CYAN    = 0xFF40C8E0;

    public static void render(GuiGraphics g, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator()) return;

        drawMapFrame(g, mc);

        int x = 10, y = h - 62;
        float hp = Math.min(1f, p.getHealth() / p.getMaxHealth());
        float armor = Math.min(1f, p.getArmorValue() / 20f);
        float food = Math.min(1f, p.getFoodData().getFoodLevel() / 20f);

        bar(g, x, y, hp, RED, RED_HI);                          // червоне здоров'я
        bar(g, x, y - (BAR_H + 4), armor, BLUE, BLUE_HI);       // синя броня
        bar(g, x, y + (BAR_H + 4), food, ORANGE, ORANGE);       // голод
        if (p.isEyeInFluid(FluidTags.WATER)) {
            float air = Math.max(0f, Math.min(1f, p.getAirSupply() / (float) p.getMaxAirSupply()));
            bar(g, x, y + 2 * (BAR_H + 4), air, CYAN, CYAN);
        }

        // Панель зброї та патронів
        int px = 10, py = h - 38, pw = BAR_W + 40, ph = 28;
        g.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, METAL);
        g.fill(px, py, px + pw, py + ph, PANEL);

        ItemStack held = p.getMainHandItem();
        String weapon = held.isEmpty() ? "—" : held.getHoverName().getString();
        g.drawString(mc.font, "Зброя: " + weapon, px + 4, py + 4, 0xFFDDDDDD);
        g.drawString(mc.font, "Патрони: " + ammo(p, held), px + 4, py + 15, 0xFFE0C060);
    }

    static String ammo(LocalPlayer p, ItemStack held) {
        if (held.getItem() instanceof BowItem || held.getItem() instanceof CrossbowItem) {
            int n = 0;
            for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof ArrowItem) n += s.getCount();
            for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof ArrowItem) n += s.getCount();
            return String.valueOf(n);
        }
        return "—"; // для модів зі зброєю потрібна окрема інтеграція
    }

    static void bar(GuiGraphics g, int x, int y, float ratio, int color, int hi) {
        g.fill(x - 2, y - 2, x + BAR_W + 2, y + BAR_H + 2, FRAME);
        g.fill(x - 1, y - 1, x + BAR_W + 1, y + BAR_H + 1, METAL);
        g.fill(x, y, x + BAR_W, y + BAR_H, 0xFF05080C);
        int fw = (int) (BAR_W * Math.max(0f, ratio));
        if (fw > 0) {
            g.fill(x, y, x + fw, y + BAR_H, color);
            g.fill(x, y + 1, x + fw, y + 2, hi);
        }
    }

    static void drawMapFrame(GuiGraphics g, Minecraft mc) {
        int ro = MAP_R + 4, ri = MAP_R;
        for (int dy = -ro; dy <= ro; dy++) {
            for (int dx = -ro; dx <= ro; dx++) {
                int d2 = dx * dx + dy * dy;
                if (d2 <= ro * ro && d2 > ri * ri) {
                    int c = d2 > (ro - 1) * (ro - 1) ? FRAME : (d2 > (ri + 2) * (ri + 2) ? METAL : FRAME);
                    g.fill(MAP_CX + dx, MAP_CY + dy, MAP_CX + dx + 1, MAP_CY + dy + 1, c);
                }
            }
        }
        // Годинник
        long t = mc.level == null ? 0 : mc.level.getDayTime() % 24000;
        int hours = (int) ((t / 1000 + 6) % 24);
        int mins = (int) ((t % 1000) * 60 / 1000);
        String time = String.format("%02d:%02d", hours, mins);
        int bx = MAP_CX - 20, by = MAP_CY + MAP_R + 6;
        g.fill(bx - 1, by - 1, bx + 41, by + 13, METAL);
        g.fill(bx, by, bx + 40, by + 12, PANEL);
        g.drawString(mc.font, time, bx + 7, by + 2, 0xFFE0C060);
    }
}
