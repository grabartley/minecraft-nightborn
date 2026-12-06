package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.accessory.WornDamage;
import com.grahambartley.nightborn.accessory.WornStrikes;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.faction.FeudScale;
import com.grahambartley.nightborn.gear.WindowBlows;
import com.grahambartley.nightborn.mind.BloodTithe;
import com.grahambartley.nightborn.mob.combat.BesetBlows;
import com.grahambartley.nightborn.occult.MistForm;
import com.grahambartley.nightborn.seeker.MarkedBlows;
import com.grahambartley.nightborn.slayer.SlayerBlows;
import com.grahambartley.nightborn.trap.PinnedBlows;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

public final class DamageTaken {

  public static final float LEAST_SHARE = 0.2F;

  private DamageTaken() {}

  public static float scale(
      final LivingEntity entity, final DamageSource source, final float incoming) {
    if (entity.getWorld().isClient) {
      return incoming;
    }
    if (incoming <= 0.0F) {
      return BloodTithe.share(entity, incoming);
    }
    final float amount =
        BesetBlows.scale(entity, source, FeudScale.scale(entity, source, incoming));
    final float raised =
        MarkedBlows.scale(
            entity,
            source,
            PinnedBlows.scale(
                entity,
                source,
                WindowBlows.scale(
                    entity,
                    source,
                    SlayerBlows.scale(entity, source, WornStrikes.scale(entity, source, amount)))));
    final float worn = WornDamage.scale(entity, source, raised);
    final float formed = MistForm.harm(entity, source, worn * WingedForm.damageTaken(entity));
    final float kept = BloodTithe.share(entity, formed);
    final float taken = floored(amount, kept);
    if (taken > kept) {
      BloodTithe.settle(entity, formed, taken);
    }
    return taken;
  }

  public static float floored(final float original, final float reduced) {
    return Math.max(reduced, original * LEAST_SHARE);
  }
}
