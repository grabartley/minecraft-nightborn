package com.grahambartley.nightborn.guild.build;

import static com.grahambartley.nightborn.guild.build.HunterBuildFixtures.id;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.mob.brain.Aim;
import com.grahambartley.nightborn.mob.brain.ChoiceFixtures;
import com.grahambartley.nightborn.mob.brain.Disposition;
import com.grahambartley.nightborn.mob.brain.IntentBudget;
import com.grahambartley.nightborn.mob.brain.Mind;
import com.grahambartley.nightborn.mob.brain.Sharpness;
import com.grahambartley.nightborn.rank.RankLadder;
import com.mojang.serialization.JsonOps;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class HunterBuildTest {

  private static final HunterBuild SHIPPED = HunterBuildFixtures.build();

  @ParameterizedTest(name = "rank {0} thinks no slower than rank {1}")
  @CsvSource({"1, 0", "2, 1", "3, 2"})
  @DisplayName("an older rank thinks about its powers more often")
  void olderRanksUsePowersMoreOften(final int older, final int younger) {
    final RankLadder ladder = HunterBuildFixtures.ladder();
    final Optional<Identifier> olderId = ladder.rung(older).map(RankLadder.Rung::id);
    final Optional<Identifier> youngerId = ladder.rung(younger).map(RankLadder.Rung::id);
    assertTrue(
        SHIPPED.mind(olderId, Optional.empty()).thinkTicks()
            < SHIPPED.mind(youngerId, Optional.empty()).thinkTicks());
  }

  @ParameterizedTest(name = "rank {0} is sharper than rank {1}")
  @CsvSource({"1, 0", "2, 1", "3, 2"})
  @DisplayName("an older rank blurs its choice less, sees more and plans further ahead")
  void olderRanksAreSharper(final int older, final int younger) {
    final RankLadder ladder = HunterBuildFixtures.ladder();
    final Sharpness olderSharpness =
        SHIPPED.mind(ladder.rung(older).map(RankLadder.Rung::id), Optional.empty()).sharpness();
    final Sharpness youngerSharpness =
        SHIPPED.mind(ladder.rung(younger).map(RankLadder.Rung::id), Optional.empty()).sharpness();
    assertTrue(olderSharpness.blur() < youngerSharpness.blur());
    assertTrue(olderSharpness.foresight() > youngerSharpness.foresight());
    assertTrue(olderSharpness.reads().containsAll(youngerSharpness.reads()));
  }

  @ParameterizedTest(name = "{0} reads group {1} and place {2}")
  @CsvSource({"initiate, false, false", "master, true, true"})
  @DisplayName("an Initiate reads only itself and its foe, and a Master reads the whole fight")
  void readsByRank(final String rank, final boolean group, final boolean place) {
    final Sharpness sharpness = SHIPPED.mind(Optional.of(id(rank)), Optional.empty()).sharpness();
    assertEquals(group, sharpness.reads(Sharpness.Reads.GROUP));
    assertEquals(place, sharpness.reads(Sharpness.Reads.PLACE));
  }

  @ParameterizedTest(name = "rank {0}, kit {1}")
  @CsvSource({
    "none, none, true, true",
    "baron, seeker, true, false",
    "master, jester, false, true"
  })
  @DisplayName("a missing rank thinks keenly and a missing kit leans no way")
  void mindFallsBack(final String rank, final String kit, final boolean keen, final boolean even) {
    final Mind mind =
        SHIPPED.mind(
            rank.equals("none") ? Optional.empty() : Optional.of(id(rank)),
            kit.equals("none") ? Optional.empty() : Optional.of(id(kit)));
    assertEquals(keen, mind.sharpness().equals(Sharpness.KEEN));
    assertEquals(even, mind.disposition().equals(Disposition.EVEN));
  }

  @ParameterizedTest(name = "rank {0} weighs less than rank {1}")
  @CsvSource({"hunter, initiate", "veteran, hunter", "master, veteran"})
  @DisplayName("most hunters are Initiates and Hunters, and few are Veterans or Masters")
  void olderRanksAreRarer(final String older, final String younger) {
    assertTrue(SHIPPED.rankWeights().get(id(older)) < SHIPPED.rankWeights().get(id(younger)));
  }

  @ParameterizedTest(name = "kit {0}, skill {1}, path {2} -> {3}")
  @CsvSource({
    "seeker, slayer/quick_shot, true, 11",
    "seeker, slayer/heartstrike, true, 3",
    "slayer, slayer/heartstrike, true, 11",
    "faithful, hunter/faith, false, 8",
    "none, slayer/heartstrike, true, 3",
    "none, hunter/tracking, false, 2"
  })
  @DisplayName("what a hunter buys leans toward its kit, and its paths over its core")
  void weighsByKitAndPath(
      final String kit, final String skill, final boolean path, final int weight) {
    final Optional<Identifier> held = kit.equals("none") ? Optional.empty() : Optional.of(id(kit));
    assertEquals(weight, SHIPPED.weight(held, id(skill), path));
  }

  @ParameterizedTest(name = "carried {0}, roll {1} -> {2}")
  @CsvSource({
    "plain;silver, 0.0, plain",
    "plain;silver, 0.24, plain",
    "plain;silver, 0.25, silver",
    "plain;silver, 0.99, silver",
    "silver, 0.0, silver",
    "plain, 0.99, plain",
    "crossbow, 0.5, none"
  })
  @DisplayName("a Guild Master's kit is rolled by weight from the master kits that exist")
  void rollsAMasterKitThatExists(final String carried, final double roll, final String kit) {
    final HunterBuild build =
        new HunterBuild(
            Map.of(),
            Map.of(),
            Map.of(),
            0,
            1,
            1,
            Map.of(),
            Map.of(),
            Map.of(),
            0,
            1200,
            0,
            Map.of(id("plain"), 1, id("silver"), 3),
            Map.of(),
            List.of(),
            HunterDuelling.PLAIN,
            Map.of(),
            HunterDefence.PLAIN);
    final Set<Identifier> known =
        Arrays.stream(carried.split(";")).map(HunterBuildFixtures::id).collect(Collectors.toSet());
    assertEquals(
        kit.equals("none") ? Optional.empty() : Optional.of(id(kit)), build.masterKit(known, roll));
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"nightborn:master"})
  @DisplayName("the shipped build arms every Guild Master from a master kit")
  void shippedArmsGuildMasters(final String kit) {
    assertEquals(
        Optional.of(Identifier.of(kit)), SHIPPED.masterKit(Set.of(Identifier.of(kit)), 0.5));
  }

  @ParameterizedTest(name = "age {0} trickles: {1}")
  @CsvSource({"0, false", "1, false", "1199, false", "1200, true", "2400, true", "2401, false"})
  @DisplayName("a living hunter earns a trickle of experience at a steady interval")
  void tricklesAtItsInterval(final long age, final boolean trickles) {
    assertEquals(trickles, SHIPPED.trickles(age));
  }

  @ParameterizedTest(name = "age {0}")
  @ValueSource(longs = {1200L, 2400L})
  @DisplayName("a build with no trickle never trickles")
  void noTrickle(final long age) {
    assertFalse(HunterBuild.NONE.trickles(age));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"rank_weights\":{},\"open_wait_ticks\":{},\"open_within\":6,\"open_distance\":4,\"reload_beyond\":5,\"finish_give_up_hits\":2,\"threat_memory_ticks\":100,\"threat_near_player\":12} | true",
        "{\"rank_weights\":{}} | false",
        "{\"rank_weights\":{},\"open_wait_ticks\":{},\"open_within\":6,\"open_distance\":4,\"reload_beyond\":5,\"finish_give_up_hits\":2} | false",
        "{\"rank_weights\":{},\"think_ticks\":{\"nightborn:master\":0},\"open_wait_ticks\":{},\"open_within\":6,\"open_distance\":4,\"reload_beyond\":5,\"finish_give_up_hits\":2,\"threat_memory_ticks\":100,\"threat_near_player\":12} | false",
        "{\"rank_weights\":{},\"trickle_ticks\":0,\"open_wait_ticks\":{},\"open_within\":6,\"open_distance\":4,\"reload_beyond\":5,\"finish_give_up_hits\":2,\"threat_memory_ticks\":100,\"threat_near_player\":12} | false",
        "{\"rank_weights\":{\"nightborn:master\":1001},\"open_wait_ticks\":{},\"open_within\":6,\"open_distance\":4,\"reload_beyond\":5,\"finish_give_up_hits\":2,\"threat_memory_ticks\":100,\"threat_near_player\":12} | false",
        "{} | false"
      })
  @DisplayName("the build reads only inside its bounds and with its duelling and defence numbers")
  void readsInsideItsBounds(final String json, final boolean reads) {
    assertEquals(
        reads, HunterBuild.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0} points of stake experience")
  @ValueSource(ints = {250})
  @DisplayName("staking a vampire pays more than a trickle")
  void stakingPaysMore(final int stake) {
    assertEquals(stake, SHIPPED.stakeExperience());
    assertTrue(SHIPPED.stakeExperience() > SHIPPED.trickleExperience());
  }

  @ParameterizedTest(name = "{0}, rolls {1} and {2}: {3}")
  @CsvSource({
    "initiate, 0.25, 0.75, guard",
    "hunter, 0.25, 0.75, guard",
    "veteran, 0.25, 0.75, strike",
    "master, 0, 1, strike"
  })
  @DisplayName(
      "with the same powers in the same fight, an Initiate can be fooled by chance and a Master"
          + " cannot")
  void shippedRanksChooseByRank(
      final String rank, final double first, final double second, final String picked) {
    assertEquals(
        ChoiceFixtures.id(picked),
        ChoiceFixtures.pick(
            ChoiceFixtures.strikeOrGuard(0),
            SHIPPED.mind(Optional.of(id(rank)), Optional.empty()),
            IntentBudget.FREE,
            ChoiceFixtures.rolls(first, second)));
  }

  @ParameterizedTest(name = "{0} leans {2} toward {1}")
  @CsvSource({
    "seeker, TARGET, 1.25",
    "slayer, TARGET, 1.2",
    "faithful, ALLY, 1.25",
    "trapper, TARGET, 1.2",
    "master, TARGET, 1"
  })
  @DisplayName("a hunter's kit colours what it reaches for: its quarry, or its fellows")
  void kitsLean(final String kit, final Aim aim, final double lean) {
    assertEquals(
        lean, SHIPPED.mind(Optional.empty(), Optional.of(id(kit))).disposition().lean(aim), 1.0E-6);
  }

  @ParameterizedTest(name = "slot {0} -> {1}")
  @CsvSource({"0, faithful", "1, slayer"})
  @DisplayName("the Guild Master is always one of the Faithful and a Slayer")
  void masterPathsAreCertain(final int slot, final String path) {
    assertEquals(Map.of(id(path), 1), SHIPPED.masterLeanings().get(slot));
  }

  @ParameterizedTest(name = "rank {0} raises {1}")
  @CsvSource({
    "initiate, gold_crucifix",
    "hunter, gold_crucifix",
    "veteran, silver_crucifix",
    "master, silver_crucifix",
    "none, ''"
  })
  @DisplayName("a hunter raises gold below Veteran and silver from Veteran up")
  void crucifixByRank(final String rank, final String crucifix) {
    assertEquals(
        crucifix.isEmpty() ? Optional.empty() : Optional.of(id(crucifix)),
        SHIPPED.crucifix(rank.equals("none") ? Optional.empty() : Optional.of(id(rank))));
  }

  @ParameterizedTest(name = "{0} flees a lost limb {1} times in 100")
  @CsvSource({"initiate, 90", "hunter, 80", "veteran, 70", "master, 60", "unknown, 80", "none, 80"})
  @DisplayName(
      "an older rank flees a lost limb less often, and a rank with no chance set flees as most do")
  void maimedFleeChance(final String rank, final int chance) {
    assertEquals(
        chance,
        SHIPPED.maimedFleeChance(
            rank.equals("none") ? Optional.empty() : Optional.of(id(rank)), Optional.empty()));
  }

  @ParameterizedTest(name = "a {0} with kit {1} flees a lost limb {2} times in 100")
  @CsvSource({
    "master, raid_leader, 0",
    "master, master, 60",
    "veteran, slayer, 70",
    "initiate, raid_leader, 0"
  })
  @DisplayName("a raid leader never flees a lost limb, whatever its rank")
  void raidLeaderNeverFlees(final String rank, final String kit, final int chance) {
    assertEquals(chance, SHIPPED.maimedFleeChance(Optional.of(id(rank)), Optional.of(id(kit))));
  }

  @ParameterizedTest(
      name = "a {0} with kit {1} thinks every {2} ticks, blur {3}, reads tactics {4}")
  @CsvSource({
    "master, raid_leader, 20, 0.0, true",
    "master, master, 30, 0.0, false",
    "hunter, raid_leader, 20, 0.0, true",
    "hunter, slayer, 70, 0.25, false"
  })
  @DisplayName("a raid leader has the sharpest mind of any hunter, set by its kit")
  void raidLeaderThinksSharpest(
      final String rank,
      final String kit,
      final int thinkTicks,
      final float blur,
      final boolean tactics) {
    final Mind mind = SHIPPED.mind(Optional.of(id(rank)), Optional.of(id(kit)));
    assertEquals(thinkTicks, mind.thinkTicks());
    assertEquals(blur, mind.sharpness().blur(), 0.0001F);
    assertEquals(tactics, mind.sharpness().reads().contains(Sharpness.Reads.TACTICS));
  }

  @ParameterizedTest(name = "carried {0}, sent with {1}, roll {2}: {3}")
  @CsvSource({
    "'master,raid_leader', raid_leader, 0.0, raid_leader",
    "'master,raid_leader', raid_leader, 0.99, raid_leader",
    "'master,raid_leader', none, 0.99, master",
    "'master,raid_leader', slayer, 0.5, master",
    "master, raid_leader, 0.5, master"
  })
  @DisplayName(
      "a Master sent with a Master's kit keeps it, and otherwise rolls one, never a kit weighted"
          + " at nothing")
  void masterKeepsTheMasterKitItWasSentWith(
      final String carried, final String sent, final double roll, final String kit) {
    assertEquals(
        Optional.of(id(kit)),
        SHIPPED.masterKit(
            Arrays.stream(carried.split(","))
                .map(HunterBuildFixtures::id)
                .collect(Collectors.toSet()),
            sent.equals("none") ? Optional.empty() : Optional.of(id(sent)),
            roll));
  }
}
