package net.noiilive.hahueuh;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, HahUeuh.MODID);

    private ModParticles() {
    }

    private static final Map<SpiritRank, Map<MagicSchool, DeferredHolder<ParticleType<?>, SimpleParticleType>>> BY_TIER =
            new EnumMap<>(SpiritRank.class);

    static {
        for (SpiritRank rank : SpiritRank.values()) {
            String tier = tierName(rank);
            Map<MagicSchool, DeferredHolder<ParticleType<?>, SimpleParticleType>> schools =
                    BY_TIER.computeIfAbsent(rank, r -> new EnumMap<>(MagicSchool.class));
            Map<MagicSchool, DeferredHolder<ParticleType<?>, SimpleParticleType>> shared = sharedWith(rank);
            for (MagicSchool school : MagicSchool.values()) {
                schools.put(school, shared != null ? shared.get(school)
                        : PARTICLE_TYPES.register(tier + "_" + school.id,
                                () -> new SimpleParticleType(false)));
            }
        }
    }

    /**
     * Lesser and quasi spirits share one set of textures, so quasi reuses the lesser registration
     * rather than registering an identical eighteen-nineteenth particle type.
     */
    private static Map<MagicSchool, DeferredHolder<ParticleType<?>, SimpleParticleType>> sharedWith(SpiritRank rank) {
        return rank == SpiritRank.QUASI ? BY_TIER.get(SpiritRank.LESSER) : null;
    }

    private static String tierName(SpiritRank rank) {
        return switch (rank) {
            case LESSER, QUASI -> "lesser";
            case NORMAL -> "normal";
            case GREAT -> "greater";
        };
    }

    /**
     * A null rank means a named spirit, which has no grade of its own -- it takes the greater
     * sprite, being above every graded tier.
     */
    public static SimpleParticleType get(SpiritRank rank, MagicSchool school) {
        return BY_TIER.get(rank == null ? SpiritRank.GREAT : rank).get(school).get();
    }
}
