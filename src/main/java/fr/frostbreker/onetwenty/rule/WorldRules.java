package fr.frostbreker.onetwenty.rule;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.jukebox.BlockJukebox120;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.IWorldEventListener;
import net.minecraft.world.ServerWorldEventHandler;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.List;

/** The game rules that came in 1.19.3 and 1.19.4. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class WorldRules {
    public static final String BLOCK_DROP_DECAY = "blockExplosionDropDecay";
    public static final String MOB_DROP_DECAY = "mobExplosionDropDecay";
    /** On by default here: before 1.14 the TNT destroyed a part of the drops too. */
    public static final String TNT_DROP_DECAY = "tntExplosionDropDecay";
    public static final String SNOW_HEIGHT = "snowAccumulationHeight";
    public static final String WATER_SOURCES = "waterSourceConversion";
    public static final String LAVA_SOURCES = "lavaSourceConversion";
    public static final String GLOBAL_SOUNDS = "globalSoundEvents";
    public static final String VINES_SPREAD = "doVinesSpread";

    private WorldRules() {
    }

    @SubscribeEvent
    public static void onBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(new BlockVine120().setRegistryName("minecraft", "vine"));
        event.getRegistry().register(new BlockJukebox120().setRegistryName("minecraft", "jukebox"));
    }

    /** The fire knows the blocks of the game one by one. */
    public static void init() {
        if (Blocks.VINE instanceof BlockVine120) {
            Blocks.FIRE.setFireInfo(Blocks.VINE, 15, 100);
        }
    }

    /** A world keeps the values that it was saved with, and it gets the usual ones for the rules that it does not know. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLoad(WorldEvent.Load event) {
        World world = event.getWorld();
        if (world.isRemote) {
            return;
        }
        GameRules rules = world.getGameRules();
        for (String rule : new String[]{BLOCK_DROP_DECAY, MOB_DROP_DECAY, TNT_DROP_DECAY, WATER_SOURCES, GLOBAL_SOUNDS, VINES_SPREAD}) {
            add(rules, rule, "true", GameRules.ValueType.BOOLEAN_VALUE);
        }
        add(rules, LAVA_SOURCES, "false", GameRules.ValueType.BOOLEAN_VALUE);
        add(rules, SNOW_HEIGHT, "1", GameRules.ValueType.NUMERICAL_VALUE);
        if (world instanceof WorldServer) {
            replaceListener((WorldServer) world);
            world.addEventListener(new SnowRule.Listener());
        }
    }

    private static void add(GameRules rules, String name, String usual, GameRules.ValueType type) {
        rules.addGameRule(name, rules.hasRule(name) ? rules.getString(name) : usual, type);
    }

    /** Whether nothing speaks against it: only a rule that was switched off does. */
    public static boolean allows(World world, String rule) {
        return !world.getGameRules().hasRule(rule) || world.getGameRules().getBoolean(rule);
    }

    /** The listener that sends the sounds of the bosses to every player asks the rule first. */
    private static void replaceListener(WorldServer world) {
        List<IWorldEventListener> listeners = ObfuscationReflectionHelper.getPrivateValue(World.class, world, "field_73021_x");
        for (int i = 0; i < listeners.size(); i++) {
            if (listeners.get(i).getClass() == ServerWorldEventHandler.class) {
                listeners.set(i, new ServerWorldEventHandler(world.getMinecraftServer(), world) {
                    @Override
                    public void broadcastSound(int id, BlockPos pos, int data) {
                        if (allows(world, GLOBAL_SOUNDS)) {
                            super.broadcastSound(id, pos, data);
                        } else {
                            this.playEvent(null, id, pos, data);
                        }
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onSource(BlockEvent.CreateFluidSourceEvent event) {
        World world = event.getWorld();
        Material fluid = event.getState().getMaterial();
        if (fluid == Material.WATER && !allows(world, WATER_SOURCES)) {
            event.setResult(Event.Result.DENY);
        } else if (fluid == Material.LAVA && world.getGameRules().getBoolean(LAVA_SOURCES)) {
            event.setResult(Event.Result.ALLOW);
        }
    }
}
