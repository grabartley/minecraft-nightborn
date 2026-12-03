package com.grahambartley.nightborn.house;

import static com.grahambartley.nightborn.house.HouseFixtures.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.servant.job.Bearing;
import java.util.List;
import java.util.Optional;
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
        Arguments.of(List.of(NORTH), Optional.of(NORTH), here, List.of()),
        Arguments.of(List.of(NORTH, EAST), Optional.empty(), here, List.of(north, east)),
        Arguments.of(List.of(NORTH, EAST), Optional.of(NORTH), here, List.of(north, east)),
        Arguments.of(
            List.of(NORTH, EAST),
            Optional.of(EAST),
            here,
            List.of(
                new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, false),
                new HouseSeats.Choice(1, EAST, Bearing.EAST, 120, true))),
        Arguments.of(
            List.of(NORTH, NETHER, EAST),
            Optional.of(NETHER),
            here,
            List.of(
                new HouseSeats.Choice(0, NORTH, Bearing.NORTH, 300, false),
                new HouseSeats.Choice(2, EAST, Bearing.EAST, 120, false))));
  }

  @ParameterizedTest(name = "{index}")
  @MethodSource("choices")
  @DisplayName("the wheel offers every structure in the member's world, marking where it lives")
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
}
