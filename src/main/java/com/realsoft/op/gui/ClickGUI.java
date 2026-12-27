package com.realsoft.op.gui;

import com.realsoft.op.RealSoftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ClickGUI extends Screen {
    private final List<Toggle> toggles = new ArrayList<>();

    public ClickGUI() { super(Text.literal(RealSoftClient.NAME)); }

    @Override
    protected void init() {
        toggles.clear();
        toggles.add(new Toggle("AimBot", RealSoftClient.aimBot));
        toggles.add(new Toggle("Scaffold", RealSoftClient.scaffold));
        toggles.add(new Toggle("KillAura", RealSoftClient.killAura));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx);
        int x = 20, y = 20, w = 140, h = 20;
        ctx.fill(x - 6, y - 26, x + w + 6, y + toggles.size() * h + 26, 0xCC000000);
        ctx.drawText(textRenderer, RealSoftClient.NAME, x, y - 20, 0xFF00FF88, true);

        for (int i = 0; i < toggles.size(); i++) {
            Toggle t = toggles.get(i);
            int yy = y + i * h;
            boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= yy && mouseY <= yy + h - 2;
            ctx.fill(x, yy, x + w, yy + h - 2, hover ? 0xFF2A2A2A : 0xFF1A1A1A);
            ctx.fill(x, yy, x + 3, yy + h - 2, t.module.enabled ? 0xFF00FF88 : 0xFF555555);
            ctx.drawText(textRenderer, t.name + (t.module.enabled ? " ON" : " OFF"), x + 8, yy + 5,
                    t.module.enabled ? 0xFF00FF88 : 0xFFAAAAAA, false);

            if (t.module == RealSoftClient.killAura) {
                int bx = x + w + 4;
                boolean bhover = mouseX >= bx && mouseX <= bx + 52 && mouseY >= yy && mouseY <= yy + h - 2;
                ctx.fill(bx, yy, bx + 52, yy + h - 2, bhover ? 0xFF3A3A3A : 0xFF222222);
                ctx.drawText(textRenderer, "ПВП: " + RealSoftClient.killAura.pvpLabel(), bx + 4, yy + 5, 0xFFFFDD55, false);
            }
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = 20, y = 20, w = 140, h = 20;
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
    public boolean shouldPause() { return false; }

    private record Toggle(String name, com.realsoft.op.Module module) {}
}
