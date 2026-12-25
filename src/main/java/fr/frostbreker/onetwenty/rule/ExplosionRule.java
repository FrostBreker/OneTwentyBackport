package fr.frostbreker.onetwenty.rule;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** The game rules decide whether an explosion destroys a part of the drops. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ExplosionRule {
    /** The blocks that an explosion of this tick breaks without losing a drop. */
    private static final Map<World, Set<BlockPos>> KEPT = new WeakHashMap<>();

    private ExplosionRule() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onExplosion(ExplosionEvent.Detonate event) {
        World world = event.getWorld();
        if (world.isRemote) {
            return;
        }
        Entity source = ObfuscationReflectionHelper.getPrivateValue(Explosion.class, event.getExplosion(), "field_77283_e");
        String rule = source instanceof EntityTNTPrimed || source instanceof EntityMinecartTNT ? WorldRules.TNT_DROP_DECAY
                : source instanceof EntityLiving || source instanceof IProjectile || source instanceof EntityFireball ? WorldRules.MOB_DROP_DECAY : WorldRules.BLOCK_DROP_DECAY;
        Set<BlockPos> kept = KEPT.computeIfAbsent(world, w -> new HashSet<>());
        if (WorldRules.allows(world, rule)) {
            kept.removeAll(event.getAffectedBlocks());
        } else {
            kept.addAll(event.getAffectedBlocks());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDrops(BlockEvent.HarvestDropsEvent event) {
        Set<BlockPos> kept = event.getHarvester() == null ? KEPT.get(event.getWorld()) : null;
        if (kept != null && kept.remove(event.getPos())) {
            event.setDropChance(1.0F);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            KEPT.remove(event.world);
        }
    }
}
