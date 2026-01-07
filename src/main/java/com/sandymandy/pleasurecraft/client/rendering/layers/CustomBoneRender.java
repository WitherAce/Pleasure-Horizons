package com.sandymandy.pleasurecraft.client.rendering.layers;

import com.sandymandy.pleasurecraft.registries.PleasureCraftDataTicketRegistry;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.GeckoLibConstants;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.cache.model.GeoQuad;
import software.bernie.geckolib.cache.model.GeoVertex;
import software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone;
import software.bernie.geckolib.cache.model.cuboid.GeoCube;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.internal.PerBoneRender;
import software.bernie.geckolib.renderer.internal.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtil;

import java.util.Map;
import java.util.function.BiConsumer;

public class CustomBoneRender<T extends GeoAnimatable, O, R extends GeoRenderState> extends GeoRenderLayer<T, O, R> {

    public CustomBoneRender(GeoRenderer<T, O, R> renderer) {
        super(renderer);
    }

    /**
     * Get the render type for the render pass
     */
    protected RenderLayer getRenderType(R renderState, Identifier texture) {
        return this.renderer.getRenderType(renderState, texture);
    }

    protected Map<String, Identifier> getLayerMap(R renderState) {
        return renderState.getGeckolibData(PleasureCraftDataTicketRegistry.GIRL_BONE_TEXTURE_OVERRIDES);
    }

//    /**
//     * This method is called by the {@link GeoRenderer} before rendering, immediately after {@link GeoRenderer#preRenderPass} has been called
//     * <p>
//     * This allows for RenderLayers to perform pre-render manipulations such as hiding or showing bones.
//     * <p>
//     * <b><u>NOTE:</u></b> Changing VertexConsumers or RenderTypes must not be performed here<br>
//     * <b><u>NOTE:</u></b> If the passed {@link VertexConsumer buffer} is null, then the animatable was not actually rendered (invisible, etc)
//     * and you may need to factor this in to your design
//     */
//    @ApiStatus.Internal
//    @Override
//    public void preRender(RenderPassInfo<R> renderPassInfo, OrderedRenderCommandQueue renderTasks) {
//        if (renderPassInfo.willRender()) {
//            renderPassInfo.addBoneUpdater((renderPassInfo1, snapshots) -> snapshots.get(CustomBoneTextureGeoLayer.this.boneName)
//                    .ifPresent(bone -> {
//                        bone.skipRender(true);
//                        bone.skipChildrenRender(false);
//                    }));
//        }
//    }

    /**
     * Register per-bone render operations, to be rendered after the main model is done.
     * <p>
     * Even though the task is called after the main model renders, the {@link MatrixStack} provided will be posed as if the bone
     * is currently rendering.
     *
     * @param renderPassInfo The collated render-related data for this render pass
     * @param consumer The registrar to accept the per-bone render tasks
     */
    @Override
    public void addPerBoneRender(RenderPassInfo<R> renderPassInfo, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
        if (renderPassInfo.willRender()) {
            this.getLayerMap(renderPassInfo.renderState()).forEach((boneName, texture) ->
                            renderPassInfo.model().getBone(boneName)
//                        .filter(bone -> bone instanceof CuboidGeoBone)
                                    .ifPresentOrElse(bone ->
                                                    consumer.accept(bone, (passInfo, geoBone, renderTasks) ->
                                                            renderBone(passInfo, geoBone, renderTasks, texture)
                                                    )
                                            , () ->
                                                    GeckoLibConstants.LOGGER.error("Unable to find bone [{}] for CustomBoneTextureGeoLayer, skipping", boneName)
                                    )
            );
        }
    }

    /**
     * Render the bone with the replacement texture
     */
    protected void renderBone(RenderPassInfo<R> renderPassInfo, GeoBone bone, OrderedRenderCommandQueue renderTasks, Identifier boneTexture) {
        R renderState = renderPassInfo.renderState();
        int packedLight = renderPassInfo.packedLight();
        int packedOverlay = renderPassInfo.packedOverlay();
        int renderColor = renderPassInfo.renderColor();
        Identifier baseTexture = this.renderer.getTextureLocation(renderState);
        IntIntPair boneTextureSize = RenderUtil.getTextureDimensions(boneTexture);
        IntIntPair baseTextureSize = RenderUtil.getTextureDimensions(baseTexture);
        float widthRatio = baseTextureSize.firstInt() / (float) boneTextureSize.firstInt();
        float heightRatio = baseTextureSize.secondInt() / (float) boneTextureSize.secondInt();


        renderTasks.submitCustom(renderPassInfo.poseStack(), getRenderType(renderState, boneTexture), (pose, buffer) -> {
            MatrixStack poseStack = new MatrixStack();

            poseStack.peek().copy(pose);
            poseStack.push();
            RenderUtil.prepMatrixForBone(poseStack, bone);
            bone.updateBonePositionListeners(poseStack, renderPassInfo);

            for (GeoCube cube : ((CuboidGeoBone) bone).cubes) {
                renderCube(cube, poseStack, buffer, packedLight, packedOverlay, renderColor, widthRatio, heightRatio);
            }

            poseStack.pop();
        });
    }

    /**
     * Submit a cube's modified quads to the vertex consumer
     * @see GeoCube#render(MatrixStack, VertexConsumer, int, int, int)
     */
    @ApiStatus.Internal
    public void renderCube(GeoCube cube, MatrixStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int renderColor, float widthRatio, float heightRatio) {
        cube.translateToPivotPoint(poseStack);
        cube.rotate(poseStack);
        cube.translateAwayFromPivotPoint(poseStack);

        Matrix3f normalisedPoseState = poseStack.peek().getNormalMatrix();
        Matrix4f poseState = new Matrix4f(poseStack.peek().getPositionMatrix());

        for (GeoQuad quad : cube.quads()) {
            if (quad == null)
                continue;

            Vector3f normal = normalisedPoseState.transform(quad.normalVec());

            RenderUtil.fixInvertedFlatCube(cube, normal);
            renderQuad(quad, poseState, normal, vertexConsumer, packedLight, packedOverlay, renderColor, widthRatio, heightRatio);
        }
    }

    /**
     * Submit a modified texture quad to the vertex consumer
     * @see GeoQuad#render(Matrix4f, Vector3f, VertexConsumer, int, int, int)
     */
    @ApiStatus.Internal
    protected void renderQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int renderColor, float widthRatio, float heightRatio) {
        for (GeoVertex vertex : quad.vertices()) {
            Vector4f vector4f = pose.transform(new Vector4f(vertex.posX(), vertex.posY(), vertex.posZ(), 1));

            vertexConsumer.vertex(vector4f.x(), vector4f.y(), vector4f.z(), renderColor, vertex.texU() * widthRatio,
                    vertex.texV() * heightRatio, packedOverlay, packedLight, normal.x(), normal.y(), normal.z());
        }
    }
}
