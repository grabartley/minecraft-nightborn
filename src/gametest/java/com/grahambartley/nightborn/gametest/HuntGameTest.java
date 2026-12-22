package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.guild.GuildMasterEntity;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hunt.HuntAttachment;
import com.grahambartley.nightborn.hunt.HuntItems;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public class HuntGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void aVampireWhoKillsAHunterGainsNotoriety(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(2, 2, 4));
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(5, 2, 4));
    hunter.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          hunter.damage(vampire.getDamageSources().playerAttack(vampire), 1000.0F);
          context.assertTrue(hunter.isDead(), "the hunter is killed");
          context.assertEquals(
              HuntAttachment.get(vampire).notoriety(), 1.0, "a lone hunter adds one notoriety");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void aGuildMasterKilledByAPlayerDropsHisSeal(final TestContext context) {
    final ServerPlayerEntity killer = TestPlayers.human(context, new BlockPos(2, 2, 4));
    final GuildMasterEntity master =
        context.spawnEntity(GuildMobs.GUILD_MASTER, new BlockPos(5, 2, 4));
    master.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          master.damage(killer.getDamageSources().playerAttack(killer), 1000.0F);
          context.assertTrue(master.isDead(), "the Guild Master is killed");
          final List<ItemEntity> seals =
              context
                  .getWorld()
                  .getEntitiesByClass(
                      ItemEntity.class,
                      context.getTestBox(),
                      item -> item.getStack().isOf(HuntItems.GUILD_MASTERS_SEAL));
          context.assertEquals(seals.size(), 1, "one seal drops");
          TestPlayers.finish(context, killer);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void aHuntersHandSwingWindsDown(final TestContext context) {
    swingWindsDown(context, context.spawnEntity(GuildMobs.HUNTER, new BlockPos(3, 2, 3)));
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void aGuildMastersHandSwingWindsDown(final TestContext context) {
    swingWindsDown(context, context.spawnEntity(GuildMobs.GUILD_MASTER, new BlockPos(3, 2, 3)));
  }

  private static void swingWindsDown(final TestContext context, final MobEntity mob) {
    mob.setAiDisabled(true);
    mob.swingHand(Hand.MAIN_HAND);
    context.assertTrue(mob.handSwinging, "the swing starts");
    context.runAtTick(
        10,
        () -> {
          context.assertFalse(mob.handSwinging, "the swing winds down");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void theBellWithoutASealOnlyRings(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(4, 2, 4));
    vampire.setStackInHand(Hand.MAIN_HAND, new ItemStack(HuntItems.HUNTERS_BELL));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          HuntItems.HUNTERS_BELL.use(context.getWorld(), vampire, Hand.MAIN_HAND);
          context.assertTrue(
              vampire.getMainHandStack().isOf(HuntItems.HUNTERS_BELL), "the bell is never used up");
          context.assertFalse(
              vampire.hasAttached(HuntAttachment.CALL),
              "nobody answers a bell rung without a seal");
          TestPlayers.finish(context, vampire);
        });
  }
}
