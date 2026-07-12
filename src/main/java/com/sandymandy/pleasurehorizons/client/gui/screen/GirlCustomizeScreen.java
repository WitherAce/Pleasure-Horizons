package com.sandymandy.pleasurehorizons.client.gui.screen;

import com.sandymandy.pleasurehorizons.client.gui.screen.customize.ButtonSection;
import com.sandymandy.pleasurehorizons.client.gui.screen.customize.CustomizeSection;
import com.sandymandy.pleasurehorizons.client.gui.screen.customize.SliderSection;
import com.sandymandy.pleasurehorizons.client.gui.screen.customize.Vec3dInputSection;
import com.sandymandy.pleasurehorizons.entity.base.GirlSceneEntity;
import com.sandymandy.pleasurehorizons.networking.C2S.GirlCustomizeC2SPacket;
import com.sandymandy.pleasurehorizons.util.PleasureHorizonsLangUtils;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;

public class GirlCustomizeScreen extends CustomizeScreen<GirlSceneEntity> {

    private int breastSize;
    private boolean canGetImpregnated;
    private Vec3d breastOffset;

    public GirlCustomizeScreen(int entityId, int previewEntityId) {
        super(PleasureHorizonsLangUtils.screen("customize.girl.title"), entityId, previewEntityId, GirlSceneEntity.class);
        entity.setGUIOpenState(true);

        if (entity != null) {
            this.breastSize = entity.getBreastSize();
            this.breastOffset = entity.getBreastOffset();
            this.canGetImpregnated = entity.canGetImpregnated();
        }
    }

    @Override
    protected void addSections() {
        //Breast Size Slider
        sections.add(new SliderSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.girl.breast_size"), entity.getBreastMinSize(), entity.getBreastMaxSize(),
                () -> breastSize,
                value -> breastSize = value,
                null
        ));

        //Breast Offset
        sections.add(new Vec3dInputSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.girl.breast_offset"),
                () -> breastOffset,
                vec3d -> breastOffset = vec3d
        ));

        // Can Get Impregnated
        sections.add(new ButtonSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.girl.can_get_impregnated"),
                () -> canGetImpregnated,
                value -> canGetImpregnated = value
        ));

        //Clear
        sections.add(new CustomizeSection<GirlSceneEntity>(entity, previewEntity) {
            @Override
            public void init(CustomizeScreen<GirlSceneEntity> screen, LayoutConfig layout, int startY) {
            }

            @Override
            public int render(CustomizeScreen<GirlSceneEntity> screen, LayoutConfig layout, int currentY) {
                ButtonWidget randomizeBtn = ButtonWidget.builder(
                        PleasureHorizonsLangUtils.screen("customize.girl.clear").formatted(Formatting.RED, Formatting.BOLD),
                        button -> {
                            onClear();
                            screen.close();
                        }
                ).dimensions(layout.centerX, currentY, layout.contentWidth, 20).build();

                screen.addWidget(randomizeBtn);
                return currentY + 25;
            }
        });    }

    public void onClear() {
        ClientPlayNetworking.send(new GirlCustomizeC2SPacket(
                this.entityId,
                100,
                new Vec3d(0, 0, 0),
                this.canGetImpregnated
        ));
    }

    @Override
    protected void onConfirm() {
        ClientPlayNetworking.send(new GirlCustomizeC2SPacket(
                this.entityId,
                this.breastSize,
                this.breastOffset,
                this.canGetImpregnated
        ));
    }

    @Override
    protected void applyToPreview() {
        previewEntity.setBreastSize(breastSize);
        previewEntity.setBreastOffset(breastOffset);
    }

    @Override
    protected int contentHeight() {
        return 400;
    }

}
