package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.faction.OathAttachment;
import com.grahambartley.nightborn.guild.build.HunterGrowth;
import com.grahambartley.nightborn.rank.RankLadder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.test.TestContext;

final class TestHunters {

  private TestHunters() {}

  static void unskilled(final TestContext context, final LivingEntity hunter) {
    swear(hunter, ladder(context), 0);
  }

  static void master(final TestContext context, final LivingEntity hunter) {
    final RankLadder ladder = ladder(context);
    swear(hunter, ladder, ladder.size() - 1);
  }

  static void ranked(final TestContext context, final LivingEntity hunter, final int rank) {
    swear(hunter, ladder(context), rank);
  }

  private static void swear(final LivingEntity hunter, final RankLadder ladder, final int rank) {
    OathAttachment.set(hunter, HunterGrowth.sworn(ladder, rank));
  }

  private static RankLadder ladder(final TestContext context) {
    return RankLadder.of(context.getWorld().getRegistryManager());
  }
}
