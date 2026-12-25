package com.grahambartley.nightborn.mob.brain;

import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.Wounds;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.mob.Unsticking;
import com.grahambartley.nightborn.sun.DirectSun;
import com.grahambartley.shared.guns.api.GunShooting;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public final class Situations {

  static final Set<Fact> SIGNS =
      Collections.unmodifiableSet(
          EnumSet.of(
              Fact.TARGET_WINDING_UP,
              Fact.TARGET_RUNNING,
              Fact.TARGET_SLOWED,
              Fact.TARGET_AIRBORNE,
              Fact.TARGET_VAMPIRE,
              Fact.TARGET_HUNTER,
              Fact.TARGET_AWARE,
              Fact.TARGET_THREATENING));

  private Situations() {}

  public static Situation read(
      final MobEntity mob, final Intent intent, final Set<Fact> needed, final Vec3d moved) {
    return read(
        mob, intent, needed, moved, readsGroup(needed) ? GroupViews.read(mob) : null, false);
  }

  public static Situation read(
      final MobEntity mob,
      final Intent intent,
      final Set<Fact> needed,
      final Vec3d moved,
      @Nullable final Situation.Group group,
      final boolean windowToolReady) {
    final LivingEntity target = mob.getTarget();
    return new Situation(
        intent,
        new Situation.Self(
            health(mob),
            BloodAttachment.get(mob),
            BatForm.isBat(mob) || WingedForm.on(mob),
            needed.contains(Fact.SUN_ON_ME) && DirectSun.reaches(mob),
            Downed.state(mob) != null,
            Unsticking.stuck(mob),
            needed.contains(Fact.OWN_HELD) && TargetSigns.held(mob),
            body(mob),
            windowToolReady,
            needed.contains(Fact.OWN_RELOADING)
                && (HandCrossbowItem.reloading(mob) || GunShooting.reloading(mob)),
            readsTrick(needed) ? TrickReaches.read(mob, target) : TrickReach.NONE),
        target == null
            ? null
            : TargetSigns.read(
                mob,
                target,
                needed.contains(Fact.TARGET_IN_SIGHT) && mob.canSee(target),
                health(target),
                readsSigns(needed),
                readsTactics(needed),
                moved),
        PlaceViews.read(mob, needed),
        group == null ? Situation.Group.UNKNOWN : group,
        null);
  }

  public static Situation.Body body(final LivingEntity entity) {
    final BodyState state = Dismemberment.state(entity);
    return state.whole() && !state.gashed(entity.getWorld().getTime())
        ? Situation.Body.WHOLE
        : new Situation.Body(state, Wounds.bleeding(entity));
  }

  static boolean readsGroup(final Set<Fact> needed) {
    return !Collections.disjoint(needed, Fact.GROUP);
  }

  static boolean readsTrick(final Set<Fact> needed) {
    return !Collections.disjoint(needed, Fact.TRICK);
  }

  static boolean readsTactics(final Set<Fact> needed) {
    return !Collections.disjoint(needed, Fact.TACTICS);
  }

  static boolean readsSigns(final Set<Fact> needed) {
    return !Collections.disjoint(needed, SIGNS);
  }

  private static float health(final LivingEntity entity) {
    return entity.getMaxHealth() <= 0.0F ? 0.0F : entity.getHealth() / entity.getMaxHealth();
  }
}
