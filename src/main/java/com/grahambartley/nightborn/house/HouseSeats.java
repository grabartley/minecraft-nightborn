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

  public record Page(List<Choice> shown, Optional<Integer> next) {}

  public static Optional<GlobalPos> nearest(final List<GlobalPos> seats, final GlobalPos from) {
    return seats.stream()
        .filter(seat -> seat.dimension().equals(from.dimension()))
        .min(Comparator.comparingDouble(seat -> seat.pos().getSquaredDistance(from.pos())));
  }

  public static List<Choice> choices(
      final List<GlobalPos> seats, final Optional<GlobalPos> home, final GlobalPos from) {
    final Optional<GlobalPos> lived =
        home.filter(seats::contains).or(() -> seats.stream().findFirst());
    return IntStream.range(0, seats.size())
        .filter(index -> seats.get(index).dimension().equals(from.dimension()))
        .mapToObj(index -> choice(index, seats.get(index), lived, from))
        .sorted(Comparator.comparingInt(Choice::blocks))
        .toList();
  }

  public static GlobalPos measuredFrom(
      final List<GlobalPos> seats, final Optional<GlobalPos> home, final GlobalPos standing) {
    return home.filter(seats::contains)
        .or(() -> seats.stream().findFirst())
        .filter(lived -> lived.dimension().equals(standing.dimension()))
        .orElse(standing);
  }

  public static Optional<GlobalPos> moveTo(final List<Choice> choices, final int index) {
    return choices.stream()
        .filter(choice -> choice.index() == index && !choice.current())
        .map(Choice::seat)
        .findFirst();
  }

  public static boolean inWorldOf(final List<GlobalPos> places, final GlobalPos from) {
    return nearest(places, from).isPresent();
  }

  public static Page page(final List<Choice> choices, final int page, final int room) {
    final int perPage = room - 1;
    if (page < 0 || perPage < 1) {
      return new Page(List.of(), Optional.empty());
    }
    final int from = Math.min(choices.size(), page * perPage);
    final int to = Math.min(choices.size(), from + perPage);
    return new Page(
        choices.subList(from, to), to < choices.size() ? Optional.of(page + 1) : Optional.empty());
  }

  public static boolean offersMove(final List<Choice> choices) {
    return choices.stream().anyMatch(choice -> !choice.current());
  }

  private static Choice choice(
      final int index,
      final GlobalPos seat,
      final Optional<GlobalPos> lived,
      final GlobalPos from) {
    return new Choice(
        index,
        seat,
        Bearing.between(from.pos(), seat.pos()),
        Bearing.blocks(from.pos(), seat.pos()),
        lived.filter(seat::equals).isPresent());
  }
}
