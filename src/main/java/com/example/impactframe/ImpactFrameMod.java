package com.example.impactframe;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class ImpactFrameMod implements ClientModInitializer {
    public static final String MOD_ID = "impactframe";
    public static int remainingTicks = 0;
    public static int maxTicks = 0;
    private static KeyMapping testKey;

    @Override
    public void onInitializeClient() {
        new ImpactRenderer().onInitializeClient();

        // テスト用キー (Iキー)
        testKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.impactframe.trigger",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_I,
                "category.impactframe.main"
        ));

        // メイスで攻撃した時の判定
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() && player.getMainHandItem().is(Items.MACE)) {
                if (player.fallDistance > 1.5f) {
                    // スマッシュ攻撃（落下1.5ブロック以上）：落下距離に応じて長め・強めに発動
                    int ticks = Math.min(8, 4 + (int) (player.fallDistance / 10.0f));
                    triggerImpact(ticks);
                } else {
                    // 通常殴りでも軽く3ティック発動
                    triggerImpact(3);
                }
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (testKey.consumeClick()) {
                triggerImpact(5);
            }
            if (remainingTicks > 0) {
                remainingTicks--;
            }
        });
    }

    public static void triggerImpact(int ticks) {
        remainingTicks = Math.max(remainingTicks, ticks);
        maxTicks = Math.max(maxTicks, ticks);
    }
}
