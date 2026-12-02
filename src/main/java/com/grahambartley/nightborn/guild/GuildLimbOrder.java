package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.dismember.LimbClip;
import com.grahambartley.nightborn.dismember.LimbKind;
import com.grahambartley.nightborn.dismember.LimbMoments;
import com.grahambartley.nightborn.dismember.SilverLimbData;
import com.grahambartley.nightborn.dismember.SilverLimbs;
import com.grahambartley.nightborn.faction.GuildMembership;
import com.grahambartley.nightborn.guild.rite.RiteTithe;
import com.grahambartley.nightborn.wheel.WheelAction;
import com.grahambartley.nightborn.wheel.WheelEntry;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class GuildLimbOrder implements WheelAction<GuildMasterEntity> {

  public static final Identifier ID = Identifier.of(Nightborn.MOD_ID, "guild_silver_limb");
  public static final Identifier ICON = WheelEntry.icon("silver_limb");
  static final String FIT = "nightborn.guild.silver_limb.";
  static final String TOO_POOR = "nightborn.guild.silver_limb.too_poor";
  static final String FITTED = "nightborn.guild.silver_limb.fitted";

  @Override
  public Identifier id() {
    return ID;
  }

  @Override
  public boolean allows(final ServerPlayerEntity player, final GuildMasterEntity master) {
    return !fittable(player).isEmpty();
  }

  @Override
  public List<WheelEntry> entries(final ServerPlayerEntity player, final GuildMasterEntity master) {
    final int price = price(player);
    return fittable(player).stream()
        .map(kind -> new WheelEntry(ID, kind.ordinal(), ICON, label(kind, price), false))
        .toList();
  }

  static Text label(final LimbKind kind, final int price) {
    return Text.translatable(FIT + kind.name().toLowerCase(Locale.ROOT), price);
  }

  public enum Outcome {
    NONE,
    TOO_POOR,
    FIT
  }

  static Outcome outcome(final boolean fittable, final int held, final int price) {
    if (!fittable) {
      return Outcome.NONE;
    }
    return RiteTithe.affords(held, price) ? Outcome.FIT : Outcome.TOO_POOR;
  }

  @Override
  public void perform(
      final ServerPlayerEntity player, final GuildMasterEntity master, final WheelEntry chosen) {
    final LimbKind kind = LimbKind.values()[chosen.argument()];
    final int price = price(player);
    switch (outcome(fittable(player).contains(kind), RiteTithe.held(player), price)) {
      case NONE -> {}
      case TOO_POOR -> player.sendMessage(Text.translatable(TOO_POOR, price), true);
      case FIT ->
          SilverLimbs.fits(player, kind)
              .filter(part -> !LimbMoments.busy(player))
              .ifPresent(
                  part -> {
                    master.getNavigation().stop();
                    master.getLookControl().lookAt(player);
                    LimbMoments.show(master, LimbClip.FIT_OTHER.clip(part));
                    LimbMoments.begin(
                        player, LimbClip.fitting(true), part, () -> seat(player, kind, price));
                  });
    }
  }

  private static void seat(final ServerPlayerEntity player, final LimbKind kind, final int price) {
    if (!RiteTithe.affords(RiteTithe.held(player), price)) {
      return;
    }
    SilverLimbs.fit(player, kind)
        .ifPresent(
            fitted -> {
              RiteTithe.pay(player, price);
              player.sendMessage(Text.translatable(FITTED), true);
            });
  }

  private static int price(final ServerPlayerEntity player) {
    return SilverLimbData.terms(player.getWorld().getRegistryManager())
        .price(GuildMembership.isHunter(player));
  }

  private static List<LimbKind> fittable(final ServerPlayerEntity player) {
    return Arrays.stream(LimbKind.values())
        .filter(kind -> SilverLimbs.fits(player, kind).isPresent())
        .toList();
  }
}
