package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PowerUseTest {

  private static final Path ENGLISH =
      Path.of("src/main/resources/assets/nightborn/lang/en_us.json");

  @ParameterizedTest(name = "{1} refused as {0}")
  @CsvSource({
    "HELPLESS, core/blood_rush",
    "HELD, core/blood_rush",
    "HEADLESS, noble/command",
    "REBUKED, core/blood_rush",
    "BARRED, core/vanish",
    "REVEALED, core/vanish",
    "GROUNDED, beast/long_leap",
    "IN_WINGED_FORM, core/blood_rush",
    "AS_A_BAT, core/blood_rush",
    "WEAKENED, core/blood_rush",
    "SUNLIT, beast/bat_form",
    "COOLING, core/blood_rush",
    "THIRSTY, core/blood_rush",
    "NO_STAKE, slayer/stake_throw",
    "NO_STAKE, slayer/heartstrike",
    "UNLOADED, slayer/quick_shot",
    "UNSEEN, noble/mesmerise",
    "NOWHERE, occult/shadow_step",
    "NO_GROUND, trapper/snare",
    "NO_SUBJECT, noble/command",
    "NO_SCENE, seeker/read_the_scene",
    "NO_CRUCIFIX, faithful/rebuke",
    "NO_WEAPON, faithful/blessing",
    "TOO_HURT, faithful/blood_fire",
    "SMOTHERED, faithful/blessing"
  })
  @DisplayName("each thing that stops a power, on its own, gives its own reason and no other")
  void eachReason(final PowerUse.Verdict reason, final String skill) throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(reason.name()), skill)) {
      assertEquals(reason, Powers.check(stage.caster(), PowerStage.SKILL));
    }
  }

  @ParameterizedTest(name = "{0}: moves its caster {1}, pinned {2}")
  @CsvSource({
    "beast/bat_form, true, HELD",
    "beast/long_leap, true, HELD",
    "beast/night_terror, true, HELD",
    "beast/pounce, true, HELD",
    "core/vanish, true, HELD",
    "occult/mist_form, true, HELD",
    "occult/shadow_step, true, HELD",
    "slayer/heartstrike, true, HELD",
    "slayer/sidestep, true, HELD",
    "core/blood_rush, false, READY",
    "noble/glamour, false, READY",
    "occult/hex, false, READY",
    "slayer/riposte, false, READY",
    "trapper/snare, false, READY"
  })
  @DisplayName("a pin stops every power that moves its caster and leaves the others alone")
  void pinned(final String skill, final boolean moves, final PowerUse.Verdict expected)
      throws IOException {
    assertEquals(moves, PowerStage.skill(skill).power().orElseThrow().has(PowerGroup.MOVES));
    try (PowerStage stage = new PowerStage(Set.of("PINNED"), skill)) {
      assertEquals(expected, Powers.check(stage.caster(), PowerStage.SKILL));
    }
  }

  @ParameterizedTest(name = "{0} blood for a power costing 3: {1}")
  @CsvSource({"2, THIRSTY", "3, READY", "4, READY"})
  @DisplayName("a power needs at least the blood it costs")
  void blood(final int held, final PowerUse.Verdict expected) throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(), "core/blood_rush")) {
      stage.blood(held);
      assertEquals(expected, Powers.check(stage.caster(), PowerStage.SKILL));
    }
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(
      value = PowerUse.Verdict.class,
      mode = EnumSource.Mode.EXCLUDE,
      names = {"READY", "NO_POWER"})
  @DisplayName("every refusal the action bar shows has an English line")
  void everyVerdictIsWorded(final PowerUse.Verdict verdict) throws IOException {
    final JsonObject english =
        JsonParser.parseString(Files.readString(ENGLISH, StandardCharsets.UTF_8)).getAsJsonObject();
    assertTrue(english.has(verdict.translationKey()), verdict.translationKey());
  }
}
