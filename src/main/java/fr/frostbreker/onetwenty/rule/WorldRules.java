package fr.frostbreker.onetwenty.rule;

import fr.frostbreker.onetwenty.mixin.BooleanRuleInvoker;
import fr.frostbreker.onetwenty.mixin.IntegerRuleInvoker;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.IntegerValue;
import net.minecraft.world.level.GameRules.Key;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import javax.annotation.Nullable;

/** The game rules that came in 1.19.3 and 1.19.4. */
@Mod.EventBusSubscriber(modid = Reference.MODID)
public final class WorldRules {
    public static final Key<BooleanValue> BLOCK_DROP_DECAY = rule("blockExplosionDropDecay", Category.DROPS, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> MOB_DROP_DECAY = rule("mobExplosionDropDecay", Category.DROPS, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> TNT_DROP_DECAY = rule("tntExplosionDropDecay", Category.DROPS, BooleanRuleInvoker.create(false));
    public static final Key<IntegerValue> SNOW_HEIGHT = rule("snowAccumulationHeight", Category.UPDATES, IntegerRuleInvoker.create(1));
    public static final Key<BooleanValue> WATER_SOURCES = rule("waterSourceConversion", Category.UPDATES, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> LAVA_SOURCES = rule("lavaSourceConversion", Category.UPDATES, BooleanRuleInvoker.create(false));
    public static final Key<BooleanValue> GLOBAL_SOUNDS = rule("globalSoundEvents", Category.MISC, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> VINES_SPREAD = rule("doVinesSpread", Category.UPDATES, BooleanRuleInvoker.create(true));
    public static final Key<IntegerValue> BLOCK_LIMIT = rule("commandModificationBlockLimit", Category.MISC, IntegerRuleInvoker.create(32768));

    private WorldRules() {
    }

    private static <T extends GameRules.Value<T>> Key<T> rule(String name, Category category, GameRules.Type<T> type) {
        return GameRules.register(name, category, type);
    }

    /** Loads the class: the rules must exist before a world does. */
    public static void register() {
    }

    /** The most blocks that one command may change. */
    public static int blockLimit(int usual) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? usual : server.getGameRules().getInt(BLOCK_LIMIT);
    }

    /** Whether the blocks of an explosion lose a part of their drops. A rule that was not touched leaves the choice to the explosion. */
    public static boolean losesDrops(Level level, @Nullable Entity source, boolean usual) {
        if (level.isClientSide) {
            return usual;
        }
        if (source instanceof PrimedTnt || source instanceof MinecartTNT) {
            return level.getGameRules().getBoolean(TNT_DROP_DECAY) || usual;
        }
        return usual && level.getGameRules().getBoolean(source instanceof Mob || source instanceof Projectile ? MOB_DROP_DECAY : BLOCK_DROP_DECAY);
    }

    /** Adds a layer of snow during a snowfall, up to the height of the rule. Tells whether the game may lay a first one. */
    public static boolean snow(ServerLevel level, Biome biome, BlockPos pos) {
        int height = Math.min(8, level.getGameRules().getInt(SNOW_HEIGHT));
        if (height <= 0) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.SNOW)) {
            return biome.shouldSnow(level, pos);
        }
        int layers = state.getValue(SnowLayerBlock.LAYERS);
        if (layers < height && !biome.warmEnoughToRain(pos) && level.getBrightness(LightLayer.BLOCK, pos) < 10) {
            BlockState higher = state.setValue(SnowLayerBlock.LAYERS, layers + 1);
            Block.pushEntitiesUp(state, higher, level, pos);
            level.setBlockAndUpdate(pos, higher);
        }
        return false;
    }

    @SubscribeEvent
    public static void onSource(BlockEvent.CreateFluidSourceEvent event) {
        if (!(event.getWorld() instanceof ServerLevel)) {
            return;
        }
        GameRules rules = ((ServerLevel) event.getWorld()).getGameRules();
        if (event.getState().getFluidState().is(FluidTags.WATER) && !rules.getBoolean(WATER_SOURCES)) {
            event.setResult(Event.Result.DENY);
        } else if (event.getState().getFluidState().is(FluidTags.LAVA) && rules.getBoolean(LAVA_SOURCES)) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}
