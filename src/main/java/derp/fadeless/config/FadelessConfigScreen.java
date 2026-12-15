package derp.fadeless.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionEventListener;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FadelessConfigScreen {
    private FadelessConfigScreen() {
    }

    public static Screen create(Screen parent) {
        Option<FadelessConfig.OverlayFade> overlayFade = Option.<FadelessConfig.OverlayFade>createBuilder()
                .name(Component.translatable("fadeless.config.overlay_fade"))
                .description(OptionDescription.of(Component.translatable("fadeless.config.overlay_fade.desc")))
                .controller(option -> EnumControllerBuilder.create(option).enumClass(FadelessConfig.OverlayFade.class).formatValue(value -> Component.translatable("fadeless.config.option." + value.name().toLowerCase())))
                .binding(FadelessConfig.OverlayFade.DISABLED, () -> FadelessConfig.overlayFade, value -> FadelessConfig.overlayFade = value)
                .build();

        Option<FadelessConfig.TitleScreenFadeEnabled> titleScreenFade = Option.<FadelessConfig.TitleScreenFadeEnabled>createBuilder()
                .name(Component.translatable("fadeless.config.title_screen_fade"))
                .description(OptionDescription.of(Component.translatable("fadeless.config.title_screen_fade.desc")))
                .controller(option -> EnumControllerBuilder.create(option).enumClass(FadelessConfig.TitleScreenFadeEnabled.class).formatValue(value -> Component.translatable("fadeless.config.option." + value.name().toLowerCase())))
                .binding(FadelessConfig.TitleScreenFadeEnabled.DISABLED, () -> FadelessConfig.titlescreenFade, value -> FadelessConfig.titlescreenFade = value)
                .build();

        Option<Float> titleScreenFadeTime = Option.<Float>createBuilder()
                .name(Component.translatable("fadeless.config.title_screen_fade_time"))
                .description(OptionDescription.of(Component.translatable("fadeless.config.title_screen_fade_time.desc")))
                .controller(option -> FloatSliderControllerBuilder.create(option)
                        .range(0.0F, 200.0F)
                        .step(1.0F)
                        .formatValue(value -> Component.translatable(
                                "fadeless.unit.seconds",
                                String.format("%.0f", value)
                        )))
                .binding(0.0F, () -> FadelessConfig.titlescreenFadetime, value -> FadelessConfig.titlescreenFadetime = value)
                .available(FadelessConfig.titlescreenFade == FadelessConfig.TitleScreenFadeEnabled.ENABLED)
                .build();

        titleScreenFade.addEventListener((option, event) -> {
            if (event == OptionEventListener.Event.STATE_CHANGE || event == OptionEventListener.Event.INITIAL) {
                titleScreenFadeTime.setAvailable(option.pendingValue() == FadelessConfig.TitleScreenFadeEnabled.ENABLED);
            }
        });

        Option<FadelessConfig.SubtitleFade> subtitleFade = Option.<FadelessConfig.SubtitleFade>createBuilder()
                .name(Component.translatable("fadeless.config.subtitle_fade"))
                .description(OptionDescription.of(Component.translatable("fadeless.config.subtitle_fade.desc")))
                .controller(option -> EnumControllerBuilder.create(option).enumClass(FadelessConfig.SubtitleFade.class).formatValue(value -> Component.translatable("fadeless.config.option." + value.name().toLowerCase())))
                .binding(FadelessConfig.SubtitleFade.ENABLED, () -> FadelessConfig.subtitleFade, value -> FadelessConfig.subtitleFade = value)
                .build();

        Option<FadelessConfig.ChatFade> chatFade = Option.<FadelessConfig.ChatFade>createBuilder()
                .name(Component.translatable("fadeless.config.chat_fade"))
                .description(OptionDescription.of(Component.translatable("fadeless.config.chat_fade.desc")))
                .controller(option -> EnumControllerBuilder.create(option).enumClass(FadelessConfig.ChatFade.class).formatValue(value -> Component.translatable("fadeless.config.option." + value.name().toLowerCase())))
                .binding(FadelessConfig.ChatFade.ENABLED, () -> FadelessConfig.chatFade, value -> FadelessConfig.chatFade = value)
                .build();

        Option<Integer> chatFadeTime = Option.<Integer>createBuilder()
                .name(Component.translatable("fadeless.config.chat_fade_time"))
                .description(OptionDescription.of(Component.translatable("fadeless.config.chat_fade_time.desc")))
                .controller(option -> IntegerSliderControllerBuilder.create(option)
                        .range(0, 10000)
                        .step(20)
                        .formatValue(value -> Component.translatable(
                                "fadeless.unit.seconds",
                                String.format("%.0f", value / 20.0F)
                        )))
                .binding(200, () -> FadelessConfig.customChatFadeTime, value -> FadelessConfig.customChatFadeTime = value)
                .available(FadelessConfig.chatFade != FadelessConfig.ChatFade.PERMANENT)
                .build();

        chatFade.addEventListener((option, event) -> {
            if (event == OptionEventListener.Event.STATE_CHANGE || event == OptionEventListener.Event.INITIAL) {
                chatFadeTime.setAvailable(option.pendingValue() != FadelessConfig.ChatFade.PERMANENT);
            }
        });

        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("fadeless.config.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("fadeless.config.category.general"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("fadeless.config.group.screens"))
                                .option(overlayFade)
                                .option(titleScreenFade)
                                .option(titleScreenFadeTime)
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("fadeless.config.group.hud"))
                                .option(subtitleFade)
                                .option(chatFade)
                                .option(chatFadeTime)
                                .build())
                        .build())
                .save(FadelessConfig::save)
                .build()
                .generateScreen(parent);
    }
}
