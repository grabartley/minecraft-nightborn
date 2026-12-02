package com.grahambartley.nightborn.mob;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrawlAnimatorTest {

  private static final Map<Character, CrawlAnimator.Body> BODIES =
      Map.of(
          'S', body(false, true, true, false, false, false, false, true),
          'C', body(true, false, true, false, true, false, false, true),
          'D', body(false, false, false, false, true, false, false, true),
          'B', body(false, true, true, true, false, false, false, true),
          'L', body(true, false, true, false, true, false, false, false),
          'H', body(true, false, true, false, true, false, true, true),
          'R', body(false, true, true, false, true, true, false, true),
          'E', body(false, false, false, false, true, true, false, true));

  private static CrawlAnimator.Body body(
      final boolean crawling,
      final boolean standing,
      final boolean alive,
      final boolean aloft,
      final boolean crawls,
      final boolean riding,
      final boolean hurt,
      final boolean rightArm) {
    return new CrawlAnimator.Body(
        crawling, standing, alive, aloft, crawls, riding, hurt, 0.0F, rightArm, true, true);
  }

  @ParameterizedTest(name = "{0}: {1}")
  @CsvSource({
    "fresh body already lying plays no fall, C C, IDLE IDLE",
    "losing the legs falls until the fall ends then lies still, S C Cx C, - FALL FALL IDLE",
    "the fall is dropped if another pose is shown over it, S Ch C, - FALL IDLE",
    "standing again plays the rise once to its end, C Sx S, IDLE RISE -",
    "the rise holds until it finishes, C S Sx S, IDLE RISE RISE -",
    "dying on the ground stays down with no rise, C D D, IDLE IDLE IDLE",
    "taking to the air stands without a rise, C B, IDLE -",
    "a swing strikes and the strike plays out after the swing ends, C W C Cx C, IDLE STRIKE_RIGHT"
        + " STRIKE_RIGHT STRIKE_RIGHT IDLE",
    "a held swing strikes once, C W Wx W, IDLE STRIKE_RIGHT STRIKE_RIGHT IDLE",
    "a body with only its left arm strikes with it, L V Lx L, IDLE_LEFT_ARM STRIKE_LEFT STRIKE_LEFT"
        + " IDLE_LEFT_ARM",
    "a flinch does not swallow a strike thrown while it plays, C H X H Hx C, IDLE HURT STRIKE_RIGHT"
        + " STRIKE_RIGHT STRIKE_RIGHT IDLE",
    "sitting down and getting off neither rises nor falls again, C R R C, IDLE - - IDLE",
    "dying in a seat is not dying on the ground, C R E, IDLE - -"
  })
  @DisplayName(
      "the crawl follows the synced pose and body: a fall when crawling starts, a rise only once"
          + " the body really stands, and strikes that play out")
  void sequence(final String scenario, final String ticks, final String expected) {
    final CrawlAnimator animator = new CrawlAnimator();
    final List<String> seen = new ArrayList<>();
    for (final String tick : ticks.split(" ")) {
      final char kind = tick.charAt(0);
      final boolean swinging = kind == 'W' || kind == 'V' || kind == 'X';
      final CrawlAnimator.Body body =
          BODIES.get(kind == 'W' ? 'C' : kind == 'V' ? 'L' : kind == 'X' ? 'H' : kind);
      seen.add(animator.pick(body, 0.0F, swinging, false).map(CrawlClip::name).orElse("-"));
      animator.shown(!tick.contains("h"), tick.contains("x"));
    }
    assertEquals(expected, String.join(" ", seen));
  }

  @ParameterizedTest(name = "shown {0}: showing {1}")
  @CsvSource({"true, true", "false, false"})
  @DisplayName("the crawl counts as showing only while its clip is the one drawn")
  void showing(final boolean shown, final boolean showing) {
    final CrawlAnimator animator = new CrawlAnimator();
    animator.pick(BODIES.get('C'), 0.0F, false, false);
    animator.shown(shown, false);
    assertEquals(showing, animator.showing());
  }
}
