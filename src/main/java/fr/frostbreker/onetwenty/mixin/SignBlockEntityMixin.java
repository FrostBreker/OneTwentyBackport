package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.UUID;

/** Keeps the back of the sign and its wax under the names that the game uses since 1.20. */
@Mixin(SignBlockEntity.class)
public abstract class SignBlockEntityMixin extends BlockEntity implements TwoSidedSign {
    @Unique
    private static final String onetwenty$BACK = "back_text";
    /** Where the versions of this mod before 2.1 kept the wax. */
    @Unique
    private static final String onetwenty$OLD_WAX = "onetwenty_waxed";

    @Shadow
    @Final
    private Component[] messages;
    @Shadow
    private DyeColor color;
    @Shadow
    private boolean hasGlowingText;
    @Unique
    private final Component[] onetwenty$back = Signs.emptyLines();
    @Unique
    private DyeColor onetwenty$backColor = DyeColor.BLACK;
    @Unique
    private boolean onetwenty$backGlowing;
    @Unique
    private boolean onetwenty$waxed;
    @Unique
    @Nullable
    private UUID onetwenty$editor;

    private SignBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Shadow
    public abstract void setMessage(int line, Component text);

    @Inject(method = "saveAdditional", at = @At("RETURN"))
    private void onetwenty$save(CompoundTag tag, CallbackInfo info) {
        CompoundTag back = new CompoundTag();
        ListTag lines = new ListTag();
        for (Component line : this.onetwenty$back) {
            lines.add(StringTag.valueOf(Component.Serializer.toJson(line)));
        }
        back.put("messages", lines);
        back.putString("color", this.onetwenty$backColor.getName());
        back.putBoolean("has_glowing_text", this.onetwenty$backGlowing);
        tag.put(onetwenty$BACK, back);
        tag.putBoolean("is_waxed", this.onetwenty$waxed);
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void onetwenty$load(CompoundTag tag, CallbackInfo info) {
        CompoundTag back = tag.getCompound(onetwenty$BACK);
        ListTag lines = back.getList("messages", 8);
        for (int i = 0; i < this.onetwenty$back.length; i++) {
            Component line = i < lines.size() ? Component.Serializer.fromJson(lines.getString(i)) : null;
            this.onetwenty$back[i] = line == null ? CommonComponents.EMPTY : line;
        }
        this.onetwenty$backColor = DyeColor.byName(back.getString("color"), DyeColor.BLACK);
        this.onetwenty$backGlowing = back.getBoolean("has_glowing_text");
        this.onetwenty$waxed = tag.getBoolean("is_waxed") || tag.getCompound("ForgeData").getBoolean(onetwenty$OLD_WAX);
    }

    @Override
    public Component onetwenty$getLine(boolean front, int line) {
        Component text = front ? this.messages[line] : this.onetwenty$back[line];
        return text == null ? CommonComponents.EMPTY : text;
    }

    @Override
    public void onetwenty$setLine(boolean front, int line, Component text) {
        if (front) {
            this.setMessage(line, text);
        } else {
            this.onetwenty$back[line] = text;
        }
    }

    @Override
    public DyeColor onetwenty$getColor(boolean front) {
        return front ? this.color : this.onetwenty$backColor;
    }

    @Override
    public void onetwenty$setColor(boolean front, DyeColor color) {
        if (front) {
            this.color = color;
        } else {
            this.onetwenty$backColor = color;
        }
    }

    @Override
    public boolean onetwenty$isGlowing(boolean front) {
        return front ? this.hasGlowingText : this.onetwenty$backGlowing;
    }

    @Override
    public void onetwenty$setGlowing(boolean front, boolean glowing) {
        if (front) {
            this.hasGlowingText = glowing;
        } else {
            this.onetwenty$backGlowing = glowing;
        }
    }

    @Override
    public boolean onetwenty$isWaxed() {
        return this.onetwenty$waxed;
    }

    @Override
    public void onetwenty$setWaxed(boolean waxed) {
        this.onetwenty$waxed = waxed;
        this.getPersistentData().remove(onetwenty$OLD_WAX);
    }

    @Nullable
    @Override
    public UUID onetwenty$getEditor() {
        return this.onetwenty$editor;
    }

    @Override
    public void onetwenty$setEditor(@Nullable UUID player) {
        this.onetwenty$editor = player;
    }
}
