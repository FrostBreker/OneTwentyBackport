package fr.frostbreker.onetwenty.sign;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;

import javax.annotation.Nullable;
import java.util.UUID;

/** What every sign has since 1.20: a text, a color and a glow on each side, and wax. A mixin adds it to the signs of the game. */
public interface TwoSidedSign {
    Component onetwenty$getLine(boolean front, int line);

    void onetwenty$setLine(boolean front, int line, Component text);

    DyeColor onetwenty$getColor(boolean front);

    void onetwenty$setColor(boolean front, DyeColor color);

    boolean onetwenty$isGlowing(boolean front);

    void onetwenty$setGlowing(boolean front, boolean glowing);

    boolean onetwenty$isWaxed();

    void onetwenty$setWaxed(boolean waxed);

    /** The player who types on the sign now. */
    @Nullable
    UUID onetwenty$getEditor();

    void onetwenty$setEditor(@Nullable UUID player);
}
