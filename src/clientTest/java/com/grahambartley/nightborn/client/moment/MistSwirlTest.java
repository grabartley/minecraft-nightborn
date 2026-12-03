package com.grahambartley.nightborn.client.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MistSwirlTest {

  @ParameterizedTest(name = "start {0} at age {1} of {2} -> {3}")
  @CsvSource({"0.5, 0, 40, 0.5", "0.5, 20, 40, 0.65", "0.5, 40, 40, 0.8", "0.5, 80, 40, 0.8"})
  @DisplayName("the mist drifts outward as it ages and no further once it is spent")
  void radius(final float start, final float age, final int maxAge, final float radius) {
    assertEquals(radius, MistSwirl.radius(start, age, maxAge), 1.0E-5F);
  }

  @ParameterizedTest(name = "phase {0} at age {1} -> {2}")
  @CsvSource({"0, 0, 0", "0, 10, 1.8", "1.5, 10, 3.3"})
  @DisplayName("the mist turns steadily about the player from where it began")
  void angle(final float phase, final float age, final float angle) {
    assertEquals(angle, MistSwirl.angle(phase, age), 1.0E-5F);
  }

  @ParameterizedTest(name = "radius {0}, angle {1} -> ({2}, {3})")
  @CsvSource({"1, 0, 1, 0", "2, 1.5707964, 0, 2", "0.5, 3.1415927, -0.5, 0"})
  @DisplayName("a point on the swirl sits on a circle of its radius")
  void offsets(final float radius, final float angle, final double x, final double z) {
    assertEquals(x, MistSwirl.offsetX(radius, angle), 1.0E-4);
    assertEquals(z, MistSwirl.offsetZ(radius, angle), 1.0E-4);
  }
}
