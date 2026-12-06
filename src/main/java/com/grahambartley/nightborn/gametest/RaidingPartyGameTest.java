package com.grahambartley.nightborn.gametest;

import com.grahambartley.nightborn.age.AgeNight;
import com.grahambartley.nightborn.coffin.CoffinBlock;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.guild.raiding.RaidArms;
import com.grahambartley.nightborn.guild.raiding.RaidDispatch;
import com.grahambartley.nightborn.guild.raiding.RaidEnding;
import com.grahambartley.nightborn.guild.raiding.RaidOrders;
import com.grahambartley.nightborn.guild.raiding.RaidRules;
import com.grahambartley.nightborn.guild.raiding.RaidingData;
import com.grahambartley.nightborn.guild.raiding.RaidingParties;
import com.grahambartley.nightborn.guild.raiding.RaidingParty;
import com.grahambartley.nightborn.hunt.HuntAttachment;
import com.grahambartley.nightborn.hunt.Hunts;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.GlobalPos;

public class RaidingPartyGameTest implements FabricGameTest {

  static final String ARENA = "nightborn:vampire_arena";
  static final long FAR_OFF = 100_000L;
  static final String RAID_LEADER = "nightborn:raid_leader";
  static final Identifier MASTER = Identifier.of("nightborn", "master");

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 30)
  public void anElderIsRaidedByEightHuntersLedByOneMasterRaidLeader(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 1));
    final BlockPos house = context.getAbsolutePos(new BlockPos(6, 2, 6));
    final List<HunterEntity> raiders = new ArrayList<>();
    final List<RaidingParty> raids = new ArrayList<>();
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          final RaidArms arms =
              RaidingData.arms(
                      context.getWorld().getRegistryManager(), Identifier.of("nightborn", "elder"))
                  .orElseThrow();
          final RaidingParty raid =
              RaidDispatch.send(
                      context.getWorld(),
                      context.getAbsolutePos(new BlockPos(4, 2, 4)),
                      vampire,
                      Optional.of(GlobalPos.create(context.getWorld().getRegistryKey(), house)),
                      arms,
                      context.getWorld().getTimeOfDay())
                  .orElseThrow();
          raids.add(raid);
          raid.members().stream()
              .map(context.getWorld()::getEntity)
              .filter(HunterEntity.class::isInstance)
              .map(HunterEntity.class::cast)
              .forEach(
                  raider -> {
                    raider.setAiDisabled(true);
                    raiders.add(raider);
                  });
        });
    context.runAtTick(
        TestPlayers.READY + 5,
        () -> {
          context.assertEquals(raiders.size(), 8, "an elder faces eight hunters");
          final List<HunterEntity> leaders =
              raiders.stream().filter(raider -> raider.kit().equals(RAID_LEADER)).toList();
          context.assertEquals(leaders.size(), 1, "one raid leader leads the party");
          context.assertEquals(
              leaders.getFirst().shownRank(), Optional.of(MASTER), "the raid leader is a Master");
          context.assertTrue(
              raiders.stream()
                  .allMatch(
                      raider ->
                          raider.raid().flatMap(RaidOrders::place).equals(Optional.of(house))),
              "every raider is sent to the house");
          RaidEnding.end(
              context.getWorld().getServer(), raids.getFirst(), RaidRules.End.CALLED_OFF);
          context.assertTrue(
              raiders.stream().allMatch(HunterEntity::isRemoved), "the party leaves when it ends");
          TestPlayers.finish(context, vampire);
        });
  }

  @GameTest(templateName = ARENA, tickLimit = 20)
  public void aVeteranHunterFromAnOlderWorldLoadsAsANamedMasterRaidLeader(
      final TestContext context) {
    final HunterEntity saved = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(4, 2, 4));
    saved.setAiDisabled(true);
    saved.setCustomName(Text.literal("Olive"));
    final NbtCompound nbt = new NbtCompound();
    saved.saveNbt(nbt);
    saved.discard();
    nbt.putString("id", "nightborn:veteran_hunter");
    nbt.putString("Veteran", "nightborn:veteran");
    nbt.putString("Kit", "nightborn:veteran");
    nbt.remove("UUID");
    final Entity loaded =
        EntityType.loadEntityWithPassengers(nbt, context.getWorld(), entity -> entity);
    context.assertTrue(loaded instanceof HunterEntity, "the old veteran loads as a hunter");
    context.getWorld().spawnEntity(loaded);
    context.runAtTick(
        5,
        () -> {
          final HunterEntity leader = (HunterEntity) loaded;
          context.assertEquals(leader.kit(), RAID_LEADER, "it carries the raid leader kit");
          context.assertEquals(leader.shownRank(), Optional.of(MASTER), "it is a Master");
          context.assertEquals(leader.getCustomName().getString(), "Olive", "it keeps its name");
          leader.discard();
          context.complete();
        });
  }

  @GameTest(templateName = CoffinStage.YARD, tickLimit = 40)
  public void aRaiderOpensTheLidOfAClosedCoffin(final TestContext context) {
    final BlockPos head = CoffinStage.coffin(context, new BlockPos(4, 2, 6), Direction.NORTH);
    final HunterEntity raider = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(5, 2, 4));
    raider.setAiDisabled(true);
    final UUID quarry = UUID.randomUUID();
    final long until = context.getWorld().getTimeOfDay() + FAR_OFF;
    final GlobalPos house =
        GlobalPos.create(context.getWorld().getRegistryKey(), context.getAbsolutePos(head));
    RaidingParties.get(context.getWorld().getServer())
        .start(
            new RaidingParty(
                quarry, List.of(raider.getUuid()), 1, until, Optional.of(house), Optional.empty()));
    raider.enlist(new RaidOrders(quarry, until, Optional.of(house.pos())), "");
    context.runAtEveryTick(
        () -> {
          if (context.getBlockState(head).get(CoffinBlock.OPEN)) {
            RaidingParties.get(context.getWorld().getServer()).remove(quarry);
            context.complete();
          }
        });
  }

  @GameTest(templateName = ARENA, tickLimit = TestPlayers.READY + 40)
  public void theLastRaiderToFallEndsTheRaidAndBringsQuietNights(final TestContext context) {
    final ServerPlayerEntity vampire = TestPlayers.vampire(context, new BlockPos(1, 2, 1));
    final HunterEntity raider = context.spawnEntity(GuildMobs.HUNTER, new BlockPos(6, 2, 6));
    raider.setAiDisabled(true);
    context.runAtTick(
        TestPlayers.READY,
        () -> {
          final long until = context.getWorld().getTimeOfDay() + FAR_OFF;
          raider.enlist(new RaidOrders(vampire.getUuid(), until, Optional.empty()), "");
          RaidingParties.get(context.getWorld().getServer())
              .start(
                  new RaidingParty(
                      vampire.getUuid(),
                      List.of(raider.getUuid()),
                      1,
                      until,
                      Optional.empty(),
                      Optional.empty()));
          raider.kill();
          context.assertTrue(
              RaidingParties.get(context.getWorld().getServer())
                  .against(vampire.getUuid())
                  .isEmpty(),
              "the raid ends with its last hunter");
        });
    context.runAtTick(
        TestPlayers.READY + 30,
        () -> {
          context.assertTrue(
              HuntAttachment.get(vampire).quiet(AgeNight.index(Hunts.time(vampire))),
              "the vampire has quiet nights after the raid");
          TestPlayers.finish(context, vampire);
        });
  }
}
