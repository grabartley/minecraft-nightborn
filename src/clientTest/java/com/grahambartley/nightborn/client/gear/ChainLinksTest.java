package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChainLinksTest {

  @ParameterizedTest(name = "{0} blocks: {1} links")
  @CsvSource({"0.0, 0", "0.25, 1", "1.0, 4", "12.0, 48", "100.0, 160"})
  @DisplayName("a cast chain draws one link every quarter of a block, up to a cap")
  void count(final double length, final int links) {
    assertEquals(links, ChainLinks.count(length));
  }

  @ParameterizedTest(name = "{0} blocks")
  @CsvSource({"1.0", "3.0", "12.0"})
  @DisplayName("links run evenly from the hand to the hook and turn by turns")
  void along(final double length) {
    final List<ChainLinks.Link> links = ChainLinks.along(Vec3d.ZERO, new Vec3d(length, 0.0, 0.0));
    final double step = length / links.size();
    for (int i = 0; i < links.size(); i++) {
      assertEquals(step * (i + 0.5), links.get(i).center().x, 1.0E-9);
      assertEquals(i % 2 == 1, links.get(i).turned());
    }
  }

  @ParameterizedTest(name = "({0}, {1}, {2})")
  @CsvSource({"1, 0, 0", "0, 0, 1", "0, 1, 0", "0, -1, 0", "0.6, 0.8, 0"})
  @DisplayName("every direction, straight up included, has a side to lay a link across")
  void across(final double x, final double y, final double z) {
    final Vec3d direction = new Vec3d(x, y, z).normalize();
    final Vec3d side = ChainLinks.across(direction);
    assertEquals(1.0, side.length(), 1.0E-9);
    assertEquals(0.0, side.dotProduct(direction), 1.0E-9);
  }
}
