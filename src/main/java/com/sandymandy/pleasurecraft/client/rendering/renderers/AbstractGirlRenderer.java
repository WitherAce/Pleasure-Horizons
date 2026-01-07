package com.sandymandy.pleasurecraft.client.rendering.renderers;

import com.mojang.datafixers.util.Either;
import com.sandymandy.pleasurecraft.PleasureCraftClient;
import com.sandymandy.pleasurecraft.config.ModConfig;
import com.sandymandy.pleasurecraft.entity.base.GirlEntityScene;
import com.sandymandy.pleasurecraft.networking.C2S.BonePosSyncC2SPacket;
import com.sandymandy.pleasurecraft.registries.PleasureCraftDataTicketRegistry;
import com.sandymandy.pleasurecraft.client.rendering.layers.CustomBoneRender;
import com.sandymandy.pleasurecraft.util.rendering.JigglePhysics;
import com.sandymandy.pleasurecraft.util.variables.JiggleBoneConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.internal.BoneSnapshots;
import software.bernie.geckolib.renderer.internal.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;

import java.util.*;

public abstract class AbstractGirlRenderer<T extends GirlEntityScene, R extends LivingEntityRenderState & GeoRenderState> extends GeoEntityRenderer<T, R> {
    private final Map<Long, Map<String, JigglePhysics>> jiggleMapByEntity = new HashMap<>();
    private final Map<Long, Map<String, Vec3d>> defaultRotationsByEntity = new HashMap<>();
    private final Map<Long, Long> lastUpdateTimeByEntity = new HashMap<>();
    private static final double FIXED_TIMESTEP = 1.0 / 25.0;// 25Hz
    private final Map<Long, Double> timeAccumulator = new HashMap<>();
    private static final List<AbstractGirlRenderer<?,?>> RENDERER_INSTANCES = new ArrayList<>();

    public AbstractGirlRenderer(EntityRendererFactory.Context renderManager, GeoModel<T> model) {
        super(renderManager, model);
        this.withRenderLayer(new CustomBoneRender<>(this));
        this.withRenderLayer(new BlockAndItemGeoLayer<>(this) {
            @Override
            public void addRenderData(T animatable, Void relatedObject, R renderState, float partialTick) {
                // This part is correct: you are saving the stack into the renderState
                renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_MAIN_HAND_STACK, animatable.getMainHandStack());
                renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_WEAPON_BONE_ROTATION_X, animatable.getWeaponBoneXRotation());
            }

            @Override
            protected List<RenderData<R>> getRelevantBones(R renderState, BakedGeoModel model) {
                List<RenderData<R>> list = new ArrayList<>();

                list.add(new RenderData<>(
                        "weapon",
                        ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                        (bone, state) -> {
                            ItemStack stack = state.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_MAIN_HAND_STACK);
                            return Either.left(stack == null ? ItemStack.EMPTY : stack);
                        }
                ));
                return list;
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
                String name = bone.name();
                float boneRotX = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_WEAPON_BONE_ROTATION_X);

