package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.wheel.CommandWheel;
import net.minecraft.entity.player.PlayerEntity;

public final class HouseWheel {

  private HouseWheel() {}

  static void register() {
    CommandWheel.subject(VampireEntity.class, SkillTree.VAMPIRE)
        .add(new MemberOrders())
        .add(new MemberSeatOrder());
    CommandWheel.subject(PlayerEntity.class, SkillTree.VAMPIRE)
        .add(new HouseInvite())
        .add(new HouseChallengeAction())
        .add(new HouseHandover())
        .add(new HouseLeave());
    CommandWheel.bareHand(VampireEntity.class);
    CommandWheel.bareHand(PlayerEntity.class);
  }
}
