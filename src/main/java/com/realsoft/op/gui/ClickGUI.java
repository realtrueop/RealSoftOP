package com.realsoft.op.gui;

import com.realsoft.op.RealSoftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends Screen {
    private final List<Toggle> toggles = new ArrayList<>();

    private int winX = 20;
    private int winY = 20;
    private boolean dragging = false;
    private int dragOffX = 0;
    private int dragOffY = 0;

    public ClickGUI() { super(Text.literal(RealSoftClient.NAME)); }

    @Override
    protected void init() {
        toggles.clear();
        toggles.add(new Toggle("AimBot", RealSoftClient.aimBot, 0xFF55DDFF));   // голубой
        toggles.add(new Toggle("Scaffold", RealSoftClient.scaffold, 0xFFFFDD55)); // жёлтый
        toggles.add(new Toggle("KillAura", RealSoftClient.killAura, 0xFFFF4444)); // красный
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);

        int x = winX, y = winY, w = 140, h = 20;
        ctx.fill(x - 6, y - 26, x + w + 62, y + toggles.size() * h + 6, 0xCC000000);

        // Радужный заголовок
        int titleColor = rainbow(System.currentTimeMillis());
        ctx.drawText(textRenderer, RealSoftClient.NAME, x, y - 20, titleColor, true);

        for (int i = 0; i < toggles.size(); i++) {
            Toggle t = toggles.get(i);
            int yy = y + i * h;
            boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= yy && mouseY <= yy + h - 2;
            ctx.fill(x, yy, x + w, yy + h - 2, hover ? 0xFF2A2A2A : 0xFF1A1A1A);
            ctx.fill(x, yy, x + 3, yy + h - 2, t.module.enabled ? t.color : 0xFF555555);

            int textColor = t.module.enabled ? t.color : 0xFFAAAAAA;
            ctx.drawText(textRenderer, t.name + (t.module.enabled ? " ON" : " OFF"), x + 8, yy + 5, textColor, false);

            if (t.module == RealSoftClient.killAura) {
                int bx = x + w + 4;
                boolean bhover = mouseX >= bx && mouseX <= bx + 52 && mouseY >= yy && mouseY <= yy + h - 2;
                ctx.fill(bx, yy, bx + 52, yy + h - 2, bhover ? 0xFF3A3A3A : 0xFF222222);
                ctx.drawText(textRenderer, "ПВП: " + RealSoftClient.killAura.pvpLabel(), bx + 4, yy + 5, 0xFFFFDD55, false);
            }
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    private int rainbow(long ms) {
        float hue = (ms % 4000L) / 4000f;
        return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 1f, 1f);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = winX, y = winY, w = 140, h = 20;

        // Заголовок — зона перетаскивания
        if (mx >= x - 6 && mx <= x + w + 62 && my >= y - 26 && my <= y - 4) {
            dragging = true;
            dragOffX = (int) mx - winX;
            dragOffY = (int) my - winY;
            return true;
        }

        for (int i = 0; i < toggles.size(); i++) {
            int yy = y + i * h;
            Toggle t = toggles.get(i);

            if (mx >= x && mx <= x + w && my >= yy && my <= yy + h - 2) {
                t.module.toggle();
                return true;
            }

            if (t.module == RealSoftClient.killAura) {
                int bx = x + w + 4;
                if (mx >= bx && mx <= bx + 52 && my >= yy && my <= yy + h - 2) {
                    RealSoftClient.killAura.togglePvp();
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            winX = (int) mx - dragOffX;
            winY = (int) my - dragOffY;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }

    private record Toggle(String name, com.realsoft.op.Module module, int color) {}
}
