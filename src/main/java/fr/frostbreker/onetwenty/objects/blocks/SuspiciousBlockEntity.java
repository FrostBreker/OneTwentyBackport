package fr.frostbreker.onetwenty.objects.blocks;

import fr.frostbreker.onetwenty.objects.blocks.custom.SuspiciousBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SuspiciousBlockEntity extends BlockEntity {
    private static final int BRUSH_COOLDOWN_TICKS = 10;
    private static final int BRUSH_RESET_TICKS = 40;
    private static final int REQUIRED_BRUSHES_TO_BREAK = 10;

    private int brushCount = 0;
    private long brushCountResetsAtTick = 0L;
    private long coolDownEndsAtTick = 0L;
    private ItemStack item = ItemStack.EMPTY;
    @Nullable
    private ResourceLocation lootTable;
    private long lootTableSeed;

    public SuspiciousBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SUSPICIOUS_BLOCK.get(), pos, state);
    }

    public boolean brush(long gameTime, Player player, Direction hitDirection) {
        this.brushCountResetsAtTick = gameTime + BRUSH_RESET_TICKS;
        if (gameTime >= this.coolDownEndsAtTick && this.level instanceof ServerLevel) {
            this.coolDownEndsAtTick = gameTime + BRUSH_COOLDOWN_TICKS;
            this.unpackLoot(player);
            int prevStage = this.getCompletionState();
            if (++this.brushCount >= REQUIRED_BRUSHES_TO_BREAK) {
                this.brushingCompleted(player, hitDirection);
                return true;
            } else {
                this.level.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), BRUSH_RESET_TICKS);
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
                this.level.scheduleTick(this.getBlockPos(), this.getBlockState().getBlock(), 4);
            }
        }
    }

    /** Vanilla: worldgen gives the block a loot table; a block without one (player-placed) holds nothing. */
    public void setLootTable(ResourceLocation lootTable, long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
        this.setChanged();
    }

    private void unpackLoot(Player player) {
        if (this.lootTable == null || this.level == null || this.level.isClientSide || this.level.getServer() == null) {
            return;
        }
        LootTable table = this.level.getServer().getLootTables().get(this.lootTable);
        LootContext context = new LootContext.Builder((ServerLevel) this.level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition))
                .withLuck(player.getLuck())
                .withParameter(LootContextParams.THIS_ENTITY, player)
                .withOptionalRandomSeed(this.lootTableSeed)
                .create(LootContextParamSets.CHEST);
        List<ItemStack> items = table.getRandomItems(context);
        this.item = items.isEmpty() ? ItemStack.EMPTY : items.get(0);
        this.lootTable = null;
        this.setChanged();
    }

    private void brushingCompleted(Player player, Direction hitDirection) {
        if (this.level != null && !this.level.isClientSide) {
            this.dropContent(player, hitDirection);
            Block turnsInto = Blocks.SAND;
            if (this.getBlockState().getBlock() instanceof SuspiciousBlock suspiciousBlock) {
                turnsInto = suspiciousBlock.getTurnsInto();
            }
            this.level.setBlock(this.worldPosition, turnsInto.defaultBlockState(), 3);
        }
    }

    private void dropContent(Player player, Direction hitDirection) {
        if (this.level != null && !this.item.isEmpty()) {
            if (fr.frostbreker.onetwenty.init.ModItems.isPotterySherd(this.item.getItem())) {
                fr.frostbreker.onetwenty.events.ModAdvancements.grant(player, "adventure/salvage_sherd", "has_sherd");
            }
            double width = EntityType.ITEM.getWidth();
            double offset = 1.0D - width;
            double half = width / 2.0D;
            BlockPos dropPos = this.worldPosition.relative(hitDirection);
            double x = dropPos.getX() + 0.5D * offset + half;
            double y = dropPos.getY() + 0.5D + (EntityType.ITEM.getHeight() / 2.0F);
            double z = dropPos.getZ() + 0.5D * offset + half;
            ItemEntity itemEntity = new ItemEntity(this.level, x, y, z, this.item.split(this.level.random.nextInt(21) + 10));
            itemEntity.setDeltaMovement(Vec3.ZERO);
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
    public void load(CompoundTag tag) {
        super.load(tag);
        this.lootTable = tag.contains("LootTable", 8) ? new ResourceLocation(tag.getString("LootTable")) : null;
        this.lootTableSeed = tag.getLong("LootTableSeed");
        if (tag.contains("item", 10)) {
            this.item = ItemStack.of(tag.getCompound("item"));
        } else {
            this.item = ItemStack.EMPTY;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (this.lootTable != null) {
            tag.putString("LootTable", this.lootTable.toString());
            if (this.lootTableSeed != 0L) tag.putLong("LootTableSeed", this.lootTableSeed);
        }
        if (!this.item.isEmpty()) {
            tag.put("item", this.item.save(new CompoundTag()));
        }
    }
}
