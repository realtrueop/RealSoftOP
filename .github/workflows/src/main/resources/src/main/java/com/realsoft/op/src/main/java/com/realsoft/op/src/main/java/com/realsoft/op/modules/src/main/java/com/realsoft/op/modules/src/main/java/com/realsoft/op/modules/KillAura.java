package com.realsoft.op.modules;

import com.realsoft.op.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;

public class KillAura extends Module {
    public KillAura() { super("KillAura"); }
    public float range = 4.0f;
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
        for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class, mc.player.getBoundingBox().expand(range), x -> x != mc.player && x.isAlive())) {
            double d = mc.player.squaredDistanceTo(e);
            if (d < best) { best = d; target = e; }
        }
        if (target == null) return;
        mc.player.swingHand(Hand.MAIN_HAND);
        if (mc.interactionManager != null) mc.interactionManager.attackEntity(mc.player, target);
    }
}
