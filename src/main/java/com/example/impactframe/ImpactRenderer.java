package com.example.impactframe;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import org.joml.Matrix4f;

import java.util.Random;

public class ImpactRenderer implements ClientModInitializer {
    private static final Random RANDOM = new Random();

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(this::onHudRender);
    }

    private void onHudRender(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (ImpactFrameMod.remainingTicks <= 0) return;

        Minecraft mc = Minecraft.getInstance();
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        // 1. 発動直後の瞬間：赤黒フラッシュオーバーレイ
        boolean isFirstFrame = (ImpactFrameMod.remainingTicks == ImpactFrameMod.maxTicks);
        if (isFirstFrame) {
            graphics.fill(0, 0, width, height, 0x99DC0018);
        } else {
            graphics.fill(0, 0, width, height, 0x443A0008);
        }

        float cx = width / 2.0f;
        float cy = height / 2.0f;
        float maxRadius = (float) Math.hypot(cx, cy) * 1.18f;
        float innerRadius = Math.min(width, height) * 0.20f;

        RANDOM.setSeed(mc.level != null ? mc.level.getGameTime() * 7919L + ImpactFrameMod.remainingTicks : ImpactFrameMod.remainingTicks);

        int lineCount = 110;
        Matrix4f pose = graphics.pose().last().pose();

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < lineCount; i++) {
            double baseAngle = (Math.PI * 2.0 * i) / lineCount;
            double jitter = (RANDOM.nextDouble() - 0.5) * 0.045;
            double angle = baseAngle + jitter;

            double halfSpread = 0.006 + RANDOM.nextDouble() * 0.024;
            float startR = innerRadius + RANDOM.nextFloat() * (maxRadius * 0.32f);
            float endR = maxRadius;

            float xTip = cx + (float) Math.cos(angle) * startR;
            float yTip = cy + (float) Math.sin(angle) * startR;

            float xLeft = cx + (float) Math.cos(angle - halfSpread) * endR;
            float yLeft = cy + (float) Math.sin(angle - halfSpread) * endR;

            float xRight = cx + (float) Math.cos(angle + halfSpread) * endR;
            float yRight = cy + (float) Math.sin(angle + halfSpread) * endR;

            int alpha = 225 + RANDOM.nextInt(31);
            int color;
            if (RANDOM.nextFloat() < 0.25f) {
                int r = 210 + RANDOM.nextInt(46);
                int g = RANDOM.nextInt(25);
                int b = 15 + RANDOM.nextInt(25);
                color = (alpha << 24) | (r << 16) | (g << 8) | b;
            } else {
                color = (alpha << 24) | 0x050002;
            }

            buffer.addVertex(pose, xTip, yTip, 0).setColor(color);
            buffer.addVertex(pose, xLeft, yLeft, 0).setColor(color);
            buffer.addVertex(pose, xRight, yRight, 0).setColor(color);
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(CoreShaders.POSITION_COLOR);
        RenderSystem.disableDepthTest();

        MeshData mesh = buffer.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();

        // 2. 二重の赤黒コマ枠
        int outerBorder = 7;
        int innerBorder = 3;
        int blackColor = 0xFF050002;
        int redColor = 0xFFE6001E;

        graphics.fill(0, 0, width, outerBorder, blackColor);
        graphics.fill(0, height - outerBorder, width, height, blackColor);
        graphics.fill(0, 0, outerBorder, height, blackColor);
        graphics.fill(width - outerBorder, 0, width, height, blackColor);

        graphics.fill(outerBorder, outerBorder, width - outerBorder, outerBorder + innerBorder, redColor);
        graphics.fill(outerBorder, height - outerBorder - innerBorder, width - outerBorder, height - outerBorder, redColor);
        graphics.fill(outerBorder, outerBorder, outerBorder + innerBorder, height - outerBorder, redColor);
        graphics.fill(width - outerBorder - innerBorder, outerBorder, width - outerBorder, height - outerBorder, redColor);
    }
}
