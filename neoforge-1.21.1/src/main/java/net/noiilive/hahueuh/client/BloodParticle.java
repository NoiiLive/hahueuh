package net.noiilive.hahueuh.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class BloodParticle extends TextureSheetParticle {

    private final boolean drip;

    protected BloodParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites, boolean drip) {
        super(level, x, y, z, 0.0, 0.0, 0.0);
        this.drip = drip;
        this.setSpriteFromAge(sprites);
        this.quadSize *= drip ? 0.55f : 0.8f;
        this.gravity = drip ? 0.6f : 0.0f;
        this.hasPhysics = true;
        this.lifetime = drip ? 60 : 20 + this.random.nextInt(20);
        this.xd = 0.0;
        this.yd = drip ? -0.05 : 0.0;
        this.zd = 0.0;
        this.rCol = 1.0f;
        this.gCol = 1.0f;
        this.bCol = 1.0f;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.drip || this.removed) return;
        if (this.onGround || (this.xd == 0.0 && this.yd == 0.0 && this.age > 2)) {
            this.level.addParticle(net.noiilive.hahueuh.ModParticles.BLOOD_LAND.get(),
                    this.x, this.y, this.z, 0.0, 0.0, 0.0);
            this.remove();
        }
    }

    public static class DripProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public DripProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double dx, double dy, double dz) {
            return new BloodParticle(level, x, y, z, this.sprites, true);
        }
    }

    public static class LandProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public LandProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z, double dx, double dy, double dz) {
            return new BloodParticle(level, x, y, z, this.sprites, false);
        }
    }
}
