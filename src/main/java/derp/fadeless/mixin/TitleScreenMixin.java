package derp.fadeless.mixin;

import derp.fadeless.config.FadelessConfig;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import static derp.fadeless.config.FadelessConfig.titlescreenFadetime;


@Mixin(TitleScreen.class)
public class TitleScreenMixin {

    @ModifyConstant(
            method = "extractRenderState", constant = @Constant(floatValue = 2000.0F, ordinal = 0), require = 0
    )
    public float removeFade(float instance) {
        if (FadelessConfig.titlescreenFade == FadelessConfig.TitleScreenFadeEnabled.DISABLED) {
            return 0.001F;
        }

        return titlescreenFadetime * 1000.0F;
    }
}