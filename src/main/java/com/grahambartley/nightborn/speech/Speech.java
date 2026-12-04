package com.grahambartley.nightborn.speech;

import com.grahambartley.nightborn.Nightborn;
import java.util.Collection;
import java.util.Optional;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class Speech {

  public static final RegistryKey<Registry<SpeechLines>> LINES =
      RegistryKey.ofRegistry(Identifier.of(Nightborn.MOD_ID, "speech"));

  static final String CHAT_LINE = "chat.type.text";

  private Speech() {}

  public static void register() {
    DynamicRegistries.register(LINES, SpeechLines.CODEC);
  }

  public static Identifier lines(final String path) {
    return Identifier.of(Nightborn.MOD_ID, path);
  }

  public static Text line(final Text speaker, final Text said) {
    return Text.translatable(CHAT_LINE, speaker, said);
  }

  public static void say(final PlayerEntity listener, final Entity speaker, final Text said) {
    listener.sendMessage(line(speaker.getDisplayName(), said), false);
  }

  public static void sayTo(
      final Collection<? extends PlayerEntity> listeners, final Entity speaker, final Text said) {
    final Text spoken = line(speaker.getDisplayName(), said);
    listeners.forEach(listener -> listener.sendMessage(spoken, false));
  }

  public static void sayOneOf(
      final PlayerEntity listener,
      final Entity speaker,
      final Identifier lines,
      final Object... args) {
    pick(speaker, lines, args).ifPresent(said -> say(listener, speaker, said));
  }

  static Optional<Text> pick(final Entity speaker, final Identifier lines, final Object... args) {
    final Optional<SpeechLines> found =
        speaker.getRegistryManager().getOptional(LINES).flatMap(r -> r.getOrEmpty(lines));
    if (found.isEmpty()) {
      Nightborn.LOGGER.error("No speech lines named {}", lines);
    }
    return found.map(said -> said.pick(speaker.getRandom().nextInt(Integer.MAX_VALUE), args));
  }
}
