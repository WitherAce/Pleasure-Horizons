package com.sandymandy.pleasurehorizons.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.Objects;

public class PleasureHorizonsMessages {
    public static void GlobleMessage(World world, Text message) {
        if (world.isClient()) return;

        Objects.requireNonNull(world.getServer())
                .getPlayerManager()
                .broadcast(message, false);
    }

    public static void GlobleMessage(World world, String message) {
        GlobleMessage(world, Text.literal(message));
    }

    public static void PlayerSpecificMessage(PlayerEntity playerEntity, Text message){
        playerEntity.sendMessage(message,false);
    }

    public static void PlayerSpecificMessage(PlayerEntity playerEntity, String messageContent){
        PlayerSpecificMessage(playerEntity, Text.literal(messageContent));
    }

}
