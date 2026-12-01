package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrawlRulesTest {

  @ParameterizedTest(name = "lost {0}, aloft {1}: legless {2}, crawls {3}")
  @CsvSource({
    "'', false, false, false",
    "RIGHT_LEG, false, false, false",
    "RIGHT_LEG LEFT_LEG, false, true, true",
    "RIGHT_LEG LEFT_LEG, true, true, false",
    "RIGHT_LEG LEFT_LEG*, false, false, false",
    "RIGHT_LEG LEFT_LEG RIGHT_ARM LEFT_ARM, false, true, true"
  })
  @DisplayName("a body with both legs gone crawls unless it flies, and a silver leg stands it up")
  void crawls(final String lost, final boolean aloft, final boolean legless, final boolean crawls) {
    assertEquals(legless, CrawlRules.legless(LimbLossesTest.body(lost)));
    assertEquals(crawls, CrawlRules.crawls(LimbLossesTest.body(lost), aloft));
  }

  @ParameterizedTest(name = "crawls {0}, sleeping {1}, riding {2}: low {3}")
  @CsvSource({
    "true, false, false, true",
    "true, true, false, false",
    "true, false, true, false",
    "false, false, false, false"
  })
  @DisplayName("a crawling body is held low except while it sleeps or rides")
  void holdsLow(
      final boolean crawls, final boolean sleeping, final boolean riding, final boolean low) {
    assertEquals(low, CrawlRules.holdsLow(crawls, sleeping, riding));
  }

  @ParameterizedTest(name = "low {0}, now {1}, room {2}: {3}")
  @CsvSource({
    "true, STANDING, true, SWIMMING",
    "true, SWIMMING, false, SWIMMING",
    "false, SWIMMING, true, STANDING",
    "false, SWIMMING, false, SWIMMING",
    "false, STANDING, false, STANDING",
    "false, SLEEPING, true, SLEEPING"
  })
  @DisplayName("a body goes low at once and stands again only where there is room")
  void pose(
      final boolean low, final EntityPose current, final boolean room, final EntityPose next) {
    assertEquals(next, CrawlRules.pose(low, current, room));
  }

  @ParameterizedTest(name = "{0} x {1}: {2} tall, eyes at {3}")
  @CsvSource({"0.6, 1.95, 0.6, 0.4", "0.6, 1.8, 0.6, 0.4", "0.4, 0.5, 0.5, 0.3333333"})
  @DisplayName("a crawling body is no taller than a swimming player and keeps its width")
  void low(final float width, final float height, final float lowHeight, final float eyes) {
    final EntityDimensions low = CrawlRules.low(EntityDimensions.changing(width, height));
    assertEquals(width, low.width(), 1.0E-5F);
    assertEquals(lowHeight, low.height(), 1.0E-5F);
    assertEquals(eyes, low.eyeHeight(), 1.0E-5F);
  }

  @ParameterizedTest(name = "crawls {0}, living mount {1}: rides {2}")
  @CsvSource({"false, true, true", "true, true, false", "true, false, true", "false, false, true"})
  @DisplayName("a crawling body can ride a boat or a cart but not a horse")
  void mayRide(final boolean crawls, final boolean living, final boolean rides) {
    assertEquals(rides, CrawlRules.mayRide(crawls, living));
  }
}
