package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.look.VampireVoice;
import com.grahambartley.nightborn.servant.job.Bearing;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.wheel.CommandWheel;
import com.grahambartley.nightborn.wheel.WheelAction;
import com.grahambartley.nightborn.wheel.WheelEntry;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.GlobalPos;

public final class MemberSeatOrder implements WheelAction<VampireEntity> {

  public static final Identifier ID = Identifier.of(Nightborn.MOD_ID, "house_seat");
  static final Identifier ICON = WheelEntry.icon("place");
  static final Identifier FURTHER_ICON = WheelEntry.icon("scout");
  static final String ELSEWHERE = "nightborn.house.order.live_elsewhere";
  static final String WHERE = "nightborn.house.where";
  static final String LABEL = "nightborn.house.order.live_at";
  static final String LIVES_HERE = "nightborn.house.order.lives_here";
  static final String FURTHER = "nightborn.house.further";
  static final String CUE = "nightborn.house.ordered.live_at";
  static final int FIRST_PAGE = -2;
  static final int PAGE_SLOTS = 8;

  @Override
  public Identifier id() {
    return ID;
  }

  @Override
  public boolean allows(final ServerPlayerEntity player, final VampireEntity member) {
    return led(player, member)
        .filter(house -> HouseSeats.offersMove(choices(house, member)))
        .isPresent();
  }

  @Override
  public List<WheelEntry> entries(final ServerPlayerEntity player, final VampireEntity member) {
    return List.of(WheelEntry.of(ID, ICON, Text.translatable(ELSEWHERE), false));
  }

  public static int pageArgument(final int page) {
    return FIRST_PAGE - page;
  }

  public static int pageOf(final int argument) {
    return argument == WheelEntry.NO_ARGUMENT ? 0 : FIRST_PAGE - argument;
  }

  @Override
  public void perform(
      final ServerPlayerEntity player, final VampireEntity member, final WheelEntry chosen) {
    final Optional<House> house = led(player, member);
    if (house.isEmpty() || !(member.getWorld() instanceof ServerWorld world)) {
      return;
    }
    final List<HouseSeats.Choice> choices = choices(house.get(), member);
    if (chosen.argument() < 0) {
      show(player, member, choices, pageOf(chosen.argument()));
      return;
    }
    final Optional<GlobalPos> target = HouseSeats.moveTo(choices, chosen.argument());
    if (target.isEmpty()) {
      return;
    }
    final House moved = house.get().housedAt(member.getUuid(), target.get());
    Houses.get(world.getServer()).put(moved);
    member.householdTie().moveHome();
    member.homeLife().release(world, member);
    MemberLife.settle(world, member, moved);
    member.getNavigation().stop();
    member.speak(VampireVoice.TALK);
    player.sendMessage(
        Text.translatable(
            CUE,
            member.getDisplayName(),
            Text.translatable(
                Bearing.between(member.getBlockPos(), target.get().pos()).translationKey())),
        true);
  }

  private static void show(
      final ServerPlayerEntity player,
      final VampireEntity member,
      final List<HouseSeats.Choice> choices,
      final int page) {
    final HouseSeats.Page shown = HouseSeats.page(choices, page, PAGE_SLOTS);
    if (shown.shown().isEmpty()) {
      return;
    }
    final List<WheelEntry> entries = new ArrayList<>();
    for (final HouseSeats.Choice choice : shown.shown()) {
      entries.add(
          new WheelEntry(
              ID,
              choice.index(),
              ICON,
              choice.current()
                  ? Text.translatable(LIVES_HERE)
                  : Text.translatable(
                      LABEL, Text.translatable(choice.bearing().translationKey()), choice.blocks()),
              choice.current()));
    }
    shown
        .next()
        .ifPresent(
            next ->
                entries.add(
                    new WheelEntry(
                        ID, pageArgument(next), FURTHER_ICON, Text.translatable(FURTHER), false)));
    CommandWheel.show(
        player,
        member,
        SkillTree.VAMPIRE,
        Text.translatable(WHERE, member.getDisplayName()),
        entries);
  }

  private static Optional<House> led(final ServerPlayerEntity player, final VampireEntity member) {
    return MemberLife.houseOf(player.getServer(), member)
        .filter(house -> house.lord().equals(player.getUuid()));
  }

  private static List<HouseSeats.Choice> choices(final House house, final VampireEntity member) {
    final GlobalPos standing =
        GlobalPos.create(member.getWorld().getRegistryKey(), member.getBlockPos());
    final Optional<GlobalPos> home = house.homeOf(member.getUuid());
    return HouseSeats.choices(
        house.seats(), home, HouseSeats.measuredFrom(house.seats(), home, standing));
  }
}
