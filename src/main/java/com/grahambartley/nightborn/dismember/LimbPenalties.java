package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.occult.MistForm;
import com.grahambartley.nightborn.vampire.Modifiers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier.Operation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;

public final class LimbPenalties {

  static final Identifier SLOWER = Identifier.of(Nightborn.MOD_ID, "lost_limb_speed");
  static final Identifier LOWER = Identifier.of(Nightborn.MOD_ID, "lost_limb_jump");
  static final Identifier CLUMSIER = Identifier.of(Nightborn.MOD_ID, "lost_limb_attack_speed");
  static final Identifier NEARER = Identifier.of(Nightborn.MOD_ID, "lost_limb_reach");
  static final Identifier CLAMBER = Identifier.of(Nightborn.MOD_ID, "lost_limb_step");

  private LimbPenalties() {}

  public static LimbCost cost(final LivingEntity entity) {
    return LimbCostData.costs(entity.getWorld().getRegistryManager())
        .total(
            LimbLosses.of(Dismemberment.state(entity), Handedness.natural(entity), aloft(entity)));
  }

  public static boolean aloft(final LivingEntity entity) {
    return BatForm.isBat(entity)
        || MistForm.on(entity)
        || Levitation.isLevitating(entity)
        || entity.isFallFlying();
  }

  public static Box attackBox(final MobEntity mob, final Box attack) {
    if (!mob.hasAttached(Dismemberment.TYPE)) {
      return attack;
    }
    final double loss = cost(mob).reachLoss((attack.getLengthX() - mob.getWidth()) / 2.0);
    return loss > 0.0 ? attack.contract(loss, 0.0, loss) : attack;
  }

  public static void apply(final LivingEntity entity) {
    final LimbCost cost = cost(entity);
    Modifiers.set(
        entity,
        EntityAttributes.GENERIC_MOVEMENT_SPEED,
        SLOWER,
        cost.movementSpeed(),
        Operation.ADD_MULTIPLIED_TOTAL);
    Modifiers.set(
        entity,
        EntityAttributes.GENERIC_JUMP_STRENGTH,
        LOWER,
        cost.jumpStrength(),
        Operation.ADD_MULTIPLIED_TOTAL);
    Modifiers.set(
        entity,
        EntityAttributes.GENERIC_ATTACK_SPEED,
        CLUMSIER,
        cost.attackSpeed(),
        Operation.ADD_MULTIPLIED_TOTAL);
    Modifiers.set(
        entity,
        EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,
        NEARER,
        cost.reach(),
        Operation.ADD_MULTIPLIED_TOTAL);
    Modifiers.set(
        entity,
        EntityAttributes.GENERIC_STEP_HEIGHT,
        CLAMBER,
        cost.stepHeight(),
        Operation.ADD_VALUE);
    if (!cost.sprint() && entity.isSprinting()) {
      entity.setSprinting(false);
    }
  }

  public static boolean sprintBarred(final LivingEntity entity) {
    return entity.hasAttached(Dismemberment.TYPE) && !cost(entity).sprint();
  }

  public static int meleeCooldown(final LivingEntity entity, final int baseTicks) {
    return entity.hasAttached(Dismemberment.TYPE) ? cost(entity).cooldown(baseTicks) : baseTicks;
  }
}
