package com.example.resonance.client.particle;

import com.example.resonance.core.Pitch;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;

public class SoundRingParticle extends SingleQuadParticle {
    private final float startSize;
    private final float endSize;
    private final float startAlpha;

    public SoundRingParticle(ClientLevel level, double x, double y, double z,
                             double vx, double vy, double vz,
                             SoundRingParticleOptions options,
                             TextureAtlasSprite sprite) {
        super(level, x, y, z, vx, vy, vz, sprite);
        this.gravity = 0.0F;
        this.friction = 0.94F;
        this.hasPhysics = false;
        this.yd = 0.02D;
        this.lifetime = 18 + Math.min(Pitch.COUNT, options.amplitude()) * 2;

        this.startSize = 0.9F + options.ring() * 0.45F;
        this.endSize = this.startSize * 2.2F;
        this.quadSize = this.startSize;
        this.startAlpha = Math.max(0.2F, Math.min(1.0F,
                0.55F + options.amplitude() / 15.0F * 0.45F - options.ring() * 0.15F));
        this.alpha = this.startAlpha;

        Pitch pitch = Pitch.of(options.pitch());
        this.setColor(pitch.red(), pitch.green(), pitch.blue());
    }

    @Override
    public void tick() {
        super.tick();
        float progress = Math.min(1.0F, (float) this.age / this.lifetime);
        this.quadSize = this.startSize + (this.endSize - this.startSize) * progress;
        this.alpha = this.startAlpha * (1.0F - progress);
    }

    @Override
    public float getQuadSize(float partialTick) {
        return this.quadSize;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SoundRingParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SoundRingParticleOptions options, ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz,
                                       RandomSource random) {
            return new SoundRingParticle(level, x, y, z, vx, vy, vz, options, this.sprites.first());
        }
    }
}
