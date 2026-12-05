package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.Nightborn;
import java.util.Optional;
import net.minecraft.component.ComponentType;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class TrickComponents {

  public static final ComponentType<TrickForm> FORM =
      Registry.register(
          Registries.DATA_COMPONENT_TYPE,
          Identifier.of(Nightborn.MOD_ID, "trick_form"),
          ComponentType.<TrickForm>builder()
              .codec(TrickForm.CODEC)
              .packetCodec(TrickForm.PACKET_CODEC)
              .build());

  public static final ComponentType<TrickForm> CHANGING =
      Registry.register(
          Registries.DATA_COMPONENT_TYPE,
          Identifier.of(Nightborn.MOD_ID, "trick_changing"),
          ComponentType.<TrickForm>builder().packetCodec(TrickForm.PACKET_CODEC).build());

  public static final ComponentType<TrickForms> STATS =
      Registry.register(
          Registries.DATA_COMPONENT_TYPE,
          Identifier.of(Nightborn.MOD_ID, "trick_stats"),
          ComponentType.<TrickForms>builder()
              .codec(TrickForms.CODEC)
              .packetCodec(TrickForms.PACKET_CODEC)
              .build());

  private TrickComponents() {}

  static void register() {}

  public static TrickForm form(final ItemStack stack) {
    return stack.getOrDefault(FORM, TrickForm.SHORT);
  }

  public static Optional<TrickForm> changing(final ItemStack stack) {
    return Optional.ofNullable(stack.get(CHANGING));
  }

  public static Optional<TrickForms> stats(final ItemStack stack) {
    return Optional.ofNullable(stack.get(STATS));
  }

  public static boolean casts(final ItemStack stack) {
    return stats(stack).filter(forms -> forms.casts(form(stack))).isPresent();
  }
}
