package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.accessory.WornStores;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.gear.ShotEvents;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.raid.HouseNoise;
import com.grahambartley.nightborn.raid.NoiseAct;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.Pounces;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.shared.guns.api.GunEvents;
import net.minecraft.entity.LivingEntity;

public final class GunFeatures {

  private GunFeatures() {}

  public static void register() {
    GunItems.register();
    GunEvents.CUE.register(GunCues::shown);
    GunEvents.FIRED.register(GunFeatures::fired);
    GunEvents.HIT.register(GunFeatures::hit);
    GunEvents.STATS.register((holder, gun, stats) -> GunEnchantments.applied(gun, stats));
    GunEvents.WORN_SUPPLIES.register(
        player -> WornStores.worn(player).stream().map(WornStores.WornStore::stack).toList());
  }

  private static void fired(final GunEvents.Shot shot) {
    if (shot.gun().getItem() instanceof WheellockItem gun) {
      HouseNoise.make(
          shot.shooter(), Guns.scatters(shot.stats()) ? NoiseAct.MUSKETOON_SHOT : NoiseAct.SHOT);
      ShotEvents.SHOT.invoker().shot(shot.shooter(), gun);
    }
  }

  private static double hit(final GunEvents.Hit hit, final double damage) {
    if (hit.knocked()
        && hit.target() instanceof LivingEntity target
        && Vampires.isVampire(target)
        && inFlight(target)) {
      Pounces.stop(target);
      Grounding.start(target, ServerConfigService.current().guns().musketoonGroundTicks());
    }
    return damage;
  }

  private static boolean inFlight(final LivingEntity target) {
    return !target.isOnGround()
        || Pounces.pouncing(target)
        || BatForm.isBat(target)
        || WingedForm.on(target)
        || Levitation.isLevitating(target);
  }
}
