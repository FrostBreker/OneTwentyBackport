package fr.frostbreker.onetwenty.command;

import fr.frostbreker.onetwenty.command.CommandDamage.Trait;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** The kinds of damage of 1.20, by the name they have in /damage: the older versions have no registry of them. */
public final class DamageKind {
    private static final Map<ResourceLocation, DamageKind> ALL = new LinkedHashMap<>();
    public static final DamageKind GENERIC = add("generic", "generic", Trait.ARMOR);

    static {
        add("in_fire", "inFire", Trait.FIRE);
        add("lightning_bolt", "lightningBolt");
        add("on_fire", "onFire", Trait.FIRE, Trait.ARMOR);
        add("lava", "lava", Trait.FIRE);
        add("hot_floor", "hotFloor", Trait.FIRE);
        add("in_wall", "inWall", Trait.ARMOR);
        add("cramming", "cramming", Trait.ARMOR);
        add("drown", "drown", Trait.ARMOR);
        add("starve", "starve", Trait.ARMOR, Trait.EFFECTS);
        add("cactus", "cactus");
        add("fall", "fall", Trait.ARMOR, Trait.FALL);
        add("fly_into_wall", "flyIntoWall", Trait.ARMOR);
        add("out_of_world", "outOfWorld", Trait.ARMOR, Trait.EVERYONE);
        add("magic", "magic", Trait.ARMOR, Trait.MAGIC);
        add("wither", "wither", Trait.ARMOR);
        add("dragon_breath", "dragonBreath", Trait.ARMOR);
        add("dry_out", "dryout");
        add("sweet_berry_bush", "sweetBerryBush");
        add("freeze", "freeze", Trait.ARMOR);
        add("stalagmite", "stalagmite", Trait.ARMOR, Trait.FALL);
        add("falling_block", "fallingBlock", Trait.HELMET);
        add("falling_anvil", "anvil", Trait.HELMET);
        add("falling_stalactite", "fallingStalactite", Trait.HELMET);
        add("sting", "sting");
        add("mob_attack", "mob");
        add("mob_attack_no_aggro", "mob", Trait.CALM);
        add("player_attack", "player");
        add("arrow", "arrow", Trait.PROJECTILE);
        add("trident", "trident", Trait.PROJECTILE);
        add("mob_projectile", "mob", Trait.PROJECTILE);
        add("fireworks", "fireworks", Trait.EXPLOSION);
        add("fireball", "fireball", Trait.FIRE, Trait.PROJECTILE);
        add("unattributed_fireball", "onFire", Trait.FIRE, Trait.PROJECTILE);
        add("wither_skull", "witherSkull", Trait.PROJECTILE);
        add("thrown", "thrown", Trait.PROJECTILE);
        add("indirect_magic", "indirectMagic", Trait.ARMOR, Trait.MAGIC);
        add("thorns", "thorns", Trait.MAGIC);
        add("explosion", "explosion", Trait.EXPLOSION, Trait.DIFFICULTY);
        add("player_explosion", "explosion.player", Trait.EXPLOSION, Trait.DIFFICULTY);
        add("sonic_boom", "sonic_boom", Trait.ARMOR, Trait.MAGIC);
        add("bad_respawn_point", "badRespawnPoint", Trait.EXPLOSION, Trait.DIFFICULTY);
        add("outside_border", "outsideBorder", Trait.ARMOR);
        add("generic_kill", "genericKill", Trait.ARMOR, Trait.EVERYONE);
    }

    /** The name of the damage in the messages of death. */
    final String message;
    final Set<Trait> traits;

    private DamageKind(String message, Set<Trait> traits) {
        this.message = message;
        this.traits = traits;
    }

    private static DamageKind add(String name, String message, Trait... traits) {
        Set<Trait> set = EnumSet.noneOf(Trait.class);
        for (Trait trait : traits) {
            set.add(trait);
        }
        DamageKind kind = new DamageKind(message, set);
        ALL.put(new ResourceLocation(name), kind);
        return kind;
    }

    @Nullable
    public static DamageKind get(ResourceLocation name) {
        return ALL.get(name);
    }

    public static Collection<ResourceLocation> names() {
        return ALL.keySet();
    }
}
