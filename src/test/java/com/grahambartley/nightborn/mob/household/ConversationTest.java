package com.grahambartley.nightborn.mob.household;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.mob.ShippedClips;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ConversationTest {

  @ParameterizedTest(name = "length roll {0}, quarrel roll {1}, tempers {2} and {3}: {4}")
  @CsvSource({
    "0, 99, 10, 10, OT TT OT",
    "3, 99, 10, 10, OT TT OT TT OT TT",
    "4, 99, 10, 10, OT TT OT",
    "0, 50, 70, 10, OT TA OA",
    "0, 50, 10, 70, OT TA OA",
    "3, 69, 70, 0, OT TT OT TA OA TA",
    "3, 70, 70, 0, OT TT OT TT OT TT"
  })
  @DisplayName("housemates take turns, and a hot temper on either side turns talk into an argument")
  void lines(
      final int lengthRoll,
      final int quarrelRoll,
      final int temper,
      final int otherTemper,
      final String expected) {
    final List<Conversation.Line> lines =
        Conversation.lines(
            lengthRoll, quarrelRoll, temper, otherTemper, Conversation.Standing.EQUALS, 0);
    assertEquals(
        expected,
        lines.stream()
            .map(line -> (line.opener() ? "O" : "T") + line.tone().name().charAt(0))
            .collect(Collectors.joining(" ")));
  }

  @ParameterizedTest(name = "{0}, length roll {1}, rebuke roll {2}, chance {3}: {4}")
  @CsvSource({
    "OPENER_LEADS, 0, 99, 25, OT TT OT",
    "PARTNER_LEADS, 0, 0, 0, OT TT OT",
    "OPENER_LEADS, 3, 24, 25, OT TT OT TT OA TT",
    "PARTNER_LEADS, 3, 24, 25, OT TT OT TA OT TA",
    "PARTNER_LEADS, 0, 10, 25, OT TA OT",
    "OPENER_LEADS, 3, 25, 25, OT TT OT TT OT TT"
  })
  @DisplayName(
      "nobody argues with the head of the house, but the head may rebuke and is not answered back")
  void deferred(
      final Conversation.Standing standing,
      final int lengthRoll,
      final int rebukeRoll,
      final int rebukeChance,
      final String expected) {
    final List<Conversation.Line> lines =
        Conversation.lines(lengthRoll, rebukeRoll, 100, 100, standing, rebukeChance);
    assertEquals(
        expected,
        lines.stream()
            .map(line -> (line.opener() ? "O" : "T") + line.tone().name().charAt(0))
            .collect(Collectors.joining(" ")));
  }

  @ParameterizedTest(name = "opener leads {0}, partner leads {1}: {2}")
  @CsvSource({
    "false, false, EQUALS",
    "true, false, OPENER_LEADS",
    "false, true, PARTNER_LEADS",
    "true, true, OPENER_LEADS"
  })
  @DisplayName("a conversation knows which side, if either, heads the house")
  void standing(
      final boolean openerLeads, final boolean partnerLeads, final Conversation.Standing standing) {
    assertEquals(standing, Conversation.Standing.of(openerLeads, partnerLeads));
  }

  @ParameterizedTest(name = "{0} plays {1}")
  @CsvSource({"TALK, talk", "ARGUE, argue"})
  @DisplayName("each tone plays its own rig clip, shipped in the animation file")
  void clip(final Conversation.Tone tone, final String clip) {
    assertEquals(clip, tone.clip());
    assertTrue(ShippedClips.vampire().contains(clip));
  }
}
