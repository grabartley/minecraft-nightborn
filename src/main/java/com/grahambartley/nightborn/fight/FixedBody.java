package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.config.MobSettings;
import java.util.OptionalDouble;

public interface FixedBody {

  OptionalDouble fixedHealth(MobSettings settings);

  default OptionalDouble fixedDamage(final MobSettings settings) {
    return OptionalDouble.empty();
  }
}
