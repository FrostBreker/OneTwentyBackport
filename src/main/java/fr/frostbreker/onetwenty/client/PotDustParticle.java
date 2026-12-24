package fr.frostbreker.onetwenty.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The puff of dust over a decorated pot that receives an item. */
@SideOnly(Side.CLIENT)
public class PotDustParticle extends Particle {
    private static final int COLOR = 0xBAB1C2;
    private static final int COUNT = 7;
    private final float fullScale;
    private float fall = 0.5F;
    private float friction = 0.96F;

    private PotDustParticle(World world, double x, double y, double z) {
        super(world, x, y, z, 0.0D, 0.0D, 0.0D);
        this.motionX *= 0.7D;
        this.motionY = this.motionY * 0.6D + 0.15D;
        this.motionZ *= 0.7D;
        float shade = this.rand.nextFloat() * 0.2F;
        this.setRBGColorF((COLOR >> 16 & 255) / 255.0F - shade, (COLOR >> 8 & 255) / 255.0F - shade, (COLOR & 255) / 255.0F - shade);
        this.particleScale *= 0.75F;
        this.fullScale = this.particleScale;
        this.particleMaxAge = Math.max((int) (7.0D / (this.rand.nextFloat() * 0.8D + 0.2D)), 1);
        this.canCollide = false;
        this.setParticleTextureIndex(7);
    }

    static void spawn(World world, BlockPos pos) {
        for (int i = 0; i < COUNT; i++) {
            Minecraft.getMinecraft().effectRenderer.addEffect(new PotDustParticle(world, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D));
        }
    }

    @Override
    public void renderParticle(BufferBuilder buffer, Entity camera, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
        this.particleScale = this.fullScale * MathHelper.clamp((this.particleAge + partialTicks) / this.particleMaxAge * 32.0F, 0.0F, 1.0F);
        super.renderParticle(buffer, camera, partialTicks, rotationX, rotationZ, rotationYZ, rotationXY, rotationXZ);
    }

    @Override
    public void onUpdate() {
        this.fall *= 0.88F;
        this.friction *= 0.92F;
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setExpired();
            return;
        }
        this.motionY -= 0.04D * this.fall;
        this.move(this.motionX, this.motionY, this.motionZ);
        this.motionX *= this.friction;
        this.motionY *= this.friction;
        this.motionZ *= this.friction;
        this.setParticleTextureIndex(Math.max(0, 7 - this.particleAge * 8 / this.particleMaxAge));
    }
}
