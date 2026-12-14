package fr.frostbreker.onetwenty.objects.items;

import fr.frostbreker.onetwenty.objects.blocks.SuspiciousBlockEntity;
import fr.frostbreker.onetwenty.objects.blocks.custom.SuspiciousBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.item.ItemUseContext;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;

public class BrushItem extends Item {
    public static final int ANIMATION_DURATION = 10;
    private static final int USE_DURATION = 200;

    public BrushItem(Properties properties) {
        super(properties);
    }

    @Override
    public ActionResultType useOn(ItemUseContext context) {
        PlayerEntity player = context.getPlayer();
        if (player != null) {
            player.startUsingItem(context.getHand());
        }
        return ActionResultType.CONSUME;
    }

    @Override
    public UseAction getUseAnimation(ItemStack stack) {
        return UseAction.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public void onUseTick(World level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (remainingUseDuration >= 0 && livingEntity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) livingEntity;
            RayTraceResult hitResult = calculateHitResult(player, level);
            if (hitResult instanceof BlockRayTraceResult && hitResult.getType() == RayTraceResult.Type.BLOCK) {
                BlockRayTraceResult blockHit = (BlockRayTraceResult) hitResult;
                int elapsed = this.getUseDuration(stack) - remainingUseDuration + 1;
                if (elapsed % ANIMATION_DURATION == 5) {
                    BlockPos pos = blockHit.getBlockPos();
                    BlockState state = level.getBlockState(pos);
                    Direction dir = blockHit.getDirection();

                    if (level.isClientSide) {
                        spawnDustParticles(level, blockHit, state);
                    }

                    SoundEvent brushSound = state.getBlock() instanceof SuspiciousBlock
                            ? ((SuspiciousBlock) state.getBlock()).getBrushSound()
                            : SoundEvents.SAND_STEP;
                    level.playSound(player, pos, brushSound, SoundCategory.BLOCKS, 0.8F, 1.1F);

                    if (!level.isClientSide) {
                        TileEntity be = level.getBlockEntity(pos);
                        if (be instanceof SuspiciousBlockEntity) {
                            SuspiciousBlockEntity suspiciousBE = (SuspiciousBlockEntity) be;
                            boolean finished = suspiciousBE.brush(level.getGameTime(), player, dir);
                            if (finished) {
                                SoundEvent doneSound = state.getBlock() instanceof SuspiciousBlock
                                        ? ((SuspiciousBlock) state.getBlock()).getBrushCompletedSound()
                                        : SoundEvents.SAND_BREAK;
                                level.playSound(null, pos, doneSound, SoundCategory.BLOCKS, 1.0F, 1.0F);
                                EquipmentSlotType slot = stack == player.getItemBySlot(EquipmentSlotType.OFFHAND)
                                        ? EquipmentSlotType.OFFHAND
                                        : EquipmentSlotType.MAINHAND;
                                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(slot));
                            }
                        }
                    }
                }
                return;
            }
            livingEntity.releaseUsingItem();
        } else {
            livingEntity.releaseUsingItem();
        }
    }

    private static RayTraceResult calculateHitResult(PlayerEntity player, World level) {
        Vector3d eyePos = player.getEyePosition(1.0F);
        Vector3d look = player.getViewVector(1.0F);
        double reach = player.getAttributeValue(net.minecraftforge.common.ForgeMod.REACH_DISTANCE.get());
        Vector3d end = eyePos.add(look.scale(reach));
        return level.clip(new RayTraceContext(eyePos, end, RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.NONE, player));
    }

    private static void spawnDustParticles(World level, BlockRayTraceResult hitResult, BlockState state) {
        Vector3d loc = hitResult.getLocation();
        BlockParticleData particle = new BlockParticleData(ParticleTypes.BLOCK, state);
        for (int i = 0; i < 6; i++) {
            double dx = (level.random.nextDouble() - 0.5D) * 0.15D;
            double dy = level.random.nextDouble() * 0.15D;
            double dz = (level.random.nextDouble() - 0.5D) * 0.15D;
            level.addParticle(particle, loc.x, loc.y, loc.z, dx, dy, dz);
        }
    }
}
