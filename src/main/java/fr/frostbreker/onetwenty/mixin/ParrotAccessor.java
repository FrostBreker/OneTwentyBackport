package fr.frostbreker.onetwenty.mixin;

import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(ParrotEntity.class)
public interface ParrotAccessor {
    @Accessor("TAME_FOOD")
    static Set<Item> onetwenty$getTameFood() {
        throw new AssertionError();
    }
}
