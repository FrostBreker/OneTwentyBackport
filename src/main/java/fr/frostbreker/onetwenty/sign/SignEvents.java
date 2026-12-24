package fr.frostbreker.onetwenty.sign;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.init.ModAdvancements;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.item.ItemHangingSign;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.DyeUtils;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Arrays;
import java.util.Optional;

/** Using a sign: typing again on either side, dyes, ink and wax. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class SignEvents {
    private SignEvents() {
    }

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<TileEntity> event) {
        if (event.getObject() instanceof TileEntitySign) {
            event.addCapability(OneTwentyMod.id("sign_sides"), new SignSides((TileEntitySign) event.getObject()));
        }
    }

    /** The game sends the front text with the chunk, the rest has to follow. */
    @SubscribeEvent
    public static void onWatch(ChunkWatchEvent.Watch event) {
        for (TileEntity tile : event.getChunkInstance().getTileEntityMap().values()) {
            SignSides sides = tile instanceof TileEntitySign ? SignSides.of((TileEntitySign) tile) : null;
            if (sides != null && !sides.isPlain()) {
                SignNetwork.sendTo(event.getPlayer(), (TileEntitySign) tile, sides);
            }
        }
    }

    /** @return the direction of the front, in degrees */
    public static float rotation(IBlockState state) {
        Block block = state.getBlock();
        if (block instanceof BlockHangingSign120.Ceiling) {
            return state.getValue(BlockHangingSign120.Ceiling.ROTATION) * 22.5F;
        }
        if (block instanceof BlockHangingSign120.Wall) {
            return state.getValue(BlockHangingSign120.Wall.FACING).getHorizontalAngle();
        }
        if (state.getPropertyKeys().contains(BlockStandingSign.ROTATION)) {
            return state.getValue(BlockStandingSign.ROTATION) * 22.5F;
        }
        return state.getPropertyKeys().contains(BlockWallSign.FACING) ? state.getValue(BlockWallSign.FACING).getHorizontalAngle() : 0.0F;
    }

    static boolean isFacingFront(EntityPlayer player, BlockPos pos, IBlockState state) {
        double x = player.posX - (pos.getX() + 0.5D);
        double z = player.posZ - (pos.getZ() + 0.5D);
        if (state.getPropertyKeys().contains(BlockWallSign.FACING)) {
            // The board of a wall sign hangs at the edge of its block.
            EnumFacing wall = state.getValue(BlockWallSign.FACING).getOpposite();
            x -= wall.getXOffset() * 0.4375D;
            z -= wall.getZOffset() * 0.4375D;
        }
        float angle = (float) Math.toDegrees(MathHelper.atan2(z, x)) - 90.0F;
        return Math.abs(MathHelper.wrapDegrees(angle - rotation(state))) <= 90.0F;
    }

    /** Runs before the Caves and Cliffs mod, which only knows the front. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        EntityPlayer player = event.getEntityPlayer();
        TileEntity tile = world.getTileEntity(event.getPos());
        SignSides sides = tile instanceof TileEntitySign ? SignSides.of((TileEntitySign) tile) : null;
        if (sides == null || player.isSneaking() && !(player.getHeldItemMainhand().isEmpty() && player.getHeldItemOffhand().isEmpty())) {
            return;
        }
        TileEntitySign sign = (TileEntitySign) tile;
        IBlockState state = world.getBlockState(event.getPos());
        ItemStack stack = event.getItemStack();
        boolean front = isFacingFront(player, event.getPos(), state);
        boolean command = sides.hasCommand(front);
        if (stack.getItem() instanceof ItemHangingSign && !(sides.isWaxed() && command) && isPlaceForNextSign(state, event.getFace())) {
            event.setUseBlock(Event.Result.DENY);
            return;
        }
        if (sides.isWaxed()) {
            if (!world.isRemote) {
                runCommands(player, sign, sides, front);
                world.playSound(null, event.getPos(), ModSounds.WAXED_SIGN_INTERACT_FAIL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            event.setUseBlock(Event.Result.DENY);
            return;
        }
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
        if (world.isRemote) {
            return;
        }
        runCommands(player, sign, sides, front);
        boolean free = player.capabilities.allowEdit && !sides.isEditedByOther(player);
        if (free && apply((WorldServer) world, player, sign, sides, front, stack)) {
            player.addStat(StatList.getObjectUseStats(stack.getItem()));
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
            SignNetwork.sendToAll(sign, sides);
        } else if (free && !command && sides.isEditable(front)) {
            SignNetwork.openEditor((EntityPlayerMP) player, sign, front);
        }
    }

    /** Below a hanging sign, or at the end of one on a wall, there is place for another one. */
    private static boolean isPlaceForNextSign(IBlockState state, EnumFacing side) {
        return state.getBlock() instanceof BlockHangingSign120.Ceiling && side == EnumFacing.DOWN
                || state.getBlock() instanceof BlockHangingSign120.Wall && side.getAxis() != state.getValue(BlockHangingSign120.Wall.FACING).getAxis();
    }

    private static void runCommands(EntityPlayer player, TileEntitySign sign, SignSides sides, boolean front) {
        if (!sides.hasCommand(front)) {
            return;
        }
        if (front) {
            sign.executeCommand(player);
        } else {
            TileEntitySign back = new TileEntitySign();
            back.setWorld(sign.getWorld());
            back.setPos(sign.getPos());
            System.arraycopy(sides.getText(false), 0, back.signText, 0, back.signText.length);
            back.executeCommand(player);
        }
    }

    /** @return whether the item changed the sign */
    private static boolean apply(WorldServer world, EntityPlayer player, TileEntitySign sign, SignSides sides, boolean front, ItemStack stack) {
        ResourceLocation id = stack.getItem().getRegistryName();
        if (stack.isEmpty() || id == null) {
            return false;
        }
        BlockPos pos = sign.getPos();
        if (isWax(stack)) {
            sides.setWaxed(true);
            play(world, pos, ModSounds.HONEYCOMB_WAX_ON);
            world.spawnParticle(EnumParticleTypes.VILLAGER_HAPPY, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.0D);
            return true;
        }
        if (!sides.hasText(front)) {
            return false;
        }
        if (id.getPath().equals("glow_ink_sac")) {
            if (sides.isGlowing(front)) {
                return false;
            }
            sides.setGlowing(front, true);
            ModAdvancements.grant(player, new ResourceLocation("cavesandcliffs", "husbandry/make_a_sign_glow"), null);
            play(world, pos, ModSounds.GLOW_INK_SAC_USE);
            return true;
        }
        Optional<EnumDyeColor> color = DyeUtils.colorFromStack(stack);
        // The black dye of this version is the ink sac, which takes the glow away.
        if (color.orElse(null) == EnumDyeColor.BLACK && sides.isGlowing(front)) {
            sides.setGlowing(front, false);
            play(world, pos, ModSounds.INK_SAC_USE);
            return true;
        }
        if (!color.isPresent() || color.get() == sides.getColor(front)) {
            return false;
        }
        sides.setColor(front, color.get());
        play(world, pos, ModSounds.DYE_USE);
        return true;
    }

    /** Honeycomb does not exist in 1.12: like in the Caves and Cliffs mod a slime ball is the wax, and so is the honeycomb of any mod. */
    private static boolean isWax(ItemStack stack) {
        return stack.getItem() == Items.SLIME_BALL
                || Arrays.stream(OreDictionary.getOreIDs(stack)).mapToObj(OreDictionary::getOreName).anyMatch("honeycomb"::equals);
    }

    private static void play(World world, BlockPos pos, SoundEvent sound) {
        world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }
}
