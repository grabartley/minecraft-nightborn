package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.EldestEntity;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.occult.MistForm;
import com.grahambartley.nightborn.occult.MistState;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.TreeProgress;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.trick.FormChanges;
import com.grahambartley.nightborn.trick.TrickCasts;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.trick.TrickStamp;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class TrickCastGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int START = 5;
  static final int WINDUP_TICKS = 20;
  static final int LANDED = START + WINDUP_TICKS + 12;
  static final int CHANGE_TICKS = 6;

  private static ItemStack loose(final LivingEntity holder) {
    final ItemStack chain = new ItemStack(TrickItems.SILVER_CHAIN);
    chain.set(TrickComponents.FORM, TrickForm.LONG);
    TrickStamp.stamp(chain, holder.getRegistryManager());
    holder.equipStack(EquipmentSlot.MAINHAND, chain);
    return chain;
  }

  @GameTest(templateName = ARENA, tickLimit = LANDED + 5)
  public void aCastChainPinsAndGroundsAVampire(final TestContext context) {
    final HunterEntity hunter = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(4, 2, 1));
    hunter.setAiDisabled(true);
    TestHunters.unskilled(context, hunter);
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, new BlockPos(4, 2, 7));
    vampire.setAiDisabled(true);
    vampire.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
    final ItemStack[] chain = {ItemStack.EMPTY};
    final float[] health = {0.0F};
    context.runAtTick(
        START,
        () -> {
          chain[0] = loose(hunter);
          hunter.setTarget(vampire);
          BloodAttachment.set(vampire, 0);
          health[0] = vampire.getHealth();
          context.assertTrue(TrickCasts.start(hunter), "the hunter winds up a cast");
        });
    context.runAtTick(
        LANDED,
        () -> {
          context.assertTrue(Holds.pinned(vampire), "the chain pins the vampire");
          context.assertTrue(Grounding.on(vampire), "the chain holds the vampire on the ground");
          context.assertTrue(vampire.getHealth() < health[0], "the hook bites");
          context.assertTrue(
              TrickComponents.form(chain[0]) == TrickForm.SHORT, "the chain coils itself again");
          context.assertTrue(TrickCasts.cooling(hunter), "the chain will not fly again yet");
          context.complete();
        });
  }

  @GameTest(templateName = ARENA, tickLimit = LANDED + CHANGE_TICKS + 5)
  public void aChainThatHasFlownWillNotShakeLooseUntilItIsReady(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final ItemStack[] chain = {ItemStack.EMPTY};
    context.runAtTick(
        START,
        () -> {
          chain[0] = loose(player);
          context.assertTrue(TrickCasts.start(player), "the player winds up a cast");
        });
    context.runAtTick(
        LANDED,
        () -> {
          context.assertTrue(
              TrickComponents.form(chain[0]) == TrickForm.SHORT, "a missed cast coils itself");
          context.assertTrue(
              player.getItemCooldownManager().isCoolingDown(TrickItems.SILVER_CHAIN),
              "the chain shows its wait");
          FormChanges.press(player);
        });
    context.runAtTick(
        LANDED + CHANGE_TICKS + 1,
        () -> {
          context.assertTrue(
              TrickComponents.form(chain[0]) == TrickForm.SHORT,
              "the chain will not shake loose while it waits");
          context.complete();
        });
  }

  private static VampireEntity still(final TestContext context, final BlockPos at) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, at);
    vampire.setAiDisabled(true);
    vampire.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
    return vampire;
  }

  private static void castAt(final ServerPlayerEntity hunter, final LivingEntity target) {
    loose(hunter);
    hunter.lookAt(EntityAnchorArgumentType.EntityAnchor.EYES, target.getBoundingBox().getCenter());
    TrickCasts.start(hunter);
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + WINDUP_TICKS + 20)
  public void aCastPullsABatOutOfTheAirAndPinsIt(final TestContext context) {
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(4, 2, 1));
    final VampireEntity bat = still(context, new BlockPos(4, 3, 6));
    SkillAttachment.set(
        bat,
        SkillTree.VAMPIRE,
        TreeProgress.EMPTY
            .withEarned(20)
            .buy(
                Identifier.of(Nightborn.MOD_ID, "beast/beast_blood"),
                1,
                Identifier.of(Nightborn.MOD_ID, "beast"))
            .buy(Identifier.of(Nightborn.MOD_ID, "beast/bat_form"), 1, null));
    BloodAttachment.set(bat, 20);
    context.runAtTick(TestPlayers.READY - 5, () -> BatForm.enter(bat));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          context.assertTrue(BatForm.isBat(bat), "the vampire is a bat before the cast");
          castAt(hunter, bat);
        });
    context.runAtTick(
        TestPlayers.READY + WINDUP_TICKS + 12,
        () -> {
          context.assertFalse(BatForm.isBat(bat), "the chain forces it out of bat form");
          context.assertTrue(Grounding.on(bat), "the chain drags it to the ground");
          context.assertTrue(Holds.pinned(bat), "the chain pins it");
          TestPlayers.finish(context, hunter);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + WINDUP_TICKS + 20)
  public void aCastPassesThroughMist(final TestContext context) {
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(4, 2, 1));
    final VampireEntity mist = still(context, new BlockPos(4, 2, 6));
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          mist.setAttached(MistForm.TYPE, new MistState(context.getWorld().getTime() + 200, 2.0F));
          castAt(hunter, mist);
        });
    context.runAtTick(
        TestPlayers.READY + WINDUP_TICKS + 12,
        () -> {
          context.assertFalse(Holds.pinned(mist), "the chain passes through the mist");
          context.assertFalse(Grounding.on(mist), "nothing is dragged down");
          TestPlayers.finish(context, hunter);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + WINDUP_TICKS + 20)
  public void aCastBringsABossDownButNeverHoldsIt(final TestContext context) {
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(4, 2, 1));
    final EldestEntity eldest = context.spawnEntity(NightbornMobs.ELDEST, new BlockPos(4, 2, 6));
    eldest.setAiDisabled(true);
    context.runAtTick(TestPlayers.READY, () -> castAt(hunter, eldest));
    context.runAtTick(
        TestPlayers.READY + WINDUP_TICKS + 12,
        () -> {
          context.assertTrue(Grounding.on(eldest), "the boss is brought down");
          context.assertFalse(Holds.still(eldest), "the boss is never held");
          TestPlayers.finish(context, hunter);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + WINDUP_TICKS + 20)
  public void aWallStopsTheChain(final TestContext context) {
    final ServerPlayerEntity hunter = TestPlayers.hunter(context, new BlockPos(4, 2, 1));
    final VampireEntity vampire = still(context, new BlockPos(4, 2, 7));
    for (int x = 1; x <= 7; x++) {
      for (int y = 2; y <= 3; y++) {
        context.setBlockState(new BlockPos(x, y, 4), Blocks.STONE);
      }
    }
    context.runAtTick(TestPlayers.READY, () -> castAt(hunter, vampire));
    context.runAtTick(
        TestPlayers.READY + WINDUP_TICKS + 12,
        () -> {
          context.assertFalse(Holds.pinned(vampire), "the chain needs a clear line");
          context.assertTrue(
              TrickComponents.form(hunter.getMainHandStack()) == TrickForm.SHORT,
              "a stopped cast coils itself");
          TestPlayers.finish(context, hunter);
        });
  }
}
