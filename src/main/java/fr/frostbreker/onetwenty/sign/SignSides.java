package fr.frostbreker.onetwenty.sign;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * What a sign has since 1.20: a text on its back, a color and a glow for each side, and wax. Every sign of the game and
 * of other mods gets it. The front text stays where it always was, in the sign itself.
 */
public final class SignSides implements ICapabilitySerializable<NBTTagCompound> {
    /** The Caves and Cliffs mod keeps the glow of the front here, and the game sends it with the front text. */
    private static final String FRONT_GLOWING = "cavesandcliffs:glowing";

    @CapabilityInject(SignSides.class)
    private static Capability<SignSides> capability;

    private final TileEntitySign sign;
    private final ITextComponent[] back = {new TextComponentString(""), new TextComponentString(""), new TextComponentString(""), new TextComponentString("")};
    private final EnumDyeColor[] colors = {EnumDyeColor.BLACK, EnumDyeColor.BLACK};
    private boolean backGlowing;
    private boolean waxed;
    @Nullable
    private UUID editor;

    SignSides(TileEntitySign sign) {
        this.sign = sign;
    }

    public static void register() {
        CapabilityManager.INSTANCE.register(SignSides.class, new Capability.IStorage<SignSides>() {
            @Override
            public NBTTagCompound writeNBT(Capability<SignSides> capability, SignSides sides, EnumFacing side) {
                return sides.serializeNBT();
            }

            @Override
            public void readNBT(Capability<SignSides> capability, SignSides sides, EnumFacing side, net.minecraft.nbt.NBTBase tag) {
                sides.deserializeNBT((NBTTagCompound) tag);
            }
        }, () -> new SignSides(new TileEntitySign()));
    }

    @Nullable
    public static SignSides of(TileEntitySign sign) {
        return sign.getCapability(capability, null);
    }

    private static int index(boolean front) {
        return front ? 0 : 1;
    }

    public ITextComponent[] getText(boolean front) {
        return front ? this.sign.signText : this.back;
    }

    public EnumDyeColor getColor(boolean front) {
        return this.colors[index(front)];
    }

    public void setColor(boolean front, EnumDyeColor color) {
        this.colors[index(front)] = color;
    }

    public boolean isGlowing(boolean front) {
        return front ? this.sign.getTileData().getBoolean(FRONT_GLOWING) : this.backGlowing;
    }

    public void setGlowing(boolean front, boolean glow) {
        if (front) {
            this.sign.getTileData().setBoolean(FRONT_GLOWING, glow);
        } else {
            this.backGlowing = glow;
        }
    }

    public boolean isWaxed() {
        return this.waxed;
    }

    public void setWaxed(boolean waxed) {
        this.waxed = waxed;
    }

    public void setEditor(@Nullable EntityPlayer player) {
        this.editor = player == null ? null : player.getUniqueID();
    }

    public boolean isEditor(EntityPlayer player) {
        return player.getUniqueID().equals(this.editor);
    }

    /** @return whether somebody else types on the sign and is still near it */
    boolean isEditedByOther(EntityPlayer player) {
        if (this.editor == null || this.isEditor(player)) {
            return false;
        }
        EntityPlayer other = player.world.getPlayerEntityByUUID(this.editor);
        return other != null && other.getDistanceSq(this.sign.getPos()) <= 64.0D;
    }

    public boolean hasText(boolean front) {
        for (ITextComponent line : this.getText(front)) {
            if (line != null && !line.getUnformattedText().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Only plain text can be typed again. */
    boolean isEditable(boolean front) {
        for (ITextComponent line : this.getText(front)) {
            if (line != null && !(line instanceof TextComponentString)) {
                return false;
            }
        }
        return true;
    }

    boolean hasCommand(boolean front) {
        for (ITextComponent line : this.getText(front)) {
            ClickEvent click = line == null ? null : line.getStyle().getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND) {
                return true;
            }
        }
        return false;
    }

    /** @return whether the sign is one that the game could have placed: then nobody has to hear about it */
    boolean isPlain() {
        return !this.waxed && !this.hasText(false) && !this.backGlowing
                && this.colors[0] == EnumDyeColor.BLACK && this.colors[1] == EnumDyeColor.BLACK;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        if (this.isPlain()) {
            return tag;
        }
        for (int i = 0; i < this.back.length; i++) {
            tag.setString("Back" + (i + 1), ITextComponent.Serializer.componentToJson(this.back[i]));
        }
        tag.setString("Color", this.colors[0].getName());
        tag.setString("BackColor", this.colors[1].getName());
        tag.setBoolean("BackGlowing", this.backGlowing);
        tag.setBoolean("Waxed", this.waxed);
        return tag;
    }

    @Override
    public void deserializeNBT(NBTTagCompound tag) {
        for (int i = 0; i < this.back.length; i++) {
            String key = "Back" + (i + 1);
            ITextComponent line = tag.hasKey(key) ? ITextComponent.Serializer.jsonToComponent(tag.getString(key)) : null;
            this.back[i] = line == null ? new TextComponentString("") : line;
        }
        this.colors[0] = color(tag.getString("Color"));
        this.colors[1] = color(tag.getString("BackColor"));
        this.backGlowing = tag.getBoolean("BackGlowing");
        this.waxed = tag.getBoolean("Waxed");
    }

    private static EnumDyeColor color(String name) {
        for (EnumDyeColor color : EnumDyeColor.values()) {
            if (color.getName().equals(name)) {
                return color;
            }
        }
        return EnumDyeColor.BLACK;
    }

    @Override
    public boolean hasCapability(Capability<?> wanted, @Nullable EnumFacing side) {
        return wanted == capability;
    }

    @Nullable
    @Override
    public <T> T getCapability(Capability<T> wanted, @Nullable EnumFacing side) {
        return wanted == capability ? capability.cast(this) : null;
    }
}
