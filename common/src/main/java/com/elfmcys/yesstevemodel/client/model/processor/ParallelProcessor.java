package com.elfmcys.yesstevemodel.client.model.processor;

import com.elfmcys.yesstevemodel.client.model.ModelResourceBundle;
import com.elfmcys.yesstevemodel.geckolib3.core.controller.IAnimationController;
import com.elfmcys.yesstevemodel.client.entity.GeoEntity;
import com.elfmcys.yesstevemodel.geckolib3.core.builder.Animation;
import com.elfmcys.yesstevemodel.client.model.AnimationDataProvider;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMaps;
import it.unimi.dsi.fastutil.objects.Object2ReferenceRBTreeMap;
import com.elfmcys.yesstevemodel.util.TriFunction;

import java.util.function.Predicate;
import java.util.regex.Pattern;

public class ParallelProcessor<T extends GeoEntity<?>, TModel> implements ModelProcessor<T, TModel> {

    private final String prefix;

    private final String slotName;

    private final Predicate<String> animationEntryMatcher;

    private final Predicate<String> controllerEntryMatcher;

    private final Predicate<String> animationNameMatcher;

    private final AnimationDataProvider<TModel> animationDataProvider;

    private final TriFunction<String, T, String, IAnimationController<T>> controllerFactory;

    public ParallelProcessor(String prefix, String slotName, boolean allowExtraSlots, AnimationDataProvider<TModel> animationDataProvider, TriFunction<String, T, String, IAnimationController<T>> controllerFactory) {
        this.prefix = prefix;
        this.slotName = slotName;
        if (allowExtraSlots) {
            this.animationEntryMatcher = asMatchPredicate(Pattern.compile(String.format("^%s\\.%s_.+", prefix, slotName)));
            this.controllerEntryMatcher = asMatchPredicate(Pattern.compile(String.format("^%s_ctrl_%s_.+", prefix, slotName)));
        } else {
            this.animationEntryMatcher = asMatchPredicate(Pattern.compile(String.format("^%s\\.%s_[0-7]$", prefix, slotName)));
            this.controllerEntryMatcher = asMatchPredicate(Pattern.compile(String.format("^%s_ctrl_%s_[0-7]$", prefix, slotName)));
        }
        this.animationNameMatcher = asMatchPredicate(Pattern.compile(String.format("^%s[0-7]$", slotName)));
        this.animationDataProvider = animationDataProvider;
        this.controllerFactory = controllerFactory;
    }

    private static Predicate<String> asMatchPredicate(Pattern pattern) {
        return input -> pattern.matcher(input).matches();
    }

    @Override
    public ControllerFactory<T> process(TModel modelData, ModelResourceBundle resourceBundle) {
        Object2ReferenceRBTreeMap matchedSlots = new Object2ReferenceRBTreeMap();
        this.animationDataProvider.getAnimationEntries(modelData, resourceBundle).forEach((key, value) -> {
            if (this.animationEntryMatcher.test(key)) {
                matchedSlots.put(key, null);
            }
        });
        Object2ReferenceMap<String, Animation> animations = this.animationDataProvider.getAnimations(modelData, resourceBundle);
        resourceBundle.getEvents().forEach((eventKey, eventValue) -> {
            if (this.controllerEntryMatcher.test(eventKey)) {
                String controllerName = eventKey.replace("_ctrl_", ".");
                try {
                    String suffix = controllerName.substring(this.prefix.length() + this.slotName.length() + 2);
                    int slotIndex = Integer.parseInt(suffix);
                    if (slotIndex >= 0 && slotIndex <= 7) {
                        String animationName = this.slotName + suffix;
                        if (animations.containsKey(animationName)) {
                            matchedSlots.put(controllerName, animationName);
                            return;
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
                matchedSlots.put(controllerName, null);
            }
        });
        animations.forEach((animKey, animValue) -> {
            if (!animValue.isEmpty() && this.animationNameMatcher.test(animKey)) {
                matchedSlots.put(String.format("%s.%s_%s", this.prefix, this.slotName, animKey.substring(this.slotName.length())), animKey);
            }
        });
        return (entity, consumer) -> {
            matchedSlots.forEach((slotKey, slotValue) -> {
                consumer.accept(this.controllerFactory.apply((String) slotKey, entity, (String) slotValue));
            });
        };
    }
}