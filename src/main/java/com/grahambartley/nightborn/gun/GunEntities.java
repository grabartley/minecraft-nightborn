package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class GunEntities {

  public static final EntityType<BallEntity> BALL =
      Registry.register(
          Registries.ENTITY_TYPE,
          Identifier.of(Nightborn.MOD_ID, "ball"),
          EntityType.Builder.<BallEntity>create(BallEntity::new, SpawnGroup.MISC)
              .dimensions(0.15F, 0.15F)
              .maxTrackingRange(4)
              .trackingTickInterval(20)
              .build("ball"));

  public static final EntityType<ShotEntity> SHOT =
      Registry.register(
          Registries.ENTITY_TYPE,
          Identifier.of(Nightborn.MOD_ID, "shot"),
          EntityType.Builder.<ShotEntity>create(ShotEntity::new, SpawnGroup.MISC)
              .dimensions(0.1F, 0.1F)
              .maxTrackingRange(4)
              .trackingTickInterval(20)
              .build("shot"));

  private GunEntities() {}

  public static void register() {}
}
