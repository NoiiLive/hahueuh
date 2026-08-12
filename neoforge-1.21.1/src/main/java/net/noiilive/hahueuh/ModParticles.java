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

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD_DRIP =
            PARTICLE_TYPES.register("blood_drip", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BLOOD_LAND =
            PARTICLE_TYPES.register("blood_land", () -> new SimpleParticleType(false));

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
            for (MagicSchool school : MagicSchool.ELEMENTS) {
                schools.put(school, shared != null ? shared.get(school)
                        : PARTICLE_TYPES.register(tier + "_" + school.id,
                                () -> new SimpleParticleType(false)));
            }
        }
    }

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

    public static SimpleParticleType get(SpiritRank rank, MagicSchool school) {
        return BY_TIER.get(rank == null ? SpiritRank.GREAT : rank).get(school).get();
    }
}
