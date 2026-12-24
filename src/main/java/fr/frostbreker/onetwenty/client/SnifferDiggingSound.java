package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.entity.EntitySniffer;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The sound of a digging sniffer. It follows the animal and stops with the dig. */
@SideOnly(Side.CLIENT)
public class SnifferDiggingSound extends MovingSound {
    private final EntitySniffer sniffer;

    SnifferDiggingSound(EntitySniffer sniffer) {
        super(ModSounds.SNIFFER_DIGGING, SoundCategory.NEUTRAL);
        this.sniffer = sniffer;
        this.followSniffer();
    }

    @Override
    public void update() {
        if (this.sniffer.isEntityAlive() && this.sniffer.canPlayDiggingSound()) {
            this.followSniffer();
        } else {
            this.donePlaying = true;
        }
    }

    private void followSniffer() {
        this.xPosF = (float) this.sniffer.posX;
        this.yPosF = (float) this.sniffer.posY;
        this.zPosF = (float) this.sniffer.posZ;
    }
}