                if ("weapon".equals(name)) {
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(boneRotX));
                    matrices.scale(0.7F, 0.7F, 0.7F);
                }

                boolean isNotInScene = !renderState.getGeckolibData(PleasureCraftDataTicketRegistry.IS_IN_SCENE);
                if(isNotInScene) super.submitItemStackRender(matrices, bone, stack, displayContext, renderState, renderTasks, cameraState, packedLight, packedOverlay, renderColor);
            }
        });

    }

    /** Reloads ALL jiggle physics. */
    public static void refreshJiggle() {
        for (AbstractGirlRenderer<?,?> renderer : RENDERER_INSTANCES) {
            renderer.refreshAllDefaults();
        }
    }

    @Override
    public RenderLayer getRenderType(R renderState, @Nullable Identifier texture) {
                return RenderLayers.entityTranslucent(texture);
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
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.IS_SPRINTING, animatable.isSprinting());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_ID, animatable.getGirlID());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.ENTITY_ID, animatable.getId());
        renderState.addGeckolibData(PleasureCraftDataTicketRegistry.GIRL_FIRST_PASSENGER, animatable.getFirstPassenger());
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
    public void preRenderPass(RenderPassInfo<R> renderPassInfo, OrderedRenderCommandQueue renderTasks) {
        R renderState = renderPassInfo.renderState();
        String passengerBoneName = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.PASSENGER_BONE_NAME);

        renderPassInfo.model().getBone(passengerBoneName)
                .ifPresent(bone -> renderPassInfo.addBonePositionListener(bone, (worldPos, modelPos, localPos) -> {
                    ClientPlayNetworking.send(new BonePosSyncC2SPacket(renderState.getGeckolibData(PleasureCraftDataTicketRegistry.ENTITY_ID), localPos));
                }));

        // in newer ver
        /*renderPassInfo.addBonePositionListener(passengerBoneName, (worldPos, modelPos, localPos) -> {
            ClientPlayNetworking.send(new BonePosSyncC2SPacket(renderState.getGeckolibData(PleasureCraftDataTicketRegistry.ENTITY_ID), localPos));
        });*/

        super.preRenderPass(renderPassInfo, renderTasks);
    }


    public static boolean IS_SHADING_DISABLED = ModConfig.INSTANCE.girls.disableShading;

    public static boolean ARE_SHADERS_DISABLED = PleasureCraftClient.areIrisShadersDisabled();
    public static void updateShadingState() {
        IS_SHADING_DISABLED = ModConfig.INSTANCE.girls.disableShading;
        ARE_SHADERS_DISABLED = PleasureCraftClient.areIrisShadersDisabled();
    }

    protected boolean isShadingDisabled() {
        return IS_SHADING_DISABLED && ARE_SHADERS_DISABLED;
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        R renderState = renderPassInfo.renderState();
        Map<String, Boolean> boneVisibility = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_VISIBILITY);
        Map<String, Vec3d> boneSize = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_SIZE_OVERRIDES);
        Map<String, Vec3d> bonePos = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_POSITION_OFFSET);

        if (boneVisibility != null) {
            for (Map.Entry<String, Boolean> entry : boneVisibility.entrySet()) {
                String boneName = entry.getKey();
                boolean isVisible = entry.getValue();

                snapshots.get(boneName).ifPresent(bone -> {
                    bone.skipRender(!isVisible);
                    bone.skipChildrenRender(!isVisible);
                });
            }
        }

        if (boneSize != null) {
            for (Map.Entry<String, Vec3d> entry : boneSize.entrySet()) {
                String boneName = entry.getKey();
                Vec3d size = entry.getValue();

                snapshots.get(boneName).ifPresent(bone -> {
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

                snapshots.get(boneName).ifPresent(bone -> {
                    bone.setTranslateX(size.toVector3f().x());
                    bone.setTranslateY(size.toVector3f().y());
                    bone.setTranslateZ(size.toVector3f().z());
                });
            }
        }

        setCustomAnimations(renderPassInfo.renderState(), snapshots);
        
        
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
    }
    
    public void setCustomAnimations(GeoRenderState renderState, BoneSnapshots snapshots) {
        boolean isSceneActive = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.IS_IN_SCENE);
        boolean hasVehicle = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.HAS_VEHICLE);
        boolean isSprinting = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.IS_SPRINTING);

        if (!isSceneActive && !hasVehicle && !isSprinting) {
            this.calculateJigglePhysics(renderState, snapshots);
        }

        snapshots.get("head").ifPresent(boneSnapshot -> {
            if (!isSceneActive) {
                float pitch = renderState.getGeckolibData(DataTickets.ENTITY_PITCH);
                float yaw = renderState.getGeckolibData(DataTickets.ENTITY_YAW);

                boneSnapshot.setRotX(-pitch * MathHelper.RADIANS_PER_DEGREE);
                boneSnapshot.setRotY(-yaw * MathHelper.RADIANS_PER_DEGREE);
            }
        });

        snapshots.get("Head2").ifPresent(boneSnapshot -> {
            MinecraftClient client = MinecraftClient.getInstance();

            boolean isFirstPerson = client.options.getPerspective().isFirstPerson();
            boolean isPlayerRider = client.getCameraEntity() == renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_FIRST_PASSENGER);

            boneSnapshot.skipRender(isFirstPerson && isPlayerRider);
        });

        snapshots.get("boobWindow").ifPresent(boneSnapshot -> {
            boneSnapshot.skipRender(ModConfig.INSTANCE.girls.boobWindow);
            boneSnapshot.skipChildrenRender(ModConfig.INSTANCE.girls.boobWindow);
        });
    }

    private void calculateJigglePhysics(GeoRenderState renderState, BoneSnapshots snapshots) {
        long instanceId = renderState.getGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID);
        boolean inGui = MinecraftClient.getInstance().currentScreen != null;

        // Read motion data
        Vec3d velocity = inGui ? Vec3d.ZERO : renderState.getOrDefaultGeckolibData(DataTickets.VELOCITY, Vec3d.ZERO);
        Vec3d prevVelocity = inGui ? Vec3d.ZERO : renderState.getOrDefaultGeckolibData(PleasureCraftDataTicketRegistry.PREVIOUS_VELOCITY, Vec3d.ZERO);
        float currentYaw = inGui ? 0 : renderState.getOrDefaultGeckolibData(PleasureCraftDataTicketRegistry.YAW, 0f);
        float prevYaw = inGui ? 0 : renderState.getOrDefaultGeckolibData(PleasureCraftDataTicketRegistry.PREVIOUS_YAW, currentYaw);


        // Compute change in yaw
        float yawDelta = currentYaw - prevYaw;
        if (yawDelta > 180) yawDelta -= 360;
        if (yawDelta < -180) yawDelta += 360;

        // Compute motion-based force
        Vec3d deltaVelocity = velocity.subtract(prevVelocity);
        Vec3d inertiaForce = deltaVelocity.multiply(1.2);
        double yawInfluenceX = Math.sin(Math.toRadians(currentYaw)) * yawDelta * 0.05;
        double yawInfluenceZ = Math.cos(Math.toRadians(currentYaw)) * yawDelta * 0.05;
        inertiaForce = inertiaForce.add(yawInfluenceX, 0, yawInfluenceZ);

        // Initialize maps
        jiggleMapByEntity.putIfAbsent(instanceId, new HashMap<>());
        defaultRotationsByEntity.putIfAbsent(instanceId, new HashMap<>());
        timeAccumulator.putIfAbsent(instanceId, 0.0);

        Map<String, JigglePhysics> jiggleMap = jiggleMapByEntity.get(instanceId);
        Map<String, Vec3d> defaultRotations = defaultRotationsByEntity.get(instanceId);

        // Time tracking
        long now = System.nanoTime();
        long lastUpdate = lastUpdateTimeByEntity.getOrDefault(instanceId, now);
        double deltaSec = (now - lastUpdate) / 1_000_000_000.0;
        lastUpdateTimeByEntity.put(instanceId, now);

        // Accumulate and clamp
        double accumulator = timeAccumulator.get(instanceId) + deltaSec;
        accumulator = Math.min(accumulator, FIXED_TIMESTEP * 5); // clamp to avoid runaway

        // Fixed-step updates
        while (accumulator >= FIXED_TIMESTEP) {
            for (JiggleBoneConfig config : JIGGLE_BONES(renderState)) {
                Vec3d finalInertiaForce = inertiaForce;
                snapshots.get(config.boneName()).ifPresent(boneSnapshot -> {

                    defaultRotations.putIfAbsent(config.boneName(),
                            new Vec3d(boneSnapshot.getRotX(), boneSnapshot.getRotY(), boneSnapshot.getRotZ()));

                    jiggleMap.putIfAbsent(config.boneName(),
                            new JigglePhysics(config.stiffness(), config.damping()));

                    jiggleMap.get(config.boneName()).update(finalInertiaForce);
                });
            }
            accumulator -= FIXED_TIMESTEP;
            if (Double.isNaN(accumulator) || accumulator > 1.0) accumulator = 0.0;
        }

        // Save accumulator for interpolation
        timeAccumulator.put(instanceId, accumulator);
        double alpha = accumulator / FIXED_TIMESTEP;

        // Apply interpolated displacements
        for (JiggleBoneConfig config : JIGGLE_BONES(renderState)) {
            Optional<BoneSnapshot> snapshot = snapshots.get(config.boneName());
            if (snapshot.isEmpty()) continue;
            BoneSnapshot bone = snapshot.get();

            Vec3d defaultRot = defaultRotations.get(config.boneName());
            JigglePhysics jiggle = jiggleMap.get(config.boneName());
            if (defaultRot == null || jiggle == null) continue;

            Vec3d offset = jiggle.getInterpolatedDisplacement(alpha);

            bone.setRotX((float) (defaultRot.x + offset.x));
            bone.setRotY((float) (defaultRot.y + offset.y));
            bone.setRotZ((float) (defaultRot.z + offset.z));
        }
    }

    protected List<JiggleBoneConfig> JIGGLE_BONES(GeoRenderState renderState) {
        List<JiggleBoneConfig> bones = new ArrayList<>();

        bones.add(new JiggleBoneConfig("cheekL", 0.2, 0.2));
        bones.add(new JiggleBoneConfig("cheekR", 0.2, 0.2));
        bones.add(new JiggleBoneConfig("belly", 0.3, 0.4));

        if (!renderState.getOrDefaultGeckolibData(PleasureCraftDataTicketRegistry.IS_STRIPPED, false)) {
            bones.add(new JiggleBoneConfig("boobs", 0.2, 0.4));
        }
        else {
            bones.add(new JiggleBoneConfig("boobL", 0.2, 0.3));
            bones.add(new JiggleBoneConfig("boobR", 0.2, 0.3));
        }

        return bones;
    }

    public void refreshAllDefaults() {
        this.defaultRotationsByEntity.clear();
        this.jiggleMapByEntity.clear();
        this.timeAccumulator.clear();
        this.lastUpdateTimeByEntity.clear();
    }

