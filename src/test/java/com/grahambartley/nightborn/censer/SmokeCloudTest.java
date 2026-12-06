package com.grahambartley.nightborn.censer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SmokeCloudTest {

  @ParameterizedTest(name = "at ({0}, {1}), feet {2}, head {3}: inside {4}")
  @CsvSource({
    "0.0, 0.0, 64.0, 65.8, true",
    "1.2, 0.0, 64.0, 65.8, true",
    "0.9, 0.9, 64.0, 65.8, false",
    "1.3, 0.0, 64.0, 65.8, false",
    "0.0, 0.0, 66.6, 68.4, false",
    "0.0, 0.0, 61.0, 62.8, false",
    "0.0, 0.0, 62.5, 64.3, true"
  })
  @DisplayName(
      "a body stands in a cloud when it is within the cloud's round and overlaps its height")
  void inside(
      final double dx,
      final double dz,
      final double feet,
      final double head,
      final boolean inside) {
    assertEquals(inside, SmokeCloud.inside(dx, dz, feet, head, 64.0, 1.25));
  }

  @ParameterizedTest(name = "age {0}: active {1}, spent {2}")
  @CsvSource({
    "0, false, false",
    "5, false, false",
    "6, true, false",
    "85, true, false",
    "86, false, true"
  })
  @DisplayName("a cloud forms as the swing ends and lasts its four seconds")
  void lifetime(final int age, final boolean active, final boolean spent) {
    assertEquals(active, SmokeCloud.active(age, 6, 80));
    assertEquals(spent, SmokeCloud.spent(age, 6, 80));
  }

  @ParameterizedTest(name = "{0} clouds, limit {1}: removes {2}")
  @CsvSource({"3, 3, ''", "4, 3, 40", "5, 3, 50 40", "1, 3, ''"})
  @DisplayName("a fourth cloud from one holder removes the oldest")
  void overLimit(final int clouds, final int limit, final String removed) {
    final List<Integer> ages = List.of(10, 20, 30, 40, 50).subList(0, clouds);
    final List<Integer> expected =
        removed.isBlank()
            ? List.of()
            : java.util.Arrays.stream(removed.split(" ")).map(Integer::valueOf).toList();
    assertEquals(
        expected, SmokeCloud.overLimit(ages, Comparator.<Integer>naturalOrder().reversed(), limit));
  }

  @ParameterizedTest(name = "age {0}: {1}")
  @CsvSource({"0, 0.0", "6, 0.05", "25, 1.0", "50, 1.0", "85, 0.05", "86, 0.0"})
  @DisplayName("a cloud fades in as it forms and thins away at the end")
  void fade(final int age, final float alpha) {
    assertEquals(alpha, SmokeCloud.fade(age, 6, 80), 1.0E-4F);
  }
}
