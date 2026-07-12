package com.sandymandy.pleasurehorizons.client.gui.screen.customize;

import com.sandymandy.pleasurehorizons.client.gui.screen.CustomizeScreen;
import com.sandymandy.pleasurehorizons.entity.base.GirlSceneEntity;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import com.sandymandy.pleasurehorizons.util.PleasureHorizonsLangUtils;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class Vec3dInputSection<T extends GirlSceneEntity> extends CustomizeSection<T> {

    private final Text label;
    private final Supplier<Vec3d> valueGetter;
    private final Consumer<Vec3d> valueSetter;

    private TextFieldWidget xField;
    private TextFieldWidget yField;
    private TextFieldWidget zField;

    public Vec3dInputSection(T entity, T previewEntity, Text label,
                             Supplier<Vec3d> valueGetter, Consumer<Vec3d> valueSetter) {
        super(entity, previewEntity);
        this.label = label;
        this.valueGetter = valueGetter;
        this.valueSetter = valueSetter;
    }

    @Override
    public void init(CustomizeScreen<T> screen, CustomizeScreen.LayoutConfig layout, int startY) {
    }

    @Override
    public int render(CustomizeScreen<T> screen, CustomizeScreen.LayoutConfig layout, int currentY) {
        Vec3d currentValue = valueGetter.get();

        // Label
        screen.addWidget(new net.minecraft.client.gui.widget.TextWidget(
                layout.centerX, currentY, layout.contentWidth, 20,
                label,
                screen.getTextRenderer()
        ));
        currentY += 20;

        int fieldWidth = 60;
        int fieldGap = 10;
        int totalWidth = (int) ((fieldWidth * 1.5) + fieldGap);
        int startX = layout.centerX  + totalWidth;

        // X Field
        xField = new TextFieldWidget(screen.getTextRenderer(), startX, currentY, fieldWidth, 20, PleasureHorizonsLangUtils.screen("common.axis.x"));
        xField.setText(String.valueOf(currentValue.getX()));
        xField.setTooltip(Tooltip.of(PleasureHorizonsLangUtils.screen("customize.vec3d.x_offset")));
        xField.setChangedListener(text -> onValueChanged());
        screen.addWidget(xField);

        // Y Field
        yField = new TextFieldWidget(screen.getTextRenderer(), startX + fieldWidth + fieldGap, currentY, fieldWidth, 20, PleasureHorizonsLangUtils.screen("common.axis.y"));
        yField.setText(String.valueOf(currentValue.getY()));
        yField.setTooltip(Tooltip.of(PleasureHorizonsLangUtils.screen("customize.vec3d.y_offset")));
        yField.setChangedListener(text -> onValueChanged());
        screen.addWidget(yField);

        // Z Field
        zField = new TextFieldWidget(screen.getTextRenderer(), startX + (fieldWidth + fieldGap) * 2, currentY, fieldWidth, 20, PleasureHorizonsLangUtils.screen("common.axis.z"));
        zField.setText(String.valueOf(currentValue.getZ()));
        zField.setTooltip(Tooltip.of(PleasureHorizonsLangUtils.screen("customize.vec3d.z_offset")));
        zField.setChangedListener(text -> onValueChanged());
        screen.addWidget(zField);

        return currentY + 25;
    }

    private void onValueChanged() {
        try {
            double x = Double.parseDouble(xField.getText());
            double y = Double.parseDouble(yField.getText());
            double z = Double.parseDouble(zField.getText());

            valueSetter.accept(new Vec3d(x, y, z));
        } catch (NumberFormatException e) {
            // Invalid input, don't update
        }
    }

}
