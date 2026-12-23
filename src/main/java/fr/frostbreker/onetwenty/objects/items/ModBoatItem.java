package fr.frostbreker.onetwenty.objects.items;

import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import net.minecraft.stats.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.util.EntityPredicates;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.world.World;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;

import java.util.List;
import java.util.function.Predicate;

public class ModBoatItem extends Item {
    private static final Predicate<Entity> ENTITY_PREDICATE =
            EntityPredicates.NO_SPECTATORS.and(Entity::isPickable);
    private final ModBoatEntity.Type type;
    private final boolean hasChest;

    public ModBoatItem(boolean hasChest, ModBoatEntity.Type type, Properties properties) {
        super(properties);
        this.hasChest = hasChest;
        this.type = type;
    }

    @Override
    public ActionResult<ItemStack> use(World level, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        RayTraceResult hitResult = getPlayerPOVHitResult(level, player, RayTraceContext.FluidMode.ANY);
        if (hitResult.getType() == RayTraceResult.Type.MISS) {
            return ActionResult.pass(stack);
        }

        Vector3d viewVector = player.getViewVector(1.0F);
        List<Entity> entities = level.getEntities(player,
                player.getBoundingBox().expandTowards(viewVector.scale(5.0D)).inflate(1.0D),
                ENTITY_PREDICATE);
        if (!entities.isEmpty()) {
            Vector3d eyePos = player.getEyePosition(1.0F);
            for (Entity entity : entities) {
                AxisAlignedBB aabb = entity.getBoundingBox().inflate(entity.getPickRadius());
                if (aabb.contains(eyePos)) {
                    return ActionResult.pass(stack);
                }
            }
        }

        if (hitResult.getType() == RayTraceResult.Type.BLOCK) {
            ModBoatEntity boat = this.hasChest
                    ? new ModChestBoatEntity(level, hitResult.getLocation().x, hitResult.getLocation().y, hitResult.getLocation().z)
                    : new ModBoatEntity(level, hitResult.getLocation().x, hitResult.getLocation().y, hitResult.getLocation().z);
            boat.setVariant(this.type);
            boat.yRot = player.yRot;
            if (!level.noCollision(boat, boat.getBoundingBox())) {
                return ActionResult.fail(stack);
            }
            if (!level.isClientSide) {
                level.addFreshEntity(boat);
                if (!player.abilities.instabuild) {
                    stack.shrink(1);
                }
            }
            player.awardStat(Stats.ITEM_USED.get(this));
            return ActionResult.sidedSuccess(stack, level.isClientSide());
        }
        return ActionResult.pass(stack);
    }

}
