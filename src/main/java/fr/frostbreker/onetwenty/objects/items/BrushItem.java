package fr.frostbreker.onetwenty.objects.items;

import fr.frostbreker.onetwenty.objects.blocks.SuspiciousBlockEntity;
import fr.frostbreker.onetwenty.objects.blocks.custom.SuspiciousBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class BrushItem extends Item {
    public static final int ANIMATION_DURATION = 10;
    private static final int USE_DURATION = 200;

    public BrushItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null) {
            player.startUsingItem(context.getHand());
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (remainingUseDuration >= 0 && livingEntity instanceof Player player) {
            HitResult hitResult = calculateHitResult(player, level);
            if (hitResult instanceof BlockHitResult blockHit && hitResult.getType() == HitResult.Type.BLOCK) {
                int elapsed = this.getUseDuration(stack) - remainingUseDuration + 1;
                if (elapsed % ANIMATION_DURATION == 5) {
                    BlockPos pos = blockHit.getBlockPos();
                    BlockState state = level.getBlockState(pos);
                    Direction dir = blockHit.getDirection();

                    if (level.isClientSide) {
                        spawnDustParticles(level, blockHit, state);
                    }

                    SoundEvent brushSound = state.getBlock() instanceof SuspiciousBlock suspicious
                            ? suspicious.getBrushSound()
                            : SoundEvents.SAND_STEP;
                    level.playSound(player, pos, brushSound, SoundSource.BLOCKS, 0.8F, 1.1F);

                    if (!level.isClientSide) {
                        BlockEntity be = level.getBlockEntity(pos);
                        if (be instanceof SuspiciousBlockEntity suspiciousBE) {
                            boolean finished = suspiciousBE.brush(level.getGameTime(), player, dir);
                            if (finished) {
                                SoundEvent doneSound = state.getBlock() instanceof SuspiciousBlock suspicious
                                        ? suspicious.getBrushCompletedSound()
                                        : SoundEvents.SAND_BREAK;
                                level.playSound(null, pos, doneSound, SoundSource.BLOCKS, 1.0F, 1.0F);
                                EquipmentSlot slot = stack == player.getItemBySlot(EquipmentSlot.OFFHAND)
                                        ? EquipmentSlot.OFFHAND
                                        : EquipmentSlot.MAINHAND;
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

    private static HitResult calculateHitResult(Player player, Level level) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        double reach = player.getReachDistance();
        Vec3 end = eyePos.add(look.scale(reach));
        return level.clip(new ClipContext(eyePos, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
    }

    private static void spawnDustParticles(Level level, BlockHitResult hitResult, BlockState state) {
        Vec3 loc = hitResult.getLocation();
        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, state);
        for (int i = 0; i < 6; i++) {
            double dx = (level.random.nextDouble() - 0.5D) * 0.15D;
            double dy = level.random.nextDouble() * 0.15D;
            double dz = (level.random.nextDouble() - 0.5D) * 0.15D;
            level.addParticle(particle, loc.x, loc.y, loc.z, dx, dy, dz);
        }
    }
}
