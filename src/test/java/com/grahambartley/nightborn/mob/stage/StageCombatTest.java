package com.grahambartley.nightborn.mob.stage;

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
import com.grahambartley.nightborn.mob.combat.Presence;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class StageCombatTest {

  @Test
  @DisplayName("a stage with no fighting habits fights like a plain vampire")
  void defaults() {
    assertEquals(
        StageCombat.PLAIN,
        StageCombat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString("{}")).getOrThrow());
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"blood_floor\": 20} | true",
        "{\"blood_floor\": 21} | false",
        "{\"think_ticks\": 0} | false",
        "{\"think_ticks\": 200} | true",
        "{\"leap_chance\": 101} | false",
        "{\"dash_chance\": -1} | false",
        "{\"dodge_chance\": 100} | true",
        "{\"power_dodge_chance\": 100} | true",
        "{\"power_dodge_chance\": 101} | false",
        "{\"power_dodge_chance\": -1} | false",
        "{\"retreat_health\": 101} | false",
        "{\"stuck\": {\"ticks\": 0}} | false",
        "{\"stuck\": {\"ticks\": 25}} | true",
        "{\"stuck\": {\"ticks\": 201}} | false",
        "{\"nearer_by\": 16} | true",
        "{\"nearer_by\": 17} | false",
        "{\"spacing\": -1} | false",
        "{\"recover_below\": 101} | false",
        "{\"recover_seconds\": 6} | true"
      })
  @DisplayName(
      "blood floors stay within a blood bar, chances within 0 to 100 and waits within ten"
          + " seconds")
  void bounds(final String json, final boolean loads) {
    assertEquals(
        loads, StageCombat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"0", "35", "100"})
  @DisplayName("a stage reads how often it dodges with a power")
  void powerDodgeChance(final int chance) {
    assertEquals(
        chance,
        StageCombat.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString("{\"power_dodge_chance\": " + chance + "}"))
            .getOrThrow()
            .powerDodgeChance());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"1", "25", "200"})
  @DisplayName("a stage reads how long it stays stuck before it tries something else")
  void stuckTicks(final int ticks) {
    assertEquals(
        ticks,
        StageCombat.CODEC
            .parse(
                JsonOps.INSTANCE, JsonParser.parseString("{\"stuck\": {\"ticks\": " + ticks + "}}"))
            .getOrThrow()
            .stuck()
            .ticks());
  }

  private static final Path STAGES =
      Path.of("src/main/resources/data/nightborn/nightborn/vampire_stage");

  private static Sharpness shipped(final String stage) throws IOException {
    return StageCombat.CODEC
        .parse(
            JsonOps.INSTANCE,
            JsonParser.parseString(Files.readString(STAGES.resolve(stage + ".json")))
                .getAsJsonObject()
                .get("combat"))
        .getOrThrow()
        .sharpness();
  }

  @ParameterizedTest(name = "{0} is sharper than {1}")
  @CsvSource({"adult, fledgling", "elder, adult", "ancient, elder"})
  @DisplayName("an older stage blurs its choice less, sees more and plans further ahead")
  void olderStagesAreSharper(final String older, final String younger) throws IOException {
    final Sharpness olderSharpness = shipped(older);
    final Sharpness youngerSharpness = shipped(younger);
    assertTrue(olderSharpness.blur() < youngerSharpness.blur());
    assertTrue(olderSharpness.foresight() > youngerSharpness.foresight());
    assertTrue(olderSharpness.reads().containsAll(youngerSharpness.reads()));
  }

  @ParameterizedTest(name = "{0} reads group {1} and place {2}")
  @CsvSource({"fledgling, false, false", "ancient, true, true"})
  @DisplayName("a fledgling reads only itself and its foe, and an ancient reads the whole fight")
  void readsByStage(final String stage, final boolean group, final boolean place)
      throws IOException {
    assertEquals(group, shipped(stage).reads(Sharpness.Reads.GROUP));
    assertEquals(place, shipped(stage).reads(Sharpness.Reads.PLACE));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {"{\"sharpness\": {\"blur\": 0.3}} | true", "{\"sharpness\": {\"blur\": 2}} | false"})
  @DisplayName("a stage refuses a sharpness out of range")
  void sharpnessBounds(final String json, final boolean loads) {
    assertEquals(
        loads, StageCombat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"fledgling", "ancient"})
  @DisplayName(
      "a stage's mind thinks at its pace and sharpness, leaning as its vampire is disposed")
  void mind(final String stage) throws IOException {
    final StageCombat combat =
        StageCombat.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(STAGES.resolve(stage + ".json")))
                    .getAsJsonObject()
                    .get("combat"))
            .getOrThrow();
    final Disposition hot = new Disposition(Map.of(Aim.TARGET, 1.5F), 0.5F);
    assertEquals(new Mind(combat.thinkTicks(), combat.sharpness(), hot), combat.mind(() -> hot));
  }

  private static StageCombat shippedCombat(final String stage) throws IOException {
    return StageCombat.CODEC
        .parse(
            JsonOps.INSTANCE,
            JsonParser.parseString(Files.readString(STAGES.resolve(stage + ".json")))
                .getAsJsonObject()
                .get("combat"))
        .getOrThrow();
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"lord", "eldest"})
  @DisplayName("the lord and the Eldest fight as before, whatever their temperament")
  void leadersAreUntempered(final String stage) throws IOException {
    final StageCombat combat = shippedCombat(stage);
    assertEquals(
        new Mind(combat.thinkTicks(), combat.sharpness(), Disposition.EVEN),
        combat.mind(
            () -> {
              throw new AssertionError("an untempered stage reads no temperament");
            }));
  }

  @ParameterizedTest(name = "the lord over the {0}")
  @CsvSource({"ancient", "elder", "adult", "fledgling"})
  @DisplayName(
      "the lord thinks faster, sees further, wastes less and reads more of the fight than any"
          + " vampire of his household, and chains one power into the next")
  void lordOutthinksHisHousehold(final String stage) throws IOException {
    final StageCombat lord = shippedCombat("lord");
    final StageCombat other = shippedCombat(stage);
    assertTrue(lord.thinkTicks() < other.thinkTicks());
    assertTrue(lord.sharpness().blur() <= other.sharpness().blur());
    assertTrue(lord.sharpness().foresight() > other.sharpness().foresight());
    assertTrue(lord.sharpness().reads().containsAll(other.sharpness().reads()));
    assertTrue(lord.sharpness().reads(Sharpness.Reads.TACTICS));
    assertFalse(other.sharpness().reads(Sharpness.Reads.TACTICS));
    assertTrue(lord.sharpness().chains());
    assertFalse(other.sharpness().chains());
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({"lord, minecraft:strength", "ancient, ''", "eldest, ''"})
  @DisplayName("only the lord lends his household strength while they fight near him")
  void onlyTheLordLeadsByPresence(final String stage, final String effect) throws IOException {
    assertEquals(
        effect.isEmpty() ? Optional.empty() : Optional.of(Identifier.of(effect)),
        shippedCombat(stage).presence().map(Presence::effect));
  }

  @ParameterizedTest(name = "{0}, rolls {1} and {2}: {3}")
  @CsvSource({
    "fledgling, 1, 0, strike",
    "fledgling, 0.25, 0.75, guard",
    "adult, 0.25, 0.75, guard",
    "elder, 0.25, 0.75, strike",
    "elder, 0, 1, guard",
    "ancient, 0, 1, strike"
  })
  @DisplayName(
      "with the same powers in the same fight, the younger the vampire the smaller the turn of"
          + " chance that fools it, and an ancient is never fooled")
  void shippedStagesChooseByAge(
      final String stage, final double first, final double second, final String picked)
      throws IOException {
    assertEquals(
        ChoiceFixtures.id(picked),
        ChoiceFixtures.pick(
            ChoiceFixtures.strikeOrGuard(0),
            shippedCombat(stage).mind(() -> Disposition.EVEN),
            IntentBudget.FREE,
            ChoiceFixtures.rolls(first, second)));
  }

  @ParameterizedTest(name = "{0} flees a lost limb {1} times in 100")
  @CsvSource({"fledgling, 90", "adult, 80", "elder, 70", "ancient, 60", "lord, 80"})
  @DisplayName(
      "an older vampire flees a lost limb less often, and a stage with no chance set flees as most"
          + " do")
  void maimedFleeChance(final String stage, final int chance) throws IOException {
    assertEquals(chance, shippedCombat(stage).maimedFleeChance());
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"maimed_flee_chance\": 0} | true",
        "{\"maimed_flee_chance\": 100} | true",
        "{\"maimed_flee_chance\": 101} | false",
        "{\"maimed_flee_chance\": -1} | false"
      })
  @DisplayName("a stage's chance to flee a lost limb is a share out of 100")
  void maimedFleeChanceBounds(final String json, final boolean loads) {
    assertEquals(
        loads, StageCombat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0} stands {1} blocks past a raised crucifix")
  @CsvSource({"fledgling, 2", "adult, 2", "elder, 2", "ancient, 2", "lord, 2", "eldest, 0"})
  @DisplayName("every stage that fights hunters steps back out of a raised crucifix's reach")
  void wardStandOff(final String stage, final int blocks) throws IOException {
    assertEquals(blocks, shippedCombat(stage).wardStandOff());
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{} | 0",
        "{\"ward_stand_off\": 0} | 0",
        "{\"ward_stand_off\": 16} | 16",
        "{\"ward_stand_off\": 17} | -1",
        "{\"ward_stand_off\": -1} | -1"
      })
  @DisplayName("a stage stands off a raised crucifix by up to 16 blocks, and by none unless told")
  void wardStandOffBounds(final String json, final int blocks) {
    final var parsed = StageCombat.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json));
    assertEquals(blocks, parsed.result().map(StageCombat::wardStandOff).orElse(-1));
  }

  @ParameterizedTest(name = "{0}: nearer by {1}, spacing {2}, recover below {3}")
  @CsvSource({
    "fledgling, 2, 1, 0",
    "adult, 2, 1, 50",
    "elder, 2, 1, 50",
    "ancient, 2, 1, 50",
    "lord, 2, 1, 50"
  })
  @DisplayName(
      "every player stage and the lord turns to a foe two blocks nearer, keeps a block from its"
          + " housemates and breaks off to recover, and a fledgling never for its health")
  void duelling(final String stage, final int nearerBy, final int spacing, final int below)
      throws IOException {
    final StageCombat combat =
        StageCombat.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(STAGES.resolve(stage + ".json")))
                    .getAsJsonObject()
                    .get("combat"))
            .getOrThrow();
    assertEquals(nearerBy, combat.nearerBy());
    assertEquals(spacing, combat.spacing());
    assertEquals(new StageRecovery(below, 15, 6, 8, 8, 12, 16), combat.recovery());
  }
}
