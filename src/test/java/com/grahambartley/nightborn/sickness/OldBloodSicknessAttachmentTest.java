package com.grahambartley.nightborn.sickness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.nightborn.testing.FakeAttachmentTarget;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OldBloodSicknessAttachmentTest {

  @Test
  @DisplayName("a healthy player stores nothing")
  void healthyStoresNothing() {
    final FakeAttachmentTarget player = new FakeAttachmentTarget();
    assertFalse(OldBloodSicknessAttachment.isSick(player));
    assertEquals(0, OldBloodSicknessAttachment.ticksRun(player));
  }

  @ParameterizedTest(name = "{0} ticks")
  @ValueSource(ints = {0, 1, 24000, 72000})
  void storesAndClears(final int ticks) {
    final FakeAttachmentTarget player = new FakeAttachmentTarget();
    OldBloodSicknessAttachment.set(player, ticks);
    assertTrue(OldBloodSicknessAttachment.isSick(player));
    assertEquals(ticks, OldBloodSicknessAttachment.ticksRun(player));
    OldBloodSicknessAttachment.clear(player);
    assertFalse(OldBloodSicknessAttachment.isSick(player));
  }

  @Test
  @DisplayName("the sickness is saved and kept through death, and never synced to anyone")
  void followsTheGrid() {
    assertTrue(OldBloodSicknessAttachment.TICKS_RUN.isPersistent());
    assertTrue(OldBloodSicknessAttachment.TICKS_RUN.copyOnDeath());
    assertFalse(OldBloodSicknessAttachment.TICKS_RUN.isSynced());
  }

  @Test
  @DisplayName("the sickness keeps its old save key, so a player sick in an older world stays sick")
  void keepsItsSaveKey() {
    assertEquals("nightborn:bite_sickness_run", OldBloodSicknessAttachment.ID.toString());
  }
}
