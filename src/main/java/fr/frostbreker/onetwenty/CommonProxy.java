package fr.frostbreker.onetwenty;

import fr.frostbreker.onetwenty.entity.EntitySniffer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** What only a client does. A dedicated server runs these empty methods. */
public class CommonProxy {
    public void init() {
    }

    public void postInit() {
    }

    /** A sniffer begins to dig. */
    public void playDiggingSound(EntitySniffer sniffer) {
    }

    /** A pot received an item. */
    public void spawnPotDust(World world, BlockPos pos) {
    }

    /** The sides of a sign arrived. With {@code edit} the player may type on one of them. */
    public void onSignSides(BlockPos pos, NBTTagCompound sides, boolean edit, boolean front) {
    }
}
