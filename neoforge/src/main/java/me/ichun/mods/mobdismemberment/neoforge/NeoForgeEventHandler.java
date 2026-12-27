package me.ichun.mods.mobdismemberment.neoforge;

import me.ichun.mods.mobdismemberment.common.MobDismemberment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public class NeoForgeEventHandler {
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level() instanceof ClientLevel && MobDismemberment.eventHandlerClient != null) {
            MobDismemberment.eventHandlerClient.onLivingDeath(entity);
        }
    }

    @SubscribeEvent
    public void onClientConnection(ClientPlayerNetworkEvent.LoggingIn event) {
        if (MobDismemberment.eventHandlerClient != null) {
            MobDismemberment.eventHandlerClient.onClientConnection();
        }
    }

    @SubscribeEvent
    public void worldTick(ClientTickEvent.Post event) {
        if (MobDismemberment.eventHandlerClient != null) {
            MobDismemberment.eventHandlerClient.worldTick(Minecraft.getInstance());
        }
    }
}
