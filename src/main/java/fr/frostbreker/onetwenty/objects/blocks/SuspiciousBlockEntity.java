package fr.frostbreker.onetwenty.objects.blocks;

import fr.frostbreker.onetwenty.objects.blocks.custom.SuspiciousBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.List;

public class SuspiciousBlockEntity extends TileEntity {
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

    public SuspiciousBlockEntity() {
        super(ModBlockEntities.SUSPICIOUS_BLOCK.get());
    }

    public boolean brush(long gameTime, PlayerEntity player, Direction hitDirection) {
        this.brushCountResetsAtTick = gameTime + BRUSH_RESET_TICKS;
        if (gameTime >= this.coolDownEndsAtTick && this.level instanceof ServerWorld) {
            this.coolDownEndsAtTick = gameTime + BRUSH_COOLDOWN_TICKS;
            this.unpackLoot(player);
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

    /** Vanilla: worldgen gives the block a loot table; a block without one (player-placed) holds nothing. */
    public void setLootTable(ResourceLocation lootTable, long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
        this.setChanged();
    }

    private static final ResourceLocation TRAIL_RUINS_COMMON =
            new ResourceLocation(fr.frostbreker.onetwenty.utils.Reference.MODID, "archaeology/trail_ruins_common");
    private static final String[] TRAIL_RUINS_CANDLES = {"red", "green", "purple", "brown"};

    /**
     * 1.16 has no candles, so the trail ruins table leaves out its four candles (weight 2 each, 8 of 45).
     * With Caves & Cliffs Backport installed, its candles take that share back, which gives the vanilla odds.
     */
    private static ItemStack rollCavesAndCliffsCandle(java.util.Random random) {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("cavesandcliffs") || random.nextInt(45) >= 8) {
            return ItemStack.EMPTY;
        }
        String color = TRAIL_RUINS_CANDLES[random.nextInt(TRAIL_RUINS_CANDLES.length)];
        net.minecraft.item.Item candle = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(
                new ResourceLocation("cavesandcliffs", color + "_candle"));
        return candle == null || candle == net.minecraft.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(candle);
    }

    private void unpackLoot(PlayerEntity player) {
        if (this.lootTable == null || !(this.level instanceof ServerWorld)) {
            return;
        }
        ServerWorld world = (ServerWorld) this.level;
        LootTable table = world.getServer().getLootTables().get(this.lootTable);
        LootContext context = new LootContext.Builder(world)
                .withParameter(LootParameters.ORIGIN, Vector3d.atCenterOf(this.worldPosition))
                .withLuck(player.getLuck())
                .withParameter(LootParameters.THIS_ENTITY, player)
                .withOptionalRandomSeed(this.lootTableSeed)
                .create(LootParameterSets.CHEST);
        List<ItemStack> items = table.getRandomItems(context);
        this.item = items.isEmpty() ? ItemStack.EMPTY : items.get(0);
        if (TRAIL_RUINS_COMMON.equals(this.lootTable)) {
            ItemStack candle = rollCavesAndCliffsCandle(world.getRandom());
            if (!candle.isEmpty()) this.item = candle;
        }
        this.lootTable = null;
        this.setChanged();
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
        this.lootTable = tag.contains("LootTable", 8) ? new ResourceLocation(tag.getString("LootTable")) : null;
        this.lootTableSeed = tag.getLong("LootTableSeed");
        if (tag.contains("item", 10)) {
            this.item = ItemStack.of(tag.getCompound("item"));
        } else {
            this.item = ItemStack.EMPTY;
        }
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        if (this.lootTable != null) {
            tag.putString("LootTable", this.lootTable.toString());
            if (this.lootTableSeed != 0L) tag.putLong("LootTableSeed", this.lootTableSeed);
        }
        if (!this.item.isEmpty()) {
            tag.put("item", this.item.save(new CompoundNBT()));
        }
        return tag;
    }
}
