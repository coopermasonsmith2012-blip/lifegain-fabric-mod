package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ExampleMod implements ModInitializer {
    // 25 hearts max = 50 health points. 3 hearts min = 6 health points.
    public static final double MAX_HEALTH = 50.0; 
    public static final double MIN_HEALTH = 6.0;  

    @Override
    public void onInitialize() {
        // Keeps player health values accurate when they respawn
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            EntityAttributeInstance oldMax = oldPlayer.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
            EntityAttributeInstance newMax = newPlayer.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
            
            if (oldMax != null && newMax != null) {
                newMax.setBaseValue(oldMax.getBaseValue());
                newPlayer.setHealth((float) oldMax.getBaseValue());
            }
        });
    }

    // Call this method whenever a player kills another player
    public static void transferHeart(ServerPlayerEntity killer, ServerPlayerEntity victim) {
        EntityAttributeInstance victimMax = victim.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        EntityAttributeInstance killerMax = killer.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);

        if (victimMax == null || killerMax == null) return;

        // Stop if victim is already at the 3-heart limit
        if (victimMax.getBaseValue() <= MIN_HEALTH) {
            killer.sendMessage(Text.literal("This player is at the minimum heart limit!"), false);
            return;
        }

        // Steal 1 heart (2 health points)
        victimMax.setBaseValue(victimMax.getBaseValue() - 2.0);

        if (killerMax.getBaseValue() < MAX_HEALTH) {
            killerMax.setBaseValue(Math.min(MAX_HEALTH, killerMax.getBaseValue() + 2.0));
        } else {
            // Drop a physical heart item if killer is maxed out
            killer.sendMessage(Text.literal("Max hearts reached! Dropping heart item instead."), false);
            victim.dropItem(Items.NETHER_STAR, false); 
        }
    }
}