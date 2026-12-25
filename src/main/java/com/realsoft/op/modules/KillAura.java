package com.realsoft.op.modules;

import com.realsoft.op.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class KillAura extends Module {
    public KillAura() { super("KillAura"); }
    public float range = 4.0f;
    public float fov = 45.0f; // угол в градусах, в пределах которого цель считается "под прицелом"
    public int delayTicks = 2;
    private int tick = 0;

    @Override
    public void onTick() {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        tick++;
        if (tick < delayTicks) return;
        tick = 0;

        LivingEntity target = null;
        double best = range * range;

        Vec3d eye = mc.player.getEyePos();
        Vec3d look = mc.player.getRotationVec(1.0f); // направление взгляда

        for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class, mc.player.getBoundingBox().expand(range), x -> x != mc.player && x.isAlive())) {
            if (!(e instanceof PlayerEntity)) continue; // только игроки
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
        if (mc.interactionManager != null) mc.interactionManager.attackEntity(mc.player, target);
    }
}
