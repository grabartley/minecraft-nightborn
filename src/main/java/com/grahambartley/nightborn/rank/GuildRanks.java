package com.grahambartley.nightborn.rank;

import com.grahambartley.nightborn.faction.GuildMembership;
import com.grahambartley.nightborn.faction.OathAttachment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.entity.LivingEntity;

public final class GuildRanks {

  private GuildRanks() {}

  public static int of(final AttachmentTarget player) {
    return GuildMembership.isHunter(player) ? OathAttachment.get(player).rank() : 0;
  }

  public static RankGifts gifts(final LivingEntity hunter) {
    return GuildMembership.isHunter(hunter)
        ? RankGifts.of(
            RankLadder.of(hunter.getRegistryManager()), OathAttachment.get(hunter).rank())
        : RankGifts.NONE;
  }
}
