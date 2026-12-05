package com.grahambartley.nightborn.guild;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import net.minecraft.util.Identifier;

public final class KitChoice {

  private KitChoice() {}

  public static Optional<Identifier> choose(
      final Map<Identifier, HunterKit> kits,
      final Optional<Identifier> wanted,
      final Optional<Identifier> firstPath,
      final boolean master,
      final Optional<Identifier> masterKit) {
    if (master && masterKit.filter(kits::containsKey).isPresent()) {
      return masterKit;
    }
    final Optional<Identifier> known = wanted.filter(kits::containsKey);
    if (known.isPresent()) {
      return known;
    }
    return firstPath.flatMap(
        path ->
            new TreeMap<>(kits)
                .entrySet().stream()
                    .filter(entry -> entry.getValue().path().filter(path::equals).isPresent())
                    .map(Map.Entry::getKey)
                    .findFirst());
  }

  public static List<Map<Identifier, Integer>> leanings(
      final Map<Identifier, HunterKit> kits, final Optional<Identifier> wanted) {
    return wanted
        .map(kits::get)
        .flatMap(HunterKit::path)
        .map(path -> List.of(Map.of(path, 1)))
        .orElse(List.of());
  }
}
