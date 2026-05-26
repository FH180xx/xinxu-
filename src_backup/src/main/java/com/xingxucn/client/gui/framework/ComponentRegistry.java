package com.xingxucn.client.gui.framework;

import com.xingxucn.client.gui.component.ExpandableGroup;
import com.xingxucn.client.modules.Setting;

import java.awt.Color;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * 组件注册器 - 为模块提供可注册设置的接口
 */
public interface ComponentRegistry {
    /**
     * 添加下拉列表（单选）
     * @param label 标签文本
     * @param options 选项列表
     * @param onChanged 选中索引变化回调
     */
    void addDropdown(String label, String[] options, IntConsumer onChanged);

    /**
     * 添加多选框
     * @param label 标签文本
     * @param options 选项列表
     * @param onChanged 选中集合变化回调
     */
    void addCheckboxGroup(String label, String[] options, Consumer<java.util.Set<Integer>> onChanged);

    /**
     * 添加数值滑块
     * @param label 标签文本
     * @param min 最小值
     * @param max 最大值
     * @param defaultValue 默认值
     * @param onChanged 值变化回调
     */
    void addSlider(String label, double min, double max, double defaultValue, Consumer<Double> onChanged);

    /**
     * 添加数值滑块（带依赖可见性）
     * @param label 标签文本
     * @param min 最小值
     * @param max 最大值
     * @param defaultValue 默认值
     * @param onChanged 值变化回调
     * @param dependency 依赖条件
     */
    default void addSlider(String label, double min, double max, double defaultValue, Consumer<Double> onChanged, Setting.Dependency dependency) {
        addSlider(label, min, max, defaultValue, onChanged);
    }

    /**
     * 添加开关切换
     * @param label 标签文本
     * @param defaultValue 默认值
     * @param onChanged 值变化回调
     */
    void addToggle(String label, boolean defaultValue, Consumer<Boolean> onChanged);

    /**
     * 添加可展开分组
     * @param label 分组标题
     * @return 展开分组对象，用于向其中添加子组件
     */
    ExpandableGroup addExpandable(String label);

    /**
     * 添加颜色选择器
     * @param label 标签文本
     * @param defaultValue 默认颜色
     * @param onChanged 颜色变化回调
     */
    default void addColor(String label, Color defaultValue, Consumer<Color> onChanged) {}
}
