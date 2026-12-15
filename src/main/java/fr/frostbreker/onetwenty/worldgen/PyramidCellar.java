package fr.frostbreker.onetwenty.worldgen;

import net.minecraft.block.BlockSandStone;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.block.BlockColored;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.template.TemplateManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The 1.20 archaeology cellar (DesertPyramidPiece#addCellar) drawn under a 1.12 desert pyramid. It takes the
 * pyramid piece's bounding box and orientation, so it uses the same local coordinates as vanilla 1.20.
 */
public class PyramidCellar extends StructureComponent {
    private static final int X = 16, Y = -4, Z = 13;

    private final List<BlockPos> sandPositions = new ArrayList<>();
    private BlockPos roofPos = BlockPos.ORIGIN;

    public PyramidCellar(StructureBoundingBox pyramidBox, EnumFacing facing) {
        super(0);
        this.boundingBox = new StructureBoundingBox(pyramidBox);
        this.setCoordBaseMode(facing);
    }

    public List<BlockPos> getSandPositions() {
        return this.sandPositions;
    }

    public BlockPos getRoofPos() {
        return this.roofPos;
    }

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox box) {
        this.sandPositions.clear();
        this.addCellarStairs(world, random, box);
        this.addCellarRoom(world, box);
        return true;
    }

    private void addCellarStairs(World world, Random random, StructureBoundingBox box) {
        IBlockState stairs = Blocks.SANDSTONE_STAIRS.getDefaultState().withProperty(BlockStairs.FACING, EnumFacing.WEST);
        this.setBlockState(world, stairs, 13, -1, 17, box);
        this.setBlockState(world, stairs, 14, -2, 17, box);
        this.setBlockState(world, stairs, 15, -3, 17, box);
        IBlockState sand = Blocks.SAND.getDefaultState();
        IBlockState sandstone = Blocks.SANDSTONE.getDefaultState();
        boolean flip = random.nextBoolean();
        this.setBlockState(world, sand, X - 4, Y + 4, Z + 4, box);
        this.setBlockState(world, sand, X - 3, Y + 4, Z + 4, box);
        this.setBlockState(world, sand, X - 2, Y + 4, Z + 4, box);
        this.setBlockState(world, sand, X - 1, Y + 4, Z + 4, box);
        this.setBlockState(world, sand, X, Y + 4, Z + 4, box);
        this.setBlockState(world, sand, X - 2, Y + 3, Z + 4, box);
        this.setBlockState(world, flip ? sand : sandstone, X - 1, Y + 3, Z + 4, box);
        this.setBlockState(world, !flip ? sand : sandstone, X, Y + 3, Z + 4, box);
        this.setBlockState(world, sand, X - 1, Y + 2, Z + 4, box);
        this.setBlockState(world, sandstone, X, Y + 2, Z + 4, box);
        this.setBlockState(world, sand, X, Y + 1, Z + 4, box);
    }

    private void addCellarRoom(World world, StructureBoundingBox box) {
        // 1.13 "cut sandstone" is 1.12 smooth sandstone.
        IBlockState cut = Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.SMOOTH);
        IBlockState chiseled = Blocks.SANDSTONE.getDefaultState().withProperty(BlockSandStone.TYPE, BlockSandStone.EnumType.CHISELED);
        int x = X, y = Y, z = Z;
        this.fillWithBlocks(world, box, x - 3, y + 1, z - 3, x - 3, y + 1, z + 2, cut, cut, true);
        this.fillWithBlocks(world, box, x + 3, y + 1, z - 3, x + 3, y + 1, z + 2, cut, cut, true);
        this.fillWithBlocks(world, box, x - 3, y + 1, z - 3, x + 3, y + 1, z - 2, cut, cut, true);
        this.fillWithBlocks(world, box, x - 3, y + 1, z + 3, x + 3, y + 1, z + 3, cut, cut, true);
        this.fillWithBlocks(world, box, x - 3, y + 2, z - 3, x - 3, y + 2, z + 2, chiseled, chiseled, true);
        this.fillWithBlocks(world, box, x + 3, y + 2, z - 3, x + 3, y + 2, z + 2, chiseled, chiseled, true);
        this.fillWithBlocks(world, box, x - 3, y + 2, z - 3, x + 3, y + 2, z - 2, chiseled, chiseled, true);
        this.fillWithBlocks(world, box, x - 3, y + 2, z + 3, x + 3, y + 2, z + 3, chiseled, chiseled, true);
        this.fillWithBlocks(world, box, x - 3, -1, z - 3, x - 3, -1, z + 2, cut, cut, true);
        this.fillWithBlocks(world, box, x + 3, -1, z - 3, x + 3, -1, z + 2, cut, cut, true);
        this.fillWithBlocks(world, box, x - 3, -1, z - 3, x + 3, -1, z - 2, cut, cut, true);
        this.fillWithBlocks(world, box, x - 3, -1, z + 3, x + 3, -1, z + 3, cut, cut, true);
        for (int sy = y + 1; sy <= y + 3; sy++) {
            for (int sx = x - 2; sx <= x + 2; sx++) {
                for (int sz = z - 2; sz <= z + 2; sz++) {
                    this.addSand(sx, sy, sz);
                }
            }
        }
        this.placeCollapsedRoof(world, box, x - 2, y + 4, z - 2, x + 2, z + 2);
        IBlockState orange = Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.ORANGE);
        IBlockState blue = Blocks.STAINED_HARDENED_CLAY.getDefaultState().withProperty(BlockColored.COLOR, EnumDyeColor.BLUE);
        this.setBlockState(world, blue, x, y, z, box);
        this.setBlockState(world, orange, x + 1, y, z - 1, box);
        this.setBlockState(world, orange, x + 1, y, z + 1, box);
        this.setBlockState(world, orange, x - 1, y, z - 1, box);
        this.setBlockState(world, orange, x - 1, y, z + 1, box);
        this.setBlockState(world, orange, x + 2, y, z, box);
        this.setBlockState(world, orange, x - 2, y, z, box);
        this.setBlockState(world, orange, x, y, z + 2, box);
        this.setBlockState(world, orange, x, y, z - 2, box);
        this.setBlockState(world, orange, x + 3, y, z, box);
        this.addSand(x + 3, y + 1, z);
        this.addSand(x + 3, y + 2, z);
        this.setBlockState(world, cut, x + 4, y + 1, z, box);
        this.setBlockState(world, chiseled, x + 4, y + 2, z, box);
        this.setBlockState(world, orange, x - 3, y, z, box);
        this.addSand(x - 3, y + 1, z);
        this.addSand(x - 3, y + 2, z);
        this.setBlockState(world, cut, x - 4, y + 1, z, box);
        this.setBlockState(world, chiseled, x - 4, y + 2, z, box);
        this.setBlockState(world, orange, x, y, z + 3, box);
        this.addSand(x, y + 1, z + 3);
        this.addSand(x, y + 2, z + 3);
        this.setBlockState(world, orange, x, y, z - 3, box);
        this.addSand(x, y + 1, z - 3);
        this.addSand(x, y + 2, z - 3);
        this.setBlockState(world, cut, x, y + 1, z - 4, box);
        this.setBlockState(world, chiseled, x, -2, z - 4, box);
    }

    private BlockPos worldPos(int x, int y, int z) {
        return new BlockPos(this.getXWithOffset(x, z), this.getYWithOffset(y), this.getZWithOffset(x, z));
    }

    private void addSand(int x, int y, int z) {
        this.sandPositions.add(this.worldPos(x, y, z));
    }

    private void placeCollapsedRoof(World world, StructureBoundingBox box, int x0, int y, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                IBlockState state = world.rand.nextFloat() < 0.33F ? Blocks.SANDSTONE.getDefaultState() : Blocks.SAND.getDefaultState();
                this.setBlockState(world, state, x, y, z, box);
            }
        }
        Random random = new Random(world.getSeed() ^ this.worldPos(x0, y, z0).toLong());
        int rx = x0 + random.nextInt(x1 - x0 + 1);
        int rz = z0 + random.nextInt(z1 - z0 + 1);
        this.roofPos = this.worldPos(rx, y, rz);
    }

    @Override
    protected void writeStructureToNBT(NBTTagCompound tag) {}

    @Override
    protected void readStructureFromNBT(NBTTagCompound tag, TemplateManager manager) {}
}
