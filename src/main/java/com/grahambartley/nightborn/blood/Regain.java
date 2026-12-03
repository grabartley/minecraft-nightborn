package com.grahambartley.nightborn.blood;

public record Regain(float heal, int bloodPaid, float owed) {

  public static final Regain NONE = new Regain(0.0F, 0, 0.0F);
  static final int TICKS_PER_SECOND = 20;

  public static boolean fighting(
      final boolean attacked, final boolean struckRecently, final boolean hasTarget) {
    return attacked || struckRecently || hasTarget;
  }

  public static boolean regains(
      final boolean mayHeal,
      final boolean held,
      final int blood,
      final long ticksUnhurt,
      final int delaySeconds) {
    return mayHeal && !held && blood > 0 && ticksUnhurt >= (long) delaySeconds * TICKS_PER_SECOND;
  }

  public static Regain tick(
      final boolean regains,
      final float missing,
      final int healthTenths,
      final int healthPerBlood,
      final float owed) {
    if (!regains || missing <= 0.0F || healthTenths <= 0) {
      return new Regain(0.0F, 0, owed);
    }
    final float heal = Math.min(missing, healthTenths / 10.0F / TICKS_PER_SECOND);
    final float due = owed + heal;
    final int paid = (int) (due / Math.max(1, healthPerBlood));
    return new Regain(heal, paid, due - paid * Math.max(1, healthPerBlood));
  }
}
