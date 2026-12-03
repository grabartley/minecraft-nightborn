package com.grahambartley.nightborn.moment;

import com.grahambartley.nightborn.network.PlayerCues;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;

final class MomentBeats {

  private MomentBeats() {}

  static void perform(
      final ServerPlayerEntity player,
      final Moment moment,
      final MomentBeat beat,
      final Optional<MomentRuns.Run> run) {
    beat.sound().ifPresent(sound -> MomentStage.sound(player, moment, sound));
    beat.burst().ifPresent(burst -> MomentStage.burst(player, moment, burst));
    if (beat.eyes()) {
      run.ifPresent(MomentRuns.Run::lightEyes);
    }
    final Optional<LivingEntity> officiant = run.flatMap(MomentRuns.Run::officiant);
    beat.clip()
        .ifPresent(
            clip -> {
              if (clip.actor() == MomentBeat.Actor.SUBJECT) {
                PlayerCues.power(player, clip.name());
              } else if (officiant.orElse(null) instanceof MomentOfficiant leading) {
                leading.showPower(clip.name());
              }
            });
    beat.equip()
        .ifPresent(
            equip ->
                officiant.ifPresent(
                    holder -> {
                      holder.equipStack(
                          equip.slot(),
                          equip
                              .item()
                              .map(item -> new ItemStack(Registries.ITEM.get(item)))
                              .orElse(ItemStack.EMPTY));
                      run.ifPresent(running -> running.equipped(equip.slot()));
                    }));
  }

  static void release(final MomentRuns.Run run) {
    final Optional<LivingEntity> officiant = run.officiant();
    final Set<EquipmentSlot> held = run.releaseOfficiant();
    officiant.ifPresent(
        holder -> {
          held.forEach(slot -> holder.equipStack(slot, ItemStack.EMPTY));
          if (holder instanceof MomentOfficiant leading) {
            leading.dismiss();
          }
        });
  }
}
