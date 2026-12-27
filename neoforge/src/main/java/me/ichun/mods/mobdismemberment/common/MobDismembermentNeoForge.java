package me.ichun.mods.mobdismemberment.common;

import me.ichun.mods.mobdismemberment.client.core.EventHandlerClient;
import me.ichun.mods.mobdismemberment.client.entity.EntityGib;
import me.ichun.mods.mobdismemberment.client.particle.BloodParticleProvider;
import me.ichun.mods.mobdismemberment.client.render.RenderGib;
import me.ichun.mods.mobdismemberment.common.core.BloodParticleType;
import me.ichun.mods.mobdismemberment.common.core.Config;
import me.ichun.mods.mobdismemberment.common.core.NeoForgeConfig;
import me.ichun.mods.mobdismemberment.neoforge.NeoForgeEventHandler;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = MobDismemberment.MOD_ID, dist = Dist.CLIENT)
public class MobDismembermentNeoForge {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, MobDismemberment.MOD_ID);
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, MobDismemberment.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<EntityGib>> GIB_ENTITY = ENTITY_TYPES.register("gib",
            () -> {
                EntityType<EntityGib> type = EntityType.Builder.<EntityGib>of(EntityGib::new, MobCategory.MISC)
                        .sized(0.5F, 0.5F)
                        .clientTrackingRange(64)
                        .updateInterval(1)
                        .noSave()
                        .noSummon()
                        .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MobDismemberment.MOD_ID, "gib")));
                MobDismemberment.GIB_TYPE = type;
                return type;
            });

    public static final DeferredHolder<ParticleType<?>, BloodParticleType> BLOOD_PARTICLE = PARTICLE_TYPES.register("blood",
            () -> {
                BloodParticleType type = new BloodParticleType();
                MobDismemberment.BLOOD_TYPE = type;
                return type;
            });

    public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS =
            DependentDeferredRegister.createEntityRenderers(MobDismemberment.MOD_ID);
    public static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS =
            DependentDeferredRegister.createParticleProviders(MobDismemberment.MOD_ID);

    static {
        ENTITY_RENDERERS.registerRenderer(GIB_ENTITY, RenderGib::new);
        PARTICLE_PROVIDERS.registerSpriteRegistration(BLOOD_PARTICLE, BloodParticleProvider::new);
    }

    public MobDismembermentNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        Config.setBackend(NeoForgeConfig.INSTANCE);

        ENTITY_TYPES.register(modEventBus);
        PARTICLE_TYPES.register(modEventBus);
        ENTITY_RENDERERS.register(modEventBus);
        PARTICLE_PROVIDERS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.CLIENT, NeoForgeConfig.SPEC);

        modEventBus.addListener(this::clientSetup);
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        if (MobDismemberment.GIB_TYPE == null) {
            MobDismemberment.GIB_TYPE = GIB_ENTITY.get();
        }
        if (MobDismemberment.BLOOD_TYPE == null) {
            MobDismemberment.BLOOD_TYPE = BLOOD_PARTICLE.get();
        }
        MobDismemberment.eventHandlerClient = new EventHandlerClient();
        NeoForge.EVENT_BUS.register(new NeoForgeEventHandler());
    }
}
