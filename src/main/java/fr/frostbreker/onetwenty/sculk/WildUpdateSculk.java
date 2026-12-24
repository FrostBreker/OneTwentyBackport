package fr.frostbreker.onetwenty.sculk;

import fr.frostbreker.frostbackport.gameevent.GameEventDispatcher;
import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.ModList;

import javax.annotation.Nullable;
import java.lang.reflect.Method;

/** The sculk of the Wild Update mod, which this mod can do without. */
public final class WildUpdateSculk {
    static final String MOD_ID = "wildupdate";
    @Nullable
    private static final Method POST = find("post", ServerWorld.class, WildGameEvent.class, BlockPos.class, Entity.class, BlockState.class);
    @Nullable
    private static final Method CLICK = find("onSensorClick", ServerWorld.class, BlockPos.class, Entity.class);

    private WildUpdateSculk() {
    }

    @Nullable
    private static Method find(String name, Class<?>... parameters) {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return null;
        }
        try {
            return Class.forName("fr.frostbreker.wildupdate.sculk.Vibrations").getMethod(name, parameters);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static boolean call(@Nullable Method method, Object... arguments) {
        if (method == null) {
            return false;
        }
        try {
            method.invoke(null, arguments);
            return true;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("The sculk of the Wild Update mod failed", e);
        }
    }

    /** Something happened that the sensors and the wardens can hear. */
    public static void post(ServerWorld world, WildGameEvent event, BlockPos pos, @Nullable Entity cause, @Nullable BlockState state) {
        if (!call(POST, world, event, pos, cause, state)) {
            GameEventDispatcher.post(world, event, pos, cause, state);
        }
    }

    /** A sensor clicks: the wardens hear it, and the shriekers answer to a player. */
    public static void click(ServerWorld world, BlockPos pos, @Nullable Entity cause) {
        call(CLICK, world, pos, cause);
    }
}
