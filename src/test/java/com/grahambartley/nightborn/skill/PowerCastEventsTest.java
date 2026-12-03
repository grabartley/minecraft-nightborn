package com.grahambartley.nightborn.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Identifier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PowerCastEventsTest {

  @ParameterizedTest(name = "a cast of {0} reaches the listener")
  @ValueSource(strings = {"nightborn:core/blood_rush", "nightborn:slayer/sidestep"})
  void listenersHearEveryCast(final String power) {
    final List<Identifier> heard = new ArrayList<>();
    PowerCastEvents.CAST.register((caster, id) -> heard.add(id));
    PowerCastEvents.CAST.invoker().cast(null, Identifier.of(power));
    assertEquals(Identifier.of(power), heard.get(heard.size() - 1));
  }
}