//    @Override
//    public void renderRecursively(R renderState,
//                                  MatrixStack poseStack,
//                                  GeoBone bone,
//                                  RenderLayer renderType,
//                                  VertexConsumerProvider bufferSource,
//                                  VertexConsumer buffer,
//                                  boolean isReRender,
//                                  int packedLight,
//                                  int packedOverlay,
//                                  int renderColor) {
//
//        if (isShadingDisabled()) {
//            buffer = new UnlitNormalVertexConsumer(buffer);
//        }
//
//        Map<String, Identifier> boneTexOverrides = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES);
//        Map<String, Vec2f> boneUVOffsets = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_UV_OFFSETS);
//        Map<String, Integer> boneColorOverrides = renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_COLOR_OVERRIDES);
//
//        // Skip rendering this bone in the base pass if it has a texture override
//        if (boneTexOverrides != null && boneTexOverrides.containsKey(bone.getName())) {
//            return;
//        }
//
//        VertexConsumer targetBuffer = buffer;
//        int targetColor = renderColor;
//
//        // Still allow UV offset
//        if (boneUVOffsets != null && boneUVOffsets.containsKey(bone.getName())) {
//            Vec2f offset = boneUVOffsets.get(bone.getName());
//            if (offset != null) {
//                OffsetVertexConsumer offsetBuffer = new OffsetVertexConsumer();
//                offsetBuffer.setup(targetBuffer, offset.x, offset.y);
//                targetBuffer = offsetBuffer;
//            }
//        }
//
//        if (boneColorOverrides != null && !boneColorOverrides.isEmpty()) {
//            Integer color = boneColorOverrides.get(bone.getName());
//            if (color != null){
//                targetColor = color;
//            }
//        }
//
//        super.renderRecursively(renderState, poseStack, bone, renderType, bufferSource,
//                targetBuffer, isReRender, packedLight, packedOverlay, targetColor);
//    }
}
