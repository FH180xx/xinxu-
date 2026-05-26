package com.xingxucn.client.graphics.util;

import net.minecraft.util.Identifier;

public class ShaderLocationUtils {
    
    private static final String MOD_ID = "aurora";
    
    public static Identifier getIdentifier(String path) {
        return Identifier.of(MOD_ID, path);
    }
    
    public static Identifier getShaderIdentifier(String name) {
        return Identifier.of(MOD_ID, "shaders/core/" + name);
    }
    
    public static Identifier getPipelineIdentifier(String name) {
        return Identifier.of(MOD_ID, "pipelines/" + name);
    }
}
