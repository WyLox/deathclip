package com.deathclip.mixin;

import com.deathclip.DeathClipConfig;
import com.deathclip.TriggerManager;
import net.minecraft.advancement.AdvancementDisplay;
import net.minecraft.client.toast.AdvancementToast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementToast.class)
public class AdvancementToastMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onCreated(AdvancementDisplay display, CallbackInfo ci) {
        DeathClipConfig cfg = DeathClipConfig.getInstance();
        if (cfg != null && cfg.triggers.advancement) {
            TriggerManager.fire("advancement");
        }
    }
}
