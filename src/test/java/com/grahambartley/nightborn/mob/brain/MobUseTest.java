package com.grahambartley.nightborn.mob.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MobUseTest {

  private static Situation situation(final Intent intent, final float health) {
    return new Situation(
        intent, Situation.Self.of(health, 20), new Situation.Target(5.0, true, 1.0F));
  }

  private static MobUse use(final String intent, final String aim, final float weight) {
    return new MobUse(
        intent,
        aim,
        List.of(
            new Consideration("target_distance", Curve.BETWEEN, 0.0F, 10.0F),
            new Consideration("own_health", Curve.FALLING, 0.0F, 1.0F)),
        weight);
  }

  @ParameterizedTest(name = "{0} {1} weight {2}, intent {3}, health {4}: {5}")
  @CsvSource({
    "fight, target, 1, FIGHT, 0.5, 0.5",
    "fight, target, 4, FIGHT, 0.25, 3",
    "fight, self, 2, FIGHT, 0, 2",
    "fight, target, 1, FIGHT, 1, 0",
    "fight, target, 1, RETREAT, 0.5, 0",
    "retreat, self, 1, RETREAT, 0.5, 0.5",
    "fight, nowhere, 1, FIGHT, 0.5, 0",
    "charge, target, 1, FIGHT, 0.5, 0",
    "fight, target, 0, FIGHT, 0.5, 0"
  })
  @DisplayName(
      "a use scores its weight times each consideration, only for its own intent and a known aim,"
          + " and any zero rules it out")
  void score(
      final String intent,
      final String aim,
      final float weight,
      final Intent now,
      final float health,
      final double score) {
    assertEquals(score, use(intent, aim, weight).score(situation(now, health)), 1.0E-6);
  }

  @ParameterizedTest(name = "needs [{0}], missing [{1}]: {2}")
  @CsvSource({
    "'', '', 1",
    "legs, '', 1",
    "legs, LEFT_LEG, 0",
    "arm, RIGHT_ARM, 1",
    "arms, RIGHT_ARM, 0",
    "arm;legs, RIGHT_ARM;LEFT_ARM, 0",
    "head, HEAD, 0",
    "tail, '', 0"
  })
  @DisplayName("a use whose body is missing a part it needs is ruled out")
  void needs(final String needs, final String missing, final double score) {
    final MobUse use =
        new MobUse(
            "fight",
            "self",
            List.of(),
            1.0F,
            needs.isEmpty() ? List.of() : List.of(needs.split(";")));
    final Situation situation =
        new Situation(
            Intent.FIGHT,
            new Situation.Self(
                1.0F,
                20,
                false,
                false,
                false,
                false,
                false,
                new Situation.Body(BodyNeedTest.missing(missing), false)),
            null);
    assertEquals(score, use.score(situation), 1.0E-6);
  }

  @Test
  @DisplayName("a use with no considerations scores its weight")
  void weightAlone() {
    assertEquals(
        2.5,
        new MobUse("fight", "self", List.of(), 2.5F).score(situation(Intent.FIGHT, 1.0F)),
        1.0E-6);
  }

  @Test
  @DisplayName("a use aims at its target and weighs 1 unless it says otherwise")
  void parsesDefaults() {
    assertEquals(
        new MobUse("travel", "target", List.of(), 1.0F),
        MobUse.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString("{\"intent\":\"travel\"}"))
            .getOrThrow());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {
        "{}",
        "{\"intent\":\"fight\",\"weight\":-1}",
        "{\"intent\":\"fight\",\"weight\":101}"
      })
  @DisplayName("a use with no intent or a weight out of bounds is rejected")
  void rejects(final String json) {
    assertFalse(MobUse.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "aim [{0}] -> {1}")
  @CsvSource({"self, SELF", "target, TARGET", "spot, SPOT", "ally, ALLY", "enemy, TARGET"})
  @DisplayName("a use's aim is read from its data name, and an unknown one aims at the target")
  void aimed(final String aim, final Aim aimed) {
    assertEquals(aimed, new MobUse("fight", aim, List.of(), 1.0F).aimed());
  }

  private static Situation.Member ally(final int id, final float health, final boolean claimed) {
    return new Situation.Member(new UUID(0, id), 3.0, health, false, false, true, claimed);
  }

  private static final MobUse MEND =
      new MobUse(
          "fight",
          "ally",
          List.of(new Consideration("ally_health", Curve.FALLING, 0.0F, 1.0F)),
          2.0F);

  @ParameterizedTest(name = "allies with health [{0}], claimed [{1}]: helps {2} scoring {3}")
  @CsvSource({
    "0.8 0.2 0.5, '', 2, 1.6",
    "0.8 0.2 0.5, 2, 3, 1",
    "0.9, '', 1, 0.2",
    "0.9, 1, 0, 0",
    "'', '', 0, 0"
  })
  @DisplayName(
      "a use about one ally weighs every ally it may help and keeps the one it scores best,"
          + " passing over any another mob has claimed")
  void scoresTheBestAlly(
      final String healths, final String claimed, final int helped, final double score) {
    final List<Situation.Member> allies = new ArrayList<>();
    final String[] each = healths.isEmpty() ? new String[0] : healths.split(" ");
    for (int i = 0; i < each.length; i++) {
      allies.add(ally(i + 1, Float.parseFloat(each[i]), claimed.contains(String.valueOf(i + 1))));
    }
    final MobUse.Scoring scoring =
        MEND.scoring(
            new Situation(
                Intent.FIGHT,
                Situation.Self.of(1.0F, 20),
                null,
                Situation.Place.UNKNOWN,
                Situation.Group.of(allies, List.of()),
                null));
    assertEquals(score, scoring.score(), 1.0E-6);
    assertEquals(
        helped == 0 ? null : new UUID(0, helped),
        scoring.ally() == null ? null : scoring.ally().id());
  }

  @ParameterizedTest(name = "[{0}]: helps an ally {1}")
  @CsvSource({
    "ally_health own_health, true",
    "ally_distance, true",
    "foes_in_radius, false",
    "'', false"
  })
  @DisplayName("a use helps an ally only when it weighs a fact about one")
  void helpsAnAlly(final String facts, final boolean helps) {
    assertEquals(
        helps,
        new MobUse(
                "fight",
                "allies",
                facts.isEmpty()
                    ? List.of()
                    : Arrays.stream(facts.split(" "))
                        .map(fact -> new Consideration(fact, Curve.BETWEEN, 0.0F, 1.0F))
                        .toList(),
                1.0F)
            .helpsAnAlly());
  }

  private static final java.nio.file.Path SKILLS =
      java.nio.file.Path.of("src/main/resources/data/nightborn/nightborn/skill");

  private static double bestRetreat(final String skill, final String missing)
      throws java.io.IOException {
    final Situation situation =
        new Situation(
            Intent.RETREAT,
            new Situation.Self(
                0.9F,
                20,
                false,
                false,
                false,
                false,
                false,
                new Situation.Body(BodyNeedTest.missing(missing), true)),
            new Situation.Target(5.0, true, 1.0F),
            new Situation.Place(6.0, Route.UNKNOWN, Double.NaN, Double.NaN, Double.NaN, 4.0));
    double best = 0.0;
    for (final com.google.gson.JsonElement use :
        JsonParser.parseString(java.nio.file.Files.readString(SKILLS.resolve(skill + ".json")))
            .getAsJsonObject()
            .getAsJsonObject("power")
            .getAsJsonObject("mob")
            .getAsJsonArray("uses")) {
      best =
          Math.max(best, MobUse.CODEC.parse(JsonOps.INSTANCE, use).getOrThrow().score(situation));
    }
    return best;
  }

  @ParameterizedTest(name = "missing {0}: {1} over {2}")
  @CsvSource({
    "RIGHT_ARM, beast/bat_form, occult/mist_form",
    "RIGHT_ARM, occult/mist_form, beast/long_leap",
    "RIGHT_ARM, occult/mist_form, occult/shadow_step",
    "RIGHT_ARM, occult/mist_form, core/vanish",
    "RIGHT_ARM, beast/long_leap, core/blood_rush",
    "RIGHT_ARM, core/vanish, core/blood_rush",
    "LEFT_LEG, beast/bat_form, occult/mist_form",
    "LEFT_LEG, occult/shadow_step, beast/long_leap"
  })
  @DisplayName(
      "a maimed vampire flees by bat form first, then mist, then leaps and steps, then speed, and"
          + " never leaps on one leg")
  void shippedWaysOut(final String missing, final String better, final String worse)
      throws java.io.IOException {
    assertTrue(bestRetreat(better, missing) > bestRetreat(worse, missing));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"beast/bat_form", "occult/mist_form", "core/vanish", "occult/shadow_step"})
  @DisplayName("a whole vampire weighs no way out for a lost limb")
  void shippedWholeBodyIgnoresFlight(final String skill) throws java.io.IOException {
    assertTrue(bestRetreat(skill, "") < bestRetreat(skill, "RIGHT_ARM"));
  }

  @ParameterizedTest(name = "long {0}, target at {1}, foes at {2}: change {3}")
  @CsvSource({
    "false, 4.0, '4.0', true",
    "false, 2.0, '2.0', false",
    "false, 2.0, '2.0 4.0', true",
    "false, 6.0, '6.0', false",
    "true, 2.0, '2.0', true",
    "true, 2.0, '2.0 4.0', false",
    "true, 4.0, '4.0', false"
  })
  @DisplayName(
      "the shipped change_form goes long for a target between the reaches or two foes in long"
          + " reach, and short for a close lone target")
  void shippedChangeForm(
      final boolean longForm, final double target, final String foes, final boolean change)
      throws IOException {
    final MobAction action =
        MobAction.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    Files.readString(
                        Path.of(
                            "src/main/resources/data/nightborn/nightborn/mob_action/change_form.json"))))
            .getOrThrow();
    final Situation.Self self =
        new Situation.Self(
            1.0F,
            0,
            false,
            false,
            false,
            false,
            false,
            Situation.Body.WHOLE,
            false,
            false,
            new TrickReach(true, longForm, 3.0, 4.5, target));
    final Situation situation =
        new Situation(
            Intent.FIGHT,
            self,
            new Situation.Target(target, true, 1.0F),
            Situation.Place.UNKNOWN,
            Situation.Group.of(
                List.of(), Arrays.stream(foes.split(" ")).map(Double::parseDouble).toList()),
            null);
    assertEquals(change, action.uses().stream().anyMatch(use -> use.score(situation) > 0.0));
  }

  @ParameterizedTest(name = "braces {0}, long {1}, vampire {2} at {3}: change {4}")
  @CsvSource({
    "true, false, true, 8.0, true",
    "true, false, false, 8.0, false",
    "false, false, true, 8.0, false",
    "true, true, true, 8.0, false",
    "true, false, true, 4.5, true",
    "true, true, true, 2.0, false",
    "true, true, false, 2.0, true",
    "false, true, true, 2.0, true"
  })
  @DisplayName(
      "the shipped change_form sets a brace against a vampire beyond the long reach and keeps it"
          + " set while a vampire closes, and only for a weapon that braces")
  void shippedChangeFormBraces(
      final boolean braces,
      final boolean longForm,
      final boolean vampire,
      final double target,
      final boolean change)
      throws IOException {
    final MobAction action =
        MobAction.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    Files.readString(
                        Path.of(
                            "src/main/resources/data/nightborn/nightborn/mob_action/change_form.json"))))
            .getOrThrow();
    final Situation.Self self =
        new Situation.Self(
            1.0F,
            0,
            false,
            false,
            false,
            false,
            false,
            Situation.Body.WHOLE,
            false,
            false,
            new TrickReach(true, longForm, 4.0, 5.5, target, braces));
    final Situation situation =
        new Situation(
            Intent.FIGHT,
            self,
            new Situation.Target(
                target, true, 1.0F, false, false, false, false, vampire, false, true, false, false,
                false, false, false),
            Situation.Place.UNKNOWN,
            Situation.Group.of(List.of(), List.of(target)),
            null);
    assertEquals(change, action.uses().stream().anyMatch(use -> use.score(situation) > 0.0));
  }
}
