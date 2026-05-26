package com.xingxucn.client.render;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * 统一3D世界渲染工具 - 占位实现
 * 1.21.11 Fabric的3D世界渲染需要通过WorldRenderer Mixin注入实现
 * 此为占位版本，防止编译错误
 */
public class WorldRenderUtils {

    public static void init() {
        System.out.println("[WorldRenderUtils] Initialized");
    }

    public static void drawFilledBox(MatrixStack matrices, Box box, int color) {
        // 占位实现 - 3D渲染需要正确的WorldRenderer Mixin
    }

    public static void drawFilledFadeBox(MatrixStack matrices, Box box, int colorTop, int colorBottom) {
        // 占位实现
    }

    public static void drawOutlineBox(MatrixStack matrices, Box box, int color, float lineWidth) {
        // 占位实现
    }

    public static void drawLine(MatrixStack matrices, Vec3d from, Vec3d to, int color) {
        // 占位实现
    }
}