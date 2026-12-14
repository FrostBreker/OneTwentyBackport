package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWanderAvoidWater;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class EntitySniffer extends EntityAnimal {
    private int digTimer = 2400;

    public EntitySniffer(World worldIn) {
        super(worldIn);
        this.setSize(1.9F, 1.75F);
        this.digTimer = 1800 + rand.nextInt(1800);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(14.0);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.14);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new EntityAIPanic(this, 1.2));
        this.tasks.addTask(2, new EntityAIMate(this, 1.0));
        this.tasks.addTask(3, new EntityAITempt(this, 1.1, ModItems.TORCHFLOWER_SEEDS, false));
        this.tasks.addTask(4, new EntityAIFollowParent(this, 1.0));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 0.9));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!world.isRemote && isEntityAlive() && !isChild()) {
            if (--digTimer <= 0) {
                this.dropItem(rand.nextBoolean() ? ModItems.TORCHFLOWER_SEEDS : ModItems.PITCHER_POD, 1);
                digTimer = 2400 + rand.nextInt(2400);
            }
        }
    }

    @Override public boolean isBreedingItem(ItemStack stack) { return stack.getItem() == ModItems.TORCHFLOWER_SEEDS; }
    @Nullable @Override public EntityAgeable createChild(EntityAgeable ageable) { return new EntitySniffer(this.world); }
}
