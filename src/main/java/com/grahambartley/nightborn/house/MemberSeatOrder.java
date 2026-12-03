package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.look.VampireVoice;
import com.grahambartley.nightborn.wheel.WheelAction;
import com.grahambartley.nightborn.wheel.WheelEntry;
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
  static final String LABEL = "nightborn.house.order.live_at";
  static final String CUE = "nightborn.house.ordered.live_at";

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
    return led(player, member).map(house -> choices(house, member)).orElse(List.of()).stream()
        .map(
            choice ->
                new WheelEntry(
                    ID,
                    choice.index(),
                    ICON,
                    Text.translatable(
                        LABEL,
                        Text.translatable(choice.bearing().translationKey()),
                        choice.blocks()),
                    choice.current()))
        .toList();
  }

  @Override
  public void perform(
      final ServerPlayerEntity player, final VampireEntity member, final WheelEntry chosen) {
    final Optional<House> house = led(player, member);
    if (house.isEmpty() || !(member.getWorld() instanceof ServerWorld world)) {
      return;
    }
    final Optional<HouseSeats.Choice> choice =
        choices(house.get(), member).stream()
            .filter(found -> found.index() == chosen.argument())
            .findFirst();
    if (choice.isEmpty()) {
      return;
    }
    final House moved = house.get().housedAt(member.getUuid(), choice.get().seat());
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
            Text.translatable(choice.get().bearing().translationKey())),
        true);
  }

  private static Optional<House> led(final ServerPlayerEntity player, final VampireEntity member) {
    return MemberLife.houseOf(player.getServer(), member)
        .filter(house -> house.lord().equals(player.getUuid()));
  }

  private static List<HouseSeats.Choice> choices(final House house, final VampireEntity member) {
    return HouseSeats.choices(
        house.seats(),
        house.homeOf(member.getUuid()),
        GlobalPos.create(member.getWorld().getRegistryKey(), member.getBlockPos()));
  }
}
