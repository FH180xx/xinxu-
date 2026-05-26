package com.xingxucn.client.render.vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 贝塞尔曲线字体渲染器 - 实现单路径连笔字渲染
 * 基于矢量路径，支持线条粗细渐变、路径生长动画
 */
public class BezierFontRenderer {
    
    private static BezierFontRenderer instance;
    private final Map<Character, GlyphPath> glyphCache = new HashMap<>();
    private float animationProgress = 1.0f;
    
    public static BezierFontRenderer getInstance() {
        if (instance == null) {
            instance = new BezierFontRenderer();
            instance.initGlyphs();
        }
        return instance;
    }
    
    private BezierFontRenderer() {}
    
    /**
     * 初始化常用字符的贝塞尔曲线路径
     * 每个字符由多个控制点定义，形成丝滑的连笔效果
     */
    private void initGlyphs() {
        // 数字 0-9
        glyphCache.put('0', createGlyph0());
        glyphCache.put('1', createGlyph1());
        glyphCache.put('2', createGlyph2());
        glyphCache.put('3', createGlyph3());
        glyphCache.put('4', createGlyph4());
        glyphCache.put('5', createGlyph5());
        glyphCache.put('6', createGlyph6());
        glyphCache.put('7', createGlyph7());
        glyphCache.put('8', createGlyph8());
        glyphCache.put('9', createGlyph9());
        
        // 常用字母
        for (char c = 'A'; c <= 'Z'; c++) {
            glyphCache.put(c, createSimpleGlyph(c));
        }
        for (char c = 'a'; c <= 'z'; c++) {
            glyphCache.put(c, createSimpleGlyph(c));
        }
        
        // 符号
        glyphCache.put('.', createDot());
        glyphCache.put('/', createSlash());
        glyphCache.put(' ', createSpace());
    }
    
    private GlyphPath createGlyph0() {
        GlyphPath path = new GlyphPath(10, 16);
        // 椭圆形路径 - 一笔成型
        path.moveTo(5, 2);
        path.cubicTo(8, 2, 9, 5, 9, 8);
        path.cubicTo(9, 11, 8, 14, 5, 14);
        path.cubicTo(2, 14, 1, 11, 1, 8);
        path.cubicTo(1, 5, 2, 2, 5, 2);
        return path;
    }
    
    private GlyphPath createGlyph1() {
        GlyphPath path = new GlyphPath(8, 16);
        path.moveTo(6, 2);
        path.lineTo(2, 5);
        path.lineTo(2, 14);
        path.lineTo(6, 14);
        return path;
    }
    
