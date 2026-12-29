package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.faction.Allies;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

final class MusketoonAim {

  private MusketoonAim() {}

  static <T extends MobEntity & GuildFighter> boolean clear(
      final T hunter, final LivingEntity target) {
    final Vec3d eye = hunter.getEyePos();
    final Vec3d aim = target.getBoundingBox().getCenter().subtract(eye);
    final double half =
        GunInfo.held(hunter, Hand.OFF_HAND, hunter.belt().gun())
            .map(gun -> gun.stats().get(GunStat.CONE))
            .orElse(0.0);
    final double reach = ServerConfigService.current().guns().musketoonClearBlocks();
    return hunter
        .getWorld()
        .getEntitiesByClass(
            LivingEntity.class,
            new Box(eye, eye).expand(reach),
            other ->
                other != hunter
                    && other != target
                    && other.isAlive()
                    && Allies.allied(hunter, other))
        .stream()
        .noneMatch(
            ally ->
                inside(
                    eye,
                    aim,
                    half,
                    ally.getBoundingBox().getCenter(),
                    ally.getWidth() / 2.0,
                    reach));
  }

  private static boolean inside(
      final Vec3d origin,
      final Vec3d aim,
      final double halfAngleDegrees,
      final Vec3d point,
      final double radius,
      final double reach) {
    final Vec3d to = point.subtract(origin);
    final double distance = to.length();
    if (distance - radius > reach) {
      return false;
    }
    if (distance <= radius) {
      return true;
    }
    final double off =
        Math.toDegrees(
            Math.acos(Math.clamp(to.normalize().dotProduct(aim.normalize()), -1.0, 1.0)));
    final double width = Math.toDegrees(Math.asin(Math.min(1.0, radius / distance)));
    return off - width <= halfAngleDegrees;
  }
}
