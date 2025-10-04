package com.sandymandy.pleasurecraft.client.renderers;

import com.sandymandy.pleasurecraft.entity.base.SceneEntity;
import com.sandymandy.pleasurecraft.networking.C2S.BonePosSyncC2SPacket;
import com.sandymandy.pleasurecraft.util.renderer.OffsetVertexConsumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.item.ShieldItem;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

import java.util.Map;

public abstract class AbstractGirlRenderer<T extends SceneEntity> extends GeoEntityRenderer<T> {


    protected ItemStack mainHandItem;

    public AbstractGirlRenderer(EntityRendererFactory.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
        this.addRenderLayer(new BlockAndItemGeoLayer<T>(this) {
            private float heldItemScale = 1.0F;

            @Override
            @Nullable
            protected ItemStack getStackForBone(GeoBone bone, T entity) {
                if (bone.getName().equals("weapon")) {
                    return AbstractGirlRenderer.this.mainHandItem;
                }
                return null;
            }

            @Override
            protected ModelTransformationMode getTransformTypeForStack(GeoBone bone, ItemStack stack, T entity) {
                // Always treat it as if held in the right hand
                return ModelTransformationMode.THIRD_PERSON_RIGHT_HAND;
            }

            @Override
            protected void renderStackForBone(
                    MatrixStack matrices,
                    GeoBone bone,
                    ItemStack stack,
                    T entity,
                    VertexConsumerProvider bufferSource,
                    float tickDelta,
                    int light,
                    int overlay
            ) {
                if (bone.getName().equals("weapon") && stack == AbstractGirlRenderer.this.mainHandItem) {
                    // Rotate around X -90°
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0F));

                    if (stack.getItem() instanceof ShieldItem) {
                        matrices.translate(0.0F, 0.125F, -0.25F);
                    } else if (stack.isIn(ItemTags.SWORDS)) {
                        matrices.translate(0.0F, 0.05F, 0.0F);
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(10.0F));
                        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(5.0F));
                    }
                }

                this.heldItemScale = 0.7F;
                matrices.scale(this.heldItemScale, this.heldItemScale, this.heldItemScale);

                // Call parent to actually render
                super.renderStackForBone(matrices, bone, stack, entity, bufferSource, tickDelta, light, overlay);
            }

        });


    }

    @Override
    public void defaultRender(MatrixStack poseStack, T animatable, VertexConsumerProvider bufferSource,
                              @Nullable RenderLayer renderType, @Nullable VertexConsumer buffer,
                              float partialTick, int packedLight) {
        super.defaultRender(poseStack, animatable, bufferSource, renderType, buffer, partialTick, packedLight);
    }

    @Override
    public void preRender(MatrixStack poseStack, T entity, BakedGeoModel model,
                          VertexConsumerProvider bufferSource, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight,
                          int packedOverlay, int color) {
        this.mainHandItem = entity.getMainHandStack();

        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender,
                partialTick, packedLight, packedOverlay, color);

        if (entity.boneVisibility != null) {
            for (Map.Entry<String, Boolean> entry : entity.boneVisibility.entrySet()) {
                String boneName = entry.getKey();
                boolean isVisible = entry.getValue();

                model.getBone(boneName).ifPresent(bone -> {
                    bone.setHidden(!isVisible);
                    bone.setChildrenHidden(!isVisible);
                });
            }
        }
    }

    @Override
    public void renderFinal(MatrixStack matrices, T entity, BakedGeoModel model,
                            VertexConsumerProvider vertexConsumers, VertexConsumer vertexConsumer,
                            float tickDelta, int light, int overlay, int color) {

        GeoBone bone = getGeoModel().getBone(entity.passengerBoneName).get();

        Vector3d bonePos = bone.getWorldPosition();
        Vec3d passengerBonePos = new Vec3d(bonePos.x, bonePos.y, bonePos.z);
        ClientPlayNetworking.send(new BonePosSyncC2SPacket(entity.getId(), passengerBonePos));
        super.renderFinal(matrices, entity, model, vertexConsumers, vertexConsumer,
                tickDelta, light, overlay, color);
    }

    @Override
    public void applyRenderLayers(MatrixStack poseStack, T animatable, BakedGeoModel model, @Nullable RenderLayer renderType, VertexConsumerProvider bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, int renderColor) {


        // First call super to run normal layers
        super.applyRenderLayers(poseStack, animatable, model, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay, renderColor);

        // Now perform overlays for any bones needing a texture override
        Map<String, Identifier> boneTexOverrides = animatable.boneTextureOverrides;
        Map<String, Identifier> playerTextures = animatable.playerTexture;

        if (boneTexOverrides != null && !boneTexOverrides.isEmpty()) {
            for (Map.Entry<String, Identifier> e : boneTexOverrides.entrySet()) {
                String boneName = e.getKey();
                Identifier tex = e.getValue();
                if (tex == null) continue;

                // get the bone from the model
                model.getBone(boneName).ifPresent(bone -> {
                    // prepare a translucent entity layer for this texture
                    RenderLayer overrideLayer = RenderLayer.getEntityTranslucent(tex);
                    VertexConsumer overrideBuffer = bufferSource.getBuffer(overrideLayer);

                    // call GeoEntityRenderer's implementation directly to draw this bone with overrideBuffer
                    super.renderRecursively(poseStack, animatable, bone, overrideLayer, bufferSource, overrideBuffer, false, partialTick, packedLight, packedOverlay, renderColor);
                });
            }
        }

        // Player textures overlay (render on top of whatever)
        if (playerTextures != null && !playerTextures.isEmpty()) {
            for (Map.Entry<String, Identifier> e : playerTextures.entrySet()) {
                String boneName = e.getKey();
                Identifier playerTex = e.getValue();
                if (playerTex == null) continue;

                model.getBone(boneName).ifPresent(bone -> {
                    RenderLayer playerLayer = RenderLayer.getEntityTranslucent(playerTex);
                    VertexConsumer playerBuffer = bufferSource.getBuffer(playerLayer);

                    super.renderRecursively(poseStack, animatable, bone, playerLayer, bufferSource, playerBuffer, false, partialTick, packedLight, packedOverlay, renderColor);
                });
            }
        }
    }

    @Override
    public void renderRecursively(MatrixStack poseStack, T animatable, GeoBone bone,
                                  RenderLayer renderType, VertexConsumerProvider bufferSource,
                                  VertexConsumer buffer, boolean isReRender,
                                  float partialTick, int packedLight, int packedOverlay,
                                  int renderColor) {

        Map<String, Identifier> boneTexOverrides = animatable.boneTextureOverrides;
        Map<String, Vec2f> boneUVOffsets = animatable.boneUVOffsets;

        // Skip rendering this bone in the base pass if it has a texture override
        if (boneTexOverrides != null && boneTexOverrides.containsKey(bone.getName())) {
            return;
        }

        VertexConsumer targetBuffer = buffer;

        // Still allow UV offset
        if (boneUVOffsets != null && boneUVOffsets.containsKey(bone.getName())) {
            Vec2f offset = boneUVOffsets.get(bone.getName());
            if (offset != null) {
                OffsetVertexConsumer offsetBuffer = new OffsetVertexConsumer();
                offsetBuffer.setup(targetBuffer, offset.x, offset.y);
                targetBuffer = offsetBuffer;
            }
        }

        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource,
                targetBuffer, isReRender, partialTick, packedLight, packedOverlay, renderColor);
    }
}
