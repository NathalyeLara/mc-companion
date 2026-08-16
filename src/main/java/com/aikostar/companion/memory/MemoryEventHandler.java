package com.aikostar.companion.memory;

import com.aikostar.companion.Companion;
import com.aikostar.companion.Config;
import com.aikostar.companion.entity.CompanionEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * Routes "my owner fought for me" into the memory triggers: whenever a player wounds or kills
 * a mob, every companion of theirs nearby gets a chance to remember it as protection.
 */
@Mod.EventBusSubscriber(modid = Companion.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MemoryEventHandler {
    @SubscribeEvent
    static void onLivingHurt(LivingHurtEvent event) {
        onOwnerFought(event.getEntity(), event.getSource(), false);
    }

    @SubscribeEvent
    static void onLivingDeath(LivingDeathEvent event) {
        onOwnerFought(event.getEntity(), event.getSource(), true);
    }

    private static void onOwnerFought(LivingEntity victim, DamageSource source, boolean killed) {
        if (victim.level().isClientSide || victim instanceof CompanionEntity) {
            return;
        }
        if (!(source.getEntity() instanceof Player player)) {
            return;
        }

        double radius = Config.memoryProximityRadius;
        List<CompanionEntity> nearby = victim.level().getEntitiesOfClass(
                CompanionEntity.class, victim.getBoundingBox().inflate(radius),
                companion -> player.getUUID().equals(companion.getOwnerUUID()));

        for (CompanionEntity companion : nearby) {
            companion.getMemoryTriggers().onOwnerFought(victim, killed);
        }
    }
}
