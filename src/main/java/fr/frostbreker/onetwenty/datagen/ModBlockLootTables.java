package fr.frostbreker.onetwenty.datagen;

import net.minecraft.data.loot.BlockLootTables;
import net.minecraft.block.Block;

import java.util.ArrayList;
import java.util.List;

public class ModBlockLootTables extends BlockLootTables {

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
