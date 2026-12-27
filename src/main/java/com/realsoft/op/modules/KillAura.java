package com.realsoft.op.modules;

import com.realsoft.op.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class KillAura extends Module {
    public KillAura() { super("KillAura"); }
    public float range = 3.5f;
    public float fov = 60.0f;
    public boolean onlyPlayers = true;
    public int delayTicks = 1; // 1 тик = ~20 ударов в секунду; на 1.8-сервере это норм

    private int tick = 0;

    @Override
    public void onTick() {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        tick++;
        if (tick < delayTicks) return;
        tick = 0;

        LivingEntity target = null;
        double best = range * range;
        Vec3d eye = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVec(1.0f);

        for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class,
                mc.player.getBoundingBox().expand(range),
                x -> x != mc.player && x.isAlive())) {
            if (onlyPlayers && !(e instanceof PlayerEntity)) continue;
            double d = mc.player.squaredDistanceTo(e);
            if (d >= best) continue;

            Vec3d toTarget = e.getPos().add(0, e.getHeight() / 2, 0).subtract(eye).normalize();
            double dot = look.dotProduct(toTarget);
            double angle = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, dot))));
            if (angle > fov) continue;

            best = d;
            target = e;
        }

        if (target == null) return;

        mc.player.swingHand(Hand.MAIN_HAND);
        mc.interactionManager.attackEntity(mc.player, target);
    }
}
