package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.mob.look.VampireRig;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public final class RigClipFiles {

  private RigClipFiles() {}

  public static Identifier file(final Identifier rig) {
    return Identifier.of(
        rig.getNamespace(), "animations/entity/" + rig.getPath() + ".animation.json");
  }

  public static List<Identifier> read(final Identifier rig) {
    final Identifier own = file(rig);
    final boolean vampire =
        Arrays.stream(VampireRig.values()).anyMatch(worn -> worn.clips().equals(own));
    return vampire ? Stream.of(own, VampireRig.sharedClips()).distinct().toList() : List.of(own);
  }

  public static Optional<Set<String>> clips(
      final Identifier rig, final Function<Identifier, Optional<Set<String>>> loaded) {
    final List<Identifier> files = read(rig);
    final Optional<Set<String>> own = loaded.apply(files.getFirst());
    if (own.isEmpty()) {
      return Optional.empty();
    }
    final Set<String> clips = new HashSet<>(own.get());
    files.stream().skip(1).map(loaded).flatMap(Optional::stream).forEach(clips::addAll);
    return Optional.of(clips);
  }
}
