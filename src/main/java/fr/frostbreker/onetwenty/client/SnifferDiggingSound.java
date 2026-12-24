package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;

/** The sound of a digging sniffer. It follows the animal and stops with the dig. */
public class SnifferDiggingSound extends AbstractTickableSoundInstance {
    private final SnifferEntity sniffer;

    private SnifferDiggingSound(SnifferEntity sniffer) {
        super(ModSounds.SNIFFER_DIGGING.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.sniffer = sniffer;
        this.followSniffer();
    }

    public static void play(SnifferEntity sniffer) {
        Minecraft.getInstance().getSoundManager().play(new SnifferDiggingSound(sniffer));
    }

    @Override
    public boolean canPlaySound() {
        return !this.sniffer.isSilent();
    }

    @Override
    public void tick() {
        if (this.sniffer.isAlive() && this.sniffer.canPlayDiggingSound()) {
            this.followSniffer();
        } else {
            this.stop();
        }
    }

    private void followSniffer() {
        this.x = this.sniffer.getX();
        this.y = this.sniffer.getY();
        this.z = this.sniffer.getZ();
    }
}
