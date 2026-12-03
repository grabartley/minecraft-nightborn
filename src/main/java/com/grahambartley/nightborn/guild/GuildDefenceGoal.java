package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class GuildDefenceGoal extends ActiveTargetGoal<MobEntity> {

  public static final TagKey<EntityType<?>> LEFT_ALONE =
      TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(Nightborn.MOD_ID, "guild_leaves_alone"));

  public <T extends MobEntity & GuildFighter> GuildDefenceGoal(final T fighter) {
    super(fighter, MobEntity.class, true, GuildFoes::threatens);
  }

  public static boolean defends(
      final boolean hostile,
      final boolean leftAlone,
      final boolean attacksMember,
      final boolean guild) {
    return hostile && !leftAlone && attacksMember && !guild;
  }
}
