package dev.nova.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.nova.Module;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class LowFireMixin {
    @Inject(method = "renderFire", at = @At("HEAD"))
    private static void nova$lower(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        pose.pushPose();
        if (Module.LOW_FIRE.enabled) pose.translate(0f, -0.2f - 0.1f * Module.LOW_FIRE.option, 0f);
    }

    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void nova$restore(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
        pose.popPose();
    }
}
