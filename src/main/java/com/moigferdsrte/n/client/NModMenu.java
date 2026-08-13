package com.moigferdsrte.n.client;

import com.moigferdsrte.n.config.NConfig;
import com.moigferdsrte.n.config.NConfigManager;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class NModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return NModMenu::createScreen;
    }

    private static Screen createScreen(final Screen parent) {
        NConfig current = NConfigManager.get();
        boolean[] enabled = {current.directionalFallLimitEnabled()};
        int[] seconds = {current.directionalFallLimitSeconds()};

        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.translatable("config.nr.title"));
        ConfigCategory category = builder.getOrCreateCategory(
            Component.translatable("config.nr.category.safety")
        );
        ConfigEntryBuilder entries = builder.entryBuilder();

        category.addEntry(entries.startBooleanToggle(
                Component.translatable("config.nr.directional_fall_limit_enabled"),
                current.directionalFallLimitEnabled()
            )
            .setDefaultValue(NConfig.DEFAULT_DIRECTIONAL_FALL_LIMIT_ENABLED)
            .setTooltip(Component.translatable("config.nr.directional_fall_limit_enabled.tooltip"))
            .setSaveConsumer(value -> enabled[0] = value)
            .build());
        category.addEntry(entries.startIntSlider(
                Component.translatable("config.nr.directional_fall_limit_seconds"),
                current.directionalFallLimitSeconds(),
                NConfig.MIN_DIRECTIONAL_FALL_LIMIT_SECONDS,
                NConfig.MAX_DIRECTIONAL_FALL_LIMIT_SECONDS
            )
            .setDefaultValue(NConfig.DEFAULT_DIRECTIONAL_FALL_LIMIT_SECONDS)
            .setTextGetter(value -> Component.translatable("config.nr.seconds", value))
            .setTooltip(Component.translatable("config.nr.directional_fall_limit_seconds.tooltip"))
            .setSaveConsumer(value -> seconds[0] = value)
            .build());

        builder.setSavingRunnable(() -> NConfigManager.save(
            new NConfig(enabled[0], seconds[0])
        ));
        return builder.build();
    }
}
