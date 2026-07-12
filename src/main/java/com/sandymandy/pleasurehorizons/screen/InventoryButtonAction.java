package com.sandymandy.pleasurehorizons.screen;

import com.sandymandy.pleasurehorizons.entity.base.GirlEntity;
import com.sandymandy.pleasurehorizons.util.PleasureHorizonsLangUtils;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.function.BiConsumer;

public record InventoryButtonAction(String labelKey, int requiredRelationshipLevel, BiConsumer<GirlEntity, PlayerEntity> action) {
    public Text label() {
        return PleasureHorizonsLangUtils.action(labelKey);
    }
}
