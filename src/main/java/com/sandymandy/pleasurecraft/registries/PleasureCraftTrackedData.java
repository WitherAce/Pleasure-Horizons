package com.sandymandy.pleasurecraft.registries;

import com.sandymandy.pleasurecraft.PleasureCraft;
import com.sandymandy.pleasurecraft.util.SceneOptions;
import com.sandymandy.pleasurecraft.util.ScenePhase;
import net.minecraft.entity.data.TrackedDataHandler;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class PleasureCraftTrackedData {

    public static final TrackedDataHandler<SceneOptions> SCENE_OPTION =
            TrackedDataHandler.create(SceneOptions.PACKET_CODEC);

    public static final TrackedDataHandler<ScenePhase> SCENE_PHASE =
            TrackedDataHandler.create(ScenePhase.PACKET_CODEC);

    public static final TrackedDataHandler<Vec3d> VEC3D =
            TrackedDataHandler.create(Vec3d.PACKET_CODEC);

    public static void registerTrackedData(){
        PleasureCraft.LOGGER.info("Registering custom TrackedDataHandlers for PleasureCraft");
        TrackedDataHandlerRegistry.register(PleasureCraftTrackedData.SCENE_OPTION);
        TrackedDataHandlerRegistry.register(PleasureCraftTrackedData.SCENE_PHASE);
        TrackedDataHandlerRegistry.register(PleasureCraftTrackedData.VEC3D);

    }
}
