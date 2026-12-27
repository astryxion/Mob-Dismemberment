package me.ichun.mods.mobdismemberment.common;

import me.ichun.mods.mobdismemberment.client.core.EventHandlerClient;
import me.ichun.mods.mobdismemberment.client.entity.EntityGib;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.entity.EntityType;

/**
 * Shared mod metadata and client runtime state.
 */
public final class MobDismemberment {
    public static final String MOD_ID = "mobdismemberment";
    public static final String MOD_NAME = "Mob Dismemberment";

    public static EntityType<EntityGib> GIB_TYPE;
    public static SimpleParticleType BLOOD_TYPE;

    public static EventHandlerClient eventHandlerClient;
    public static int clientTicks = 0;

    private MobDismemberment() {
    }
}
