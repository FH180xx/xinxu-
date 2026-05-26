package com.xingxucn.standalone.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FeatureManager {
    private static FeatureManager instance;
    private List<Feature> features;
    private Map<String, Feature> featureMap;
    private List<FeatureChangeListener> listeners;

    public static FeatureManager getInstance() {
        if (instance == null) {
            instance = new FeatureManager();
        }
        return instance;
    }

    private FeatureManager() {
        features = new ArrayList<>();
        featureMap = new HashMap<>();
        listeners = new ArrayList<>();
        initDefaultFeatures();
    }

    private void initDefaultFeatures() {
        // 战斗分类
        addFeature(new Feature("combat_killaura", "KillAura", "战斗"));
        addFeature(new Feature("combat_aimassist", "AimAssist", "战斗"));
        addFeature(new Feature("combat_reach", "Reach", "战斗"));
        addFeature(new Feature("combat_velocity", "Velocity", "战斗"));
        
        // 玩家分类
        addFeature(new Feature("player_fly", "Fly", "玩家"));
        addFeature(new Feature("player_speed", "Speed", "玩家"));
        addFeature(new Feature("player_nofall", "NoFall", "玩家"));
        addFeature(new Feature("player_sprint", "Sprint", "玩家"));
        
        // 功能分类
        addFeature(new Feature("util_xray", "X-Ray", "功能"));
        addFeature(new Feature("util_fullbright", "Fullbright", "功能"));
        addFeature(new Feature("util_nuker", "Nuker", "功能"));
        addFeature(new Feature("util_autoarmor", "AutoArmor", "功能"));
    }

    public void addFeature(Feature feature) {
        features.add(feature);
        featureMap.put(feature.getId(), feature);
        notifyListeners();
    }

    public void removeFeature(String id) {
        Feature feature = featureMap.remove(id);
        if (feature != null) {
            features.remove(feature);
            notifyListeners();
        }
    }

    public Feature getFeature(String id) {
        return featureMap.get(id);
    }

    public List<Feature> getFeatures() {
        return new ArrayList<>(features);
    }

    public List<Feature> getFeaturesByCategory(String category) {
        List<Feature> result = new ArrayList<>();
        for (Feature feature : features) {
            if (feature.getCategory().equals(category)) {
                result.add(feature);
            }
        }
        return result;
    }

    public void toggleFeature(String id) {
        Feature feature = featureMap.get(id);
        if (feature != null) {
            feature.toggle();
            notifyListeners();
        }
    }

    public void setFeatureEnabled(String id, boolean enabled) {
        Feature feature = featureMap.get(id);
        if (feature != null) {
            feature.setEnabled(enabled);
            notifyListeners();
        }
    }

    public void addListener(FeatureChangeListener listener) {
        listeners.add(listener);
    }

    public void removeListener(FeatureChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (FeatureChangeListener listener : listeners) {
            listener.onFeatureChanged();
        }
    }

    public interface FeatureChangeListener {
        void onFeatureChanged();
    }
}
