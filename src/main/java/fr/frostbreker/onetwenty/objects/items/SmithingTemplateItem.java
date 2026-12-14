package fr.frostbreker.onetwenty.objects.items;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class SmithingTemplateItem extends Item {
    private static final TextFormatting TITLE_FORMAT = TextFormatting.GRAY;
    private static final TextFormatting DESCRIPTION_FORMAT = TextFormatting.BLUE;

    private final ITextComponent upgradeDescription;
    private final ITextComponent appliesTo;
    private final ITextComponent ingredients;

    public SmithingTemplateItem(ITextComponent upgradeDescription, ITextComponent appliesTo, ITextComponent ingredients) {
        super(new Item.Properties().tab(ItemGroup.TAB_MATERIALS));
        this.upgradeDescription = upgradeDescription;
        this.appliesTo = appliesTo;
        this.ingredients = ingredients;
    }

    public static SmithingTemplateItem createArmorTrimTemplate(String patternId) {
        return new SmithingTemplateItem(
                new TranslationTextComponent("trim_pattern.onetwenty." + patternId).withStyle(TITLE_FORMAT),
                new TranslationTextComponent("item.onetwenty.smithing_template.armor_trim.applies_to").withStyle(DESCRIPTION_FORMAT),
                new TranslationTextComponent("item.onetwenty.smithing_template.armor_trim.ingredients").withStyle(DESCRIPTION_FORMAT)
        );
    }

    public static SmithingTemplateItem createNetheriteUpgradeTemplate() {
        return new SmithingTemplateItem(
                new TranslationTextComponent("upgrade.onetwenty.netherite_upgrade").withStyle(TITLE_FORMAT),
                new TranslationTextComponent("item.onetwenty.smithing_template.netherite_upgrade.applies_to").withStyle(DESCRIPTION_FORMAT),
                new TranslationTextComponent("item.onetwenty.smithing_template.netherite_upgrade.ingredients").withStyle(DESCRIPTION_FORMAT)
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable World level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(this.upgradeDescription);
        tooltip.add(StringTextComponent.EMPTY);
        tooltip.add(new TranslationTextComponent("item.onetwenty.smithing_template.applies_to").withStyle(TITLE_FORMAT));
        tooltip.add(new StringTextComponent(" ").append(this.appliesTo));
        tooltip.add(new TranslationTextComponent("item.onetwenty.smithing_template.ingredients").withStyle(TITLE_FORMAT));
        tooltip.add(new StringTextComponent(" ").append(this.ingredients));
    }
}
