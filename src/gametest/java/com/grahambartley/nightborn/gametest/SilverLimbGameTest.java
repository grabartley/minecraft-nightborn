package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.LimbKind;
import com.grahambartley.nightborn.dismember.SilverLimbs;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.VampireBane;
import com.grahambartley.nightborn.guild.GuildLimbOrder;
import com.grahambartley.nightborn.guild.GuildMasterEntity;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.village.ClericMending;
import com.grahambartley.nightborn.wheel.WheelEntry;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.GameMode;

public class SilverLimbGameTest implements FabricGameTest {

  static final long HEALED_LONG_AGO = 1000L;
  static final int RITE_WAIT = 80;
  static final int CLIP_WAIT = 30;
  static final Vec3d PLAYER_SPOT = new Vec3d(1.5, 2.0, 1.5);

  @GameTest(templateName = GoreGameTest.ARENA)
  public void fittingUsesOneArmAndTakingItOffGivesOneBack(final TestContext context) {
    final ServerPlayerEntity player = maimed(context, BodyPart.RIGHT_ARM);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(GearItems.SILVER_ARM, 2));
    GearItems.SILVER_ARM.use(context.getWorld(), player, Hand.MAIN_HAND);
    GearItems.SILVER_ARM.use(context.getWorld(), player, Hand.MAIN_HAND);
    context.assertTrue(
        Dismemberment.missing(player, BodyPart.RIGHT_ARM), "the arm seats later in the clip");
    context.runAtTick(
        CLIP_WAIT,
        () -> {
          context.assertTrue(
              Dismemberment.state(player).replaced(BodyPart.RIGHT_ARM), "the arm should be silver");
          context.assertEquals(count(player, GearItems.SILVER_ARM), 1, "silver arms after fitting");
          SilverLimbs.startTakeOff(player);
          SilverLimbs.startTakeOff(player);
        });
    context.runAtTick(
        2 * CLIP_WAIT,
        () -> {
          context.assertTrue(
              Dismemberment.missing(player, BodyPart.RIGHT_ARM), "the arm should be missing again");
          context.assertEquals(
              count(player, GearItems.SILVER_ARM), 2, "silver arms after taking off");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void aCutSilverLegFallsAsOneItemAndNeverBleeds(final TestContext context) {
    final ServerPlayerEntity player = maimed(context, BodyPart.LEFT_LEG);
    SilverLimbs.fit(player, LimbKind.LEG);
    Dismemberment.sever(player, BodyPart.LEFT_LEG);
    context.assertTrue(
        Dismemberment.missing(player, BodyPart.LEFT_LEG), "the leg should be missing");
    context.assertFalse(
        Dismemberment.state(player).bleeding(context.getWorld().getTime()),
        "a silver limb has nothing to bleed");
    context.assertEquals(
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                context.getTestBox(),
                item -> item.getStack().isOf(GearItems.SILVER_LEG))
            .stream()
            .mapToInt(item -> item.getStack().getCount())
            .sum(),
        1,
        "silver legs on the ground");
    context.complete();
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void theGuildMasterTakesHisPriceOnceFromEachOfTwoPlayersInOneTick(
      final TestContext context) {
    final GuildMasterEntity master = context.spawnEntity(GuildMobs.GUILD_MASTER, 3, 2, 3);
    master.setAiDisabled(true);
    final ServerPlayerEntity rich = maimed(context, BodyPart.RIGHT_ARM);
    final ServerPlayerEntity poor = maimed(context, BodyPart.RIGHT_ARM);
    rich.getInventory().insertStack(new ItemStack(Items.EMERALD, 50));
    poor.getInventory().insertStack(new ItemStack(Items.EMERALD, 30));
    final GuildLimbOrder order = new GuildLimbOrder();
    final WheelEntry arm = order.entries(rich, master).getFirst();
    order.perform(rich, master, arm);
    order.perform(rich, master, arm);
    order.perform(poor, master, arm);
    context.assertEquals(count(rich, Items.EMERALD), 50, "nothing is paid before the limb seats");
    context.runAtTick(
        CLIP_WAIT,
        () -> {
          context.assertEquals(count(rich, Items.EMERALD), 10, "emeralds left after one fitting");
          context.assertTrue(
              Dismemberment.state(rich).replaced(BodyPart.RIGHT_ARM),
              "the paying player is fitted");
          context.assertEquals(
              count(poor, Items.EMERALD), 30, "a player who cannot pay keeps it all");
          context.assertTrue(
              Dismemberment.missing(poor, BodyPart.RIGHT_ARM),
              "a player who cannot pay is not fitted");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA, tickLimit = RITE_WAIT + 20)
  public void aClericMendsOneLimbForOneGoldenApple(final TestContext context) {
    final VillagerEntity cleric = context.spawnEntity(EntityType.VILLAGER, 3, 2, 3);
    cleric.setAiDisabled(true);
    cleric.setVillagerData(cleric.getVillagerData().withProfession(VillagerProfession.CLERIC));
    final ServerPlayerEntity player = maimed(context, BodyPart.RIGHT_LEG);
    player.setPosition(cleric.getPos().add(1.0, 0.0, 0.0));
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.GOLDEN_APPLE, 2));
    ClericMending.onUse(player, context.getWorld(), Hand.MAIN_HAND, cleric, null);
    ClericMending.onUse(player, context.getWorld(), Hand.MAIN_HAND, cleric, null);
    context.assertEquals(count(player, Items.GOLDEN_APPLE), 2, "apples kept while the rite runs");
    context.runAtTick(
        RITE_WAIT,
        () -> {
          context.assertFalse(
              Dismemberment.missing(player, BodyPart.RIGHT_LEG), "the leg should be whole");
          context.assertEquals(count(player, Items.GOLDEN_APPLE), 1, "apples left after the rite");
          context.complete();
        });
  }

  @GameTest(templateName = GoreGameTest.ARENA)
  public void aBareSilverSwordArmStrikesAVampireAsSilver(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, 3, 2, 3);
    vampire.setAiDisabled(true);
    final ServerPlayerEntity player = maimed(context, BodyPart.RIGHT_ARM);
    context.assertFalse(
        VampireBane.isSilverBlow(context.getWorld().getDamageSources().playerAttack(player)),
        "a stump strikes as flesh");
    SilverLimbs.fit(player, LimbKind.ARM);
    context.assertTrue(
        VampireBane.isSilverBlow(context.getWorld().getDamageSources().playerAttack(player)),
        "a silver sword arm strikes as silver");
    context.complete();
  }

  private static ServerPlayerEntity maimed(final TestContext context, final BodyPart part) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.changeGameMode(GameMode.SURVIVAL);
    player.getInventory().clear();
    player.refreshPositionAndAngles(context.getAbsolute(PLAYER_SPOT), 0.0F, 0.0F);
    player.setAttached(
        Dismemberment.TYPE,
        BodyState.WHOLE.cut(part, context.getWorld().getTime() - HEALED_LONG_AGO, 0));
    return player;
  }

  private static int count(final ServerPlayerEntity player, final Item item) {
    return player.getInventory().count(item);
  }
}
