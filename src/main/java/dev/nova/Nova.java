package dev.nova;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public final class Nova implements ClientModInitializer {
    private boolean menuKeyWasDown;
    private boolean addedNightVision;

    @Override
    public void onInitializeClient() {
        Config.load();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nova", "hud"), Hud::render);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        boolean down = InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (down && !menuKeyWasDown && mc.screen == null) mc.setScreen(new MenuScreen());
        menuKeyWasDown = down;

        if (mc.player == null) {
            addedNightVision = false;
            return;
        }
        // Trails: particles spawned only on your screen.
        if (Module.TRAILS.enabled && mc.level != null
                && (mc.player.getX() != mc.player.xOld || mc.player.getZ() != mc.player.zOld)) {
            mc.level.addParticle(Module.TRAILS.option == 1 ? ParticleTypes.FLAME
                            : Module.TRAILS.option == 2 ? ParticleTypes.HEART : ParticleTypes.END_ROD,
                    mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), 0, 0, 0);
        }
        // Fullbright: a night vision effect that exists only on your screen.
        if (Module.FULLBRIGHT.enabled) {
            if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            addedNightVision = false;
        }
    }
}
