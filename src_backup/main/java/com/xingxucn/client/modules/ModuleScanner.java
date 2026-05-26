package com.xingxucn.client.modules;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;
import java.util.stream.*;

/**
 * 模块扫描器 - 动态扫描 resources/modules 目录下的所有模块
 * 
 * 扫描流程：
 * 1. 定位 resources/modules 目录
 * 2. 获取所有子文件夹（分类文件夹，如"世界"、"战斗"等）
 * 3. 遍历每个子文件夹，读取其中的 .class 文件
 * 4. 通过反射加载 .class 文件，识别 Module 子类并实例化
 */
public class ModuleScanner {
    
    private static final String MODULES_BASE_PATH = "com/xingxucn/client/modules";
    
    /**
     * 扫描并返回所有发现的模块实例
     */
    public static List<GameModule> scanAllModules() {
        List<GameModule> modules = new ArrayList<>();
        
        try {
            // 获取模块基础包对应的URI
            ClassLoader classLoader = ModuleScanner.class.getClassLoader();
            URL url = classLoader.getResource(MODULES_BASE_PATH);
            
            if (url == null) {
                System.err.println("[ModuleScanner] 未找到模块目录: " + MODULES_BASE_PATH);
                return modules;
            }
            
            System.out.println("[ModuleScanner] 扫描模块目录: " + url);
            
            if ("jar".equals(url.getProtocol())) {
                // 开发环境：从JAR中扫描
                scanFromJar(url, modules);
            } else {
                // 生产环境：从文件系统扫描
                scanFromFileSystem(Paths.get(url.toURI()), modules);
            }
            
            System.out.println("[ModuleScanner] 共发现 " + modules.size() + " 个模块");
            
        } catch (Exception e) {
            System.err.println("[ModuleScanner] 扫描模块时出错: " + e.getMessage());
            e.printStackTrace();
        }
        
        return modules;
    }
    
    /**
     * 从文件系统扫描模块（开发/调试环境）
     */
    private static void scanFromFileSystem(Path modulesDir, List<GameModule> modules) {
        try {
            // 遍历modules目录下的所有一级子目录（分类文件夹）
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(modulesDir, Files::isDirectory)) {
                for (Path categoryDir : stream) {
                    scanCategoryDirectory(categoryDir, modules);
                }
            }
        } catch (IOException e) {
            System.err.println("[ModuleScanner] 扫描文件系统失败: " + e.getMessage());
        }
    }
    
    /**
     * 扫描分类目录下的所有模块类
     */
    private static void scanCategoryDirectory(Path categoryDir, List<GameModule> modules) {
        try {
            // 递归查找所有.class文件
            try (Stream<Path> walk = Files.walk(categoryDir)) {
                walk.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".class"))
                    .filter(path -> !path.toString().contains("$")) // 过滤内部类
                    .forEach(path -> {
                        try {
                            loadModuleFromClass(path, modules);
                        } catch (Exception e) {
                            System.err.println("[ModuleScanner] 加载模块失败 " + path + ": " + e.getMessage());
                        }
                    });
            }
        } catch (IOException e) {
            System.err.println("[ModuleScanner] 扫描分类目录失败 " + categoryDir + ": " + e.getMessage());
        }
    }
    
    /**
     * 从.class文件路径加载模块
     */
    private static void loadModuleFromClass(Path classFile, List<GameModule> modules) throws Exception {
        // 将文件路径转换为包路径
        Path modulesDir = classFile.getRoot().relativize(classFile).getParent();
        String classFileName = classFile.getFileName().toString();
        
        // 构建完整包路径
        String relativePath = modulesDir.toString().replace(File.separator, "/");
        int modulesIndex = relativePath.indexOf(MODULES_BASE_PATH);
        if (modulesIndex == -1) return;
        
        String packagePath = relativePath.substring(modulesIndex);
        String className = packagePath.replace('/', '.') + "." + classFileName.replace(".class", "");
        
        // 加载类并实例化
        Class<?> cls = Class.forName(className);
        
        // 检查是否是Module的子类且不是抽象类
        if (GameModule.class.isAssignableFrom(cls) && !java.lang.reflect.Modifier.isAbstract(cls.getModifiers())) {
            // 跳过ModuleManager和ModuleScanner本身
            if (cls == ModuleManager.class || cls == ModuleScanner.class) return;
            if (cls == GameModule.class) return;
            
            try {
                Object instance = cls.getDeclaredConstructor().newInstance();
                if (instance instanceof GameModule) {
                    modules.add((GameModule) instance);
                    System.out.println("[ModuleScanner] 加载模块: " + cls.getSimpleName() + " (分类: " + ((GameModule) instance).getCategory() + ")");
                }
            } catch (NoSuchMethodException e) {
                System.err.println("[ModuleScanner] 模块 " + className + " 缺少无参构造函数");
            }
        }
    }
    
    /**
     * 从JAR文件扫描模块（生产环境）
     */
    private static void scanFromJar(URL url, List<GameModule> modules) {
        try {
            String jarPath = url.getPath().substring(5, url.getPath().indexOf("!"));
            
            try (JarFile jarFile = new JarFile(URLDecoder.decode(jarPath, "UTF-8"))) {
                Enumeration<JarEntry> entries = jarFile.entries();
                
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();
                    
                    // 只处理modules目录下的.class文件
                    if (name.startsWith(MODULES_BASE_PATH + "/") && 
                        name.endsWith(".class") && 
                        !name.contains("$")) {
                        
                        String className = name.replace('/', '.').replace(".class", "");
                        
                        try {
                            Class<?> cls = Class.forName(className);
                            
                            if (GameModule.class.isAssignableFrom(cls) && 
                                !java.lang.reflect.Modifier.isAbstract(cls.getModifiers())) {
                                
                                if (cls == ModuleManager.class || cls == ModuleScanner.class) continue;
                                if (cls == GameModule.class) continue;
                                
                                try {
                                    Object instance = cls.getDeclaredConstructor().newInstance();
                                    if (instance instanceof GameModule) {
                                        modules.add((GameModule) instance);
                                        System.out.println("[ModuleScanner] 加载模块(JAR): " + cls.getSimpleName() + " (分类: " + ((GameModule) instance).getCategory() + ")");
                                    }
                                } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
                                    System.err.println("[ModuleScanner] 模块 " + className + " 实例化失败: " + e.getMessage());
                                }
                            }
                        } catch (ClassNotFoundException e) {
                            System.err.println("[ModuleScanner] 无法加载类 " + className + ": " + e.getMessage());
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[ModuleScanner] 扫描JAR文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有分类文件夹名称（用于UI显示）
     */
    public static List<String> getCategories() {
        List<GameModule> modules = scanAllModules();
        Set<String> categories = new LinkedHashSet<>();
        
        for (GameModule module : modules) {
            categories.add(module.getCategory());
        }
        
        return new ArrayList<>(categories);
    }
}
