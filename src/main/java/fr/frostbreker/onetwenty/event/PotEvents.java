package fr.frostbreker.onetwenty.event;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockDecoratedPot;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Projectiles that shatter pots, and the creeper that leaves the head of a piglin. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class PotEvents {
    private static final ResourceLocation PIGLIN = new ResourceLocation("netherite", "piglin");

    private PotEvents() {
    }

    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        World world = event.getEntity().world;
        RayTraceResult hit = event.getRayTraceResult();
        if (world.isRemote || hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            return;
        }
        BlockPos pos = hit.getBlockPos();
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() == ModBlocks.DECORATED_POT
                && (shooter(event.getEntity()) instanceof EntityPlayer || world.getGameRules().getBoolean("mobGriefing"))) {
            ((BlockDecoratedPot) state.getBlock()).shatter(world, pos, state);
        }
    }

    private static Entity shooter(Entity projectile) {
        return projectile instanceof EntityArrow ? ((EntityArrow) projectile).shootingEntity
                : projectile instanceof EntityThrowable ? ((EntityThrowable) projectile).getThrower()
                : projectile instanceof EntityFireball ? ((EntityFireball) projectile).shootingEntity : null;
    }

    /** The piglin comes from the Nether mod. Only the first victim of a charged creeper loses its head. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        Entity killer = event.getSource().getTrueSource();
        if (killer instanceof EntityCreeper && ((EntityCreeper) killer).ableToCauseSkullDrop() && PIGLIN.equals(EntityList.getKey(event.getEntity()))) {
            ((EntityCreeper) killer).incrementDroppedSkulls();
            Entity piglin = event.getEntity();
            event.getDrops().add(new EntityItem(piglin.world, piglin.posX, piglin.posY, piglin.posZ, new ItemStack(ModBlocks.PIGLIN_HEAD)));
        }
    }
}
