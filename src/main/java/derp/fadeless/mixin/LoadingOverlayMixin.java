package derp.fadeless.mixin;

import derp.fadeless.config.FadelessConfig;
import derp.fadeless.config.FadelessConfig.OverlayFade;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {
    @Shadow private long fadeOutStart;

    @Inject(method = "fadeInAnim", at = @At("HEAD"), cancellable = true)
    private void skipFadeIn(CallbackInfoReturnable<Float> cir) {
        if (FadelessConfig.overlayFade == OverlayFade.DISABLED) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "isReadyToFadeOut", at = @At("HEAD"), cancellable = true)
    private void skipFadeInWait(CallbackInfoReturnable<Boolean> cir) {
        if (FadelessConfig.overlayFade == OverlayFade.DISABLED) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "fadeOutAnim", at = @At("HEAD"), cancellable = true)
    private void skipFadeOut(CallbackInfoReturnable<Float> cir) {
        if (FadelessConfig.overlayFade == OverlayFade.DISABLED && this.fadeOutStart != -1L) {
            cir.setReturnValue(2.0F);
        }
    }
}
