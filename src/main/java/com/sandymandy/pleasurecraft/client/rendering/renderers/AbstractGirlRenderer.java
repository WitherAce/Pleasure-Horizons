package com.sandymandy.pleasurecraft.client.rendering.renderers;

import com.mojang.datafixers.util.Either;
import com.sandymandy.pleasurecraft.entity.base.GirlEntityScene;
import com.sandymandy.pleasurecraft.networking.C2S.BonePosSyncC2SPacket;
import com.sandymandy.pleasurecraft.registries.PleasureCraftDataTicketRegistry;
import com.sandymandy.pleasurecraft.util.rendering.OffsetVertexConsumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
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
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractGirlRenderer<T extends GirlEntityScene, R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<T, R> {


    protected ItemStack mainHandItem;

    public AbstractGirlRenderer(EntityRendererFactory.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
        this.withRenderLayer(new BlockAndItemGeoLayer<>(this) {
            private float heldItemScale = 1.0F;

            @Override
            protected List<RenderData<R>> getRelevantBones(R renderState, BakedGeoModel model) {
                List<RenderData<R>> list = new ArrayList<>();

                // Weapon bone
                list.add(new RenderData<>(
                        "weapon",
                        ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                        (bone, state) -> {
                            // Return Either<ItemStack, BlockState>
                            ItemStack stack = AbstractGirlRenderer.this.mainHandItem;
                            return Either.left(stack);
                        }
                ));

                return list;
            }

            @Override
            public void addRenderData(T animatable, Void relatedObject, R renderState, float partialTick) {
                // You don’t need extra data for this layer,
                // but you could attach custom tickets if needed
            }

            @Override
            protected void submitItemStackRender(
                    MatrixStack matrices,
                    GeoBone bone,
                    ItemStack stack,
                    ItemDisplayContext displayContext,
                    R renderState,
                    OrderedRenderCommandQueue renderTasks,
                    CameraRenderState cameraState, int packedLight, int packedOverlay, int renderColor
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
                super.submitItemStackRender(matrices, bone, stack, displayContext, renderState, renderTasks, cameraState, packedLight, packedOverlay, renderColor);
            }

        });


    }

    @Override
    public RenderLayer getRenderType(R renderState, @Nullable Identifier texture) {
        if (shouldUseTranslucentRendering(renderState)) {
            if (texture != null) {
                return RenderLayer.getEntityTranslucent(texture);
            }
        }
        return super.getRenderType(renderState, texture);
    }

    /**
     * Override this method if the entity should use translucent rendering
     */
    protected boolean shouldUseTranslucentRendering(R renderState) {
        return false; // Default to false
    }

    @Override
    public void addRenderData(T animatable, Void relatedObject, R renderState, float partialTick) {
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.IS_STRIPPED, animatable.isStripped());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.IS_IN_SCENE, animatable.isSceneActive());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.HAS_VEHICLE, animatable.hasVehicle());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_ID, animatable.getGirlID());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.ENTITY_ID, animatable.getId());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_FIRST_PASSENGER, animatable.getFirstPassenger());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_MAIN_HAND_STACK, animatable.getMainHandStack());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_VISIBILITY, animatable.boneVisibility);
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_UV_OFFSETS, animatable.boneUVOffsets);
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES, animatable.boneTextureOverrides);
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES_LAYER_TWO, new HashMap<>(animatable.boneTextureOverridesLayer2));
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES_LAYER_THREE, new HashMap<>(animatable.boneTextureOverridesLayer3));
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_COLOR_OVERRIDES, new HashMap<>(animatable.boneColorOverrides));
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_SIZE_OVERRIDES, new HashMap<>(animatable.boneSizeOverrides));
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_POSITION_OFFSET, new HashMap<>(animatable.bonePositionOffset));
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.PASSENGER_BONE_NAME, animatable.passengerBoneName);
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.YAW, animatable.getYaw());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.PREVIOUS_YAW, animatable.previousYaw);
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.PREVIOUS_VELOCITY, animatable.previousVelocity);
    }

    @Override
    public void preRender(R renderState, MatrixStack poseStack, BakedGeoModel model, OrderedRenderCommandQueue renderTasks, CameraRenderState cameraState, int packedLight, int packedOverlay, int renderColor) {
        this.mainHandItem = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_MAIN_HAND_STACK);

        super.preRender(renderState, poseStack, model, renderTasks, cameraState, packedLight, packedOverlay, renderColor);

        Map<String, Boolean> boneVisibility = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_VISIBILITY);
        Map<String, Vec3d> boneSize = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_SIZE_OVERRIDES);
        Map<String, Vec3d> bonePos = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_POSITION_OFFSET);

        if (boneVisibility != null) {
            for (Map.Entry<String, Boolean> entry : boneVisibility.entrySet()) {
                String boneName = entry.getKey();
                boolean isVisible = entry.getValue();

                model.getBone(boneName).ifPresent(bone -> {
                    bone.setHidden(!isVisible);
                    bone.setChildrenHidden(!isVisible);
                });
            }
        }

        if (boneSize != null) {
            for (Map.Entry<String, Vec3d> entry : boneSize.entrySet()) {
                String boneName = entry.getKey();
                Vec3d size = entry.getValue();

                model.getBone(boneName).ifPresent(bone -> {
                    bone.setScaleX(size.toVector3f().x());
                    bone.setScaleY(size.toVector3f().y());
                    bone.setScaleZ(size.toVector3f().z());
                });
            }
        }

        if (bonePos != null) {
            for (Map.Entry<String, Vec3d> entry : bonePos.entrySet()) {
                String boneName = entry.getKey();
                Vec3d size = entry.getValue();

                model.getBone(boneName).ifPresent(bone -> {
                    bone.setPosX(size.toVector3f().x());
                    bone.setPosY(size.toVector3f().y());
                    bone.setPosZ(size.toVector3f().z());
                });
            }
        }
    }

    @Override
    public void renderFinal(R renderState, MatrixStack poseStack, BakedGeoModel model, OrderedRenderCommandQueue renderTasks, CameraRenderState cameraState, int packedLight, int packedOverlay, int renderColor) {
        String passengerBoneName = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.PASSENGER_BONE_NAME);

        if(getGeoModel().getBone(passengerBoneName).isPresent()){
            GeoBone bone = getGeoModel().getBone(passengerBoneName).get();
            Vector3d bonePos = bone.getWorldPosition();
            Vec3d passengerBonePos = new Vec3d(bonePos.x, bonePos.y, bonePos.z);
            ClientPlayNetworking.send(new BonePosSyncC2SPacket(renderState.getGeckolibData(PleasureCraftDataTicketRegistry.ENTITY_ID), passengerBonePos));
        }
        super.renderFinal(renderState, poseStack, model, renderTasks, cameraState, packedLight, packedOverlay, renderColor);
    }

    @Override
    public void applyRenderLayers(
            R renderState,
            MatrixStack poseStack,
            BakedGeoModel model,
            OrderedRenderCommandQueue renderTasks,
            CameraRenderState cameraState,
            int packedLight,
            int packedOverlay,
            int renderColor,
            boolean didRenderModel
    ) {
        super.applyRenderLayers(renderState, poseStack, model, renderTasks, cameraState,
                packedLight, packedOverlay, renderColor, didRenderModel);

        if (!didRenderModel)
            return;

        Map<String, Identifier> layer1 =
                renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES);
        Map<String, Identifier> layer2 =
                renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES_LAYER_TWO);
        Map<String, Identifier> layer3 =
                renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES_LAYER_THREE);

        if (layer1 != null && !layer1.isEmpty())
            renderOverrideLayer(renderState, poseStack, model, renderTasks, cameraState,
                    packedLight, packedOverlay, renderColor, layer1);

        if (layer2 != null && !layer2.isEmpty())
            renderOverrideLayer(renderState, poseStack, model, renderTasks, cameraState,
                    packedLight, packedOverlay, renderColor, layer2);

        if (layer3 != null && !layer3.isEmpty())
            renderOverrideLayer(renderState, poseStack, model, renderTasks, cameraState,
                    packedLight, packedOverlay, renderColor, layer3);
    }

    private void renderOverrideLayer(
            R renderState,
            MatrixStack poseStack,
            BakedGeoModel model,
            OrderedRenderCommandQueue renderTasks,
            CameraRenderState cameraState,
            int packedLight,
            int packedOverlay,
            int renderColor,
            Map<String, Identifier> layerMap
    ) {
        for (Map.Entry<String, Identifier> entry : layerMap.entrySet()) {
            String boneName = entry.getKey();
            Identifier tex = entry.getValue();
            if (tex == null)
                continue;

            model.getBone(boneName).ifPresent(bone -> {
                RenderLayer layer = RenderLayer.getEntityTranslucent(tex);

                renderTasks.submitCustom(poseStack, layer, (posedMatrix, buffer) -> {
                    MatrixStack newStack = new MatrixStack();
                    newStack.peek().copy(posedMatrix);
                    super.renderBone(
                            renderState,
                            newStack,
                            bone,
                            buffer,
                            cameraState,
                            packedLight,
                            packedOverlay,
                            renderColor
                    );
                });
            });
        }
    }

    @Override
    public void renderBone(R renderState, MatrixStack poseStack, GeoBone bone, VertexConsumer buffer, CameraRenderState cameraState,
                           int packedLight, int packedOverlay, int renderColor) {

        Map<String, Identifier> boneTexOverrides = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES);
        Map<String, Vec2f> boneUVOffsets = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_UV_OFFSETS);
        Map<String, Integer> boneColorOverrides = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_COLOR_OVERRIDES);

        // Skip rendering this bone in the base pass if it has a texture override
        if (boneTexOverrides != null && boneTexOverrides.containsKey(bone.getName())) {
            return;
        }

        VertexConsumer targetBuffer = buffer;

        int targetColor = renderColor;

        // Still allow UV offset
        if (boneUVOffsets != null && boneUVOffsets.containsKey(bone.getName())) {
            Vec2f offset = boneUVOffsets.get(bone.getName());
            if (offset != null) {
                OffsetVertexConsumer offsetBuffer = new OffsetVertexConsumer();
                offsetBuffer.setup(targetBuffer, offset.x, offset.y);
                targetBuffer = offsetBuffer;
            }
        }

        if (boneColorOverrides != null && !boneColorOverrides.isEmpty()) {
            Integer color = boneColorOverrides.get(bone.getName());
            if (color != null){
                targetColor = color;
            }
        }

        super.renderBone(renderState, poseStack, bone, targetBuffer, cameraState, packedLight, packedOverlay, targetColor);
    }
}
