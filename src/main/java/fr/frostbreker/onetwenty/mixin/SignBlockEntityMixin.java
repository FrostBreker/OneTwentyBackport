package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.sign.CavesAndCliffsSign;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.block.BlockState;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.UUID;

/** Keeps the back of the sign and its wax under the names that the game uses since 1.20. */
@Mixin(SignTileEntity.class)
public abstract class SignBlockEntityMixin extends TileEntity implements TwoSidedSign {
    @Unique
    private static final String onetwenty$BACK = "back_text";
    /** Where the versions of this mod before 2.1 kept the wax. */
    @Unique
    private static final String onetwenty$OLD_WAX = "onetwenty_waxed";

    @Shadow
    @Final
    private ITextComponent[] messages;
    @Shadow
    private DyeColor color;
    @Unique
    private final ITextComponent[] onetwenty$back = Signs.emptyLines();
    @Unique
    private DyeColor onetwenty$backColor = DyeColor.BLACK;
    @Unique
    private boolean onetwenty$backGlowing;
    @Unique
    private boolean onetwenty$waxed;
    @Unique
    @Nullable
    private UUID onetwenty$editor;

    private SignBlockEntityMixin(TileEntityType<?> type) {
        super(type);
    }

    @Shadow
    public abstract void setMessage(int line, ITextComponent text);

    @Inject(method = "save", at = @At("RETURN"))
    private void onetwenty$save(CompoundNBT tag, CallbackInfoReturnable<CompoundNBT> info) {
        CompoundNBT back = new CompoundNBT();
        ListNBT lines = new ListNBT();
        for (ITextComponent line : this.onetwenty$back) {
            lines.add(StringNBT.valueOf(ITextComponent.Serializer.toJson(line)));
        }
        back.put("messages", lines);
        back.putString("color", this.onetwenty$backColor.getName());
        back.putBoolean("has_glowing_text", this.onetwenty$backGlowing);
        tag.put(onetwenty$BACK, back);
        tag.putBoolean("is_waxed", this.onetwenty$waxed);
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void onetwenty$load(BlockState state, CompoundNBT tag, CallbackInfo info) {
        CompoundNBT back = tag.getCompound(onetwenty$BACK);
        ListNBT lines = back.getList("messages", 8);
        for (int i = 0; i < this.onetwenty$back.length; i++) {
            ITextComponent line = i < lines.size() ? ITextComponent.Serializer.fromJson(lines.getString(i)) : null;
            this.onetwenty$back[i] = line == null ? StringTextComponent.EMPTY : line;
        }
        this.onetwenty$backColor = DyeColor.byName(back.getString("color"), DyeColor.BLACK);
        this.onetwenty$backGlowing = back.getBoolean("has_glowing_text");
        this.onetwenty$waxed = tag.getBoolean("is_waxed") || tag.getCompound("ForgeData").getBoolean(onetwenty$OLD_WAX);
    }

    @Override
    public ITextComponent onetwenty$getLine(boolean front, int line) {
        ITextComponent text = front ? this.messages[line] : this.onetwenty$back[line];
        return text == null ? StringTextComponent.EMPTY : text;
    }

    @Override
    public void onetwenty$setLine(boolean front, int line, ITextComponent text) {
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
        return front ? CavesAndCliffsSign.isGlowing((SignTileEntity) (Object) this) : this.onetwenty$backGlowing;
    }

    @Override
    public void onetwenty$setGlowing(boolean front, boolean glowing) {
        if (front) {
            CavesAndCliffsSign.setGlowing((SignTileEntity) (Object) this, glowing);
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
        this.getTileData().remove(onetwenty$OLD_WAX);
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
