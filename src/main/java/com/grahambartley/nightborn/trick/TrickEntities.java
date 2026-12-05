package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class TrickEntities {

  private static final String CAST_CHAIN_ID = "cast_chain";

  public static final EntityType<CastChainEntity> CAST_CHAIN =
      Registry.register(
          Registries.ENTITY_TYPE,
          Identifier.of(Nightborn.MOD_ID, CAST_CHAIN_ID),
          EntityType.Builder.<CastChainEntity>create(CastChainEntity::new, SpawnGroup.MISC)
              .dimensions(0.4F, 0.4F)
              .maxTrackingRange(4)
              .trackingTickInterval(1)
              .disableSaving()
              .disableSummon()
              .build(CAST_CHAIN_ID));

  private TrickEntities() {}

  static void register() {}
}
