package fr.frostbreker.onetwenty.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

import javax.annotation.Nullable;

/** Damage done by /damage: of any kind, at any place and by any entity. */
public final class CommandDamage extends DamageSource {
    /** What makes a kind of damage special. */
    enum Trait {
        /** Armor does not help. */
        ARMOR,
        /** Effects and enchantments do not help. */
        EFFECTS,
        /** Players in creative mode are hurt too. */
        EVERYONE,
        FIRE, FALL, MAGIC, PROJECTILE, EXPLOSION,
        /** Wears the helmet. This version decides that by itself, like the two others without effect here: FALL and CALM. */
        HELMET,
        /** Does not anger the target. */
        CALM,
        /** Always depends on the difficulty, and not only when a monster is to blame. */
        DIFFICULTY
    }

    private final DamageKind kind;
    /** The entity that touches the target, and the one that is to blame. */
    @Nullable
    private final Entity direct;
    @Nullable
    private final Entity cause;
    @Nullable
    private final Vec3d place;

    CommandDamage(DamageKind kind, @Nullable Entity direct, @Nullable Entity cause, @Nullable Vec3d place) {
        super(kind.message);
        this.kind = kind;
        this.direct = direct;
        this.cause = cause;
        this.place = place;
        if (this.is(Trait.ARMOR)) {
            this.setDamageBypassesArmor();
        }
        if (this.is(Trait.EFFECTS)) {
            this.setDamageIsAbsolute();
        }
        if (this.is(Trait.EVERYONE)) {
            this.setDamageAllowedInCreativeMode();
        }
        if (this.is(Trait.FIRE)) {
            this.setFireDamage();
        }
        if (this.is(Trait.MAGIC)) {
            this.setMagicDamage();
        }
        if (this.is(Trait.PROJECTILE)) {
            this.setProjectile();
        }
        if (this.is(Trait.EXPLOSION)) {
            this.setExplosion();
        }
    }

    private boolean is(Trait trait) {
        return this.kind.traits.contains(trait);
    }

    @Nullable
    @Override
    public Entity getImmediateSource() {
        return this.direct;
    }

    @Nullable
    @Override
    public Entity getTrueSource() {
        return this.cause;
    }

    @Nullable
    @Override
    public Vec3d getDamageLocation() {
        return this.place != null ? this.place : this.direct != null ? this.direct.getPositionVector() : null;
    }

    @Override
    public boolean isDifficultyScaled() {
        return this.is(Trait.DIFFICULTY) || this.cause instanceof EntityLivingBase && !(this.cause instanceof EntityPlayer);
    }

    @Override
    public boolean isCreativePlayer() {
        return this.cause instanceof EntityPlayer && ((EntityPlayer) this.cause).capabilities.isCreativeMode;
    }

    @Override
    public ITextComponent getDeathMessage(EntityLivingBase victim) {
        String key = "death.attack." + this.damageType;
        if (this.damageType.equals("badRespawnPoint")) {
            return new TextComponentTranslation(key + ".message", victim.getDisplayName(), new TextComponentTranslation(key + ".link"));
        }
        if (this.cause == null) {
            return super.getDeathMessage(victim);
        }
        ItemStack held = this.cause instanceof EntityLivingBase ? ((EntityLivingBase) this.cause).getHeldItemMainhand() : ItemStack.EMPTY;
        if (!held.isEmpty() && held.hasDisplayName()) {
            return new TextComponentTranslation(key + ".item", victim.getDisplayName(), this.cause.getDisplayName(), held.getTextComponent());
        }
        return new TextComponentTranslation(key, victim.getDisplayName(), this.cause.getDisplayName());
    }
}
