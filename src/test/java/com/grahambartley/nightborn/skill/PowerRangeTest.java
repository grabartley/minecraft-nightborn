package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.mind.CommandPower;
import com.grahambartley.nightborn.occult.ShadowStepPower;
import com.grahambartley.nightborn.seeker.ScenePower;
import com.grahambartley.nightborn.slayer.DashPower;
import com.grahambartley.nightborn.slayer.DownBlow;
import com.grahambartley.nightborn.slayer.LungePower;
import com.grahambartley.nightborn.vanish.VanishPower;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PowerRangeTest {

  private static final CastAim CAST = CastAim.toward(new Vec3d(1, 2, 3));

  @ParameterizedTest(name = "{0} asks {1} within {2}.{3}")
  @CsvSource({
    "beast/pounce, PowerSight.aimed, pounce, range",
    "occult/hex, PowerSight.aimed, hex, range",
    "seeker/mark_quarry, PowerSight.aimed, mark_quarry, range",
    "slayer/heartstrike, PowerSight.aimed, lunge, distance",
    "noble/mesmerise, Mesmerise.target, mesmerise, range",
    "trapper/snare, TrapSpots.spot, trap, range",
    "trapper/flash_trap, TrapSpots.spot, trap, range",
    "trapper/bait, TrapSpots.spot, bait, range",
    "faithful/judgement, TrapSpots.spot, prayer, spot_range",
    "faithful/blessing, Wielders.blessed, blessing, range"
  })
  @DisplayName("a power that picks a creature or a spot looks as far as its own data says")
  void looksAsFarAsTheDataSays(
      final String skill, final String question, final String block, final String field)
      throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(), skill)) {
      aim(stage, skill);
      final List<Object> asked = stage.asked(question);
      assertEquals(stage.caster(), asked.get(0));
      assertEquals(shipped(skill, block, field), ((Number) asked.get(1)).doubleValue());
      assertEquals(CAST, asked.get(2));
    }
  }

  static Stream<Arguments> numbers() {
    return Stream.of(
        Arguments.of(
            "occult/shadow_step",
            "ShadowStep.destination",
            List.of(new ShadowStepPower(16.0F, 1.5F), CAST)),
        Arguments.of(
            "core/vanish",
            "Vanish.destination",
            List.of(new VanishPower(4.0F, 5), PowerHeading.LEFT, CAST)),
        Arguments.of(
            "slayer/sidestep",
            "Dashes.destination",
            List.of(new DashPower(4.0F, 6, 5, 30, 8.0F), PowerHeading.LEFT, CAST)),
        Arguments.of(
            "seeker/read_the_scene", "Scenes.read", List.of(new ScenePower(8.0F, 4.0F, 24000))));
  }

  @ParameterizedTest(name = "{0} asks {1}")
  @MethodSource("numbers")
  @DisplayName("a power that finds its own landing or scene is given its data, heading and aim")
  void givenItsOwnNumbers(final String skill, final String question, final List<Object> expected)
      throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(), skill)) {
      aim(stage, skill);
      final List<Object> asked = stage.asked(question);
      assertEquals(stage.caster(), asked.get(0));
      assertEquals(expected, asked.subList(1, asked.size()));
    }
  }

  @ParameterizedTest(name = "{0} asks {1}")
  @CsvSource({"slayer/heartstrike, Lunges.destination", "noble/command, Commands.aim"})
  @DisplayName("a lunge lands beside the creature it aims at, and a command looks its own distance")
  void lungesAndCommands(final String skill, final String question) throws IOException {
    try (PowerStage stage = new PowerStage(Set.of(), skill)) {
      aim(stage, skill);
      final List<Object> expected =
          question.startsWith("Lunges")
              ? List.of(
                  stage.caster(),
                  stage.foe(),
                  new LungePower(
                      5.0F, 0.3F, 0.5F, new DownBlow(0.4F, Identifier.of("nightborn", "elder"))))
              : List.of(stage.caster(), new CommandPower(12.0F, 600));
      assertEquals(expected, stage.asked(question).subList(0, expected.size()));
    }
  }

  private static void aim(final PowerStage stage, final String skill) throws IOException {
    final SkillPower power = PowerStage.skill(skill).power().orElseThrow();
    PowerUse.aim(
        new PowerAttempt(stage.caster(), PowerStage.SKILL, power, PowerHeading.LEFT, CAST));
  }

  private static double shipped(final String skill, final String block, final String field)
      throws IOException {
    final JsonObject json =
        JsonParser.parseString(Files.readString(PowerStage.SKILLS.resolve(skill + ".json")))
            .getAsJsonObject();
    return json.getAsJsonObject("power").getAsJsonObject(block).get(field).getAsDouble();
  }
}
