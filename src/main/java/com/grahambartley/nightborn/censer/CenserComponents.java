package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.Nightborn;
import net.minecraft.component.ComponentType;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class CenserComponents {

  public static final ComponentType<Incense> INCENSE =
      Registry.register(
          Registries.DATA_COMPONENT_TYPE,
          Identifier.of(Nightborn.MOD_ID, "incense"),
          ComponentType.<Incense>builder()
              .codec(Incense.CODEC)
              .packetCodec(Incense.PACKET_CODEC)
              .build());

  private CenserComponents() {}

  static void register() {}

  public static Incense incense(final ItemStack stack) {
    return stack.getOrDefault(INCENSE, Incense.NONE);
  }

  public static boolean burning(final ItemStack stack) {
    return !stack.isEmpty() && incense(stack).burning();
  }
}
