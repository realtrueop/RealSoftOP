package com.realsoft.op.modules;

import com.realsoft.op.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class AimBot extends Module {
    public AimBot() { super("AimBot"); }
    public float speed = 2.5f;       // скорость доводки (больше = быстрее)
    public float range = 8.0f;
    public float fov = 120.0f;       // радиус в градусах, в котором ищем цель

    private PlayerEntity lastTarget = null;
    private float smoothYaw = 0f;
    private float smoothPitch = 0f;

    @Override
    public void onTick() {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        PlayerEntity target = null;
        double best = range * range;
        var eye = mc.player.getEyePos();
        var look = mc.player.getRotationVec(1.0f);

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive() || p.isInvisible()) continue;
            double d = mc.player.squaredDistanceTo(p);
            if (d >= best) continue;

            var toTarget = p.getPos().add(0, p.getHeight() / 2, 0).subtract(eye).normalize();
            double dot = look.dotProduct(toTarget);
            double angle = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, dot))));
            if (angle > fov) continue;

            best = d;
            target = p;
        }

        if (target == null) {
            lastTarget = null;
            return;
        }

        double dx = target.getX() - mc.player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose()))
                  - (mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose()));
        double dz = target.getZ() - mc.player.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, horiz));

        if (target != lastTarget) {
            smoothYaw = mc.player.getYaw();
            smoothPitch = mc.player.getPitch();
            lastTarget = target;
        }

        float deltaYaw = MathHelper.wrapDegrees(targetYaw - smoothYaw);
        float deltaPitch = targetPitch - smoothPitch;

        // Плавная доводка: делим на speed, чтобы шаг был мягким
        float stepYaw = deltaYaw / speed;
        float stepPitch = deltaPitch / speed;

        smoothYaw += stepYaw;
        smoothPitch += stepPitch;

        mc.player.setYaw(smoothYaw);
        mc.player.setPitch(MathHelper.clamp(smoothPitch, -90f, 90f));
    }
}
