package com.grahambartley.nightborn.trick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.MinecraftBootstrapExtension;
import java.util.Optional;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class TrickStampTest {

  static final Identifier SOUND = Identifier.of("nightborn", "item.saw_blade.open");
  static final TrickForms SAW =
      new TrickForms(
          new FormStats(5.0F, 2.0F, 12, 0.0, false, 3.0, new ChangeStrike(6.0F, 0.0)),
          new FormStats(7.0F, 2.0F, 20, 1.5, true, 3.0, new ChangeStrike(8.0F, 1.5)),
          "saw_blade",
          new TrickSounds(SOUND, SOUND, Optional.empty()));

  @ParameterizedTest(name = "{0}")
  @EnumSource(TrickForm.class)
  @DisplayName("a stamped weapon carries both forms and the drawn form's attributes")
  void stamps(final TrickForm form) {
    final ItemStack saw = new ItemStack(TrickItems.SAW_BLADE);
    saw.set(TrickComponents.FORM, form);
    TrickStamp.stamp(saw, SAW);
    assertEquals(SAW, saw.get(TrickComponents.STATS));
    assertEquals(FormModifiers.of(SAW.of(form)), saw.get(DataComponentTypes.ATTRIBUTE_MODIFIERS));
    final ItemStack again = saw.copy();
    TrickStamp.stamp(again, SAW);
    assertEquals(saw.getComponents(), again.getComponents(), "a second stamp changes nothing");
  }
}
