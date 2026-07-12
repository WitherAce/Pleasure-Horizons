package com.sandymandy.pleasurehorizons.registries;

import com.sandymandy.pleasurehorizons.networking.C2S.InventoryButtonC2SPacket;
import com.sandymandy.pleasurehorizons.screen.InventoryButtonAction;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import java.util.List;

public class InventoryButtonRegistry {
    public static final List<InventoryButtonAction> BUTTONS_LEFT = List.of(
            new InventoryButtonAction("inventory.break_up", 0,(girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "breakUp"));
            }),

            new InventoryButtonAction("inventory.set_base_here", 1,(girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "setBase"));
            }),

            new InventoryButtonAction("inventory.go_to_base", 1,(girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "goToBase"));
            }),

            new InventoryButtonAction("inventory.customize", 1,(girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "customize"));
            })
    );

    public static final List<InventoryButtonAction> BUTTONS_RIGHT = List.of(

            new InventoryButtonAction("inventory.sit", 2,(girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "sit"));
            }),

            new InventoryButtonAction("inventory.follow_me", 3,(girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "follow"));
            }),

            new InventoryButtonAction("inventory.strip", 4,(girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "stripOrDressup"));
            }),

            new InventoryButtonAction("inventory.talk",4 , (girl, player) -> {
                ClientPlayNetworking.send(new InventoryButtonC2SPacket(girl.getId(), "talk"));
            })
    );
}
