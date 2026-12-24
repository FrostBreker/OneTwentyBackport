package fr.frostbreker.onetwenty.item;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** A template for the smithing table. The tooltip tells what it does. */
public class ItemSmithingTemplate extends ItemSimple120 {
    private final String upgradeKey;
    private final String type;

    /**
     * @param upgradeKey the translation key of what the template makes
     * @param type       armor_trim or netherite_upgrade
     */
    public ItemSmithingTemplate(String name, String upgradeKey, String type) {
        super(name);
        this.upgradeKey = upgradeKey;
        this.type = type;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        String key = "item.onetwenty.smithing_template.";
        tooltip.add(TextFormatting.GRAY + I18n.format(this.upgradeKey));
        tooltip.add("");
        tooltip.add(TextFormatting.GRAY + I18n.format(key + "applies_to.name"));
        tooltip.add(" " + TextFormatting.BLUE + I18n.format(key + this.type + ".applies_to.name"));
        tooltip.add(TextFormatting.GRAY + I18n.format(key + "ingredients.name"));
        tooltip.add(" " + TextFormatting.BLUE + I18n.format(key + this.type + ".ingredients.name"));
    }
}
