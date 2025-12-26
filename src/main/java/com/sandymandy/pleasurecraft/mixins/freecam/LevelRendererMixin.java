package com.sandymandy.pleasurecraft.mixins.freecam;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.world.tick.TickManager;
import com.sandymandy.pleasurecraft.freecam.Freecam;
import com.sandymandy.pleasurecraft.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.sandymandy.pleasurecraft.freecam.Freecam.MC;

@Mixin(WorldRenderer.class)
public abstract class LevelRendererMixin {

    @Shadow protected abstract EntityRenderState getAndUpdateRenderState(Entity e, float g);

    // Makes the player render if showPlayer is enabled.
    @Inject(method = "fillEntityRenderStates", at = @At(value = "RETURN"))
    private void onExtractVisibleEntities(Camera camera, Frustum frustum, RenderTickCounter deltaTracker, WorldRenderState renderState, CallbackInfo ci) {
        if (MC.world != null && Freecam.isEnabled() && ModConfig.INSTANCE.visual.showPlayer) {
            Entity player = MC.player;
            TickManager tickRateManager = MC.world.getTickManager();
            float g = deltaTracker.getTickProgress(!tickRateManager.shouldSkipTick(player));
            EntityRenderState entityRenderState = this.getAndUpdateRenderState(player, g);
            renderState.entityRenderStates.add(entityRenderState);
        }
    }
}
