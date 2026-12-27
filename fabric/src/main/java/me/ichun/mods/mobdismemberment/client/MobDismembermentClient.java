package me.ichun.mods.mobdismemberment.client;

import me.ichun.mods.mobdismemberment.client.core.EventHandlerClient;
import me.ichun.mods.mobdismemberment.client.entity.EntityGib;
import me.ichun.mods.mobdismemberment.client.particle.BloodParticleProvider;
import me.ichun.mods.mobdismemberment.client.render.RenderGib;
import me.ichun.mods.mobdismemberment.common.MobDismemberment;
import me.ichun.mods.mobdismemberment.common.core.BloodParticleType;
import me.ichun.mods.mobdismemberment.fabric.FabricConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class MobDismembermentClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricConfig.load();
        // Do not rewrite the JSON on quit — that can clobber leave-world → edit → rejoin changes.

        Identifier gibId = Identifier.fromNamespaceAndPath(MobDismemberment.MOD_ID, "gib");
        ResourceKey<EntityType<?>> gibKey = ResourceKey.create(Registries.ENTITY_TYPE, gibId);
        MobDismemberment.GIB_TYPE = Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                gibId,
                EntityType.Builder.<EntityGib>of(EntityGib::new, MobCategory.MISC)
                        .sized(0.5F, 0.5F)
                        .clientTrackingRange(64)
                        .updateInterval(1)
                        .noSave()
                        .noSummon()
                        .build(gibKey)
        );

        Identifier bloodId = Identifier.fromNamespaceAndPath(MobDismemberment.MOD_ID, "blood");
        MobDismemberment.BLOOD_TYPE = Registry.register(
                BuiltInRegistries.PARTICLE_TYPE,
                bloodId,
                new BloodParticleType()
        );

        EntityRendererProvider<EntityGib> gibRenderer = RenderGib::new;
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, gibId, gibRenderer);
        ParticleProviderRegistry.getInstance().register(MobDismemberment.BLOOD_TYPE, BloodParticleProvider::new);

        MobDismemberment.eventHandlerClient = new EventHandlerClient();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            // Leave world → edit config → rejoin picks up JSON changes without a full game quit.
            FabricConfig.load();
            MobDismemberment.eventHandlerClient.onClientConnection();
        });
        ClientTickEvents.END_CLIENT_TICK.register(MobDismemberment.eventHandlerClient::worldTick);
    }
}
