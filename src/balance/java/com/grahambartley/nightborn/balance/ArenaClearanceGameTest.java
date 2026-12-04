package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class ArenaClearanceGameTest implements FabricGameTest {

  private static final String ARENA = "nightborn:vampire_arena";

  @GameTest(templateName = ARENA, batchId = "balance-clearance", tickLimit = 10)
  public void aClearedArenaTakesEveryFighterWhereverItStrayed(final TestContext context) {
    final HunterEntity inside = hunter(context, new BlockPos(1, 2, 1));
    final HunterEntity strayed = hunter(context, new BlockPos(7, 2, 7));
    final HunterEntity bystander = hunter(context, new BlockPos(6, 2, 7));
    final Box ground = new Box(context.getAbsolutePos(new BlockPos(2, 2, 2))).expand(1.5);
    ArenaClearance.clear(context.getWorld(), ground, List.of(inside, strayed));
    context.assertTrue(inside.isRemoved(), "the fighter inside the arena is gone");
    context.assertTrue(strayed.isRemoved(), "the fighter that strayed out is gone");
    context.assertFalse(bystander.isRemoved(), "a mob outside that never fought stays");
    context.complete();
  }

  private static HunterEntity hunter(final TestContext context, final BlockPos pos) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, pos);
    hunter.setAiDisabled(true);
    return hunter;
  }
}
