package derp.fadeless.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import derp.fadeless.config.FadelessConfig;
import derp.fadeless.config.FadelessConfigScreen;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

import java.net.URI;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class FadelessCommands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
                literal("fadeless")
                        .executes(ctx -> openConfig(ctx.getSource()))
                        .then(literal("config")
                                .executes(ctx -> openConfig(ctx.getSource()))
                                .then(enumOption("overlay_fade", FadelessConfig.OverlayFade.values(), () -> FadelessConfig.overlayFade, value -> FadelessConfig.overlayFade = value))
                                .then(enumOption("title_screen_fade", FadelessConfig.TitleScreenFadeEnabled.values(), () -> FadelessConfig.titlescreenFade, value -> FadelessConfig.titlescreenFade = value))
                                .then(enumOption("subtitle_fade", FadelessConfig.SubtitleFade.values(), () -> FadelessConfig.subtitleFade, value -> FadelessConfig.subtitleFade = value))
                                .then(enumOption("chat_fade", FadelessConfig.ChatFade.values(), () -> FadelessConfig.chatFade, value -> FadelessConfig.chatFade = value))
                                .then(literal("title_screen_fade_time")
                                        .executes(ctx -> feedback(ctx.getSource(), "title_screen_fade_time", Component.translatable("fadeless.unit.seconds", FadelessConfig.titlescreenFadetime)))
                                        .then(argument("seconds", FloatArgumentType.floatArg(0, 200))
                                                .executes(ctx -> {
                                                    FadelessConfig.titlescreenFadetime = FloatArgumentType.getFloat(ctx, "seconds");
                                                    return save(ctx.getSource(), "title_screen_fade_time", Component.translatable("fadeless.unit.seconds", FadelessConfig.titlescreenFadetime));
                                                })))
                                .then(literal("chat_fade_time")
                                        .executes(ctx -> feedback(ctx.getSource(), "chat_fade_time", Component.translatable("fadeless.unit.ticks", FadelessConfig.customChatFadeTime)))
                                        .then(argument("ticks", IntegerArgumentType.integer(0, 10000))
                                                .executes(ctx -> {
                                                    FadelessConfig.customChatFadeTime = IntegerArgumentType.getInteger(ctx, "ticks");
                                                    return save(ctx.getSource(), "chat_fade_time", Component.translatable("fadeless.unit.ticks", FadelessConfig.customChatFadeTime));
                                                }))))));
    }

    private static <E extends Enum<E>> LiteralArgumentBuilder<FabricClientCommandSource> enumOption(String name, E[] values, Supplier<E> current, Consumer<E> set) {
        var option = literal(name).executes(ctx -> feedback(ctx.getSource(), name, Component.literal(current.get().name().toLowerCase(Locale.ROOT))));
        for (E value : values) {
            String literalValue = value.name().toLowerCase(Locale.ROOT);
            option.then(literal(literalValue).executes(ctx -> {
                set.accept(value);
                return save(ctx.getSource(), name, Component.literal(literalValue));
            }));
        }
        return option;
    }

    private static int openConfig(FabricClientCommandSource source) {
        if (!FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
            Component yaclLink = Component.literal("YACL")
                    .withStyle(style -> style
                            .withColor(ChatFormatting.AQUA)
                            .withUnderlined(true)
                            .withClickEvent(new ClickEvent.OpenUrl(URI.create("https://modrinth.com/mod/yacl"))));
            source.sendFeedback(Component.translatable("fadeless.command.config.unavailable", yaclLink));
            return 1;
        }

        Minecraft client = Minecraft.getInstance();
        client.execute(() -> client.gui.setScreen(FadelessConfigScreen.create(null)));
        return 1;
    }

    private static int save(FabricClientCommandSource source, String name, Component value) {
        if (!FadelessConfig.save()) {
            source.sendError(Component.translatable("fadeless.command.save_failed", name));
            return 0;
        }
        return feedback(source, name, value);
    }

    private static int feedback(FabricClientCommandSource source, String name, Component value) {
        source.sendFeedback(Component.literal(name + " = ").append(value));
        return 1;
    }
}
