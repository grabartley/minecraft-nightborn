package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.challenge.Deed;
import com.grahambartley.nightborn.challenge.DeedKinds;
import com.grahambartley.nightborn.challenge.Deeds;
import com.grahambartley.nightborn.config.SkillSettings;
import com.grahambartley.nightborn.skill.SkillEarning;
import com.grahambartley.nightborn.speech.Speech;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;

public final class ContractPayout {

  static final Identifier PAID = Speech.lines("guild_master/paid");

  private ContractPayout() {}

  public static void pay(
      final ServerPlayerEntity hunter,
      final GuildMasterEntity master,
      final ItemStack contractStack,
      final HunterContract contract,
      final SkillSettings settings) {
    contractStack.decrement(1);
    final ServerWorld world = hunter.getServerWorld();
    final LootTable table =
        world.getServer().getReloadableRegistries().getLootTable(contract.reward());
    final LootContextParameterSet parameters =
        new LootContextParameterSet.Builder(world)
            .add(LootContextParameters.THIS_ENTITY, hunter)
            .add(LootContextParameters.ORIGIN, hunter.getPos())
            .luck(hunter.getLuck())
            .build(LootContextTypes.GIFT);
    table.generateLoot(parameters).forEach(stack -> hunter.getInventory().offerOrDrop(stack));
    SkillEarning.fromContract(hunter, settings);
    Deeds.record(hunter, Deed.of(DeedKinds.CONTRACT_FINISHED));
    Speech.sayOneOf(hunter, master, PAID, contract.description());
    world.playSound(
        null,
        hunter.getBlockPos(),
        SoundEvents.ENTITY_VILLAGER_YES,
        SoundCategory.NEUTRAL,
        1.0F,
        0.9F);
  }
}
