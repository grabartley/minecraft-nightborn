package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.fight.WindUps;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.Gestures;
import com.grahambartley.nightborn.mob.VampirePose;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.slayer.Charges;
import com.grahambartley.nightborn.sound.NightbornSounds;
import com.grahambartley.nightborn.vampire.Vampires;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

public final class HandShots {

  public static final AttachmentType<HandShotMark> TYPE =
      AttachmentRegistry.create(
          Identifier.of(Nightborn.MOD_ID, "hand_shot"),
          builder ->
              builder
                  .persistent(HandShotMark.CODEC)
                  .syncWith(HandShotMark.PACKET_CODEC, AttachmentSyncPredicate.all()));

  private HandShots() {}

  static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (victim, source, base, taken, blocked) -> struck(victim, source, blocked));
  }

  public static void mark(final Entity shot, final int trueBlocks) {
    shot.setAttached(TYPE, HandShotMark.at(shot.getPos(), trueBlocks));
  }

  public static boolean marked(final Entity shot) {
    return shot != null && shot.hasAttached(TYPE);
  }

  public static void landsThroughImmunity(final Entity shot, final Entity target) {
    if (marked(shot) && target instanceof LivingEntity living) {
      living.timeUntilRegen = 0;
    }
  }

  public static double gravity(final Entity shot, final double usual) {
    final HandShotMark mark = shot.getAttached(TYPE);
    return mark == null ? usual : mark.gravity(shot.getPos());
  }

  private static void struck(
      final LivingEntity victim, final DamageSource source, final boolean blocked) {
    if (!(source.getAttacker() instanceof LivingEntity shooter)
        || !HandShot.interrupts(
            blocked,
            marked(source.getSource()),
            Vampires.isVampire(victim),
            WindUps.windingUp(victim))
        || !Holds.open(
            shooter, victim, ServerConfigService.current().gear().handCrossbowStaggerTicks())) {
      return;
    }
    Pounces.stop(victim);
    Charges.clear(victim);
    if (victim instanceof MobEntity mob) {
      Holds.stillGoals(mob);
    }
    Gestures.show(victim, VampirePose.SMALL_FLINCH);
    victim
        .getWorld()
        .playSound(
            null,
            victim.getBlockPos(),
            NightbornSounds.HAND_CROSSBOW_INTERRUPT,
            SoundCategory.PLAYERS,
            1.0F,
            1.0F);
    HandCrossbowEvents.INTERRUPTED.invoker().interrupted(shooter, victim);
  }
}
