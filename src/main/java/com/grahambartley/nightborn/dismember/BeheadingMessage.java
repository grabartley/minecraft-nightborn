package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.vampire.Vampires;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;

public final class BeheadingMessage {

  static final String KEY = "death.attack.nightborn.beheaded";
  static final long FRESH_TICKS = 20L;

  private BeheadingMessage() {}

  public static Text of(final LivingEntity victim, final Text original) {
    final LivingEntity by = victim.getPrimeAdversary();
    return key(
            Dismemberment.state(victim),
            victim.getWorld().getTime(),
            Vampires.isVampire(victim),
            by != null)
        .<Text>map(
            key ->
                by == null
                    ? Text.translatable(key, victim.getDisplayName())
                    : Text.translatable(key, victim.getDisplayName(), by.getDisplayName()))
        .orElse(original);
  }

  static Optional<String> key(
      final BodyState body, final long now, final boolean vampire, final boolean byAnyone) {
    final boolean freshHead =
        !vampire
            && body.newestCut().filter(BodyPart.HEAD::equals).isPresent()
            && now - body.lastCutAt() <= FRESH_TICKS;
    return freshHead ? Optional.of(byAnyone ? KEY + ".player" : KEY) : Optional.empty();
  }
}
