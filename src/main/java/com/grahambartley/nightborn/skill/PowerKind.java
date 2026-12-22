package com.grahambartley.nightborn.skill;

import java.util.Optional;
import java.util.Set;

public interface PowerKind {

  PowerAim aim(PowerAttempt attempt);

  default Optional<PowerGroup> group() {
    return Optional.empty();
  }

  default Set<PowerTrait> traits() {
    return Set.of();
  }
}
