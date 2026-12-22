package com.grahambartley.nightborn.mob.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class MobActionTest {

  private static final Path ACTIONS =
      Path.of("src/main/resources/data/nightborn/nightborn/mob_action");

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {"leap", "dash", "dodge", "holy_water", "crucifix", "hand_crossbow", "pistol"})
  @DisplayName("each shipped built-in action loads with uses for a fight")
  void shipped(final String action) throws IOException {
    final MobAction loaded =
        MobAction.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(ACTIONS.resolve(action + ".json"))))
            .getOrThrow();
    assertFalse(loaded.uses().isEmpty());
    assertTrue(loaded.uses().stream().allMatch(use -> use.intent().equals("fight")));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"uses\":[{\"intent\":\"fight\"}]}|1",
        "{\"uses\":[{\"intent\":\"fight\"},{\"intent\":\"retreat\"}]}|2",
        "{\"uses\":[]}|0"
      })
  @DisplayName("an action reads its uses")
  void reads(final String json, final int uses) {
    final MobAction action =
        MobAction.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(uses, action.uses().size());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"{}", "{\"weight\":1}"})
  @DisplayName("an action with no uses listed is refused")
  void needsUses(final String json) {
    assertTrue(MobAction.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isError());
  }

  @ParameterizedTest(name = "{0} uses")
  @ValueSource(ints = {0, 1, 3})
  @DisplayName("an action keeps its own copy of its uses")
  void copiesUses(final int count) {
    final List<MobUse> uses =
        new ArrayList<>(Collections.nCopies(count, new MobUse("fight", "target", List.of(), 1.0F)));
    final MobAction action = new MobAction(uses, false);
    uses.add(new MobUse("retreat", "self", List.of(), 1.0F));
    assertEquals(count, action.uses().size());
  }

  @ParameterizedTest(name = "{0}: opens a window {1}")
  @CsvSource({
    "hand_crossbow, true",
    "pistol, true",
    "leap, false",
    "holy_water, false",
    "crucifix, false"
  })
  @DisplayName("the hand crossbow and the pistol are the built-in actions that open a window")
  void opensWindow(final String action, final boolean opens) throws IOException {
    assertEquals(
        opens,
        MobAction.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(ACTIONS.resolve(action + ".json"))))
            .getOrThrow()
            .opensWindow());
  }

  @ParameterizedTest(name = "{0}, winding up {1}: {2}")
  @CsvSource({
    "hand_crossbow, true, 3.0",
    "hand_crossbow, false, 0.0",
    "pistol, true, 3.0",
    "pistol, false, 0.0"
  })
  @DisplayName("a hunter saves its shot for a vampire winding up in sight")
  void savesTheShot(final String action, final boolean windingUp, final double score)
      throws IOException {
    final Situation situation =
        ChoiceFixtures.situation(
            Intent.FIGHT,
            ChoiceFixtures.self(1.0F, 0),
            new Situation.Target(
                5.0, true, 1.0F, windingUp, false, false, false, true, false, true, false, false,
                false, false, false));
    assertEquals(
        score,
        MobAction.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(Files.readString(ACTIONS.resolve(action + ".json"))))
            .getOrThrow()
            .uses()
            .stream()
            .mapToDouble(use -> use.score(situation))
            .max()
            .orElse(0.0),
        1.0E-6);
  }
}
