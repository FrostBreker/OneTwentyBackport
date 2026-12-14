package fr.frostbreker.onetwenty.datagen;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ModBlockLootTables extends BlockLootSubProvider {

    private final List<Block> generatedBlocks = new ArrayList<>();

    public ModBlockLootTables() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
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
