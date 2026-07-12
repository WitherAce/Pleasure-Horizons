package com.sandymandy.pleasurehorizons.entity.girls;

import com.sandymandy.pleasurehorizons.entity.base.tamable.SettlementGirlEntityAI;
import com.sandymandy.pleasurehorizons.util.variables.Scene;
import com.sandymandy.pleasurehorizons.util.PleasureHorizonsLangUtils;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.util.List;

public class LucyEntity extends SettlementGirlEntityAI {

    public LucyEntity(EntityType<? extends SettlementGirlEntityAI> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public Item isAttractedTo() {
        return Items.ALLIUM;
    }

    @Override
    public String getGirlID() {
        return "lucy";
    }

    @Override
    public int getSizeGUI(){return 29;}

    @Override
    public float getYAxisGUI(){return 0.0525F;}

    @Override
    public List<Scene> getScenes() {
        return List.of(

                Scene.stationary("scene.pleasurehorizons.masturbation",
                        4,
                        "masturbating",
                        4,
                        true,
                        true),

                Scene.onPlayer("scene.pleasurehorizons.paizuri",
                        6,
                        List.of("paizuri_intro"),
                        List.of("paizuri_slow"),
                        List.of("paizuri_fast"),
                        "paizuri_cum",
                        4,
                        true,
                        false,
                        false),


                Scene.onPlayer("scene.pleasurehorizons.blow_job",
                        8,
                        List.of("blowjob_intro"),
                        List.of("blowjob_slow"),
                        List.of("blowjob_fast"),
                        "blowjob_cum",
                        2.5f,
                        false,
                        false,
                        false),

                Scene.onBed("scene.pleasurehorizons.doggy",
                        10,
                        List.of("doggy_intro"),
                        List.of("doggy_slow"),
                        List.of("doggy_fast1", "doggy_fast2"),
                        "doggy_cum",
                        4.5f,
                        true,
                        true,
                        true,
                        0f,
                        "doggy_lay_on_bed",
                        "doggy_bed_idle")
                );
    }

    @Override
    public List<Text> giftRepliesLike() {
        return List.of(
                PleasureHorizonsLangUtils.dialogue("lucy.gift.like.0"),
                PleasureHorizonsLangUtils.dialogue("lucy.gift.like.1"),
                PleasureHorizonsLangUtils.dialogue("lucy.gift.like.2")
        );
    }

    @Override
    public List<Text> giftRepliesLove() {
        return List.of(
                PleasureHorizonsLangUtils.dialogue("lucy.gift.love.0"),
                PleasureHorizonsLangUtils.dialogue("lucy.gift.love.1"),
                PleasureHorizonsLangUtils.dialogue("lucy.gift.love.2")
        );
    }
}