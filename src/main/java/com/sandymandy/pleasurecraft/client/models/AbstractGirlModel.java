package com.sandymandy.pleasurecraft.client.models;

import com.sandymandy.pleasurecraft.PleasureCraft;
import com.sandymandy.pleasurecraft.entity.base.GirlEntityScene;
import com.sandymandy.pleasurecraft.registries.PleasureCraftDataTicketRegistry;
import com.sandymandy.pleasurecraft.util.rendering.JigglePhysics;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public abstract class AbstractGirlModel<T extends GirlEntityScene> extends GeoModel<T> {
    private final Map<Long, Map<String, JigglePhysics>> jiggleMapByEntity = new HashMap<>();
    private final Map<Long, Map<String, Vec3d>> defaultRotationsByEntity = new HashMap<>();
    private final Map<Long, Long> lastUpdateTimeByEntity = new HashMap<>();
    private static final double FIXED_TIMESTEP = 1.0 / 25.0;// 25Hz
    private final Map<Long, Double> timeAccumulator = new HashMap<>();
    private static final List<AbstractGirlModel<?>> MODEL_INSTANCES = new ArrayList<>();

    public AbstractGirlModel() {
        MODEL_INSTANCES.add(this);
    }



    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        // Check if entity is stripped
        boolean stripped = renderState.getOrDefaultGeckolibData(PleasureCraftDataTicketRegistry.IS_STRIPPED, false).booleanValue();
        String girlID = renderState.getOrDefaultGeckolibData(PleasureCraftDataTicketRegistry.GIRL_ID, "");


        // Pick the folder based on stripped/dressed state
        String folder = stripped ? "nude/" : "dressed/";

        // Use the model file provided by your getModelFile() method
        String filePath = folder + girlID;

        return Identifier.of(PleasureCraft.MOD_ID, filePath);
    }


    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        String girlID = renderState.getOrDefaultGeckolibData(PleasureCraftDataTicketRegistry.GIRL_ID, "");

        String filePath = "textures/entities/" + girlID + ".png";

        return Identifier.of(PleasureCraft.MOD_ID, filePath);
    }

    @Override
    public Identifier getAnimationResource(T animatable) {
        return Identifier.of(PleasureCraft.MOD_ID, animatable.getGirlID());
    }

}