package com.grahambartley.nightborn.guild;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public final class HunterDataCheck {

  public record Items(
      Predicate<Identifier> isItem,
      Predicate<Identifier> isCrossbow,
      Predicate<Identifier> isCrucifix,
      Predicate<Identifier> isStake,
      Predicate<Identifier> isGun) {}

  private HunterDataCheck() {}

  public static List<String> problems(
      final Map<Identifier, HunterLook> looks,
      final Map<Identifier, HunterKit> kits,
      final Set<Identifier> paths,
      final Collection<Identifier> crucifixes,
      final Items items) {
    final List<String> problems = new ArrayList<>();
    for (final HunterRig rig : HunterRig.values()) {
      if (looks.values().stream().noneMatch(look -> look.rig() == rig)) {
        problems.add("there is no " + rig.asString() + " hunter look");
      }
    }
    if (kits.isEmpty()) {
      problems.add("there are no hunter kits");
    }
    new TreeMap<>(kits).forEach((id, kit) -> kitProblems(id, kit, paths, items, problems));
    for (final Identifier path : new TreeSet<>(paths)) {
      if (kits.values().stream().noneMatch(kit -> kit.path().filter(path::equals).isPresent())) {
        problems.add("no kit follows the path " + path);
      }
    }
    new TreeSet<>(crucifixes)
        .stream()
            .filter(items.isCrucifix().negate())
            .forEach(item -> problems.add("a hunter raises " + item + ", which is not a crucifix"));
    return problems;
  }

  private static void kitProblems(
      final Identifier id,
      final HunterKit kit,
      final Set<Identifier> paths,
      final Items items,
      final List<String> problems) {
    Stream.of(
            Stream.of(kit.mainHand()),
            kit.offHand().stream(),
            kit.bolt().stream(),
            kit.stake().stream(),
            guns(kit).map(KitGun::item),
            guns(kit).map(KitGun::round),
            guns(kit).flatMap(gun -> gun.raidRound().stream()),
            kit.rareWeapons().stream()
                .flatMap(rare -> Stream.concat(Stream.of(rare.item()), rare.inPlaceOf().stream())))
        .flatMap(named -> named)
        .filter(items.isItem().negate())
        .forEach(item -> problems.add(id + " uses " + item + ", which is not an item"));
    kit.path()
        .filter(path -> !paths.contains(path))
        .ifPresent(path -> problems.add(id + " follows " + path + ", which is not a hunter path"));
    kit.stake()
        .filter(items.isItem())
        .filter(items.isStake().negate())
        .ifPresent(item -> problems.add(id + " finishes with " + item + ", which is not a stake"));
    if (kit.bolt().isPresent()
        && !kit.handCrossbowInHand()
        && items.isItem().test(kit.mainHand())
        && !items.isCrossbow().test(kit.mainHand())) {
      problems.add(id + " has a bolt but " + kit.mainHand() + " is not a crossbow");
    }
    if (kit.bolt().isPresent() && kit.bolts() <= 0) {
      problems.add(id + " has a bolt but carries no bolts");
    }
    if (kit.handCrossbow().isPresent() && !kit.pouch()) {
      problems.add(id + " carries a hand crossbow but no bolts");
    }
    if (kit.handCrossbowInHand() && (kit.crucifixInHand() || kit.offHand().isPresent())) {
      problems.add(id + " holds its hand crossbow and something else in its off hand");
    }
    guns(kit)
        .map(KitGun::item)
        .filter(items.isItem())
        .filter(items.isGun().negate())
        .forEach(item -> problems.add(id + " carries " + item + " as a gun, which is not a gun"));
    if (guns(kit).findAny().isPresent()
        && (kit.handCrossbowInHand() || kit.offHand().isPresent())) {
      problems.add(id + " carries a gun for an off hand it already fills");
    }
    if (kit.crucifixInHand() && kit.offHand().isPresent()) {
      problems.add(id + " holds both its crucifix and " + kit.offHand().get() + " in its off hand");
    }
    if (kit.bolt().isPresent() && kit.meleeWithin() > kit.rangedBeyond()) {
      problems.add(id + " closes in further out than it stands off");
    }
    if (!KitRare.fits(kit.rareWeapons())) {
      problems.add(id + " gives its rare weapons chances that add up to more than one");
    }
  }

  private static Stream<KitGun> guns(final HunterKit kit) {
    return Stream.concat(kit.pistol().stream(), kit.musketoon().stream());
  }
}
