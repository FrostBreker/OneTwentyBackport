package fr.frostbreker.onetwenty.mixin;

import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(Parrot.class)
public interface ParrotAccessor {
    @Accessor("TAME_FOOD")
    static Set<Item> onetwenty$getTameFood() {
        throw new AssertionError();
    }
}
