package fr.frostbreker.onetwenty.rule;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IWorldEventListener;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** How high the snow of a snowfall piles up. The game lays the first layer itself, so it is taken away again when the rule wants none. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class SnowRule {
    private static final int LAYERS = 8;
    /** The game asks one place in one chunk out of so many per tick. */
    private static final int CHANCE = 16;
    @Nullable
    private static World snowing;
    private static final List<BlockPos> LAID = new ArrayList<>();

    private SnowRule() {
    }

    private static int height(World world) {
        return world.getGameRules().hasRule(WorldRules.SNOW_HEIGHT) ? Math.min(LAYERS, world.getGameRules().getInt(WorldRules.SNOW_HEIGHT)) : 1;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (!(world instanceof WorldServer)) {
            return;
        }
        if (event.phase == TickEvent.Phase.START) {
            snowing = world.isRaining() && height(world) <= 0 ? world : null;
            LAID.clear();
            return;
        }
        snowing = null;
        for (BlockPos pos : LAID) {
            if (world.getBlockState(pos).getBlock() == Blocks.SNOW_LAYER && world.getEntitiesWithinAABB(EntitySnowman.class, new AxisAlignedBB(pos).grow(1.5D)).isEmpty()) {
                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
            }
        }
        LAID.clear();
        if (world.isRaining() && height(world) > 1) {
            pileUp((WorldServer) world);
        }
    }

    private static void pileUp(WorldServer world) {
        List<Chunk> chunks = new ArrayList<>();
        for (Iterator<Chunk> all = world.getPersistentChunkIterable(world.getPlayerChunkMap().getChunkIterator()); all.hasNext(); ) {
            Chunk chunk = all.next();
            if (world.rand.nextInt(CHANCE) == 0 && world.provider.canDoRainSnowIce(chunk)) {
                chunks.add(chunk);
            }
        }
        for (Chunk chunk : chunks) {
            pileUp(world, chunk);
        }
    }

    /** Adds a layer at a random place of the chunk, up to the height of the rule. */
    public static void pileUp(WorldServer world, Chunk chunk) {
        BlockPos pos = world.getPrecipitationHeight(new BlockPos((chunk.x << 4) + world.rand.nextInt(16), 0, (chunk.z << 4) + world.rand.nextInt(16)));
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock() != Blocks.SNOW_LAYER || world.getLightFor(EnumSkyBlock.BLOCK, pos) >= 10
                || world.getBiomeProvider().getTemperatureAtHeight(world.getBiome(pos).getTemperature(pos), pos.getY()) >= 0.15F) {
            return;
        }
        int layers = state.getValue(BlockSnow.LAYERS);
        if (layers < height(world)) {
            IBlockState higher = state.withProperty(BlockSnow.LAYERS, layers + 1);
            liftEntities(world, pos, state, higher);
            world.setBlockState(pos, higher);
        }
    }

    private static void liftEntities(World world, BlockPos pos, IBlockState low, IBlockState high) {
        AxisAlignedBB before = low.getCollisionBoundingBox(world, pos);
        AxisAlignedBB after = high.getCollisionBoundingBox(world, pos);
        if (after == null) {
            return;
        }
        double floor = before == null ? 0.0D : before.maxY;
        for (Entity entity : world.getEntitiesWithinAABBExcludingEntity(null, after.offset(pos))) {
            entity.setPositionAndUpdate(entity.posX, entity.posY + Math.max(0.0D, after.maxY - floor), entity.posZ);
        }
    }

    /** Sees the snow that the weather lays. */
    static final class Listener implements IWorldEventListener {
        @Override
        public void notifyBlockUpdate(World world, BlockPos pos, IBlockState oldState, IBlockState newState, int flags) {
            if (world == snowing && newState.getBlock() == Blocks.SNOW_LAYER && oldState.getBlock() != Blocks.SNOW_LAYER && newState.getValue(BlockSnow.LAYERS) == 1
                    && world.getHeight(pos).getY() <= pos.getY() + 1) {
                LAID.add(pos.toImmutable());
            }
        }

        @Override
        public void notifyLightSet(BlockPos pos) {
        }

        @Override
        public void markBlockRangeForRenderUpdate(int x1, int y1, int z1, int x2, int y2, int z2) {
        }

        @Override
        public void playSoundToAllNearExcept(@Nullable EntityPlayer player, SoundEvent sound, SoundCategory category, double x, double y, double z, float volume, float pitch) {
        }

        @Override
        public void playRecord(SoundEvent sound, BlockPos pos) {
        }

        @Override
        public void spawnParticle(int id, boolean ignoreRange, double x, double y, double z, double speedX, double speedY, double speedZ, int... parameters) {
        }

        @Override
        public void spawnParticle(int id, boolean ignoreRange, boolean minimum, double x, double y, double z, double speedX, double speedY, double speedZ, int... parameters) {
        }

        @Override
        public void onEntityAdded(Entity entity) {
        }

        @Override
        public void onEntityRemoved(Entity entity) {
        }

        @Override
        public void broadcastSound(int id, BlockPos pos, int data) {
        }

        @Override
        public void playEvent(EntityPlayer player, int type, BlockPos pos, int data) {
        }

        @Override
        public void sendBlockBreakProgress(int breaker, BlockPos pos, int progress) {
        }
    }
}
