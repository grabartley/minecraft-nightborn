package com.grahambartley.nightborn.coffin.duel;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.coffin.CoffinOwnersState;
import com.grahambartley.nightborn.duel.Challenge;
import com.grahambartley.nightborn.duel.Challenges;
import com.grahambartley.nightborn.duel.Duels;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.nightborn.wheel.WheelAction;
import com.grahambartley.nightborn.wheel.WheelEntry;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class CoffinChallengeAction implements WheelAction<PlayerEntity> {

  public static final Identifier ID = Identifier.of(Nightborn.MOD_ID, "coffin_challenge");
  static final Identifier ICON = WheelEntry.icon("challenge");
  static final String LABEL = "nightborn.coffin.wheel.challenge";
  static final String DECLARED_TO_OWNER = "nightborn.coffin.challenge.received";

  @Override
  public Identifier id() {
    return ID;
  }

  @Override
  public boolean allows(final ServerPlayerEntity player, final PlayerEntity owner) {
    return verdict(player, owner) == CoffinChallengeRules.Verdict.DECLARED;
  }

  @Override
  public List<WheelEntry> entries(final ServerPlayerEntity player, final PlayerEntity owner) {
    return List.of(WheelEntry.of(ID, ICON, Text.translatable(LABEL), false));
  }

  @Override
  public void perform(
      final ServerPlayerEntity player, final PlayerEntity owner, final WheelEntry chosen) {
    final CoffinChallengeRules.Verdict verdict = verdict(player, owner);
    final int answerNights = ServerConfigService.current().houses().answerNights();
    player.sendMessage(
        Text.translatable(verdict.key(), owner.getDisplayName(), answerNights), false);
    if (verdict != CoffinChallengeRules.Verdict.DECLARED) {
      return;
    }
    final MinecraftServer server = player.getServer();
    final CoffinChallenges challenges = CoffinChallenges.get(server);
    challenges.put(
        owner.getUuid(),
        challenges
            .of(owner.getUuid())
            .declared(Challenge.declared(player.getUuid(), Duels.night(server))));
    owner.sendMessage(
        Text.translatable(DECLARED_TO_OWNER, player.getDisplayName(), answerNights), false);
    owner.playSoundToPlayer(SoundEvents.BLOCK_BELL_RESONATE, SoundCategory.PLAYERS, 1.0F, 0.5F);
    player.playSoundToPlayer(SoundEvents.BLOCK_BELL_USE, SoundCategory.PLAYERS, 1.0F, 0.6F);
  }

  static CoffinChallengeRules.Verdict verdict(
      final ServerPlayerEntity player, final PlayerEntity owner) {
    final MinecraftServer server = player.getServer();
    final Challenges challenges = CoffinChallenges.get(server).of(owner.getUuid());
    return CoffinChallengeRules.declare(
        Vampires.isVampire(player),
        CoffinOwnersState.get(server).coffinOf(owner.getUuid()).isPresent(),
        challenges.pending().isPresent(),
        challenges.barred(player.getUuid(), Duels.night(server)));
  }
}
