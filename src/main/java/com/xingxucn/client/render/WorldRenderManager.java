package com.xingxucn.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 世界渲染管理器 - 统一管理所有3D世界渲染回调
 * 模块通过 register 注册自己的渲染逻辑
 * 在 WorldRendererMixin 中统一执行渲染
 */
public class WorldRenderManager {

    private static final List<Consumer<RenderContext>> renderCallbacks = new ArrayList<>();

    /**
     * 渲染上下文，提供给模块使用
     */
    public static class RenderContext {
        private final MatrixStack matrices;
        private final Camera camera;

        public RenderContext(MatrixStack matrices, Camera camera) {
            this.matrices = matrices;
            this.camera = camera;
        }

        public MatrixStack matrices() { return matrices; }
        public Camera camera() { return camera; }
    }

    /**
     * 注册一个世界渲染回调
     */
    public static void register(Consumer<RenderContext> callback) {
        renderCallbacks.add(callback);
    }

    /**
     * 执行所有注册的渲染回调
     * 由 WorldRendererMixin 调用
     */
    public static void render(MatrixStack matrices, Camera camera) {
        if (renderCallbacks.isEmpty()) return;

        RenderContext context = new RenderContext(matrices, camera);
        for (Consumer<RenderContext> callback : renderCallbacks) {
            try {
                callback.accept(context);
            } catch (Exception e) {
                // 忽略渲染错误，防止崩溃
            }
        }
    }
}