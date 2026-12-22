package com.grahambartley.nightborn.faith;

import com.grahambartley.nightborn.coating.Coatings;
import com.grahambartley.nightborn.skill.CastAim;
import com.grahambartley.nightborn.skill.PowerSight;
import com.grahambartley.nightborn.trap.TrapAllies;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import org.jetbrains.annotations.Nullable;

public final class Wielders {

  private Wielders() {}

  public static Optional<LivingEntity> blessed(
      final LivingEntity caster, final double range, final CastAim cast) {
    return pick(aimsAtAlly(caster, cast), carrying(ally(caster, range, cast)), carrying(caster));
  }

  public static boolean armed(final LivingEntity entity) {
    return entity.getMainHandStack().isIn(Coatings.WEAPONS);
  }

  static <T> Optional<T> pick(@Nullable final T first, @Nullable final T second) {
    return Optional.ofNullable(first).or(() -> Optional.ofNullable(second));
  }

  static <T> Optional<T> pick(
      final boolean aimedAtAlly, @Nullable final T ally, @Nullable final T caster) {
    return aimedAtAlly ? Optional.ofNullable(ally) : pick(ally, caster);
  }

  private static boolean aimsAtAlly(final LivingEntity caster, final CastAim cast) {
    return caster instanceof MobEntity && cast.helped(caster) != caster;
  }

  static boolean blessable(final boolean alive, final boolean seen, final boolean allied) {
    return alive && seen && allied;
  }

  @Nullable
  private static LivingEntity ally(
      final LivingEntity caster, final double range, final CastAim cast) {
    final LivingEntity looked =
        caster instanceof MobEntity ? aimed(caster, cast, range) : PowerSight.looked(caster, range);
    return looked != null
            && blessable(looked.isAlive(), caster.canSee(looked), TrapAllies.allied(caster, looked))
        ? looked
        : null;
  }

  @Nullable
  private static LivingEntity aimed(
      final LivingEntity caster, final CastAim cast, final double range) {
    final LivingEntity aimed = cast.helped(caster);
    return aimed != caster && caster.squaredDistanceTo(aimed) <= range * range ? aimed : null;
  }

  @Nullable
  private static LivingEntity carrying(@Nullable final LivingEntity entity) {
    return entity != null && armed(entity) ? entity : null;
  }
}
