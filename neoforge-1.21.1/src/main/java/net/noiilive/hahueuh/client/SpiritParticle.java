package net.noiilive.hahueuh.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class SpiritParticle extends TextureSheetParticle {

    private static final int FADE_IN_TICKS = 4;
    private static final int FADE_OUT_TICKS = 12;
    private static final int FULLBRIGHT = 0xF000F0;

    protected SpiritParticle(ClientLevel level, double x, double y, double z,
                             double xd, double yd, double zd, SpriteSet sprites) {
        super(level, x, y, z, xd, yd, zd);
        this.setSprite(sprites.get(this.random));
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.friction = 0.96f;
        this.gravity = 0.0f;
        this.hasPhysics = false;
        this.quadSize *= 0.75f;
        this.lifetime = 70 + this.random.nextInt(12);
        this.alpha = 0.0f;
    }

    @Override
    public void tick() {
        super.tick();
        this.alpha = alphaAt(this.age);
    }

    /**
     * Ramps in over a few ticks so the mote does not appear out of nothing, and all the way down to a
     * true zero at the end -- stopping short of 0 is what made them look like they popped out of
     * existence rather than faded.
     */
    private float alphaAt(int age) {
        if (age < FADE_IN_TICKS) {
            return (age + 1) / (float) FADE_IN_TICKS;
        }
        int remaining = this.lifetime - age;
        if (remaining < FADE_OUT_TICKS) {
            return Math.max(0.0f, remaining / (float) FADE_OUT_TICKS);
        }
        return 1.0f;
    }

    /** Spirit motes are their own light source, so they stay visible in the dark. */
    @Override
    public int getLightColor(float partialTick) {
        return FULLBRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        // Translucent, not opaque: the opaque sheet disables blending, so alpha would do nothing.
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xd, double yd, double zd) {
            return new SpiritParticle(level, x, y, z, xd, yd, zd, sprites);
        }
    }
}
