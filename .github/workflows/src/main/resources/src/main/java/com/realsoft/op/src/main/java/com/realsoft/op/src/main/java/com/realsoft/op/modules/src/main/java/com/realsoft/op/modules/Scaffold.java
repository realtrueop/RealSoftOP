package com.realsoft.op.modules;

import com.realsoft.op.Module;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class Scaffold extends Module {
    public Scaffold() { super("Scaffold"); }

    @Override
    public void onTick() {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (!mc.player.isOnGround()) return;

        BlockPos under = mc.player.getBlockPos().down();
        if (mc.world.getBlockState(under).isAir()) {
            int slot = findBlockSlot(mc);
            if (slot == -1) return;
            mc.player.getInventory().selectedSlot = slot;
            BlockHitResult hit = new BlockHitResult(new Vec3d(under.getX() + 0.5, under.getY() + 1.0, under.getZ() + 0.5), Direction.UP, under, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private int findBlockSlot(MinecraftClient mc) {
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.getItem() instanceof BlockItem && Block.getBlockFromItem(s.getItem()) != Blocks.AIR) return i;
        }
        return -1;
    }
}
