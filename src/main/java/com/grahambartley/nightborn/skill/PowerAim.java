package com.grahambartley.nightborn.skill;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public record PowerAim(PowerUse.Verdict verdict, Runnable cast) {

  public static PowerAim ready(final Runnable cast) {
    return new PowerAim(PowerUse.Verdict.READY, cast);
  }

  public static PowerAim refused(final PowerUse.Verdict reason) {
    return new PowerAim(reason, () -> {});
  }

  public static <T> PowerAim at(
      final Optional<T> found, final PowerUse.Verdict otherwise, final Consumer<T> cast) {
    return found
        .map(target -> ready(() -> cast.accept(target)))
        .orElseGet(() -> refused(otherwise));
  }

  static PowerAim all(final List<PowerAim> aims) {
    return aims.stream()
        .filter(aim -> aim.verdict() != PowerUse.Verdict.READY)
        .min(Comparator.comparing(PowerAim::verdict))
        .orElseGet(() -> ready(() -> aims.forEach(aim -> aim.cast().run())));
  }
}
