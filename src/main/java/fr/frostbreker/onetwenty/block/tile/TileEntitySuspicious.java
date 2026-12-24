package fr.frostbreker.onetwenty.block.tile;

import fr.frostbreker.onetwenty.block.BlockSuspicious;
import fr.frostbreker.onetwenty.init.ModAdvancements;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTable;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/** Brushing state and loot of a suspicious block (1.20 BrushableBlockEntity). */
public class TileEntitySuspicious extends TileEntity {
    private static final int BRUSH_COOLDOWN_TICKS = 10;
    private static final int BRUSH_RESET_TICKS = 40;
    private static final int REQUIRED_BRUSHES_TO_BREAK = 10;

    private int brushCount;
    private long brushCountResetsAtTick;
    private long coolDownEndsAtTick;
    private ItemStack item = ItemStack.EMPTY;
    @Nullable
    private ResourceLocation lootTable;
    private long lootTableSeed;

    /** Worldgen gives the block a loot table; a block without one (player-placed) holds nothing. */
    public void setLootTable(ResourceLocation lootTable, long seed) {
        this.lootTable = lootTable;
        this.lootTableSeed = seed;
        this.markDirty();
    }

    /** One brush stroke; returns true when the block is done and turned back into sand or gravel. */
    public boolean brush(long gameTime, EntityPlayer player, EnumFacing hitFace) {
        this.brushCountResetsAtTick = gameTime + BRUSH_RESET_TICKS;
        if (gameTime < this.coolDownEndsAtTick || !(this.world instanceof WorldServer)) {
            return false;
        }
        this.coolDownEndsAtTick = gameTime + BRUSH_COOLDOWN_TICKS;
        this.unpackLoot(player);
        int prevStage = this.getCompletionState();
        if (++this.brushCount >= REQUIRED_BRUSHES_TO_BREAK) {
            this.brushingCompleted(player, hitFace);
            return true;
        }
        this.world.scheduleUpdate(this.pos, this.getBlockType(), BRUSH_RESET_TICKS);
        int newStage = this.getCompletionState();
        if (prevStage != newStage) {
            IBlockState state = this.world.getBlockState(this.pos);
            this.world.setBlockState(this.pos, state.withProperty(BlockSuspicious.DUSTED, newStage), 3);
        }
        this.markDirty();
        return false;
    }

    /** Brushing progress decays when the player stops, like vanilla. */
    public void checkReset() {
        if (this.world == null) return;
        if (this.brushCount != 0 && this.world.getTotalWorldTime() >= this.brushCountResetsAtTick) {
            int prevStage = this.getCompletionState();
            this.brushCount = Math.max(0, this.brushCount - 2);
            int newStage = this.getCompletionState();
            if (prevStage != newStage) {
                IBlockState state = this.world.getBlockState(this.pos);
                this.world.setBlockState(this.pos, state.withProperty(BlockSuspicious.DUSTED, newStage), 3);
            }
            this.brushCountResetsAtTick = this.world.getTotalWorldTime() + 4L;
            this.markDirty();
        }
        if (this.brushCount == 0) {
            this.brushCountResetsAtTick = 0L;
            this.coolDownEndsAtTick = 0L;
        } else {
            this.world.scheduleUpdate(this.pos, this.getBlockType(), 4);
        }
    }

    private static final ResourceLocation TRAIL_RUINS_COMMON = new ResourceLocation("onetwenty", "archaeology/trail_ruins_common");
    private static final String[] TRAIL_RUINS_CANDLES = {"red", "green", "purple", "brown"};

    /**
     * 1.12 has no candles, so the trail ruins table leaves out its four candles (weight 2 each, 8 of 45).
     * With Caves & Cliffs Backport installed, its candles take that share back, which gives the vanilla odds.
     */
    private static ItemStack rollCavesAndCliffsCandle(Random random) {
        if (!net.minecraftforge.fml.common.Loader.isModLoaded("cavesandcliffs") || random.nextInt(45) >= 8) {
            return ItemStack.EMPTY;
        }
        String color = TRAIL_RUINS_CANDLES[random.nextInt(TRAIL_RUINS_CANDLES.length)];
        net.minecraft.item.Item candle = net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(
                new ResourceLocation("cavesandcliffs", color + "_candle"));
        return candle == null ? ItemStack.EMPTY : new ItemStack(candle);
    }

    private void unpackLoot(EntityPlayer player) {
        if (this.lootTable == null || !(this.world instanceof WorldServer)) return;
        WorldServer server = (WorldServer) this.world;
        LootTable table = server.getLootTableManager().getLootTableFromLocation(this.lootTable);
        LootContext context = new LootContext.Builder(server).withLuck(player.getLuck()).withPlayer(player).build();
        Random random = this.lootTableSeed == 0L ? server.rand : new Random(this.lootTableSeed);
        List<ItemStack> items = table.generateLootForPools(random, context);
        this.item = items.isEmpty() ? ItemStack.EMPTY : items.get(0);
        if (TRAIL_RUINS_COMMON.equals(this.lootTable)) {
            ItemStack candle = rollCavesAndCliffsCandle(server.rand);
            if (!candle.isEmpty()) this.item = candle;
        }
        this.lootTable = null;
        this.markDirty();
    }

    private void brushingCompleted(EntityPlayer player, EnumFacing hitFace) {
        IBlockState state = this.world.getBlockState(this.pos);
        if (ModItems.POTTERY_SHERDS.contains(this.item.getItem())) {
            ModAdvancements.grant(player, "adventure/salvage_sherd");
        }
        this.dropContent(hitFace);
        if (state.getBlock() instanceof BlockSuspicious) {
            this.world.playEvent(2001, this.pos, net.minecraft.block.Block.getStateId(state));
            this.world.setBlockState(this.pos, ((BlockSuspicious) state.getBlock()).getTurnsInto().getDefaultState(), 3);
        }
    }

    private void dropContent(EnumFacing hitFace) {
        if (this.item.isEmpty()) return;
        double width = 0.25D;
        double inner = 1.0D - width;
        double half = width / 2.0D;
        BlockPos out = this.pos.offset(hitFace == null ? EnumFacing.UP : hitFace);
        double x = out.getX() + 0.5D * inner + half;
        double y = out.getY() + 0.5D + width / 2.0D;
        double z = out.getZ() + 0.5D * inner + half;
        EntityItem entity = new EntityItem(this.world, x, y, z, this.item.copy());
        entity.motionX = entity.motionY = entity.motionZ = 0.0D;
        this.world.spawnEntity(entity);
        this.item = ItemStack.EMPTY;
    }

    private int getCompletionState() {
        if (this.brushCount == 0) return 0;
        if (this.brushCount < 3) return 1;
        if (this.brushCount < 6) return 2;
        return 3;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.lootTable = tag.hasKey("LootTable", 8) ? new ResourceLocation(tag.getString("LootTable")) : null;
        this.lootTableSeed = tag.getLong("LootTableSeed");
        this.item = tag.hasKey("item", 10) ? new ItemStack(tag.getCompoundTag("item")) : ItemStack.EMPTY;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (this.lootTable != null) {
            tag.setString("LootTable", this.lootTable.toString());
            if (this.lootTableSeed != 0L) tag.setLong("LootTableSeed", this.lootTableSeed);
        }
        if (!this.item.isEmpty()) {
            tag.setTag("item", this.item.writeToNBT(new NBTTagCompound()));
        }
        return tag;
    }

    @Override
    public boolean shouldRefresh(net.minecraft.world.World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }
}
