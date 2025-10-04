package com.sandymandy.pleasurecraft.client.renderers;

import com.sandymandy.pleasurecraft.client.models.MikaModel;
import com.sandymandy.pleasurecraft.entity.girls.MikaEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;

public class MikaRenderer extends AbstractGirlRenderer<MikaEntity>{
    public MikaRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new MikaModel());
    }


}
