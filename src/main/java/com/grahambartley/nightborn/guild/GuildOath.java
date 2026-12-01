package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.advancement.Milestone;
import com.grahambartley.nightborn.advancement.MilestoneCriterion;
import com.grahambartley.nightborn.faction.GuildMembership;
import com.grahambartley.nightborn.journal.Journal;
import com.grahambartley.nightborn.journal.Journals;
import com.grahambartley.nightborn.moment.Moment;
import com.grahambartley.nightborn.moment.Moments;
import com.grahambartley.nightborn.rank.Ranking;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

public final class GuildOath {

  static final String SWORN = "nightborn.oath.sworn";

  private GuildOath() {}

  public static boolean swear(
      final ServerPlayerEntity player, final Optional<GuildMasterEntity> master) {
    if (!GuildMembership.swear(player)) {
      return false;
    }
    master.ifPresentOrElse(
        giver -> Moments.begin(player, Moment.OATH, giver, () -> sworn(player)),
        () -> {
          Moments.begin(player, Moment.OATH);
          sworn(player);
        });
    salute(player, false);
    return true;
  }

  private static void sworn(final ServerPlayerEntity player) {
    MilestoneCriterion.reach(player, Milestone.SWORN_IN);
    player.sendMessage(Text.translatable(SWORN), false);
    Ranking.sworn(player);
    Journals.give(player, Journal.HUNTER);
    salute(player, true);
  }

  private static void salute(final ServerPlayerEntity player, final boolean cheering) {
    final int range = ServerConfigService.current().factions().ceremonyRange();
    for (final HunterEntity hunter :
        player
            .getServerWorld()
            .getEntitiesByClass(
                HunterEntity.class,
                Box.of(player.getPos(), range * 2.0, range * 2.0, range * 2.0),
                hunter -> hunter.isAlive() && hunter.squaredDistanceTo(player) <= range * range)) {
      hunter
          .getLookControl()
          .lookAt(player, GuildMasterEntity.LOOK_TURN, GuildMasterEntity.LOOK_TURN);
      if (cheering) {
        hunter.speak(HunterVoice.CHEER);
      }
    }
  }
}
