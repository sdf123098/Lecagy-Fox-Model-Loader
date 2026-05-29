package com.elfmcys.yesstevemodel.client.gui;

import com.elfmcys.yesstevemodel.client.model.ModelAssembly;
import com.elfmcys.yesstevemodel.resource.models.AuthorInfo;
import com.elfmcys.yesstevemodel.resource.models.Metadata;
import com.elfmcys.yesstevemodel.geckolib3.core.molang.util.StringPool;
import com.elfmcys.yesstevemodel.resource.models.MainModelInfo;
import com.elfmcys.yesstevemodel.resource.models.ModelPackData;
import com.google.common.collect.Lists;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.Minecraft;

import net.minecraft.util.text.ITextComponent;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ModelMetadataPresenter {

    public static final String DEFAULT_LOCALE = "en_us";

    public static String getLocalizedString(ModelPackData modelPackData, String key, @Nullable String defaultValue) {
        if (defaultValue == null) {
            defaultValue = StringPool.EMPTY;
        }
        String selectedLocale = Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode();
        Map<String, Map<String, String>> translations = modelPackData.getTranslations();

        if (translations == null || translations.isEmpty()) {
            return defaultValue;
        }
        if (translations.containsKey(selectedLocale)) {
            return translations.get(selectedLocale).getOrDefault(key, defaultValue);
        }
        if (translations.containsKey(DEFAULT_LOCALE)) {
            return translations.get(DEFAULT_LOCALE).getOrDefault(key, defaultValue);
        }
        return defaultValue;
    }

    public static String getLocalizedModelString(ModelAssembly modelAssembly, String key, String defaultValue) {
        return getLocalizedModelStringForLocale(modelAssembly, Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode(), key, defaultValue);
    }

    public static String getLocalizedModelStringForLocale(ModelAssembly modelAssembly, String locale, String key, String defaultValue) {
        Map<String, Map<String, String>> metadataMap = modelAssembly.getExpressionCache().getMetadata();

        if (metadataMap.isEmpty()) {
            return defaultValue;
        }
        if (metadataMap.containsKey(locale)) {
            return metadataMap.get(locale).getOrDefault(key, defaultValue);
        }
        if (metadataMap.containsKey(DEFAULT_LOCALE)) {
            return metadataMap.get(DEFAULT_LOCALE).getOrDefault(key, defaultValue);
        }
        return defaultValue;
    }

    public static List<ITextComponent> buildModelTooltip(ModelAssembly modelAssembly, String locale, String fileName, boolean showAdvancedInfo) {
        List<ITextComponent> tooltipLines = Lists.newArrayList();
        Metadata extraInfo = modelAssembly.getModelData().getExtraInfo();

        if (extraInfo != null) {
            String localizedName = getLocalizedModelStringForLocale(modelAssembly, locale, "metadata.name", extraInfo.getName());
            if (StringUtils.isNoneBlank(localizedName)) {
                tooltipLines.add(new TextComponentString(localizedName).setStyle(new Style().setColor(TextFormatting.GOLD)));
            }

            String localizedTips = getLocalizedModelStringForLocale(modelAssembly, locale, "metadata.tips", extraInfo.getTips());
            if (StringUtils.isNoneBlank(localizedTips)) {
                Arrays.stream(localizedTips.replace("\r", StringPool.EMPTY).split("\n")).forEach(tipLine -> {
                    tooltipLines.add(new TextComponentString(tipLine).setStyle(new Style().setColor(TextFormatting.GRAY)));
                });
            }

            if (!extraInfo.getAuthors().isEmpty() || StringUtils.isNoneBlank(extraInfo.getLicense().getFirst())) {
                tooltipLines.add(new TextComponentString(" "));
            }

            if (!extraInfo.getAuthors().isEmpty()) {
                String authorsString = StringUtils.join(extraInfo.getAuthors().stream()
                        .map(createAuthorNameMapper(modelAssembly, locale, new int[]{-1}))
                        .toArray(String[]::new), "丨");

                tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.authors",
                        new TextComponentString(authorsString).setStyle(new Style().setColor(TextFormatting.DARK_GRAY))));
            }

            if (StringUtils.isNoneBlank(extraInfo.getLicense().getFirst())) {
                tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.license",
                        new TextComponentString(extraInfo.getLicense().getFirst()).setStyle(new Style().setColor(TextFormatting.DARK_GRAY))));
            }
        }

        if (showAdvancedInfo) {
            tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.file", new TextComponentString(fileName).setStyle(new Style().setColor(TextFormatting.DARK_GRAY))));
            tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.hash", new TextComponentString(modelAssembly.getModelData().getModelHash()).setStyle(new Style().setColor(TextFormatting.DARK_GRAY))));

            if (StringUtils.isNoneBlank(modelAssembly.getModelData().getExtra())) {
                tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.extra", new TextComponentString(modelAssembly.getModelData().getExtra()).setStyle(new Style().setColor(TextFormatting.DARK_GRAY))));
            }

            if (modelAssembly.getModelData().getTimestamp() != 0) {
                String formattedDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(modelAssembly.getModelData().getTimestamp() * 1000), ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.timestamp", new TextComponentString(formattedDate).setStyle(new Style().setColor(TextFormatting.DARK_GRAY))));
            }

            if (StringUtils.isNoneBlank(modelAssembly.getModelData().getRand())) {
                tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.rand", new TextComponentString(modelAssembly.getModelData().getRand()).setStyle(new Style().setColor(TextFormatting.DARK_GRAY))));
            }
        }

        MainModelInfo info = modelAssembly.getModelData().getMainModelInfo();
        if (info != null) {
            tooltipLines.add(new TextComponentString(" "));
            tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.main_model_info", info.getBones(), info.getCubes(), info.getFaces()).setStyle(new Style().setColor(TextFormatting.GRAY)));
            tooltipLines.add(new TextComponentTranslation("gui.yes_steve_model.model.texture_info", modelAssembly.getAnimationBundle().getTextures().size()).setStyle(new Style().setColor(TextFormatting.GRAY)));
        }

        return tooltipLines;
    }

    @NotNull
    private static Function<AuthorInfo, String> createAuthorNameMapper(ModelAssembly modelAssembly, String locale, int[] index) {
        return authorInfo -> {
            index[0] = index[0] + 1;
            String localizedAuthorName = getLocalizedModelStringForLocale(modelAssembly, locale, String.format("metadata.authors.%d.name", Integer.valueOf(index[0])), authorInfo.getName());

            if (authorInfo.getRole().isEmpty()) {
                return localizedAuthorName;
            }

            String localizedRole = getLocalizedModelStringForLocale(modelAssembly, locale, String.format("metadata.authors.%d.role", Integer.valueOf(index[0])), authorInfo.getRole());
            return localizedRole + ": " + localizedAuthorName;
        };
    }
}