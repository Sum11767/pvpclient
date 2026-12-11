package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityCullingMixin {
    @Inject(method = "getRenderer", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$cullDistantBlockEntities(BlockEntity blockEntity, CallbackInfoReturnable<?> cir) {
        if (!ModConfig.INSTANCE.cullBlockEntities) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && blockEntity.getBlockPos().distSqr(mc.player.blockPosition()) > 1024.0) {
            cir.setReturnValue(null);
        }
    }
}
