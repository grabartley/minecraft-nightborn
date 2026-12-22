package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import com.grahambartley.nightborn.batform.BatFormPower;
import com.grahambartley.nightborn.batform.WingedFormPower;
import com.grahambartley.nightborn.faith.KindlePower;
import com.grahambartley.nightborn.faith.PrayerPower;
import com.grahambartley.nightborn.lord.RallyPower;
import com.grahambartley.nightborn.lord.SummonPower;
import com.grahambartley.nightborn.mind.CommandPower;
import com.grahambartley.nightborn.mind.GlamourPower;
import com.grahambartley.nightborn.mind.MesmerisePower;
import com.grahambartley.nightborn.mob.ShippedClips;
import com.grahambartley.nightborn.occult.FamiliarPower;
import com.grahambartley.nightborn.occult.FogPower;
import com.grahambartley.nightborn.occult.MistPower;
import com.grahambartley.nightborn.occult.ShadowStepPower;
import com.grahambartley.nightborn.occult.SwarmPower;
import com.grahambartley.nightborn.seeker.MarkPower;
import com.grahambartley.nightborn.seeker.SightPower;
import com.grahambartley.nightborn.sight.SensePower;
import com.grahambartley.nightborn.trap.FieldPower;
import com.grahambartley.nightborn.trap.TrapPower;
import com.grahambartley.nightborn.vanish.VanishPower;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.entity.effect.StatusEffects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SkillPowerTest {

  private static final Path SKILLS = Path.of("src/main/resources/data/nightborn/nightborn/skill");

  private static final Set<String> DEFAULTS_LEFT_OUT =
      Set.of(
          "amplifier = 0.0",
          "low = 0.0",
          "min_range = 0.0",
          "operation = add_value",
          "pitch = 1.0",
          "size = 0.5",
          "weight = 1.0");

  @Test
  @DisplayName("a power reads its blood cost, cooldown, effects and sound")
  void parses() {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":3,\"cooldown_ticks\":600,\"effects\":[{\"id\":\"minecraft:speed\",\"amplifier\":1,\"duration\":160}],\"sound\":\"minecraft:entity.warden.heartbeat\"}"))
            .getOrThrow();
    assertEquals(3, power.blood());
    assertEquals(600, power.cooldownTicks());
    assertEquals(StatusEffects.SPEED, power.effects().get(0).getEffectType());
    assertEquals(160, power.effects().get(0).getDuration());
    assertTrue(power.sound().isPresent());
    assertTrue(power.kind(TrackPower.class).isEmpty());
    assertTrue(power.kind(BatFormPower.class).isEmpty());
    assertTrue(power.kind(LeapPower.class).isEmpty());
    assertTrue(power.kind(MesmerisePower.class).isEmpty());
    assertTrue(power.kind(FamiliarPower.class).isEmpty());
    assertTrue(power.kind(FogPower.class).isEmpty());
    assertTrue(power.kind(ShadowStepPower.class).isEmpty());
    assertTrue(power.kind(VanishPower.class).isEmpty());
    assertTrue(power.kind(RallyPower.class).isEmpty());
    assertTrue(power.kind(SummonPower.class).isEmpty());
    assertTrue(power.mob().isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"blood\":3,\"cooldown_ticks\":400,\"rally\":{\"range\":32}} | true | false",
        "{\"blood\":4,\"cooldown_ticks\":600,\"summon\":{\"entity\":\"nightborn:vampire_bat\",\"count\":4}} | false | true"
      })
  @DisplayName("a power can rally a household or summon creatures to the caster")
  void ralliesOrSummons(final String json, final boolean rally, final boolean summon) {
    final SkillPower power =
        SkillPower.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(rally, power.has(RallyPower.class));
    assertEquals(summon, power.has(SummonPower.class));
  }

  @ParameterizedTest(name = "{0} -> mobs never use {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"blood\":0,\"cooldown_ticks\":20} | false",
        "{\"blood\":0,\"cooldown_ticks\":20,\"mobs_never_use\":true} | true",
        "{\"blood\":0,\"cooldown_ticks\":20,\"mobs_never_use\":false} | false"
      })
  @DisplayName("a power can say on purpose that mobs never use it")
  void mobsNeverUse(final String json, final boolean never) {
    assertEquals(
        never,
        SkillPower.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .getOrThrow()
            .mobsNeverUse());
  }

  @Test
  @DisplayName("a power can say how a vampire mob uses it")
  void mobUse() {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":3,\"cooldown_ticks\":600,\"mob\":{\"max_range\":20,\"tell_ticks\":12,\"tell_sound\":\"minecraft:entity.warden.sonic_charge\",\"tell_clip\":\"blood_rush_tell\"}}"))
            .getOrThrow();
    assertEquals(12, power.mob().orElseThrow().tellTicks());
  }

  @Test
  @DisplayName("a power can track the nearest vampire instead of giving effects")
  void tracks() {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":0,\"cooldown_ticks\":1200,\"track\":{\"range\":64,\"duration_ticks\":200}}"))
            .getOrThrow();
    assertEquals(0, power.blood());
    assertTrue(power.effects().isEmpty());
    assertEquals(new TrackPower(64, 200), power.kind(TrackPower.class).orElseThrow());
  }

  @Test
  @DisplayName("a power can turn the caster into a bat or throw it into a leap")
  void shapes() {
    final SkillPower bat =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":2,\"cooldown_ticks\":100,\"bat_form\":{\"land_range\":3}}"))
            .getOrThrow();
    final SkillPower leap =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":1,\"cooldown_ticks\":100,\"leap\":{\"forward\":1.4,\"up\":0.5}}"))
            .getOrThrow();
    assertEquals(new BatFormPower(3.0F, List.of()), bat.kind(BatFormPower.class).orElseThrow());
    assertTrue(bat.kind(LeapPower.class).isEmpty());
    assertEquals(new LeapPower(1.4F, 0.5F), leap.kind(LeapPower.class).orElseThrow());
    assertTrue(leap.kind(BatFormPower.class).isEmpty());
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {
        "{\"blood\":21,\"cooldown_ticks\":0}",
        "{\"blood\":-1,\"cooldown_ticks\":0}",
        "{\"blood\":1,\"cooldown_ticks\":-5}",
        "{\"cooldown_ticks\":10}"
      })
  @DisplayName(
      "a power costing more than a full blood bar, or with a negative cooldown, is rejected")
  void rejects(final String json) {
    assertFalse(SkillPower.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @Test
  @DisplayName("a power can mesmerise whatever the caster stares at")
  void mesmerises() {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":2,\"cooldown_ticks\":300,\"mesmerise\":{\"range\":12,\"stare_ticks\":20,\"duration_ticks\":200,\"player_duration_ticks\":60,\"player_slowness\":2}}"))
            .getOrThrow();
    assertEquals(20, power.kind(MesmerisePower.class).orElseThrow().stareTicks());
    assertTrue(power.effects().isEmpty());
  }

  @Test
  @DisplayName("a power can summon a familiar, breathe a fog or step through the shadows")
  void occult() {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":4,\"cooldown_ticks\":600,"
                        + "\"familiar\":{\"lifetime_ticks\":1200,\"health\":10,\"damage\":3,\"scout_range\":24,\"scout_ticks\":200,\"mark_radius\":8,\"mark_ticks\":200,\"carry_slots\":9},"
                        + "\"fog\":{\"radius\":4,\"duration_ticks\":160,\"effects\":[{\"id\":\"minecraft:blindness\",\"duration\":60}]},"
                        + "\"shadow_step\":{\"range\":16,\"behind\":1.5}}"))
            .getOrThrow();
    assertEquals(1200, power.kind(FamiliarPower.class).orElseThrow().lifetimeTicks());
    assertEquals(4.0F, power.kind(FogPower.class).orElseThrow().radius());
    assertEquals(16.0F, power.kind(ShadowStepPower.class).orElseThrow().range());
  }

  @ParameterizedTest(name = "{0} blocks, gone {1} ticks")
  @CsvSource({"4, 5", "2, 1", "8, 20"})
  @DisplayName("a power can vanish the caster a set distance for a set time")
  void vanishes(final float distance, final int goneTicks) {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":1,\"cooldown_ticks\":100,\"vanish\":{\"distance\":"
                        + distance
                        + ",\"gone_ticks\":"
                        + goneTicks
                        + "}}"))
            .getOrThrow();
    assertEquals(distance, power.kind(VanishPower.class).orElseThrow().distance());
    assertEquals(goneTicks, power.kind(VanishPower.class).orElseThrow().goneTicks());
    assertTrue(power.kind(ShadowStepPower.class).isEmpty());
  }

  @ParameterizedTest(name = "shadow step {0}, vanish {1}: loads {2}")
  @CsvSource({"true, false, true", "false, true, true", "true, true, false", "false, false, true"})
  @DisplayName("a power moves its caster one way at most")
  void oneMove(final boolean step, final boolean vanish, final boolean loads) {
    final String json =
        "{\"blood\":1,\"cooldown_ticks\":100"
            + (step ? ",\"shadow_step\":{\"range\":16,\"behind\":1.5}" : "")
            + (vanish ? ",\"vanish\":{\"distance\":4,\"gone_ticks\":5}" : "")
            + "}";
    assertEquals(
        loads, SkillPower.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"blood\":2,\"cooldown_ticks\":400,\"pounce\":{\"range\":10,\"pin_ticks\":40,\"player_pin_ticks\":20}} | pounce",
        "{\"blood\":4,\"cooldown_ticks\":1200,\"mist\":{\"duration_ticks\":160,\"harm\":2}} | mist",
        "{\"blood\":2,\"cooldown_ticks\":600,\"command\":{\"range\":12,\"duration_ticks\":600}} | command",
        "{\"blood\":5,\"cooldown_ticks\":3600,\"glamour\":{\"duration_ticks\":600}} | glamour",
        "{\"blood\":1,\"cooldown_ticks\":600,\"sense\":{\"range\":24,\"duration_ticks\":160}} | sense",
        "{\"blood\":6,\"cooldown_ticks\":6000,\"swarm\":{\"radius\":12,\"duration_ticks\":300,\"damage\":1,\"every_ticks\":20,\"recent_ticks\":200},\"frees\":{\"skills\":[\"nightborn:occult/shadow_step\"],\"duration_ticks\":300}} | swarm"
      })
  @DisplayName("a power reads each new kind of effect from its own block")
  void newBlocks(final String json, final String block) {
    final SkillPower power =
        SkillPower.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(block.equals("pounce"), power.has(PouncePower.class));
    assertEquals(block.equals("mist"), power.has(MistPower.class));
    assertEquals(block.equals("command"), power.has(CommandPower.class));
    assertEquals(block.equals("glamour"), power.has(GlamourPower.class));
    assertEquals(block.equals("sense"), power.has(SensePower.class));
    assertEquals(block.equals("swarm"), power.has(SwarmPower.class) && power.has(FreePower.class));
  }

  @ParameterizedTest(name = "leap {0}, mist {1}: loads {2}")
  @CsvSource({"true, false, true", "false, true, true", "true, true, false"})
  @DisplayName("a power that leaps cannot also turn its caster to mist")
  void oneShape(final boolean leap, final boolean mist, final boolean loads) {
    final String json =
        "{\"blood\":1,\"cooldown_ticks\":100"
            + (leap ? ",\"leap\":{\"forward\":1.4,\"up\":0.55}" : "")
            + (mist ? ",\"mist\":{\"duration_ticks\":160,\"harm\":2}" : "")
            + "}";
    assertEquals(
        loads, SkillPower.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).isSuccess());
  }

  @ParameterizedTest(name = "{0} -> leaves the ground {1}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"blood\":2,\"cooldown_ticks\":400,\"leap\":{\"forward\":1.5,\"up\":0.6}} | true",
        "{\"blood\":2,\"cooldown_ticks\":400,\"pounce\":{\"range\":10,\"pin_ticks\":40,\"player_pin_ticks\":20}} | true",
        "{\"blood\":3,\"cooldown_ticks\":600,\"effects\":[{\"id\":\"minecraft:speed\",\"duration\":160}]} | false",
        "{\"blood\":0,\"cooldown_ticks\":500,\"net\":{\"range\":24,\"speed\":2,\"ground_ticks\":100,\"damage_type\":\"nightborn:silver\"}} | false"
      })
  @DisplayName("a leap or pounce leaves the ground, so a netted caster cannot use it")
  void leavesTheGround(final String json, final boolean leaves) {
    assertEquals(
        leaves,
        SkillPower.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .getOrThrow()
            .has(PowerTrait.LEAVES_THE_GROUND));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"blood\":0,\"cooldown_ticks\":20,\"clip\":\"power_gaze\"} | power_gaze",
        "{\"blood\":0,\"cooldown_ticks\":20} | ''"
      })
  @DisplayName("a power may name the one clip any caster plays when it is used")
  void clip(final String json, final String clip) {
    assertEquals(
        clip,
        SkillPower.CODEC
            .parse(JsonOps.INSTANCE, JsonParser.parseString(json))
            .getOrThrow()
            .clip()
            .orElse(""));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedPowers")
  @DisplayName(
      "every value a shipped power names is read and written back, unless it is the default")
  void shippedValues(final Path file) throws IOException {
    final JsonObject shipped =
        JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonObject("power");
    final Set<String> lost = new TreeSet<>(values("", shipped));
    lost.removeAll(values("", written(power(file).orElseThrow())));
    lost.removeIf(
        value ->
            DEFAULTS_LEFT_OUT.contains(
                value.substring(value.lastIndexOf('.', value.indexOf(" = ")) + 1)));
    assertEquals(Set.of(), lost);
  }

  private static Set<String> values(final String path, final JsonElement json) {
    final Set<String> values = new TreeSet<>();
    if (json.isJsonObject()) {
      json.getAsJsonObject()
          .entrySet()
          .forEach(entry -> values.addAll(values(path + "." + entry.getKey(), entry.getValue())));
    } else if (json.isJsonArray()) {
      final JsonArray array = json.getAsJsonArray();
      for (int at = 0; at < array.size(); at++) {
        values.addAll(values(path + "[" + at + "]", array.get(at)));
      }
      values.add(path + " holds " + array.size());
    } else {
      final JsonPrimitive value = json.getAsJsonPrimitive();
      values.add(path + " = " + (value.isNumber() ? value.getAsFloat() : value.getAsString()));
    }
    return values;
  }

  private static JsonObject written(final SkillPower power) {
    return SkillPower.CODEC.encodeStart(JsonOps.INSTANCE, power).getOrThrow().getAsJsonObject();
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(
      strings = {
        "\"heal\":{\"health\":4,\"ticks\":20},\"leap\":{\"forward\":1.4,\"up\":0.5}",
        "\"leap\":{\"forward\":1.4,\"up\":0.5},\"heal\":{\"health\":4,\"ticks\":20}"
      })
  @DisplayName("a power moves its caster before it does anything else, however the data lists it")
  void movesFirst(final String blocks) {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString("{\"blood\":0,\"cooldown_ticks\":0," + blocks + "}"))
            .getOrThrow();
    assertEquals(List.of(new LeapPower(1.4F, 0.5F), new HealPower(4.0F, 20, false)), power.kinds());
    assertTrue(power.has(PowerGroup.MOVES));
  }

  static Stream<Path> shippedPowers() throws IOException {
    try (Stream<Path> files = Files.walk(SKILLS)) {
      return files
          .filter(file -> file.toString().endsWith(".json"))
          .filter(file -> power(file).isPresent())
          .toList()
          .stream();
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedPowers")
  @DisplayName(
      "every shipped power plays a clip the player rig ships, unless it changes the player's"
          + " whole shape")
  void shippedPlayerClips(final Path file) {
    final SkillPower power = power(file).orElseThrow();
    final boolean changesShape =
        power.has(BatFormPower.class)
            || power.has(WingedFormPower.class)
            || power.has(MistPower.class);
    assertEquals(!changesShape, power.clip().isPresent(), "names a clip");
    power.clip().ifPresent(clip -> assertTrue(ShippedClips.vampire().contains(clip), clip));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("shippedPowers")
  @DisplayName(
      "every shipped power has a sound, and its sounds are softer than full volume so repeating"
          + " them never grates")
  void shippedSoundsAreSoft(final Path file) {
    final SkillPower power = power(file).orElseThrow();
    assertTrue(power.sound().isPresent(), "has a sound");
    Stream.of(
            power.sound(),
            power.endSound(),
            power.kind(TrapPower.class).map(trap -> trap.spring().sound()))
        .flatMap(Optional::stream)
        .forEach(sound -> assertTrue(sound.volume() < 1.0F, sound.id() + " " + sound.volume()));
  }

  @Test
  @DisplayName("a power may name a sound it makes when it ends")
  void endSound() {
    final SkillPower power =
        SkillPower.CODEC
            .parse(
                JsonOps.INSTANCE,
                JsonParser.parseString(
                    "{\"blood\":0,\"cooldown_ticks\":20,\"end_sound\":{\"id\":\"minecraft:block.bell.use\",\"volume\":0.5}}"))
            .getOrThrow();
    assertEquals(0.5F, power.endSound().orElseThrow().volume());
  }

  private static Optional<SkillPower> power(final Path file) {
    try {
      final JsonObject skill = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
      return skill.has("power")
          ? Optional.of(SkillPower.CODEC.parse(JsonOps.INSTANCE, skill.get("power")).getOrThrow())
          : Optional.empty();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"blood\":0,\"cooldown_ticks\":0} | | false",
        "{\"blood\":0,\"cooldown_ticks\":0,\"clip\":\"gaze\"} | gaze | false",
        "{\"blood\":0,\"cooldown_ticks\":0,\"clip\":\"gaze\",\"needs\":[\"eyes\"]} | gaze | true",
        "{\"blood\":0,\"cooldown_ticks\":0,\"needs\":[\"voice\"]} | | true"
      })
  @DisplayName("a power keeps its clip beside the senses it works through")
  void clipAndNeeds(final String json, final String clip, final boolean needsAHead) {
    final SkillPower power =
        SkillPower.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
    assertEquals(Optional.ofNullable(clip), power.clip());
    assertEquals(power.body().clip(), power.clip());
    assertEquals(needsAHead, power.body().needsAHead());
  }

  @ParameterizedTest(name = "{0} needs {1}")
  @CsvSource({
    "noble/mesmerise, EYES",
    "noble/sovereigns_gaze, EYES",
    "noble/glamour, EYES",
    "noble/command, VOICE",
    "lord/rally, VOICE",
    "occult/hex, VOICE",
    "occult/black_mass, VOICE"
  })
  @DisplayName("each shipped power that works through the eyes or the voice says so")
  void shippedNeeds(final String skill, final PowerSense sense) throws IOException {
    final JsonObject json =
        JsonParser.parseString(Files.readString(SKILLS.resolve(skill + ".json"))).getAsJsonObject();
    final SkillPower power =
        SkillPower.CODEC.parse(JsonOps.INSTANCE, json.get("power")).getOrThrow();
    assertEquals(List.of(sense), power.body().needs());
  }

  static Stream<Arguments> hunterPaths() {
    return Stream.of(
        Arguments.of(
            "faithful/blood_fire",
            (Function<SkillPower, Object>) p -> p.kind(KindlePower.class).orElseThrow().damage(),
            1.5F),
        Arguments.of(
            "faithful/mend",
            (Function<SkillPower, Object>) p -> p.kind(PrayerPower.class).orElseThrow().selfShare(),
            0.5F),
        Arguments.of(
            "faithful/consecrate",
            (Function<SkillPower, Object>)
                p -> p.kind(FieldPower.class).orElseThrow().weakens().orElseThrow().strength(),
            Optional.of(25)),
        Arguments.of(
            "faithful/sanctuary",
            (Function<SkillPower, Object>) p -> p.kind(PrayerPower.class).orElseThrow().radius(),
            6.0F),
        Arguments.of(
            "seeker/mark_quarry",
            (Function<SkillPower, Object>) p -> p.kind(MarkPower.class).orElseThrow().damageShare(),
            0.2),
        Arguments.of(
            "seeker/mark_quarry",
            (Function<SkillPower, Object>)
                p -> p.kind(MarkPower.class).orElseThrow().staggerBonusTicks(),
            10),
        Arguments.of(
            "seeker/true_sight",
            (Function<SkillPower, Object>)
                p ->
                    p.kind(SightPower.class).orElseThrow().bars().stream()
                        .map(Object::toString)
                        .toList(),
            List.of(
                "nightborn:core/vanish",
                "nightborn:occult/shadow_veil",
                "nightborn:occult/mist_form")),
        Arguments.of(
            "seeker/true_sight",
            (Function<SkillPower, Object>) p -> p.mob().orElseThrow().tellTicks(),
            10),
        Arguments.of(
            "seeker/revelation",
            (Function<SkillPower, Object>) p -> p.mob().orElseThrow().tellTicks(),
            16),
        Arguments.of(
            "trapper/snare",
            (Function<SkillPower, Object>)
                p -> p.kind(TrapPower.class).orElseThrow().arming().ticks(true),
            10),
        Arguments.of(
            "trapper/snare",
            (Function<SkillPower, Object>)
                p -> p.kind(TrapPower.class).orElseThrow().arming().rushedWithin(),
            4.0F),
        Arguments.of(
            "trapper/snare",
            (Function<SkillPower, Object>)
                p -> p.kind(TrapPower.class).orElseThrow().arming().ticks(false),
            40),
        Arguments.of(
            "trapper/net_shot", (Function<SkillPower, Object>) SkillPower::cooldownTicks, 300),
        Arguments.of(
            "trapper/flash_trap",
            (Function<SkillPower, Object>) p -> p.mob().orElseThrow().uses().size(),
            3));
  }

  @ParameterizedTest(name = "{0} -> {2}")
  @MethodSource("hunterPaths")
  @DisplayName("each hunter path ships the numbers its rebalance sets")
  void shippedHunterPaths(
      final String skill, final Function<SkillPower, Object> read, final Object expected)
      throws IOException {
    final JsonObject json =
        JsonParser.parseString(Files.readString(SKILLS.resolve(skill + ".json"))).getAsJsonObject();
    final SkillPower power =
        SkillPower.CODEC.parse(JsonOps.INSTANCE, json.get("power")).getOrThrow();
    assertEquals(expected, read.apply(power));
  }
}
