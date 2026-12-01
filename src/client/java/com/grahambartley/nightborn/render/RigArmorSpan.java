package com.grahambartley.nightborn.render;

enum RigArmorSpan {
  WHOLE,
  UPPER,
  LOWER;

  static final double SLACK = 0.01;

  static RigArmorSpan of(
      final boolean belowTheJoint, final double anchorHeight, final double pieceHeight) {
    if (anchorHeight + SLACK >= pieceHeight) {
      return WHOLE;
    }
    return belowTheJoint ? LOWER : UPPER;
  }

  boolean split() {
    return this != WHOLE;
  }
}
