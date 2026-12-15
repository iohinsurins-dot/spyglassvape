package com.spyglassvape.mixin;

import com.spyglassvape.SpyglassVapeClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stops the spyglass zoom + black scope overlay when the spyglass is a vape. */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "isUsingSpyglass", at = @At("HEAD"), cancellable = true)
    private void spyglassvape$noZoomForVape(CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (self.isUsingItem() && SpyglassVapeClient.isVape(self.getActiveItem())) {
            cir.setReturnValue(false);
        }
    }
}
