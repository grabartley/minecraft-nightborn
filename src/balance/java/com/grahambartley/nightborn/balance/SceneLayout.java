package com.grahambartley.nightborn.balance;

import java.util.List;
import java.util.Optional;

public final class SceneLayout {

  public enum Cell {
    FLOOR,
    WALL,
    AIR
  }

  public record Spot(double x, double z) {}

  public record Home(int x, int y, int z) {}

  public static final int HALF = 10;
  public static final int WALL = HALF + 1;
  public static final int MIN_X = -WALL;
  public static final int MAX_X = WALL;
  public static final int MIN_Z = -WALL - 6;
  public static final int MAX_Z = WALL;
  public static final int TOP = 6;
  static final int ROOF = TOP;
  static final int HOUSE_ROOF = 4;
  static final int DOOR_HEIGHT = 2;
  static final int OUTSIDE_DOOR_X = 4;
  static final int SUN_EDGE = -4;
  static final int TEAM_GAP = 7;
  static final int FAR_END = 9;
  static final int OUTSIDE_DOOR_Z = -WALL - 3;
  static final Home HOUSE_HOME = new Home(-5, 1, 5);
  static final List<Spot> HOUSE_ROOMS =
      List.of(new Spot(-6.5, 7.5), new Spot(6.5, 7.5), new Spot(-6.5, 4.5));

  private SceneLayout() {}

  public static Cell cell(final Scene scene, final int x, final int y, final int z) {
    if (y == 0) {
      return Cell.FLOOR;
    }
    if (Math.abs(x) > WALL || z > WALL) {
      return Cell.AIR;
    }
    if (z < -WALL) {
      return scene == Scene.HOUSE && (z == MIN_Z || Math.abs(x) == WALL) ? Cell.WALL : Cell.AIR;
    }
    final boolean outer = Math.abs(x) == WALL || Math.abs(z) == WALL;
    return scene == Scene.HOUSE ? house(x, y, z, outer) : arena(scene, y, z, outer);
  }

  private static Cell arena(final Scene scene, final int y, final int z, final boolean outer) {
    if (outer) {
      return Cell.WALL;
    }
    if (y == ROOF) {
      return scene == Scene.SUNLIGHT && z <= SUN_EDGE ? Cell.AIR : Cell.WALL;
    }
    return Cell.AIR;
  }

  private static Cell house(final int x, final int y, final int z, final boolean outer) {
    if (y > HOUSE_ROOF) {
      return Cell.AIR;
    }
    if (y == HOUSE_ROOF) {
      return Cell.WALL;
    }
    final boolean doorHigh = y <= DOOR_HEIGHT;
    if (outer) {
      final boolean door = z == -WALL && doorway(x, OUTSIDE_DOOR_X);
      return door && doorHigh ? Cell.AIR : Cell.WALL;
    }
    if (x == 0) {
      return doorHigh && doorway(Math.abs(z), 5) ? Cell.AIR : Cell.WALL;
    }
    if (z == 0) {
      return doorHigh && doorway(Math.abs(x), 5) ? Cell.AIR : Cell.WALL;
    }
    return Cell.AIR;
  }

  private static boolean doorway(final int along, final int first) {
    return along == first || along == first + 1;
  }

  public static Spot vampireSpot(final Scene scene, final int index, final int size) {
    return switch (scene) {
      case HOUSE -> HOUSE_ROOMS.get(index % HOUSE_ROOMS.size());
      case PREPARED -> row(index, size, 0, FAR_END);
      default -> row(index, size, 0, TEAM_GAP);
    };
  }

  public static Spot hunterSpot(final Scene scene, final int index, final int size) {
    return scene == Scene.HOUSE
        ? row(index, size, OUTSIDE_DOOR_X, OUTSIDE_DOOR_Z)
        : row(index, size, 0, -TEAM_GAP);
  }

  public static float vampireYaw() {
    return 180.0F;
  }

  public static float hunterYaw() {
    return 0.0F;
  }

  public static Home home(final Scene scene) {
    return scene == Scene.HOUSE ? HOUSE_HOME : new Home(0, 1, 0);
  }

  public static Optional<Home> sentTo(final Scene scene) {
    return scene == Scene.HOUSE ? Optional.of(home(scene)) : Optional.empty();
  }

  public static int chase(final int configured, final int spacing) {
    return Math.min(configured, spacing / 2);
  }

  private static Spot row(final int index, final int size, final int centre, final int z) {
    return new Spot(centre + 0.5 + (index - (size - 1) / 2.0) * 2.0, z + 0.5);
  }
}
