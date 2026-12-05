package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.age.Ageing;
import com.grahambartley.nightborn.blood.BloodQuality;
import com.grahambartley.nightborn.decor.ChaliceBlock;
import com.grahambartley.nightborn.decor.ChaliceBlood;
import com.grahambartley.nightborn.decor.ChaliceContents;
import com.grahambartley.nightborn.decor.DecorBlocks;
import com.grahambartley.nightborn.house.BloodStore;
import com.grahambartley.nightborn.house.ChaliceInvitation;
import com.grahambartley.nightborn.house.GuestAsking;
import com.grahambartley.nightborn.house.House;
import com.grahambartley.nightborn.house.HouseFounding;
import com.grahambartley.nightborn.house.HouseRules;
import com.grahambartley.nightborn.house.Houses;
import com.grahambartley.nightborn.house.MemberLife;
import com.grahambartley.nightborn.house.MemberOrder;
import com.grahambartley.nightborn.house.MemberOrders;
import com.grahambartley.nightborn.house.MemberSeatOrder;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.servant.Stance;
import com.grahambartley.nightborn.structure.HouseholdRoll;
import com.grahambartley.nightborn.wheel.CommandWheel;
import com.grahambartley.nightborn.wheel.WheelEntry;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;

public final class HouseGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final int ADULT = 1;
  static final Identifier FLEDGLING = Identifier.of("nightborn", "fledgling");
  static final BlockPos LORD_AT = new BlockPos(4, 2, 4);
  static final BlockPos GUEST_AT = new BlockPos(5, 2, 5);
  static final BlockPos OLD_HOME = new BlockPos(6, 2, 6);

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void anAdultLyingInTheirOwnCoffinFoundsAHouse(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final BlockPos head = CoffinStage.coffin(context, new BlockPos(1, 2, 1), Direction.EAST);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Ageing.setRank(lord, ADULT);
          final BlockPos absolute = context.getAbsolutePos(head);
          context.assertEquals(
              HouseFounding.lieDown(lord, absolute),
              HouseRules.Founding.FOUND,
              "an adult founds a house");
          context.assertEquals(
              Houses.get(context.getWorld().getServer())
                  .ledBy(lord.getUuid())
                  .flatMap(House::anchor),
              Optional.of(GlobalPos.create(context.getWorld().getRegistryKey(), absolute)),
              "the house stands at the coffin");
          TestPlayers.finish(context, lord);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void aFullChaliceBringsAYoungerVampireIntoTheHouse(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final VampireEntity guest = fledgling(context);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Ageing.setRank(lord, ADULT);
          final World world = context.getWorld();
          final GlobalPos oldHome =
              GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(OLD_HOME));
          final HouseholdRoll roll = HouseholdRoll.get(context.getWorld().getServer());
          roll.enlist(oldHome, guest.getUuid());
          final Houses houses = Houses.get(context.getWorld().getServer());
          houses.put(
              House.founded(
                  lord.getUuid(),
                  GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(LORD_AT))));
          lord.setStackInHand(Hand.MAIN_HAND, fullChalice());
          context.assertEquals(invite(lord, guest), ActionResult.SUCCESS, "the chalice is used");
          context.assertTrue(
              houses.ledBy(lord.getUuid()).orElseThrow().npcs().contains(guest.getUuid()),
              "the vampire is counted in the house");
          context.assertTrue(roll.record(oldHome).gone(), "it is gone from its old household");
          context.assertEquals(
              guest.householdTie().lord(), Optional.of(lord.getUuid()), "it serves the lord");
          context.assertTrue(
              ChaliceBlock.contents(lord.getMainHandStack()).empty(), "the invitation empties it");
          TestPlayers.finish(context, lord);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void aVampireAskedBareHandedAnswersButStaysWhereItIs(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final VampireEntity guest = fledgling(context);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Ageing.setRank(lord, ADULT);
          final World world = context.getWorld();
          final Houses houses = Houses.get(context.getWorld().getServer());
          houses.put(
              House.founded(
                  lord.getUuid(),
                  GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(LORD_AT))));
          lord.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
          context.assertEquals(
              GuestAsking.onUse(lord, world, Hand.MAIN_HAND, guest, null),
              ActionResult.SUCCESS,
              "the vampire answers a bare hand");
          context.assertTrue(guest.householdTie().lord().isEmpty(), "asking alone brings no one");
          context.assertFalse(
              houses.ledBy(lord.getUuid()).orElseThrow().npcs().contains(guest.getUuid()),
              "the house does not count it");
          TestPlayers.finish(context, lord);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void aFledglingLordCannotTakeAMember(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final VampireEntity guest = fledgling(context);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          final World world = context.getWorld();
          final Houses houses = Houses.get(context.getWorld().getServer());
          houses.put(
              House.founded(
                  lord.getUuid(),
                  GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(LORD_AT))));
          guest.becomeStage(FLEDGLING);
          Ageing.setRank(lord, ADULT);
          lord.setStackInHand(Hand.MAIN_HAND, fullChalice());
          invite(lord, guest);
          final VampireEntity second = fledgling(context);
          lord.setStackInHand(Hand.MAIN_HAND, fullChalice());
          invite(lord, second);
          final VampireEntity third = fledgling(context);
          lord.setStackInHand(Hand.MAIN_HAND, fullChalice());
          invite(lord, third);
          context.assertEquals(
              houses.ledBy(lord.getUuid()).orElseThrow().size(), 2, "an adult's house holds two");
          context.assertTrue(third.householdTie().lord().isEmpty(), "the third stays where it was");
          context.assertFalse(
              ChaliceBlock.contents(lord.getMainHandStack()).empty(),
              "a refused chalice stays full");
          TestPlayers.finish(context, lord);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void theLordOrdersAMemberFromTheWheel(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final ServerPlayerEntity stranger = TestPlayers.vampire(context, new BlockPos(3, 2, 5));
    final VampireEntity guest = fledgling(context);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Ageing.setRank(lord, ADULT);
          final World world = context.getWorld();
          Houses.get(context.getWorld().getServer())
              .put(
                  House.founded(
                      lord.getUuid(),
                      GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(LORD_AT))));
          lord.setStackInHand(Hand.MAIN_HAND, fullChalice());
          invite(lord, guest);
          lord.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
          context.assertFalse(
              WheelUse.forge(stranger, guest, MemberOrders.ID, MemberOrder.STAY.ordinal()),
              "a stranger cannot order it");
          context.assertTrue(
              WheelUse.pick(lord, guest, MemberOrders.ID, MemberOrder.GUARD.ordinal()),
              "the lord orders it");
          context.assertEquals(
              guest.householdTie().stance(), Optional.of(Stance.GUARD), "it guards");
          TestPlayers.finish(context, lord, stranger);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void theLordOpensAMembersWheelOnlyBareHandedAndStanding(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final VampireEntity guest = fledgling(context);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Ageing.setRank(lord, ADULT);
          final World world = context.getWorld();
          Houses.get(world.getServer())
              .put(
                  House.founded(
                      lord.getUuid(),
                      GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(LORD_AT))));
          lord.setStackInHand(Hand.MAIN_HAND, fullChalice());
          invite(lord, guest);
          lord.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.STICK));
          WheelUse.use(lord, guest);
          context.assertFalse(
              WheelUse.offers(lord, guest, MemberOrders.ID), "an item in hand opens no wheel");
          lord.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
          lord.setSneaking(true);
          WheelUse.use(lord, guest);
          context.assertFalse(
              WheelUse.offers(lord, guest, MemberOrders.ID), "sneaking opens no wheel");
          lord.setSneaking(false);
          context.assertEquals(
              WheelUse.use(lord, guest), ActionResult.SUCCESS, "a bare hand opens the wheel");
          context.assertTrue(
              WheelUse.offers(lord, guest, MemberOrders.ID), "the wheel offers member orders");
          CommandWheel.close(lord, guest.getId());
          TestPlayers.finish(context, lord);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void claimingASecondStructureKeepsTheFirst(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final BlockPos head = CoffinStage.coffin(context, new BlockPos(1, 2, 1), Direction.EAST);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Ageing.setRank(lord, ADULT);
          final World world = context.getWorld();
          final GlobalPos first =
              GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(OLD_HOME));
          final GlobalPos second =
              GlobalPos.create(
                  world.getRegistryKey(), context.getAbsolutePos(new BlockPos(2, 2, 6)));
          final HouseholdRoll roll = HouseholdRoll.get(world.getServer());
          final UUID fallen = UUID.randomUUID();
          roll.enlist(second, fallen);
          roll.headSleepsAt(
              second, GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(head)));
          roll.forget(second, fallen);
          final Houses houses = Houses.get(world.getServer());
          houses.put(House.founded(lord.getUuid(), first).withSeat(first));
          context.assertEquals(
              HouseFounding.lieDown(lord, context.getAbsolutePos(head)),
              HouseRules.Founding.CLAIM,
              "the fallen household's structure is claimed");
          context.assertEquals(
              houses.ledBy(lord.getUuid()).map(House::seats),
              Optional.of(List.of(first, second)),
              "the house holds both structures");
          context.assertTrue(houses.holding(first).isPresent(), "the first is still held");
          TestPlayers.finish(context, lord);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 20)
  public void theLordSendsAMemberToLiveInAnotherStructure(final TestContext context) {
    final ServerPlayerEntity lord = TestPlayers.vampire(context, LORD_AT);
    final VampireEntity guest = fledgling(context);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          Ageing.setRank(lord, ADULT);
          final World world = context.getWorld();
          final GlobalPos near =
              GlobalPos.create(world.getRegistryKey(), context.getAbsolutePos(OLD_HOME));
          final GlobalPos far =
              GlobalPos.create(
                  world.getRegistryKey(), context.getAbsolutePos(new BlockPos(6, 2, -200)));
          final Houses houses = Houses.get(world.getServer());
          houses.put(House.founded(lord.getUuid(), near).withSeat(near).withSeat(far));
          lord.setStackInHand(Hand.MAIN_HAND, fullChalice());
          invite(lord, guest);
          lord.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
          context.assertEquals(
              houses.ledBy(lord.getUuid()).flatMap(house -> house.homeOf(guest.getUuid())),
              Optional.of(near),
              "a new member lives in the nearest structure");
          MemberLife.sendOut(guest, true);
          context.assertTrue(
              WheelUse.pick(lord, guest, MemberSeatOrder.ID, WheelEntry.NO_ARGUMENT),
              "the lord asks where it should live");
          context.assertTrue(
              WheelUse.forge(lord, guest, MemberSeatOrder.ID, 1), "the lord sends it away");
          context.assertTrue(guest.householdTie().provider(), "it still brings blood home");
          context.assertEquals(
              houses.ledBy(lord.getUuid()).flatMap(house -> house.homeOf(guest.getUuid())),
              Optional.of(far),
              "it belongs to the far structure");
          context.assertEquals(
              guest.homeLife().home(), Optional.of(far.pos()), "it makes its home there");
          TestPlayers.finish(context, lord);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void bloodBroughtHomeFillsTheMarkedChalice(final TestContext context) {
    final BlockPos chalice = new BlockPos(4, 2, 4);
    context.setBlockState(chalice, DecorBlocks.CHALICE);
    context.assertTrue(
        BloodStore.deposit(
            context.getWorld(), context.getAbsolutePos(chalice), BloodQuality.VILLAGER),
        "the chalice takes the bottle");
    context.checkBlockState(
        chalice,
        state ->
            state.get(ChaliceBlock.BLOOD) == ChaliceBlood.VILLAGER
                && ChaliceBlock.contents(state).bottles() == 1,
        () -> "the chalice holds one bottle of villager blood");
    context.complete();
  }

  private static VampireEntity fledgling(final TestContext context) {
    final VampireEntity vampire = context.spawnEntity(NightbornMobs.VAMPIRE, GUEST_AT);
    vampire.setAiDisabled(true);
    vampire.becomeStage(FLEDGLING);
    vampire.settleAt(context.getAbsolutePos(OLD_HOME));
    return vampire;
  }

  private static ItemStack fullChalice() {
    return ChaliceBlock.item(new ChaliceContents(ChaliceBlood.ANIMAL, ChaliceContents.CAPACITY));
  }

  private static ActionResult invite(final ServerPlayerEntity lord, final Entity guest) {
    return ChaliceInvitation.onUse(lord, lord.getWorld(), Hand.MAIN_HAND, guest, null);
  }
}
