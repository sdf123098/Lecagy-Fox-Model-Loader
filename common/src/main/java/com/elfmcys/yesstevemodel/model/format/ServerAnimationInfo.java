package com.elfmcys.yesstevemodel.model.format;

import it.unimi.dsi.fastutil.objects.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ServerAnimationInfo {

    // 动画的文件前缀 + 里面所有的动画名字
    private final Map<String, Set<String>> animations;

    // 模型的材质名字
    private final List<String> textures;

    public ServerAnimationInfo(Map<String, String[]> animations, String[] textures) {
        Object2ObjectOpenHashMap<String, Set<String>> animMap = new Object2ObjectOpenHashMap<>();
        for (Map.Entry<String, String[]> entry : animations.entrySet()) {
            ObjectOpenHashSet<String> set = new ObjectOpenHashSet<>();
            for (String s : entry.getValue()) {
                set.add(s);
            }
            animMap.put(entry.getKey(), ObjectSets.unmodifiable(set));
        }
        this.animations = Object2ObjectMaps.unmodifiable(animMap);
        ObjectArrayList<String> texList = new ObjectArrayList<>();
        for (String t : textures) {
            texList.add(t);
        }
        this.textures = ObjectLists.unmodifiable(texList);
    }

    public Map<String, Set<String>> getAnimations() {
        return this.animations;
    }

    public List<String> getTextures() {
        return this.textures;
    }
}