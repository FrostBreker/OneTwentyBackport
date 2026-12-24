package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** A petal that falls from cherry leaves and that the wind carries. */
@SideOnly(Side.CLIENT)
public class CherryParticle extends Particle {
    private static final TextureAtlasSprite[] SPRITES = new TextureAtlasSprite[12];
    private static final int LIFETIME = 300;
    private static final float WIND_SCALE = 0.0025F;
    private final double windX;
    private final double windZ;
    private final float spinAcceleration;
    private float spin;

    private CherryParticle(World world, double x, double y, double z) {
        super(world, x, y, z);
        this.setParticleTexture(SPRITES[this.rand.nextInt(SPRITES.length)]);
        this.spin = (float) Math.toRadians(this.rand.nextBoolean() ? -30.0D : 30.0D);
        this.spinAcceleration = (float) Math.toRadians(this.rand.nextBoolean() ? -5.0D : 5.0D);
        double angle = Math.toRadians(this.rand.nextFloat() * 60.0F);
        this.windX = Math.cos(angle) * 2.0D;
        this.windZ = Math.sin(angle) * 2.0D;
        this.particleMaxAge = LIFETIME;
        float size = this.rand.nextBoolean() ? 0.05F : 0.075F;
        this.particleScale = size * 10.0F;
        this.setSize(size, size);
    }

    static void registerSprites(TextureMap map) {
        for (int i = 0; i < SPRITES.length; i++) {
            SPRITES[i] = map.registerSprite(OneTwentyMod.id("particle/cherry_petal_" + i));
        }
    }

    public static void spawn(World world, double x, double y, double z) {
        Minecraft.getMinecraft().effectRenderer.addEffect(new CherryParticle(world, x, y, z));
    }

    @Override
    public int getFXLayer() {
        return 1;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
            return;
        }
        double strength = Math.pow(Math.min(this.particleAge / (float) LIFETIME, 1.0F), 1.25D) * WIND_SCALE;
        this.motionX += this.windX * strength;
        this.motionZ += this.windZ * strength;
        this.motionY -= 7.5E-4D;
        this.spin += this.spinAcceleration / 20.0F;
        this.prevParticleAngle = this.particleAngle;
        this.particleAngle += this.spin / 20.0F;
        this.move(this.motionX, this.motionY, this.motionZ);
        if (this.onGround || this.particleAge > 1 && (this.motionX == 0.0D || this.motionZ == 0.0D)) {
            this.setExpired();
        }
    }
}
