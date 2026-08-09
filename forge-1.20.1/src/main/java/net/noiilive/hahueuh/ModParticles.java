package net.noiilive.hahueuh;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModParticles {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, HahUeuh.MODID);

    private ModParticles() {
    }

    private static final Map<SpiritRank, Map<MagicSchool, RegistryObject<SimpleParticleType>>> BY_TIER =
            new EnumMap<>(SpiritRank.class);

    static {
        for (SpiritRank rank : SpiritRank.values()) {
            String tier = tierName(rank);
            Map<MagicSchool, RegistryObject<SimpleParticleType>> schools =
                    BY_TIER.computeIfAbsent(rank, r -> new EnumMap<>(MagicSchool.class));
            Map<MagicSchool, RegistryObject<SimpleParticleType>> shared = sharedWith(rank);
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
    private static Map<MagicSchool, RegistryObject<SimpleParticleType>> sharedWith(SpiritRank rank) {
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
