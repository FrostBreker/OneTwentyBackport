package fr.frostbreker.onetwenty.sign;

import fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Knows the hanging signs of every mod by their names, which are the ones of the later versions. */
public final class HangingSigns {
    private static final String CEILING = "_hanging_sign";
    private static final String WALL = "_wall_hanging_sign";
    /** How the signs of other mods tell whether their chains meet. */
    private static final Map<Class<?>, Optional<Method>> ATTACHED = new HashMap<>();

    private HangingSigns() {
    }

    private static String path(Block block) {
        return block == null || block.getRegistryName() == null ? "" : block.getRegistryName().getPath();
    }

    public static boolean isHanging(Block block) {
        return path(block).endsWith(CEILING);
    }

    public static boolean isWall(Block block) {
        return path(block).endsWith(WALL);
    }

    public static boolean isItem(ItemStack stack) {
        Item item = stack.getItem();
        return item instanceof ItemBlock && isHanging(((ItemBlock) item).getBlock()) || item.getRegistryName() != null && item.getRegistryName().getPath().endsWith(CEILING);
    }

    /** The picture of a hanging sign, which every mod keeps in the same place. */
    public static ResourceLocation texture(Block block, String directory) {
        String wood = path(block).replace(WALL, "").replace(CEILING, "");
        return new ResourceLocation(block.getRegistryName().getNamespace(), "textures/" + directory + "/" + wood + ".png");
    }

    /** Whether both chains go to one point. */
    public static boolean isAttached(TileEntitySign sign) {
        if (sign instanceof TileEntityHangingSign) {
            return ((TileEntityHangingSign) sign).isAttached();
        }
        Optional<Method> method = ATTACHED.computeIfAbsent(sign.getClass(), type -> {
            try {
                return Optional.of(type.getMethod("isAttached"));
            } catch (NoSuchMethodException e) {
                return Optional.empty();
            }
        });
        try {
            return method.isPresent() && Boolean.TRUE.equals(method.get().invoke(sign));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
