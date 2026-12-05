package com.grahambartley.nightborn.client.gear;

import com.grahambartley.nightborn.client.SyncedServerConfig;
import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.gun.Fouling;
import com.grahambartley.nightborn.gun.GunComponents;
import com.grahambartley.nightborn.gun.GunItem;
import com.grahambartley.nightborn.gun.GunState;
import com.grahambartley.nightborn.gun.Gunfire;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class GunTooltip {

  static final String KEY = "item.nightborn.wheellock_pistol.";

  private GunTooltip() {}

  public static void register() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, type, lines) -> {
          if (stack.getItem() instanceof GunItem gun) {
            lines.addAll(1, lines(stack, gun, SyncedServerConfig.get().guns()));
          }
        });
  }

  static List<Text> lines(final ItemStack stack, final GunItem gun, final GunSettings settings) {
    final GunState state = GunComponents.state(stack);
    return lines(
        state.powder(),
        gun.profile(settings).shotsPerPowder(),
        state.loaded() ? Optional.of(state.round().getName()) : Optional.empty(),
        Gunfire.fouling(stack, settings).stage(state.fouling()));
  }

  static List<Text> lines(
      final int powder,
      final int shotsPerPowder,
      final Optional<Text> loadedWith,
      final Fouling.Stage stage) {
    return List.of(
        Text.translatable(KEY + "powder", powder, shotsPerPowder).formatted(Formatting.GRAY),
        loadedWith
            .map(round -> Text.translatable(KEY + "loaded", round))
            .orElseGet(() -> Text.translatable(KEY + "unloaded"))
            .formatted(Formatting.GRAY),
        Text.translatable(KEY + "fouling." + stage.name().toLowerCase(Locale.ROOT))
            .formatted(Formatting.DARK_GRAY));
  }
}
