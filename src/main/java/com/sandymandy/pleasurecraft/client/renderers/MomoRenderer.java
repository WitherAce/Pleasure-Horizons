package com.sandymandy.pleasurecraft.client.renderers;

import com.sandymandy.pleasurecraft.client.models.MomoModel;
import com.sandymandy.pleasurecraft.entity.girls.MomoEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;

public class MomoRenderer extends AbstractGirlRenderer<MomoEntity> {
    public MomoRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new MomoModel());
    }
}
