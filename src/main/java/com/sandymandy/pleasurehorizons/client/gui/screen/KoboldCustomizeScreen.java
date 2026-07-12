package com.sandymandy.pleasurehorizons.client.gui.screen;

import com.sandymandy.pleasurehorizons.client.gui.screen.customize.*;
import com.sandymandy.pleasurehorizons.entity.base.GirlEntity;
import com.sandymandy.pleasurehorizons.entity.girls.KoboldEntity;
import com.sandymandy.pleasurehorizons.networking.C2S.KoboldCustomizeC2SPacket;
import com.sandymandy.pleasurehorizons.util.Colors;
import com.sandymandy.pleasurehorizons.util.PleasureHorizonsLangUtils;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import static com.sandymandy.pleasurehorizons.util.Utils.getFormattedByUnderscore;

public class KoboldCustomizeScreen extends CustomizeScreen<KoboldEntity> {

    private int bodySize;
    private int breastSize;
    private int primaryColor;
    private int secondaryColor;
    private int irisColor;
    private int topHornType;
    private int bottomHornType;

    public KoboldCustomizeScreen(int entityId, int previewEntityId) {
        super(PleasureHorizonsLangUtils.screen("customize.kobold.title").formatted(Formatting.GOLD, Formatting.BOLD), entityId, previewEntityId, KoboldEntity.class);

        if (entity != null) {
            this.bodySize = entity.getBodySize();
            this.breastSize = entity.getKoboldBreastSize();
            this.primaryColor = entity.getPrimaryColor();
            this.secondaryColor = entity.getSecondaryColor();
            this.irisColor = entity.getIrisColor();
            this.topHornType = entity.getTopHornType();
            this.bottomHornType = entity.getBottomHornType();
        }
    }

    @Override
    protected void addSections() {
        // Body Size Slider
        sections.add(new SliderSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.kobold.body_size"), 65, 115,
                () -> bodySize,
                value -> bodySize = value,
                PleasureHorizonsLangUtils.tooltip("customize.kobold.body_size")
        ));

        // Breast Size Slider
        sections.add(new SliderSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.kobold.breast_size"), 60, 160,
                () -> breastSize,
                value -> {
                    breastSize = value;
                },
                PleasureHorizonsLangUtils.tooltip("customize.kobold.breast_size")
        ));

        // Color Presets
        sections.add(new ButtonGridSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.kobold.color_pattern").formatted(Formatting.YELLOW),
                "color_preset",
                KoboldEntity.PatternPresets.values(),
                2, // 2 columns
                preset -> PleasureHorizonsLangUtils.translate("customize.pleasurehorizons.kobold.pattern." + preset.name().toLowerCase()),
                preset -> {
                    primaryColor = preset.primary;
                    secondaryColor = preset.secondary;
                },
                () -> {
                    // Find current preset
                    for (KoboldEntity.PatternPresets preset : KoboldEntity.PatternPresets.values()) {
                        if (preset.primary == primaryColor && preset.secondary == secondaryColor) {
                            return preset;
                        }
                    }
                    return null;
                }
        ));

        // Iris Color
        Integer[] irisColors = {
                Colors.SKY_BLUE, Colors.GREEN, Colors.RED,
                Colors.PURPLE, Colors.ORANGE, Colors.YELLOW,
                Colors.PINK, Colors.CYAN, Colors.LIME,
                Colors.WHITE, Colors.GRAY, Colors.BLACK
        };

        sections.add(new ButtonGridSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.kobold.iris_color").formatted(Formatting.YELLOW),
                "iris_color",
                irisColors,
                3, // 3 columns
                color -> Text.literal("■").styled(style -> style.withColor(color)),
                color -> {
                    irisColor = color;
                },
                () -> irisColor
        ));

        // Top Horns
        Integer[] topHornTypes = {0, 1, 2, 3, 4, 5, 6, 7};
        sections.add(new ButtonGridSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.kobold.top_horns").formatted(Formatting.YELLOW),
                "top_horn",
                topHornTypes,
                4, // 4 columns
                type -> PleasureHorizonsLangUtils.screen("customize.kobold.horn_type", type),
                type -> {
                    topHornType = type;
                },
                () -> topHornType
        ));

        // Bottom Horns
        Integer[] bottomHornTypes = {0, 1, 2};
        sections.add(new ButtonGridSection<>(
                entity, previewEntity,
                PleasureHorizonsLangUtils.screen("customize.kobold.bottom_horns").formatted(Formatting.YELLOW),
                "bottom_horn",
                bottomHornTypes,
                3, // 3 columns
                type -> PleasureHorizonsLangUtils.screen("customize.kobold.horn_type", type),
                type -> {
                    bottomHornType = type;
                },
                () -> bottomHornType
        ));

        // Randomize Button
        sections.add(new CustomizeSection<KoboldEntity>(entity, previewEntity) {
            @Override
            public void init(CustomizeScreen<KoboldEntity> screen, LayoutConfig layout, int startY) {
            }

            @Override
            public int render(CustomizeScreen<KoboldEntity> screen, LayoutConfig layout, int currentY) {
                ButtonWidget randomizeBtn = ButtonWidget.builder(
                        PleasureHorizonsLangUtils.screen("customize.kobold.randomize").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD),
                        button -> randomizeAll()
                ).dimensions(layout.centerX, currentY, layout.contentWidth, 20).build();

                screen.addWidget(randomizeBtn);
                return currentY + 25;
            }
        });
    }

    private void randomizeAll() {
        bodySize = GirlEntity.RANDOM.nextInt(65, 116);
        breastSize = GirlEntity.RANDOM.nextInt(60, 161);

        KoboldEntity.PatternPresets preset = KoboldEntity.PatternPresets.values()[
                GirlEntity.RANDOM.nextInt(KoboldEntity.PatternPresets.values().length)
                ];
        primaryColor = preset.primary;
        secondaryColor = preset.secondary;

        Integer[] colors = {
                Colors.SKY_BLUE, Colors.GREEN, Colors.RED,
                Colors.PURPLE, Colors.ORANGE, Colors.YELLOW,
                Colors.PINK, Colors.CYAN, Colors.LIME,
                Colors.WHITE, Colors.GRAY, Colors.BLACK
        };
        irisColor = colors[GirlEntity.RANDOM.nextInt(colors.length)];

        topHornType = GirlEntity.RANDOM.nextInt(0, 8);
        bottomHornType = GirlEntity.RANDOM.nextInt(0, 3);

        init(); // Refresh UI to show new selections
    }

    @Override
    protected void applyToPreview() {
        previewEntity.setBodySize(bodySize);
        previewEntity.setKoboldBreastSize(breastSize);
        previewEntity.setPrimaryColor(primaryColor);
        previewEntity.setSecondaryColor(secondaryColor);
        previewEntity.setIrisColor(irisColor);
        previewEntity.setTopHornType(topHornType);
        previewEntity.setBottomHornType(bottomHornType);
    }

    @Override
    protected void onConfirm() {
        ClientPlayNetworking.send(new KoboldCustomizeC2SPacket(
                entityId, bodySize, breastSize,
                primaryColor, secondaryColor, irisColor,
                topHornType, bottomHornType
        ));
    }

    @Override
    protected int contentHeight() {
        return 550;
    }
}