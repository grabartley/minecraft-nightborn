package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.config.MusketoonSettings;
import com.grahambartley.nightborn.faction.Allies;
import com.grahambartley.nightborn.gun.MusketoonItem;
import com.grahambartley.nightborn.gun.PelletCone;
import com.grahambartley.nightborn.server.ServerConfigService;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class MusketoonAim {

  private MusketoonAim() {}

  public static boolean clear(final MobEntity hunter, final LivingEntity target) {
    final MusketoonSettings settings = ServerConfigService.current().musketoon();
    final Vec3d eye = hunter.getEyePos();
    final Vec3d aim = target.getBoundingBox().getCenter().subtract(eye);
    final double half = settings.cone(MusketoonItem.crowded(hunter.getMainHandStack()));
    final double reach = settings.clearBlocks();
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
                PelletCone.inside(
                    eye,
                    aim,
                    half,
                    ally.getBoundingBox().getCenter(),
                    ally.getWidth() / 2.0,
                    reach));
  }
}
