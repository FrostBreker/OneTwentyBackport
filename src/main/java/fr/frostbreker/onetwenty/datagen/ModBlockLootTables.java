package fr.frostbreker.onetwenty.datagen;

import net.minecraft.data.loot.BlockLoot;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public class ModBlockLootTables extends BlockLoot {

    private final List<Block> generatedBlocks = new ArrayList<>();

    @Override
    protected void addTables() {
        // New 1.20 block loot tables will be added here via dropSelfGenerated(...) or addGenerated(...)
    }

    protected void dropSelfGenerated(Block block) {
        this.generatedBlocks.add(block);
        this.dropSelf(block);
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return this.generatedBlocks;
    }
}
