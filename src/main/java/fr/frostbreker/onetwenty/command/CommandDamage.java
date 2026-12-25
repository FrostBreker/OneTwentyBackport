package fr.frostbreker.onetwenty.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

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
    private final Vector3d place;

    CommandDamage(DamageKind kind, @Nullable Entity direct, @Nullable Entity cause, @Nullable Vector3d place) {
        super(kind.message);
        this.kind = kind;
        this.direct = direct;
        this.cause = cause;
        this.place = place;
        if (this.is(Trait.ARMOR)) {
            this.bypassArmor();
        }
        if (this.is(Trait.EFFECTS)) {
            this.bypassMagic();
        }
        if (this.is(Trait.EVERYONE)) {
            this.bypassInvul();
        }
        if (this.is(Trait.FIRE)) {
            this.setIsFire();
        }
        if (this.is(Trait.MAGIC)) {
            this.setMagic();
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
    public Entity getDirectEntity() {
        return this.direct;
    }

    @Nullable
    @Override
    public Entity getEntity() {
        return this.cause;
    }

    @Nullable
    @Override
    public Vector3d getSourcePosition() {
        return this.place != null ? this.place : this.direct != null ? this.direct.position() : null;
    }

    @Override
    public boolean scalesWithDifficulty() {
        return this.is(Trait.DIFFICULTY) || this.cause instanceof LivingEntity && !(this.cause instanceof PlayerEntity);
    }

    @Override
    public boolean isCreativePlayer() {
        return this.cause instanceof PlayerEntity && ((PlayerEntity) this.cause).abilities.instabuild;
    }

    @Override
    public ITextComponent getLocalizedDeathMessage(LivingEntity victim) {
        String key = "death.attack." + this.msgId;
        if (this.msgId.equals("badRespawnPoint")) {
            return new TranslationTextComponent(key + ".message", victim.getDisplayName(), new TranslationTextComponent(key + ".link"));
        }
        if (this.cause == null) {
            return super.getLocalizedDeathMessage(victim);
        }
        ItemStack held = this.cause instanceof LivingEntity ? ((LivingEntity) this.cause).getMainHandItem() : ItemStack.EMPTY;
        if (!held.isEmpty() && held.hasCustomHoverName()) {
            return new TranslationTextComponent(key + ".item", victim.getDisplayName(), this.cause.getDisplayName(), held.getDisplayName());
        }
        return new TranslationTextComponent(key, victim.getDisplayName(), this.cause.getDisplayName());
    }
}
