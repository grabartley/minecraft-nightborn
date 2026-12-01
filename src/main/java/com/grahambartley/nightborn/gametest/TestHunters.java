package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.faction.OathAttachment;
import com.grahambartley.nightborn.guild.build.HunterGrowth;
import com.grahambartley.nightborn.rank.RankLadder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.test.TestContext;

final class TestHunters {

  private TestHunters() {}

  static void unskilled(final TestContext context, final LivingEntity hunter) {
    swear(context, hunter, 0);
  }

  static void master(final TestContext context, final LivingEntity hunter) {
    swear(context, hunter, ladder(context).size() - 1);
  }

  private static void swear(final TestContext context, final LivingEntity hunter, final int rank) {
    OathAttachment.set(hunter, HunterGrowth.sworn(ladder(context), rank));
  }

  private static RankLadder ladder(final TestContext context) {
    return RankLadder.of(context.getWorld().getRegistryManager());
  }
}
