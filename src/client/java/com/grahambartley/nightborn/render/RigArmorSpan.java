package com.grahambartley.nightborn.render;

enum RigArmorSpan {
  WHOLE,
  UPPER,
  LOWER;

  static final double SLACK = 0.01;
  static final String SHIN_BONE_SUFFIX = "_shin";
  static final String SLOT_BONE_PREFIX = "armor";

  static RigArmorSpan of(
      final boolean belowTheJoint, final double anchorHeight, final double pieceHeight) {
    if (anchorHeight + SLACK >= pieceHeight) {
      return WHOLE;
    }
    return belowTheJoint ? LOWER : UPPER;
  }

  boolean draws(final String bone, final String parent) {
    final boolean shin = bone.endsWith(SHIN_BONE_SUFFIX);
    return switch (this) {
      case WHOLE -> true;
      case UPPER -> !shin;
      case LOWER -> shin || !parent.startsWith(SLOT_BONE_PREFIX);
    };
  }

  boolean split() {
    return this != WHOLE;
  }
}
