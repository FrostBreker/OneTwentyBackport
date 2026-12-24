package fr.frostbreker.onetwenty.client.particle;

import net.minecraft.client.particle.IAnimatedSprite;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particles.BasicParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** The puff of dust of 1.20.3 over a decorated pot that receives an item. */
@OnlyIn(Dist.CLIENT)
public class DustPlumeParticle extends SpriteTexturedParticle {
    private static final int COLOR = 0xBAB1C2;
    private final IAnimatedSprite sprites;
    // 1.16.5 particles have no friction field
    private float friction;

    protected DustPlumeParticle(ClientWorld level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, IAnimatedSprite sprites) {
        super(level, x, y, z, 0.0D, 0.0D, 0.0D);
        this.sprites = sprites;
        this.friction = 0.96F;
        this.gravity = 0.5F;
        this.xd = this.xd * 0.7D + xSpeed;
        this.yd = this.yd * 0.6D + ySpeed + 0.15D;
        this.zd = this.zd * 0.7D + zSpeed;
        float shade = (float) Math.random() * 0.2F;
        this.setColor((COLOR >> 16 & 255) / 255.0F - shade, (COLOR >> 8 & 255) / 255.0F - shade, (COLOR & 255) / 255.0F - shade);
        this.quadSize *= 0.75F;
        this.lifetime = Math.max((int) (7.0D / (this.random.nextFloat() * 0.8D + 0.2D)), 1);
        this.hasPhysics = false;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public float getQuadSize(float partialTicks) {
        return this.quadSize * Math.max(0.0F, Math.min(1.0F, (this.age + partialTicks) / this.lifetime * 32.0F));
    }

    @Override
    public void tick() {
        this.gravity *= 0.88F;
        this.friction *= 0.92F;
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.yd -= 0.04D * this.gravity;
        this.move(this.xd, this.yd, this.zd);
        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;
        if (!this.removed) {
            this.setSpriteFromAge(this.sprites);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements IParticleFactory<BasicParticleType> {
        private final IAnimatedSprite sprites;

        public Provider(IAnimatedSprite sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(BasicParticleType type, ClientWorld level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new DustPlumeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
