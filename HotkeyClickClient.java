package com.example.hotkeyclick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class HotkeyClickClient implements ClientModInitializer {
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("hotkeyclick", "main"));

    private static KeyBinding modifier, key4, key5, keyR;
    private int lastSlot = -1;

    @Override
    public void onInitializeClient() {
        modifier = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hotkeyclick.modifier", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, CATEGORY));
        key4 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hotkeyclick.key4", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_4, CATEGORY));
        key5 = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hotkeyclick.key5", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_5, CATEGORY));
        keyR = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hotkeyclick.keyr", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.currentScreen != null) {
            lastSlot = -1;
            return;
        }

        int slot = client.player.getInventory().getSelectedSlot();
        boolean held = modifier.isPressed();

        // 수식키를 누르고 있는 동안 4/5로 핫바가 바뀌면 원래 슬롯으로 되돌림
        if (held && lastSlot != -1 && slot != lastSlot) {
            client.player.getInventory().setSelectedSlot(lastSlot);
            slot = lastSlot;
        }
        lastSlot = slot;

        boolean triggered = false;
        while (key4.wasPressed()) triggered = true;
        while (key5.wasPressed()) triggered = true;
        while (keyR.wasPressed()) triggered = true;

        if (held && triggered) {
            // 우클릭(사용 키) 입력 1회 발생
            KeyBinding.onKeyPressed(
                    InputUtil.fromTranslationKey(client.options.useKey.getBoundKeyTranslationKey()));
        }
    }
}
