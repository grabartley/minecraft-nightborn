package com.grahambartley.nightborn.client.gear;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class ChainLinks {

  public record Link(Vec3d center, boolean turned) {}

  public static final double LINK_LENGTH = 0.25;
  public static final int MOST_LINKS = 160;

  private ChainLinks() {}

  public static List<Link> along(final Vec3d from, final Vec3d to) {
    final Vec3d span = to.subtract(from);
    final int count = count(span.length());
    final List<Link> links = new ArrayList<>(count);
    for (int i = 0; i < count; i++) {
      links.add(new Link(from.add(span.multiply((i + 0.5) / count)), i % 2 == 1));
    }
    return links;
  }

  public static int count(final double length) {
    return (int) Math.min(MOST_LINKS, Math.max(0L, Math.round(length / LINK_LENGTH)));
  }

  public static Vec3d across(final Vec3d direction) {
    final Vec3d up = Math.abs(direction.y) > 0.99 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0, 1, 0);
    return direction.crossProduct(up).normalize();
  }
}
