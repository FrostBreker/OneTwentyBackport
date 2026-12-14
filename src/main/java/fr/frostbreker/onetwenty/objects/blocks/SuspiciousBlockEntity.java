package fr.frostbreker.onetwenty.objects.blocks;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.objects.blocks.custom.SuspiciousBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.server.ServerWorld;
import java.util.Random;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.vector.Vector3d;

import java.util.List;

public class SuspiciousBlockEntity extends TileEntity {
    private static final int BRUSH_COOLDOWN_TICKS = 10;
    private static final int BRUSH_RESET_TICKS = 40;
    private static final int REQUIRED_BRUSHES_TO_BREAK = 10;

    private int brushCount = 0;
    private long brushCountResetsAtTick = 0L;
    private long coolDownEndsAtTick = 0L;
    private ItemStack item = ItemStack.EMPTY;

    public SuspiciousBlockEntity() {
        super(ModBlockEntities.SUSPICIOUS_BLOCK.get());
    }

    public boolean brush(long gameTime, PlayerEntity player, Direction hitDirection) {
        this.brushCountResetsAtTick = gameTime + BRUSH_RESET_TICKS;
        if (gameTime >= this.coolDownEndsAtTick && this.level instanceof ServerWorld) {
            this.coolDownEndsAtTick = gameTime + BRUSH_COOLDOWN_TICKS;
            this.unpackLoot();
            int prevStage = this.getCompletionState();
            if (++this.brushCount >= REQUIRED_BRUSHES_TO_BREAK) {
                this.brushingCompleted(player, hitDirection);
                return true;
            } else {
                this.level.getBlockTicks().scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), BRUSH_RESET_TICKS);
                int newStage = this.getCompletionState();
                if (prevStage != newStage) {
                    BlockState updated = this.getBlockState().setValue(SuspiciousBlock.DUSTED, newStage);
                    this.level.setBlock(this.getBlockPos(), updated, 3);
                }
                this.setChanged();
                return false;
            }
        }
        return false;
    }

    public void checkReset() {
        if (this.level != null) {
            if (this.brushCount != 0 && this.level.getGameTime() >= this.brushCountResetsAtTick) {
                int prevStage = this.getCompletionState();
                this.brushCount = Math.max(0, this.brushCount - 2);
                int newStage = this.getCompletionState();
                if (prevStage != newStage) {
                    this.level.setBlock(this.getBlockPos(), this.getBlockState().setValue(SuspiciousBlock.DUSTED, newStage), 3);
                }
                this.brushCountResetsAtTick = this.level.getGameTime() + 4L;
                this.setChanged();
            }
            if (this.brushCount == 0) {
                this.brushCountResetsAtTick = 0L;
                this.coolDownEndsAtTick = 0L;
            } else {
                this.level.getBlockTicks().scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 4);
            }
        }
    }

    private void unpackLoot() {
        if (!this.item.isEmpty() || this.level == null || this.level.isClientSide) {
            return;
        }
        Random random = this.level.getRandom();
        boolean isGravel = this.getBlockState().is(ModBlocks.SUSPICIOUS_GRAVEL.get());
        this.item = rollArchaeologyItem(random, isGravel);
        this.setChanged();
    }

    private static ItemStack rollArchaeologyItem(Random random, boolean isGravel) {
        int roll = random.nextInt(100);
        if (roll < 35) {
            // Pottery Sherd
            List<Item> sherds = ModItems.getAllPotterySherds();
            if (!sherds.isEmpty()) {
                return new ItemStack(sherds.get(random.nextInt(sherds.size())));
            }
        }
        if (!isGravel && roll < 45) {
            return new ItemStack(ModBlocks.SNIFFER_EGG.get());
        }
        if (isGravel) {
            if (roll < 42) {
                return new ItemStack(ModItems.MUSIC_DISC_RELIC.get());
            }
            if (roll < 52) {
                Item[] trailTrims = new Item[]{
                        ModItems.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE.get(),
                        ModItems.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE.get(),
                        ModItems.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE.get(),
                        ModItems.HOST_ARMOR_TRIM_SMITHING_TEMPLATE.get()
                };
                return new ItemStack(trailTrims[random.nextInt(trailTrims.length)]);
            }
        }
        Item[] commonLoot = new Item[]{
                Items.EMERALD, Items.DIAMOND, Items.GOLD_NUGGET, Items.BRICK,
                Items.COAL, Items.WHEAT, Items.WOODEN_HOE,
                Items.TERRACOTTA, Items.CLAY_BALL
        };
        return new ItemStack(commonLoot[random.nextInt(commonLoot.length)]);
    }

    private void brushingCompleted(PlayerEntity player, Direction hitDirection) {
        if (this.level != null && !this.level.isClientSide) {
            this.dropContent(player, hitDirection);
            Block turnsInto = Blocks.SAND;
            if (this.getBlockState().getBlock() instanceof SuspiciousBlock) {
                SuspiciousBlock suspiciousBlock = (SuspiciousBlock) this.getBlockState().getBlock();
                turnsInto = suspiciousBlock.getTurnsInto();
            }
            this.level.setBlock(this.worldPosition, turnsInto.defaultBlockState(), 3);
        }
    }

    private void dropContent(PlayerEntity player, Direction hitDirection) {
        if (this.level != null && !this.item.isEmpty()) {
            double width = EntityType.ITEM.getWidth();
            double offset = 1.0D - width;
            double half = width / 2.0D;
            BlockPos dropPos = this.worldPosition.relative(hitDirection);
            double x = dropPos.getX() + 0.5D * offset + half;
            double y = dropPos.getY() + 0.5D + (EntityType.ITEM.getHeight() / 2.0F);
            double z = dropPos.getZ() + 0.5D * offset + half;
            ItemEntity itemEntity = new ItemEntity(this.level, x, y, z, this.item.split(this.level.random.nextInt(21) + 10));
            itemEntity.setDeltaMovement(Vector3d.ZERO);
            this.level.addFreshEntity(itemEntity);
            this.item = ItemStack.EMPTY;
        }
    }

    private int getCompletionState() {
        if (this.brushCount == 0) {
            return 0;
        } else if (this.brushCount < 3) {
            return 1;
        } else if (this.brushCount < 6) {
            return 2;
        }
        return 3;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        if (tag.contains("item", 10)) {
            this.item = ItemStack.of(tag.getCompound("item"));
        } else {
            this.item = ItemStack.EMPTY;
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        if (!this.item.isEmpty()) {
            tag.put("item", this.item.save(new CompoundNBT()));
        }
        return tag;
    }
}
