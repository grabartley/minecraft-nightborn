package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickComponentsTest {

  static final Identifier SOUND = Identifier.of("nightborn", "item.silver_chain.coil");
  static final FormStats COILED =
      new FormStats(4.0F, 2.0F, 16, 1.5, false, 3.0, new ChangeStrike(5.0F, 1.5));
  static final FormStats LOOSE =
      new FormStats(2.0F, 2.0F, 20, 0.0, false, 1.0, new ChangeStrike(0.0F, 0.0));

  @ParameterizedTest(name = "cast {0}, stamped {1}, form {2}: {3}")
  @CsvSource({
    "true, true, LONG, true",
    "true, true, SHORT, false",
    "false, true, LONG, false",
    "true, false, LONG, false"
  })
  @DisplayName("a stack casts only when it is stamped with a cast and drawn in its long form")
  void casts(final boolean cast, final boolean stamped, final TrickForm form, final boolean casts) {
    final ItemStack chain = new ItemStack(TrickItems.SILVER_CHAIN);
    chain.set(TrickComponents.FORM, form);
    if (stamped) {
      chain.set(
          TrickComponents.STATS,
          new TrickForms(
              COILED,
              LOOSE,
              "silver_chain",
              new TrickSounds(SOUND, SOUND, Optional.empty()),
              cast
                  ? Optional.of(new TrickCast(20, 300, 12.0, 1.5, 60, SOUND, SOUND, SOUND, SOUND))
                  : Optional.empty()));
    }
    assertEquals(casts, TrickComponents.casts(chain));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"SHORT", "LONG"})
  @DisplayName("an unmarked stack is drawn short until a form is set")
  void form(final TrickForm set) {
    final ItemStack chain = new ItemStack(TrickItems.SILVER_CHAIN);
    assertEquals(TrickForm.SHORT, TrickComponents.form(chain));
    chain.set(TrickComponents.FORM, set);
    assertEquals(set, TrickComponents.form(chain));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({"SHORT", "LONG"})
  @DisplayName("a weapon keeps its form when it is saved and loaded")
  void savedForm(final TrickForm set) {
    final ItemStack saw = new ItemStack(TrickItems.SAW_BLADE);
    saw.set(TrickComponents.FORM, set);
    final ItemStack loaded =
        ItemStack.CODEC
            .parse(NbtOps.INSTANCE, ItemStack.CODEC.encodeStart(NbtOps.INSTANCE, saw).getOrThrow())
            .getOrThrow();
    assertEquals(set, loaded.get(TrickComponents.FORM));
  }
}
