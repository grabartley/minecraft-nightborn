package com.grahambartley.nightborn.client.wound;

import com.grahambartley.nightborn.dismember.BodyPart;

public final class SeveredPiece {

  private final RigSource source;
  private final BodyPart part;
  private final WoundLook look;
  private final boolean vampire;
  private final float yaw;
  private final float scale;
  private final PieceShape shape;
  private PieceFlight flight;
  private PieceFlight last;
  private int age;

  SeveredPiece(
      final RigSource source,
      final BodyPart part,
      final WoundLook look,
      final boolean vampire,
      final float yaw,
      final float scale,
      final PieceShape shape,
      final PieceFlight flight) {
    this.source = source;
    this.part = part;
    this.look = look;
    this.vampire = vampire;
    this.yaw = yaw;
    this.scale = scale;
    this.shape = shape;
    this.flight = flight;
    this.last = flight;
  }

  void advance(final PieceFlight next) {
    last = flight;
    flight = next;
    age++;
  }

  RigSource source() {
    return source;
  }

  BodyPart part() {
    return part;
  }

  WoundLook look() {
    return look;
  }

  boolean vampire() {
    return vampire;
  }

  float yaw() {
    return yaw;
  }

  float scale() {
    return scale;
  }

  PieceShape shape() {
    return shape;
  }

  PieceFlight flight() {
    return flight;
  }

  PieceFlight last() {
    return last;
  }

  int age() {
    return age;
  }

  PieceLife life() {
    return PieceLife.at(age, vampire);
  }
}
