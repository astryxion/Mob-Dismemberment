package me.ichun.mods.mobdismemberment.common.core;

import net.minecraft.core.particles.SimpleParticleType;

/**
 * Public subtype so common/Fabric code can construct a simple particle type.
 * {@link SimpleParticleType}'s constructor is protected in 26.4.
 */
public final class BloodParticleType extends SimpleParticleType {
    public BloodParticleType() {
        super(false);
    }
}
