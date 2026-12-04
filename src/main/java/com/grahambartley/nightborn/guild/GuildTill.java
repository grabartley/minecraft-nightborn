package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.accessory.GiftAttributes;
import com.grahambartley.nightborn.accessory.GiftPrices;
import com.grahambartley.nightborn.speech.Speech;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.village.Merchant;
import net.minecraft.village.TradeOffer;

public final class GuildTill {

  private GuildTill() {}

  public static void open(
      final Merchant counter,
      final ServerPlayerEntity visitor,
      final Entity keeper,
      final Identifier nothing) {
    if (counter.getOffers().isEmpty()) {
      Speech.sayOneOf(visitor, keeper, nothing);
      return;
    }
    counter.getOffers().forEach(TradeOffer::clearSpecialPrice);
    GiftPrices.discount(counter.getOffers(), visitor, GiftAttributes.GUILD_PRICE);
    counter.setCustomer(visitor);
    counter.sendOffers(visitor, keeper.getDisplayName(), 1);
  }
}
