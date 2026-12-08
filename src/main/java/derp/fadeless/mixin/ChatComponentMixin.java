package derp.fadeless.mixin;

import derp.fadeless.config.FadelessConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage.*;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {

    @Shadow @Final
    Minecraft minecraft;

    @Shadow
    public abstract boolean isChatFocused();

    @ModifyVariable(method = "forEachLine", at = @At("STORE"), name = "alpha")
    private float modifyChatFade(float original, @Local(name = "message") Line line) {
        if (this.isChatFocused()) {
            return original;
        }

        int maxTicks = Math.max(1, FadelessConfig.customChatFadeTime);
        int nowTicks = this.minecraft.gui.hud.getGuiTicks();
        int ticksElapsed = nowTicks - line.addedTime();

        return switch (FadelessConfig.chatFade) {
            case DISABLED -> ticksElapsed >= maxTicks ? 0.0F : 1.0F;
            case PERMANENT -> 1.0F;
            case ENABLED -> {
                double d = (double) ticksElapsed / (double) maxTicks;
                d = 1.0D - d;
                d *= 10.0D;
                d = Math.clamp(d, 0.0D, 1.0D);
                d *= d;
                yield (float) d;
            }
        };
    }
}
