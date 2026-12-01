package com.grahambartley.nightborn.formview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FormViewKeptTest {

  private static final FormViewEcho ECHO =
      new FormViewEcho(3.5F, 0.7F, 20.0F, 1.6F, 10.0F, 24.0F, 1.5F, 1.6F, 0.15F, 0.6F, 0, 0.0F);

  private static FormView view(final FormViewKept kept) {
    return new FormView(
        Identifier.of("nightborn", "headless"),
        -1,
        20,
        15,
        1.0F,
        Optional.of(ECHO),
        Optional.of(new FormViewTint(0x9E1418, 0.2F, 0.6F)),
        Optional.of(new FormViewTremble(0.006F, 0.45F, 9.0F)),
        Optional.empty(),
        Optional.empty(),
        Optional.of(kept));
  }

  @ParameterizedTest(name = "darkness {0}, reach {1}..{2}")
  @CsvSource({"0.5, 4, 14", "0.0, 0, 2", "1.0, 10, 40"})
  @DisplayName("the kept look keeps the form, its rank and fades, and only its own parts")
  void keepsOnlyItsOwnParts(final float darkness, final float near, final float far) {
    final FormViewWash grey = new FormViewWash(0x808080, 0.1F, 0.0F, 0.0F, 0.0F);
    final FormViewKept kept =
        new FormViewKept(darkness, Optional.of(grey), Optional.of(new FormViewReach(near, far)));
    final FormView source = view(kept);
    final FormView off = kept.on(source);
    assertEquals(
        new FormView(
            source.form(),
            -1,
            20,
            15,
            darkness,
            Optional.empty(),
            Optional.empty(),
            Optional.empty(),
            Optional.of(grey),
            Optional.of(new FormViewReach(near, far)),
            Optional.empty()),
        off);
  }
}
