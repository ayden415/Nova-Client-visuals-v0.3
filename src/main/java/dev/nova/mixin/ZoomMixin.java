package dev.nova.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nova.Module;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void nova$zoom(Camera camera, float partial, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (Module.ZOOM.enabled && mc.screen == null
                && InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_C)) {
            cir.setReturnValue(cir.getReturnValueF() / (float) (2 << Module.ZOOM.option));
        }
    }
}
