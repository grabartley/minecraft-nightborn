package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.guild.GuildFighter;
import com.grahambartley.nightborn.guild.HunterKit;
import com.grahambartley.nightborn.guild.KitPistol;
import com.grahambartley.nightborn.guild.KitRare;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class HandTags {

  public static final String MAIN_HAND = "hunter main hand ";
  public static final String OFF_HAND = "hunter off hand ";
  public static final String CLOSE_HAND = "hunter close hand ";
  static final String NONE = "none";

  private HandTags() {}

  public static String name(final Identifier item) {
    return item.getPath().replace('_', ' ').toLowerCase(Locale.ROOT);
  }

  public static String name(final ItemStack held) {
    return held.isEmpty() ? NONE : name(Registries.ITEM.getId(held.getItem()));
  }

  public static Optional<Identifier> offHand(
      final HunterKit kit,
      final boolean pistol,
      final Optional<Identifier> crucifix,
      final Optional<KitRare> rare) {
    if (pistol && kit.pistol().isPresent()) {
      return kit.pistol().map(KitPistol::item);
    }
    if (kit.handCrossbow().isPresent()) {
      return Optional.of(HunterKit.HAND_CROSSBOW);
    }
    if (kit.crucifixInHand()) {
      return crucifix;
    }
    return kit.off(HunterKit.Grip.FIGHT, crucifix, rare);
  }

  public static Identifier mainHand(final HunterKit kit, final Optional<KitRare> rare) {
    return kit.main(HunterKit.Grip.FIGHT, rare);
  }

  public static Identifier closeHand(final HunterKit kit, final Optional<KitRare> rare) {
    return kit.main(HunterKit.Grip.CLOSE, rare);
  }

  static List<String> of(final LivingEntity fighter) {
    if (fighter instanceof GuildFighter guild && guild.carriedKit() != null) {
      final HunterKit kit = guild.carriedKit();
      return List.of(
          MAIN_HAND + name(mainHand(kit, guild.carriedRare())),
          CLOSE_HAND + name(closeHand(kit, guild.carriedRare())),
          OFF_HAND
              + offHand(kit, guild.belt().carriesPistol(), guild.crucifix(), guild.carriedRare())
                  .map(HandTags::name)
                  .orElse(NONE));
    }
    return List.of(
        MAIN_HAND + name(fighter.getMainHandStack()), OFF_HAND + name(fighter.getOffHandStack()));
  }
}
