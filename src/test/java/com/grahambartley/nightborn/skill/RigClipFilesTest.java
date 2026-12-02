package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class RigClipFilesTest {

  private static Identifier file(final String name) {
    return Identifier.of("nightborn", "animations/entity/" + name + ".animation.json");
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      value = {
        "nightborn:hunter|hunter",
        "nightborn:vampire|vampire",
        "nightborn:vampire_lord|vampire_lord vampire",
        "nightborn:vampire_eldest|vampire_eldest vampire",
        "nightborn:restless_dead|restless_dead"
      })
  void aRigReadsItsOwnFileThenAnyFileItFallsBackTo(final String rig, final String files) {
    assertEquals(
        Stream.of(files.split(" ")).map(RigClipFilesTest::file).toList(),
        RigClipFiles.read(Identifier.of(rig)));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"nightborn:hunter,hunter", "other:hunter,hunter"})
  void aRigsFileSitsInItsOwnNamespace(final String rig, final String name) {
    final Identifier id = Identifier.of(rig);
    assertEquals(
        Identifier.of(id.getNamespace(), "animations/entity/" + name + ".animation.json"),
        RigClipFiles.file(id));
  }

  static Stream<Arguments> clipCases() {
    return Stream.of(
        Arguments.of(
            "a rig with no fallback has only its own clips",
            "hunter",
            Map.of(file("hunter"), Set.of("stake_strike"), file("vampire"), Set.of("hiss")),
            Optional.of(Set.of("stake_strike"))),
        Arguments.of(
            "a lord has its own clips and the shared ones",
            "vampire_lord",
            Map.of(file("vampire_lord"), Set.of("rally_tell"), file("vampire"), Set.of("hiss")),
            Optional.of(Set.of("rally_tell", "hiss"))),
        Arguments.of(
            "a lord whose shared file is missing keeps its own clips",
            "vampire_lord",
            Map.of(file("vampire_lord"), Set.of("rally_tell")),
            Optional.of(Set.of("rally_tell"))),
        Arguments.of(
            "a rig whose own file is missing has no clips",
            "vampire_lord",
            Map.of(file("vampire"), Set.of("hiss")),
            Optional.empty()),
        Arguments.of("an unknown rig has no clips", "ghoul", Map.of(), Optional.empty()));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("clipCases")
  void aRigHoldsTheClipsOfEveryFileItReads(
      final String name,
      final String rig,
      final Map<Identifier, Set<String>> loaded,
      final Optional<Set<String>> clips) {
    assertEquals(
        clips,
        RigClipFiles.clips(
            Identifier.of("nightborn", rig), file -> Optional.ofNullable(loaded.get(file))));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"vampire", "vampire_lord", "vampire_eldest"})
  void everyVampireRigEndsOnTheSharedClips(final String rig) {
    assertEquals(
        file("vampire"), List.copyOf(RigClipFiles.read(Identifier.of("nightborn", rig))).getLast());
  }
}
