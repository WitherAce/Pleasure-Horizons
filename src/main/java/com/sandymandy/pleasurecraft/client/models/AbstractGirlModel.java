package com.sandymandy.pleasurecraft.client.models;

import com.sandymandy.pleasurecraft.PleasureCraft;
import com.sandymandy.pleasurecraft.config.ModConfig;
import com.sandymandy.pleasurecraft.entity.base.AbstractGirlEntity;
import com.sandymandy.pleasurecraft.util.renderer.GeoBoneExtension;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoRenderer;


public abstract class AbstractGirlModel<T extends AbstractGirlEntity> extends GeoModel<T> {

    @Override
    public Identifier getModelResource(T animatable, GeoRenderer<T> renderer) {
        // Check if entity is stripped
        boolean stripped = animatable.isStripped();

        // Pick the folder based on stripped/dressed state
        String folder = stripped ? "nude" : "dressed";

        // Use the model file provided by your getModelFile() method
        String filePath = "geo/" + folder + "/" + animatable.getGirlID() + ".geo.json";

        return Identifier.of(PleasureCraft.MOD_ID, filePath);
    }

    @Override
    public Identifier getTextureResource(T animatable, GeoRenderer<T> renderer) {

        String filePath = "textures/entities/" + animatable.getGirlID() + ".png";

        return Identifier.of(PleasureCraft.MOD_ID, filePath);
    }

    @Override
    public Identifier getAnimationResource(T animatable) {

        String filePath = "animations/" + animatable.getGirlID() + ".animation.json";

        return Identifier.of(PleasureCraft.MOD_ID, filePath);
    }


    @Override
    public void setCustomAnimations(T girl, long instanceId, AnimationState<T> animationState) {
        GeoBone head = getAnimationProcessor().getBone("head");

        // Set head rotation
        if (head != null) {
            EntityModelData entityData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (entityData != null) {
                head.setRotX(entityData.headPitch() * MathHelper.RADIANS_PER_DEGREE);
                head.setRotY(entityData.netHeadYaw() * MathHelper.RADIANS_PER_DEGREE);
            }
        }

        GeoBone headBone = this.getAnimationProcessor().getBone("Head2");
        if (headBone != null) {
            MinecraftClient client = MinecraftClient.getInstance();

            boolean isFirstPerson = client.options.getPerspective().isFirstPerson();
            boolean isPlayerRider = client.cameraEntity == girl.getFirstPassenger();

            ((GeoBoneExtension) headBone).setHiddenWithoutHidingChildren(isFirstPerson && isPlayerRider);
        }

        GeoBone boobWindow = this.getAnimationProcessor().getBone("boobWindow");
        if (boobWindow != null) {
            boobWindow.setHidden(ModConfig.INSTANCE.girls.boobWindow);
        }

    }
}
