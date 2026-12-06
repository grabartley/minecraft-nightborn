package com.grahambartley.nightborn.guild;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

public record KitBeltWeapon(Identifier item, double drawBeyond, double sheatheWithin) {

  public static final Codec<KitBeltWeapon> CODEC =
      RecordCodecBuilder.<KitBeltWeapon>create(
              instance ->
                  instance
                      .group(
                          Identifier.CODEC.fieldOf("item").forGetter(KitBeltWeapon::item),
                          Codec.doubleRange(0.0, HunterKit.MOST_RANGE)
                              .fieldOf("draw_beyond")
                              .forGetter(KitBeltWeapon::drawBeyond),
                          Codec.doubleRange(0.0, HunterKit.MOST_RANGE)
                              .fieldOf("sheathe_within")
                              .forGetter(KitBeltWeapon::sheatheWithin))
                      .apply(instance, KitBeltWeapon::new))
          .validate(KitBeltWeapon::fits);

  static DataResult<KitBeltWeapon> fits(final KitBeltWeapon weapon) {
    return weapon.sheatheWithin() < weapon.drawBeyond()
        ? DataResult.success(weapon)
        : DataResult.error(
            () ->
                "A belt weapon is sheathed nearer than it is drawn, got sheathe_within "
                    + weapon.sheatheWithin()
                    + " and draw_beyond "
                    + weapon.drawBeyond());
  }

  public boolean drawn(final boolean wasDrawn, final double distance, final boolean reachable) {
    if (!reachable || distance > drawBeyond) {
      return true;
    }
    return wasDrawn && distance > sheatheWithin;
  }
}
