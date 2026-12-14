package fr.frostbreker.onetwenty.objects.items;

import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class SmithingTemplateItem extends Item {
    private static final ChatFormatting TITLE_FORMAT = ChatFormatting.GRAY;
    private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;

    private final Component upgradeDescription;
    private final Component appliesTo;
    private final Component ingredients;

    public SmithingTemplateItem(Component upgradeDescription, Component appliesTo, Component ingredients) {
        super(new Item.Properties().tab(CreativeModeTab.TAB_MATERIALS));
        this.upgradeDescription = upgradeDescription;
        this.appliesTo = appliesTo;
        this.ingredients = ingredients;
    }

    public static SmithingTemplateItem createArmorTrimTemplate(String patternId) {
        return new SmithingTemplateItem(
                new TranslatableComponent("trim_pattern.onetwenty." + patternId).withStyle(TITLE_FORMAT),
                new TranslatableComponent("item.onetwenty.smithing_template.armor_trim.applies_to").withStyle(DESCRIPTION_FORMAT),
                new TranslatableComponent("item.onetwenty.smithing_template.armor_trim.ingredients").withStyle(DESCRIPTION_FORMAT)
        );
    }

    public static SmithingTemplateItem createNetheriteUpgradeTemplate() {
        return new SmithingTemplateItem(
                new TranslatableComponent("upgrade.onetwenty.netherite_upgrade").withStyle(TITLE_FORMAT),
                new TranslatableComponent("item.onetwenty.smithing_template.netherite_upgrade.applies_to").withStyle(DESCRIPTION_FORMAT),
                new TranslatableComponent("item.onetwenty.smithing_template.netherite_upgrade.ingredients").withStyle(DESCRIPTION_FORMAT)
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(this.upgradeDescription);
        tooltip.add(TextComponent.EMPTY);
        tooltip.add(new TranslatableComponent("item.onetwenty.smithing_template.applies_to").withStyle(TITLE_FORMAT));
        tooltip.add(new TextComponent(" ").append(this.appliesTo));
        tooltip.add(new TranslatableComponent("item.onetwenty.smithing_template.ingredients").withStyle(TITLE_FORMAT));
        tooltip.add(new TextComponent(" ").append(this.ingredients));
    }
}
