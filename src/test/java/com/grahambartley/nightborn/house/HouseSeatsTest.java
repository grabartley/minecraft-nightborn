package com.grahambartley.nightborn.house;

import static com.grahambartley.nightborn.house.HouseFixtures.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.servant.job.Bearing;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HouseSeatsTest {

  private static final GlobalPos NORTH = at(0, 70, -300);
  private static final GlobalPos EAST = at(120, 64, 0);
  private static final GlobalPos NETHER = at(World.NETHER, 5, 64, 0);

  static Stream<Arguments> nearest() {
    final GlobalPos here = at(0, 64, 0);
    return Stream.of(
        Arguments.of(List.of(), here, Optional.empty()),
        Arguments.of(List.of(NORTH), here, Optional.of(NORTH)),
        Arguments.of(List.of(NORTH, EAST), here, Optional.of(EAST)),
        Arguments.of(List.of(NORTH, EAST), at(0, 64, -250), Optional.of(NORTH)),
        Arguments.of(List.of(NETHER, NORTH), here, Optional.of(NORTH)),
        Arguments.of(List.of(NETHER), here, Optional.empty()));
  }

  @ParameterizedTest(name = "{index}: -> {2}")
  @MethodSource("nearest")
  @DisplayName("a new member lives in the nearest structure in its own world")
  void nearest(final List<GlobalPos> seats, final GlobalPos from, final Optional<GlobalPos> seat) {
    assertEquals(seat, HouseSeats.nearest(seats, from));
  }

  static Stream<Arguments> choices() {
    final GlobalPos here = at(0, 64, 0);
    final HouseSeats.Choice north = new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, true);
    final HouseSeats.Choice east = new HouseSeats.Choice(1, EAST, Bearing.EAST, 120, false);
    return Stream.of(
        Arguments.of(List.of(), Optional.empty(), here, List.of()),
        Arguments.of(
            List.of(NORTH),
            Optional.of(NORTH),
            here,
            List.of(new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, true))),
        Arguments.of(List.of(NORTH, EAST), Optional.empty(), here, List.of(east, north)),
        Arguments.of(List.of(NORTH, EAST), Optional.of(NORTH), here, List.of(east, north)),
        Arguments.of(
            List.of(NORTH, EAST),
            Optional.of(EAST),
            here,
            List.of(
                new HouseSeats.Choice(1, EAST, Bearing.EAST, 120, true),
                new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, false))),
        Arguments.of(
            List.of(NORTH, NETHER, EAST),
            Optional.of(NETHER),
            here,
            List.of(
                new HouseSeats.Choice(2, EAST, Bearing.EAST, 120, false),
                new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, false))));
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("choices")
  @DisplayName(
      "the wheel offers every structure in the member's world, nearest first, marking where it lives")
  void choices(
      final List<GlobalPos> seats,
      final Optional<GlobalPos> home,
      final GlobalPos from,
      final List<HouseSeats.Choice> choices) {
    assertEquals(choices, HouseSeats.choices(seats, home, from));
  }

  @ParameterizedTest(name = "{index}: -> {1}")
  @MethodSource("offers")
  @DisplayName("the wheel offers a move only when another structure is in reach of the member")
  void offersMove(final List<HouseSeats.Choice> choices, final boolean offered) {
    assertEquals(offered, HouseSeats.offersMove(choices));
  }

  static Stream<Arguments> offers() {
    final HouseSeats.Choice lived = new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, true);
    final HouseSeats.Choice other = new HouseSeats.Choice(1, EAST, Bearing.EAST, 120, false);
    return Stream.of(
        Arguments.of(List.of(), false),
        Arguments.of(List.of(lived), false),
        Arguments.of(List.of(other), true),
        Arguments.of(List.of(lived, other), true));
  }

  static Stream<Arguments> moves() {
    final HouseSeats.Choice lived = new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, true);
    final HouseSeats.Choice other = new HouseSeats.Choice(1, EAST, Bearing.EAST, 120, false);
    return Stream.of(
        Arguments.of(List.of(lived, other), 1, Optional.of(EAST)),
        Arguments.of(List.of(lived, other), 0, Optional.empty()),
        Arguments.of(List.of(lived, other), 2, Optional.empty()),
        Arguments.of(List.of(), 0, Optional.empty()));
  }

  @ParameterizedTest(name = "{index}: pick {1} -> {2}")
  @MethodSource("moves")
  @DisplayName("picking where the member already lives moves nothing")
  void moveTo(
      final List<HouseSeats.Choice> choices, final int index, final Optional<GlobalPos> target) {
    assertEquals(target, HouseSeats.moveTo(choices, index));
  }

  @ParameterizedTest(name = "{index}: -> {2}")
  @MethodSource("worlds")
  @DisplayName("a guest is near the house when it holds a place in the guest's world")
  void inWorldOf(final List<GlobalPos> places, final GlobalPos from, final boolean near) {
    assertEquals(near, HouseSeats.inWorldOf(places, from));
  }

  static Stream<Arguments> worlds() {
    return Stream.of(
        Arguments.of(List.of(), at(0, 64, 0), false),
        Arguments.of(List.of(NETHER), at(0, 64, 0), false),
        Arguments.of(List.of(NETHER, NORTH), at(0, 64, 0), true),
        Arguments.of(List.of(NORTH), at(World.NETHER, 0, 64, 0), false));
  }

  static Stream<Arguments> pages() {
    return Stream.of(
        Arguments.of(0, 0, 8, 0, -1, -1),
        Arguments.of(3, 0, 8, 3, 0, -1),
        Arguments.of(7, 0, 8, 7, 0, -1),
        Arguments.of(8, 0, 8, 7, 0, 1),
        Arguments.of(8, 1, 8, 1, 7, -1),
        Arguments.of(9, 1, 8, 2, 7, -1),
        Arguments.of(14, 1, 8, 7, 7, -1),
        Arguments.of(15, 1, 8, 7, 7, 2),
        Arguments.of(15, 2, 8, 1, 14, -1),
        Arguments.of(20, 0, 8, 7, 0, 1),
        Arguments.of(20, 1, 8, 7, 7, 2),
        Arguments.of(20, 2, 8, 6, 14, -1),
        Arguments.of(20, 3, 8, 0, -1, -1),
        Arguments.of(5, -1, 8, 0, -1, -1),
        Arguments.of(40, 2, 16, 10, 30, -1));
  }

  @ParameterizedTest(name = "{0} structures, page {1} -> {3} shown, next {5}")
  @MethodSource("pages")
  @DisplayName("every structure is reachable, a page at a time, with one slot kept to go further")
  void page(
      final int count,
      final int page,
      final int room,
      final int shown,
      final int firstIndex,
      final int next) {
    final List<HouseSeats.Choice> choices =
        IntStream.range(0, count)
            .mapToObj(i -> new HouseSeats.Choice(i, at(i, 64, 0), Bearing.EAST, i, false))
            .toList();
    final HouseSeats.Page result = HouseSeats.page(choices, page, room);
    assertEquals(shown, result.shown().size());
    assertEquals(firstIndex, result.shown().isEmpty() ? -1 : result.shown().getFirst().index());
    assertEquals(next < 0 ? Optional.empty() : Optional.of(next), result.next());
  }

  static Stream<Arguments> spreads() {
    return Stream.of(
        Arguments.of(List.of(900, 15, 300, 40, 2000, 7, 650, 120, 75, 1500, 3, 410)),
        Arguments.of(List.of(5, 4, 3, 2, 1)),
        Arguments.of(List.of(60, 60, 10, 800, 10)));
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("spreads")
  @DisplayName("page after page, the structures run from the closest to the furthest")
  void closestFirst(final List<Integer> eastward) {
    final GlobalPos here = at(0, 64, 0);
    final List<GlobalPos> seats = eastward.stream().map(x -> at(x, 64, 0)).toList();
    final List<HouseSeats.Choice> choices = HouseSeats.choices(seats, Optional.empty(), here);
    final List<Integer> walked = new ArrayList<>();
    Optional<Integer> page = Optional.of(0);
    while (page.isPresent()) {
      final HouseSeats.Page shown = HouseSeats.page(choices, page.get(), 8);
      shown.shown().forEach(choice -> walked.add(choice.blocks()));
      page = shown.next();
    }
    assertEquals(eastward.stream().sorted().toList(), walked);
  }

  static Stream<Arguments> measures() {
    final GlobalPos standing = at(50, 64, 50);
    return Stream.of(
        Arguments.of(List.of(NORTH, EAST), Optional.of(EAST), standing, EAST),
        Arguments.of(List.of(NORTH, EAST), Optional.empty(), standing, NORTH),
        Arguments.of(List.of(NETHER, EAST), Optional.of(NETHER), standing, standing),
        Arguments.of(List.of(NORTH), Optional.of(EAST), standing, NORTH),
        Arguments.of(List.of(), Optional.empty(), standing, standing));
  }

  @ParameterizedTest(name = "{index}: -> {3}")
  @MethodSource("measures")
  @DisplayName("distances count from where the member lives, so the list holds still as it walks")
  void measuredFrom(
      final List<GlobalPos> seats,
      final Optional<GlobalPos> home,
      final GlobalPos standing,
      final GlobalPos from) {
    assertEquals(from, HouseSeats.measuredFrom(seats, home, standing));
  }
}
