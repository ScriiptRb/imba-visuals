package dev.imba.visuals.mixin;

import dev.imba.visuals.ImbaVisualsClient;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void imba$changeSkyColor(Vec3 cameraPosition, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        if (ImbaVisualsClient.isSkyColorEnabled()) {
            cir.setReturnValue(ImbaVisualsClient.getSkyColor());
        }
    }
}
