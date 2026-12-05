package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.trick.FormChanges;
import com.grahambartley.nightborn.trick.TrickCasts;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.trick.TrickStamp;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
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
}
