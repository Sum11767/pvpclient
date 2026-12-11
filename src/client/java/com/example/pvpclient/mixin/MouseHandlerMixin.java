package com.example.pvpclient.mixin;

import com.example.pvpclient.PvPClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "onButton(JLnet/minecraft/client/input/MouseButtonInfo;I)V", at = @At("HEAD"))
    private void pvpclient$onMouseButton(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
        if (action == GLFW.GLFW_PRESS && this.minecraft.screen == null) {
            if (buttonInfo.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                PvPClient.recordLeftClick();
            } else if (buttonInfo.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
                PvPClient.recordRightClick();
            }
        }
    }
}
