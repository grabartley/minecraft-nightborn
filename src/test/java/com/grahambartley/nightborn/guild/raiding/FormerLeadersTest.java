package com.grahambartley.nightborn.guild.raiding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FormerLeadersTest {

  private static final RaidLeader ELDER_LEADER =
      new RaidLeader(
          Identifier.of("nightborn", "raid_leader"), Identifier.of("nightborn", "master"));
  private static final RaidLeader ANCIENT_LEADER =
      new RaidLeader(
          Identifier.of("nightborn", "old_leader"), Identifier.of("nightborn", "master"));

  @ParameterizedTest(name = "{0} loads as {1}")
  @CsvSource({
    "nightborn:veteran_hunter, nightborn:hunter",
    "nightborn:hunter, nightborn:hunter",
    "nightborn:guild_master, nightborn:guild_master",
    "minecraft:zombie, minecraft:zombie",
    "'', ''"
  })
  @DisplayName("only a saved veteran hunter is loaded as a hunter")
  void renamesOnlyTheFormerType(final String saved, final String loaded) {
    final NbtCompound nbt = new NbtCompound();
    nbt.putString(FormerLeaders.TYPE_KEY, saved);
    FormerLeaders.rename(nbt);
    assertEquals(loaded, nbt.getString(FormerLeaders.TYPE_KEY));
  }

  @ParameterizedTest(name = "saved with its old key {0}: former {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a hunter is a former leader only when it was saved as one")
  void knowsAFormerLeader(final boolean saved) {
    final NbtCompound nbt = new NbtCompound();
    if (saved) {
      nbt.putString(FormerLeaders.FORMER_KEY, "nightborn:veteran");
    }
    assertEquals(saved, FormerLeaders.former(nbt));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"none", "elder", "ancient", "both"})
  @DisplayName("a former leader takes the leader of the first party that has one")
  void takesTheFirstLeader(final String led) {
    final Map<String, Optional<RaidLeader>> leaders =
        Map.of(
            "none", Optional.empty(),
            "elder", Optional.of(ELDER_LEADER),
            "ancient", Optional.of(ANCIENT_LEADER),
            "both", Optional.of(ANCIENT_LEADER));
    final Stream<RaidArms> arms =
        Stream.of(
            arms("nightborn:fledgling", Optional.empty()),
            arms(
                "nightborn:elder",
                led.equals("elder") || led.equals("both")
                    ? Optional.of(ELDER_LEADER)
                    : Optional.empty()),
            arms(
                "nightborn:ancient",
                led.equals("ancient") || led.equals("both")
                    ? Optional.of(ANCIENT_LEADER)
                    : Optional.empty()));
    assertEquals(leaders.get(led), FormerLeaders.first(arms));
  }

  private static RaidArms arms(final String stage, final Optional<RaidLeader> leader) {
    return new RaidArms(Identifier.of(stage), leader, List.of(), Map.of());
  }

  @ParameterizedTest(name = "pending {0}: still former after a save {0}")
  @CsvSource({"true", "false"})
  @DisplayName("a hunter saved before it is rebuilt is still rebuilt when it next loads")
  void keepsAPendingConversionThroughASave(final boolean pending) {
    final NbtCompound saved = new NbtCompound();
    FormerLeaders.keep(saved, pending);
    assertEquals(pending, FormerLeaders.former(saved));
  }
}
