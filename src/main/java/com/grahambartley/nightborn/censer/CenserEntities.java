package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class CenserEntities {

  private static final String CENSER_SMOKE_ID = "censer_smoke";

  public static final EntityType<CenserSmokeEntity> CENSER_SMOKE =
      Registry.register(
          Registries.ENTITY_TYPE,
          Identifier.of(Nightborn.MOD_ID, CENSER_SMOKE_ID),
          EntityType.Builder.<CenserSmokeEntity>create(CenserSmokeEntity::new, SpawnGroup.MISC)
              .dimensions(2.5F, 2.5F)
              .makeFireImmune()
              .maxTrackingRange(8)
              .trackingTickInterval(10)
              .disableSaving()
              .disableSummon()
              .build(CENSER_SMOKE_ID));

  private CenserEntities() {}

  static void register() {}
}
