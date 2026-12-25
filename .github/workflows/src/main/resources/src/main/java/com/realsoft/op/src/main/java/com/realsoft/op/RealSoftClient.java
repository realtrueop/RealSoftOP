package com.realsoft.op;

import com.realsoft.op.gui.ClickGUI;
import com.realsoft.op.modules.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class RealSoftClient implements ClientModInitializer {
    public static final String NAME = "RealSoftOP";
    public static AimBot aimBot;
    public static Scaffold scaffold;
    public static KillAura killAura;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        aimBot = new AimBot();
        scaffold = new Scaffold();
        killAura = new KillAura();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.realsoftop.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "RealSoftOP"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGUI());
            }
            if (client.player == null) return;
            aimBot.onTick();
            scaffold.onTick();
            killAura.onTick();
        });
    }
}
