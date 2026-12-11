package com.example.pvpclient.mixin;

import com.example.pvpclient.gui.PvPVideoSettingsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow @Final public Options options;
    @Shadow @Nullable public Screen screen;

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen pvpclient$replaceVideoSettings(Screen nextScreen) {
        if (nextScreen instanceof VideoSettingsScreen && !(this.screen instanceof PvPVideoSettingsScreen)) {
            return new PvPVideoSettingsScreen(this.screen, this.options);
        }
        return nextScreen;
    }
}
