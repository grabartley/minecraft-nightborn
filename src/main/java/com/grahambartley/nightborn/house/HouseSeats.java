package com.grahambartley.nightborn.house;

import com.grahambartley.nightborn.servant.job.Bearing;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.util.math.GlobalPos;

public final class HouseSeats {

  private HouseSeats() {}

  public record Choice(int index, GlobalPos seat, Bearing bearing, int blocks, boolean current) {}

  public static Optional<GlobalPos> nearest(final List<GlobalPos> seats, final GlobalPos from) {
    return seats.stream()
        .filter(seat -> seat.dimension().equals(from.dimension()))
        .min(Comparator.comparingDouble(seat -> seat.pos().getSquaredDistance(from.pos())));
  }

  public static List<Choice> choices(
      final List<GlobalPos> seats, final Optional<GlobalPos> home, final GlobalPos from) {
    if (seats.size() < 2) {
      return List.of();
    }
    final GlobalPos lived = home.filter(seats::contains).orElse(seats.getFirst());
    return IntStream.range(0, seats.size())
        .filter(index -> seats.get(index).dimension().equals(from.dimension()))
        .mapToObj(index -> choice(index, seats.get(index), lived, from))
        .toList();
  }

  public static boolean offersMove(final List<Choice> choices) {
    return choices.stream().anyMatch(choice -> !choice.current());
  }

  private static Choice choice(
      final int index, final GlobalPos seat, final GlobalPos lived, final GlobalPos from) {
    final double dx = seat.pos().getX() - from.pos().getX();
    final double dz = seat.pos().getZ() - from.pos().getZ();
    return new Choice(
        index,
        seat,
        Bearing.of(dx, dz),
        (int) Math.round(Math.sqrt(dx * dx + dz * dz)),
        seat.equals(lived));
  }
}
