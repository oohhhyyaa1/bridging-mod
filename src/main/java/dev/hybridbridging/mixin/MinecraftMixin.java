package dev.hybridbridging.mixin;

import dev.hybridbridging.FallbackPlacement;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla only attempts a block placement when the crosshair is on a block, so the fallback has to
 * supply a target before vanilla reads it. Everything after that (hand order, cooldown, arm swing,
 * networking) stays vanilla.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    public HitResult hitResult;

    @Unique
    private HitResult hybridBridging$vanillaHit;

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void hybridBridging$supplyTarget(CallbackInfo ci) {
        hybridBridging$vanillaHit = null;
        BlockHitResult fallback = FallbackPlacement.find((Minecraft) (Object) this);
        if (fallback == null) return;
        hybridBridging$vanillaHit = hitResult;
        hitResult = fallback;
    }

    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void hybridBridging$restoreTarget(CallbackInfo ci) {
        if (hybridBridging$vanillaHit == null) return;
        hitResult = hybridBridging$vanillaHit;
        hybridBridging$vanillaHit = null;
    }
}
