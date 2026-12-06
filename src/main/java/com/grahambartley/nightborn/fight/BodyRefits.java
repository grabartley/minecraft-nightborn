package com.grahambartley.nightborn.fight;

import com.grahambartley.nightborn.age.AgeBody;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.guild.GuildMasterEntity;
import com.grahambartley.nightborn.guild.HunterEntity;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.stage.VampireStaging;
import com.grahambartley.nightborn.rank.RankBody;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class BodyRefits {

  private BodyRefits() {}

  public static void register() {
    ServerConfigService.onChange((server, config) -> refitAll(server));
  }

  public static void refit(final ServerPlayerEntity player, final NightbornConfig config) {
    RankBody.apply(player, config.skills());
    if (Vampires.isVampire(player)) {
      AgeBody.apply(player, config);
    }
  }

  static void refitAll(final MinecraftServer server) {
    final NightbornConfig config = ServerConfigService.current();
    for (final ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
      refit(player, config);
    }
    for (final ServerWorld world : server.getWorlds()) {
      for (final Entity entity : world.iterateEntities()) {
        if (entity instanceof VampireEntity vampire) {
          VampireStaging.refit(vampire, world.getRegistryManager(), vampire.stageId());
        } else if (entity instanceof HunterEntity hunter) {
          hunter.refitBody();
        } else if (entity instanceof GuildMasterEntity master) {
          RankBody.apply(master, config.skills());
        }
      }
    }
  }
}
