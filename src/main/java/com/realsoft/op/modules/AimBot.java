package com.realsoft.op.modules;

import com.realsoft.op.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class AimBot extends Module {
    public AimBot() { super("AimBot"); }
    public float speed = 0.25f;
    public float range = 8.0f;

    @Override
    public void onTick() {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        PlayerEntity target = null;
        double best = range * range;

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive()) continue;
            if (p.isInvisible()) continue;
            double d = mc.player.squaredDistanceTo(p);
            if (d < best) {
                best = d;
                target = p;
            }
        }

        if (target == null) return;

        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose())) - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dz = target.getZ() - mc.player.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));

        float curYaw = mc.player.getYaw();
        float curPitch = mc.player.getPitch();

        float newYaw = curYaw + MathHelper.wrapDegrees(yaw - curYaw) * speed;
        float newPitch = curPitch + (pitch - curPitch) * speed;

        mc.player.setYaw(newYaw);
        mc.player.setPitch(newPitch);
    }
}
