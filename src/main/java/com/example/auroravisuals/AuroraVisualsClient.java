package com.example.auroravisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AuroraVisualsClient implements ClientModInitializer {

    public static boolean fullbrightEnabled = false;
    public static boolean autoSprintEnabled = true;
    public static boolean auroraEnabled = true;
    public static boolean noHurtCamEnabled = true;
    public static boolean hudEnabled = true;

    private static double savedGamma = 1.0;

    private static KeyBinding toggleFullbrightKey;
    private static KeyBinding toggleAutoSprintKey;
    private static KeyBinding toggleAuroraKey;
    private static KeyBinding toggleNoHurtCamKey;
    private static KeyBinding toggleHudKey;

    @Override
    public void onInitializeClient() {
        String category = "Aurora Visuals";

        toggleFullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auroravisuals.fullbright", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        toggleAutoSprintKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auroravisuals.autosprint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        toggleAuroraKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auroravisuals.aurora", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
        toggleNoHurtCamKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auroravisuals.nohurtcam", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auroravisuals.hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(AuroraSkyRenderer::render);
        AuroraHudRenderer.register();
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null) return;

        while (toggleFullbrightKey.wasPressed()) {
            fullbrightEnabled = !fullbrightEnabled;
            if (fullbrightEnabled) savedGamma = client.options.getGamma().getValue();
            else client.options.getGamma().setValue(savedGamma);
            sendStatus(client, "Fullbright", fullbrightEnabled);
        }

        while (toggleAutoSprintKey.wasPressed()) {
            autoSprintEnabled = !autoSprintEnabled;
            sendStatus(client, "AutoSprint", autoSprintEnabled);
        }

        while (toggleAuroraKey.wasPressed()) {
            auroraEnabled = !auroraEnabled;
            sendStatus(client, "Custom Sky", auroraEnabled);
        }

        while (toggleNoHurtCamKey.wasPressed()) {
            noHurtCamEnabled = !noHurtCamEnabled;
            sendStatus(client, "NoHurtCam", noHurtCamEnabled);
        }

        while (toggleHudKey.wasPressed()) {
            hudEnabled = !hudEnabled;
            sendStatus(client, "HUD", hudEnabled);
        }

        if (fullbrightEnabled) {
            client.options.getGamma().setValue(16.0);
        }

        if (autoSprintEnabled && client.options.forwardKey.isPressed()
                && !client.player.isSneaking()
                && !client.player.horizontalCollision
                && client.player.getHungerManager().getFoodLevel() > 6) {
            client.player.setSprinting(true);
        }
    }

    private void sendStatus(MinecraftClient client, String name, boolean state) {
        client.player.sendMessage(
                Text.literal("§b[Aurora] §f" + name + ": " + (state ? "§aON" : "§cOFF")),
                true
        );
    }
}
