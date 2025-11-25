package com.sandymandy.pleasurecraft.mixins.freecam;

import com.sandymandy.pleasurecraft.freecam.Freecam;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.entity.Entity;
import com.sandymandy.pleasurecraft.config.ModConfig;
import net.minecraft.world.tick.TickManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.sandymandy.pleasurecraft.freecam.Freecam.MC;
import static org.spongepowered.asm.mixin.injection.callback.LocalCapture.CAPTURE_FAILHARD;

@Mixin(WorldRenderer.class)
public abstract class LevelRendererMixin {

    protected abstract EntityRenderState extractEntity(Entity e, float g);

    @Inject(method = "fillEntityRenderStates", at = @At("RETURN"), locals = CAPTURE_FAILHARD)
    private void onRender(
            Camera camera, Frustum frustum, RenderTickCounter tickCounter, WorldRenderState renderStates, CallbackInfo ci){
        if (Freecam.isEnabled() && ModConfig.INSTANCE.visual.showPlayer) {
            Entity player = MC.player;
            TickManager tickRateManager = MC.world.getTickManager();
            float g = tickCounter.getTickProgress(!tickRateManager.shouldSkipTick(player));
            EntityRenderState entityRenderState = this.extractEntity(player, g);
            renderStates.entityRenderStates.add(entityRenderState);
        }
    }
}
