package com.example.stalkerhud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class StalkerHud {
    // ===== Налаштування (зміни під себе) =====
    // Мінікарта Xaero: постав в її налаштуваннях форму "Коло", розмір і позицію так само
    static final int MAP_CX = 62;      // центр кола X (піксель екрану)
    static final int MAP_CY = 62;      // центр кола Y
    static final int MAP_R  = 50;      // радіус рамки

    static final int BAR_W = 140, BAR_H = 7;

    // Кольори ARGB
    static final int FRAME  = 0xFF0E1620;
    static final int METAL  = 0xFF555B61;
    static final int PANEL  = 0xCC101820;
    static final int RED    = 0xFFFF2A10;
    static final int RED_HI = 0xFFFF8A70;
    static final int BLUE   = 0xFF8070E0;
    static final int BLUE_HI= 0xFFB8B0FF;
    static final int ORANGE = 0xFFE0A030;
    static final int CYAN   = 0xFF40C8E0;

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.options.hudHidden || p.isSpectator()) return;

        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        drawMapFrame(ctx, mc);

        // ---- Бари знизу зліва ----
        int x = 10, y = h - 62;
        float hp = Math.min(1f, p.getHealth() / p.getMaxHealth());
        float armor = Math.min(1f, p.getArmor() / 20f);
        float food = Math.min(1f, p.getHungerManager().getFoodLevel() / 20f);

        bar(ctx, x, y, hp, RED, RED_HI);                 // червоне здоров'я
        bar(ctx, x, y - (BAR_H + 4), armor, BLUE, BLUE_HI); // синя броня
        bar(ctx, x, y + (BAR_H + 4), food, ORANGE, ORANGE); // голод
        if (p.isSubmergedInWater()) {
            float air = Math.max(0f, Math.min(1f, p.getAir() / (float) p.getMaxAir()));
            bar(ctx, x, y + 2 * (BAR_H + 4), air, CYAN, CYAN);
        }

        // ---- Панель зброї та патронів ----
        int px = 10, py = h - 38, pw = BAR_W + 40, ph = 28;
        ctx.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, METAL);
        ctx.fill(px, py, px + pw, py + ph, PANEL);

        ItemStack held = p.getMainHandStack();
        String weapon = held.isEmpty() ? "—" : held.getName().getString();
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("Зброя: " + weapon), px + 4, py + 4, 0xFFDDDDDD);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("Патрони: " + ammo(p, held)), px + 4, py + 15, 0xFFE0C060);
    }

    static String ammo(ClientPlayerEntity p, ItemStack held) {
        if (held.getItem() instanceof BowItem || held.getItem() instanceof CrossbowItem) {
            int n = 0;
            for (ItemStack s : p.getInventory().main) if (s.getItem() instanceof ArrowItem) n += s.getCount();
            for (ItemStack s : p.getInventory().offHand) if (s.getItem() instanceof ArrowItem) n += s.getCount();
            return String.valueOf(n);
        }
        return "—"; // для модів зі зброєю потрібна окрема інтеграція
    }

    static void bar(DrawContext ctx, int x, int y, float ratio, int color, int hi) {
        ctx.fill(x - 2, y - 2, x + BAR_W + 2, y + BAR_H + 2, FRAME);
        ctx.fill(x - 1, y - 1, x + BAR_W + 1, y + BAR_H + 1, METAL);
        ctx.fill(x, y, x + BAR_W, y + BAR_H, 0xFF05080C);
        int fw = (int) (BAR_W * Math.max(0f, ratio));
        if (fw > 0) {
            ctx.fill(x, y, x + fw, y + BAR_H, color);
            ctx.fill(x, y + 1, x + fw, y + 2, hi); // "неоновий" відблиск
        }
    }

    static void drawMapFrame(DrawContext ctx, MinecraftClient mc) {
        // Кругла металева рамка (поверх мінікарти Xaero)
        int ro = MAP_R + 4, ri = MAP_R;
        for (int dy = -ro; dy <= ro; dy++) {
            for (int dx = -ro; dx <= ro; dx++) {
                int d2 = dx * dx + dy * dy;
                if (d2 <= ro * ro && d2 > ri * ri) {
                    int c = d2 > (ro - 1) * (ro - 1) ? FRAME : (d2 > (ri + 2) * (ri + 2) ? METAL : FRAME);
                    ctx.fill(MAP_CX + dx, MAP_CY + dy, MAP_CX + dx + 1, MAP_CY + dy + 1, c);
                }
            }
        }
        // Годинник як у S.T.A.L.K.E.R.
        long t = mc.world == null ? 0 : mc.world.getTimeOfDay() % 24000;
        int hours = (int) ((t / 1000 + 6) % 24);
        int mins = (int) ((t % 1000) * 60 / 1000);
        String time = String.format("%02d:%02d", hours, mins);
        int bx = MAP_CX - 20, by = MAP_CY + MAP_R + 6;
        ctx.fill(bx - 1, by - 1, bx + 41, by + 13, METAL);
        ctx.fill(bx, by, bx + 40, by + 12, PANEL);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(time), bx + 7, by + 2, 0xFFE0C060);
    }
}
