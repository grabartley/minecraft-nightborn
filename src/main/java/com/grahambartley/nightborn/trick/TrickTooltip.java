package com.grahambartley.nightborn.trick;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class TrickTooltip {

  static final String KEY = "tooltip.nightborn.trick.";
  static final double TICKS_PER_SECOND = 20.0;

  private TrickTooltip() {}

  static void append(final ItemStack stack, final List<Text> tooltip) {
    TrickComponents.stats(stack)
        .ifPresent(forms -> tooltip.addAll(lines(forms, TrickComponents.form(stack))));
  }

  public static List<Text> lines(final TrickForms forms, final TrickForm current) {
    final List<Text> lines = new ArrayList<>();
    for (final TrickForm form : TrickForm.values()) {
      final FormStats stats = forms.of(form);
      lines.add(
          Text.translatable(KEY + form.asString())
              .formatted(form == current ? Formatting.GOLD : Formatting.GRAY));
      lines.add(
          detail(
              Text.translatable(
                  KEY + "damage", number(stats.damage()), number(stats.vampireDamage()))));
      if (forms.casts(form)) {
        final TrickCast cast = forms.cast().orElseThrow();
        lines.add(
            detail(
                Text.translatable(
                    KEY + "cast",
                    number(cast.reach()),
                    number(cast.holdTicks() / TICKS_PER_SECOND))));
        lines.add(
            detail(
                Text.translatable(
                    KEY + "cast_ready", number(cast.cooldownTicks() / TICKS_PER_SECOND))));
        continue;
      }
      lines.add(
          detail(Text.translatable(KEY + "pace", number(TICKS_PER_SECOND / stats.attackTicks()))));
      if (stats.reach() > 0.0) {
        lines.add(detail(Text.translatable(KEY + "reach", number(stats.reach()))));
      }
      if (stats.sweep()) {
        lines.add(detail(Text.translatable(KEY + "sweep")));
      }
      forms
          .braces(form)
          .ifPresent(
              brace ->
                  lines.add(
                      detail(
                          Text.translatable(
                              KEY + "brace",
                              number(brace.reach()),
                              number(brace.staggerTicks() / TICKS_PER_SECOND)))));
      lines.add(
          detail(Text.translatable(KEY + "change_strike", number(stats.changeStrike().damage()))));
    }
    lines.add(
        Text.translatable(KEY + "change", Text.keybind(TrickKeys.CHANGE_FORM))
            .formatted(Formatting.DARK_GRAY));
    return lines;
  }

  static String number(final double value) {
    return AttributeModifiersComponent.DECIMAL_FORMAT.format(value);
  }

  private static MutableText detail(final MutableText line) {
    return Text.literal(" ").append(line).formatted(Formatting.DARK_GREEN);
  }
}