    private GlyphPath createGlyph2() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(2, 4);
        path.cubicTo(2, 2, 8, 2, 8, 4);
        path.cubicTo(8, 7, 2, 8, 2, 11);
        path.lineTo(8, 11);
        path.cubicTo(8, 14, 2, 14, 2, 16);
        return path;
    }
    
    private GlyphPath createGlyph3() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(2, 3);
        path.cubicTo(8, 2, 8, 7, 5, 8);
        path.cubicTo(9, 9, 9, 14, 5, 14);
        path.cubicTo(2, 14, 2, 12, 3, 11);
        return path;
    }
    
    private GlyphPath createGlyph4() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(6, 2);
        path.lineTo(2, 8);
        path.lineTo(8, 8);
        path.moveTo(8, 2);
        path.lineTo(8, 16);
        path.moveTo(2, 11);
        path.lineTo(8, 11);
        return path;
    }
    
    private GlyphPath createGlyph5() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(8, 2);
        path.lineTo(2, 2);
        path.lineTo(2, 7);
        path.cubicTo(8, 7, 8, 11, 5, 11);
        path.cubicTo(2, 11, 2, 14, 8, 14);
        return path;
    }
    
    private GlyphPath createGlyph6() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(7, 2);
        path.cubicTo(3, 2, 2, 6, 2, 10);
        path.cubicTo(2, 14, 5, 14, 8, 14);
        path.cubicTo(9, 14, 9, 11, 8, 11);
        path.cubicTo(6, 11, 5, 13, 5, 11);
        path.cubicTo(5, 8, 8, 7, 8, 4);
        path.cubicTo(8, 3, 7, 2, 7, 2);
        return path;
    }
    
    private GlyphPath createGlyph7() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(2, 2);
        path.lineTo(8, 2);
        path.lineTo(4, 16);
        return path;
    }
    
    private GlyphPath createGlyph8() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(5, 8);
        path.cubicTo(8, 6, 8, 2, 5, 2);
        path.cubicTo(2, 2, 2, 6, 5, 8);
        path.cubicTo(2, 10, 2, 14, 5, 14);
        path.cubicTo(8, 14, 8, 10, 5, 8);
        return path;
    }
    
    private GlyphPath createGlyph9() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(3, 14);
        path.cubicTo(7, 14, 8, 10, 8, 6);
        path.cubicTo(8, 2, 5, 2, 2, 2);
        path.cubicTo(1, 2, 1, 5, 2, 5);
        path.cubicTo(4, 5, 5, 3, 5, 5);
        path.cubicTo(5, 8, 2, 9, 2, 11);
        path.cubicTo(2, 14, 5, 14, 8, 14);
        return path;
    }
    
    private GlyphPath createDot() {
        GlyphPath path = new GlyphPath(4, 4);
        path.moveTo(2, 2);
        path.lineTo(2, 2);
        return path;
    }
    
    private GlyphPath createSlash() {
        GlyphPath path = new GlyphPath(10, 16);
        path.moveTo(7, 2);
        path.lineTo(3, 16);
        return path;
    }
    
    private GlyphPath createSpace() {
        return new GlyphPath(5, 16);
    }
    
    /**
     * 创建简单字符的默认路径
     * 对于未定义的字符，返回一个简单的占位符
     */
    private GlyphPath createSimpleGlyph(char c) {
        GlyphPath path = new GlyphPath(10, 16);
        // 创建一个简单的方框作为占位符
        path.moveTo(2, 2);
        path.lineTo(8, 2);
        path.lineTo(8, 14);
        path.lineTo(2, 14);
        path.lineTo(2, 2);
        return path;
    }
    
    /**
     * 获取字符的宽度
     */
    public float getCharWidth(char c, float size) {
        GlyphPath glyph = glyphCache.get(c);
        if (glyph == null) return size * 0.6f;
        return glyph.width * size / 10f;
    }
    
    /**
     * 测量字符串宽度
     */
    public float measureString(String text, float size) {
        float width = 0;
        for (char c : text.toCharArray()) {
            width += getCharWidth(c, size);
        }
        return width;
    }
    
    /**
     * 设置动画进度 (0.0 - 1.0)
     * 用于实现路径生长动画效果
     */
    public void setAnimationProgress(float progress) {
        this.animationProgress = Math.max(0f, Math.min(1f, progress));
    }
    
    public float getAnimationProgress() {
        return animationProgress;
    }
    
    /**
     * 获取字符的路径点集合
     */
    public GlyphPath getGlyphPath(char c) {
        return glyphCache.get(c);
    }
    
    /**
     * 贝塞尔曲线路径定义
     */
    public static class GlyphPath {
        public final float width;
        public final float height;
        public final List<BezierCommand> commands = new ArrayList<>();
        private float currentX = 0, currentY = 0;
        
        public GlyphPath(float width, float height) {
            this.width = width;
            this.height = height;
        }
        
        public void moveTo(float x, float y) {
            commands.add(new MoveTo(x, y));
            currentX = x;
            currentY = y;
        }
        
        public void lineTo(float x, float y) {
            commands.add(new LineTo(currentX, currentY, x, y));
            currentX = x;
            currentY = y;
        }
        
        public void cubicTo(float cx1, float cy1, float cx2, float cy2, float x, float y) {
            commands.add(new CubicTo(currentX, currentY, cx1, cy1, cx2, cy2, x, y));
            currentX = x;
            currentY = y;
        }
        
        public int getTotalPoints() {
            int count = 0;
            for (BezierCommand cmd : commands) {
                count += cmd.getPointCount();
            }
            return count;
        }
        
        /**
         * 将路径转换为OpenGL顶点数组
         * 返回格式: [x1, y1, thickness1, x2, y2, thickness2, ...]
         */
        public float[] toVertexArray(float offsetX, float offsetY, float scale, float lineWidth, float progress) {
            List<Float> vertices = new ArrayList<>();
            int targetPoints = (int)(getTotalPoints() * progress);
            int currentPoint = 0;
            
            for (BezierCommand cmd : commands) {
                if (currentPoint >= targetPoints) break;
                float[] points = cmd.toPoints();
                
                for (int i = 0; i < points.length; i += 2) {
                    if (currentPoint >= targetPoints) break;
                    vertices.add(points[i] * scale + offsetX);
                    vertices.add(points[i + 1] * scale + offsetY);
                    vertices.add(lineWidth);
                    currentPoint++;
                }
            }
            
            float[] result = new float[vertices.size()];
            for (int i = 0; i < vertices.size(); i++) {
                result[i] = vertices.get(i);
            }
            return result;
        }
    }
    
    public interface BezierCommand {
        float[] toPoints();
        int getPointCount();
    }
    
    public static class MoveTo implements BezierCommand {
        public final float x, y;
        
        public MoveTo(float x, float y) {
            this.x = x;
            this.y = y;
        }
        
        @Override
        public float[] toPoints() {
            return new float[]{x, y};
        }
        
        @Override
        public int getPointCount() {
            return 1;
        }
    }
    
    public static class LineTo implements BezierCommand {
        public final float x0, y0, x1, y1;
        
        public LineTo(float x0, float y0, float x1, float y1) {
            this.x0 = x0;
            this.y0 = y0;
            this.x1 = x1;
            this.y1 = y1;
        }
        
        @Override
        public float[] toPoints() {
            // 线性插值生成更多点
            int steps = 8;
            float[] points = new float[steps * 2];
            for (int i = 0; i < steps; i++) {
                float t = i / (float)(steps - 1);
                points[i * 2] = x0 + (x1 - x0) * t;
                points[i * 2 + 1] = y0 + (y1 - y0) * t;
            }
            return points;
        }
        
        @Override
        public int getPointCount() {
            return 8;
        }
    }
    
    public static class CubicTo implements BezierCommand {
        public final float x0, y0, cx1, cy1, cx2, cy2, x1, y1;
        
        public CubicTo(float x0, float y0, float cx1, float cy1, float cx2, float cy2, float x1, float y1) {
            this.x0 = x0;
            this.y0 = y0;
            this.cx1 = cx1;
            this.cy1 = cy1;
            this.cx2 = cx2;
            this.cy2 = cy2;
            this.x1 = x1;
            this.y1 = y1;
        }
        
        @Override
        public float[] toPoints() {
            // 三次贝塞尔曲线插值
            int steps = 16;
            float[] points = new float[steps * 2];
            for (int i = 0; i < steps; i++) {
                float t = i / (float)(steps - 1);
                float mt = 1 - t;
                float mt2 = mt * mt;
                float mt3 = mt2 * mt;
                float t2 = t * t;
                float t3 = t2 * t;
                
                points[i * 2] = mt3 * x0 + 3 * mt2 * t * cx1 + 3 * mt * t2 * cx2 + t3 * x1;
                points[i * 2 + 1] = mt3 * y0 + 3 * mt2 * t * cy1 + 3 * mt * t2 * cy2 + t3 * y1;
            }
            return points;
        }
        
        @Override
        public int getPointCount() {
            return 16;
        }
    }
}
