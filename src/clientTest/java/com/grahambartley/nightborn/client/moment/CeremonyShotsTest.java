package com.grahambartley.nightborn.client.moment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.moment.MomentShot;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CeremonyShotsTest {

  static final List<MomentShot> SHOTS =
      List.of(
          new MomentShot(0.0F, 120.0F, 10.0F, 4.0F, -0.5F, 0.6F),
          new MomentShot(0.5F, 80.0F, 20.0F, 3.0F, -0.3F, 0.4F),
          new MomentShot(1.0F, 30.0F, 4.0F, 2.0F, 0.0F, 0.0F));

  @ParameterizedTest(name = "progress {0} -> bearing {1}, pitch {2}, distance {3}")
  @CsvSource({
    "0, 120, 10, 4",
    "0.25, 100, 15, 3.5",
    "0.5, 80, 20, 3",
    "0.75, 55, 12, 2.5",
    "1, 30, 4, 2",
    "-1, 120, 10, 4",
    "2, 30, 4, 2"
  })
  @DisplayName("the view eases from one framed shot to the next and holds the last")
  void blend(final float progress, final float bearing, final float pitch, final float distance) {
    final CeremonyCamera.Shot shot = CeremonyShots.at(SHOTS, 0.0F, progress);
    assertEquals(bearing + 180.0F, shot.yaw(), 1.0E-3F);
    assertEquals(pitch, shot.pitch(), 1.0E-3F);
    assertEquals(distance, shot.distance(), 1.0E-3F);
  }

  @ParameterizedTest(name = "player facing {0} -> the view looks along {1}")
  @CsvSource({"0, 300", "90, 390", "-45, 255"})
  @DisplayName("a bearing is measured from the way the player faces, so the frame follows them")
  void followsTheFacing(final float facing, final float yaw) {
    final CeremonyCamera.Shot shot = CeremonyShots.at(SHOTS, facing, 0.0F);
    assertEquals(yaw, shot.yaw(), 1.0E-3F);
    assertEquals(facing, shot.facingYaw(), 1.0E-3F);
    assertEquals(-0.5F, shot.lift(), 1.0E-3F);
    assertEquals(0.6F, shot.ahead(), 1.0E-3F);
  }
}
