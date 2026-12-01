package com.grahambartley.nightborn.mob.brain;

import com.grahambartley.nightborn.dismember.BodyPart;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

public record Situation(
    Intent intent,
    Self self,
    @Nullable Target target,
    Place place,
    Group group,
    @Nullable Member ally) {

  public Situation(final Intent intent, final Self self, @Nullable final Target target) {
    this(intent, self, target, Place.UNKNOWN);
  }

  public Situation(
      final Intent intent, final Self self, @Nullable final Target target, final Place place) {
    this(intent, self, target, place, Group.UNKNOWN, null);
  }

  public Situation helping(final Member member) {
    return new Situation(intent, self, target, place, group, member);
  }

  public record Self(
      float health,
      int blood,
      boolean inForm,
      boolean sunlit,
      boolean downed,
      boolean stuck,
      boolean held,
      Body body) {

    public Self(
        final float health,
        final int blood,
        final boolean inForm,
        final boolean sunlit,
        final boolean downed,
        final boolean stuck,
        final boolean held) {
      this(health, blood, inForm, sunlit, downed, stuck, held, Body.WHOLE);
    }

    public Self(
        final float health,
        final int blood,
        final boolean inForm,
        final boolean sunlit,
        final boolean downed,
        final boolean stuck) {
      this(health, blood, inForm, sunlit, downed, stuck, false);
    }

    public static Self of(final float health, final int blood) {
      return new Self(health, blood, false, false, false, false);
    }
  }

  public record Body(Set<BodyPart> missing, boolean bleeding) {

    public static final Body WHOLE = new Body(Set.of(), false);

    public Body {
      missing = missing.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(missing));
    }

    public int limbsMissing() {
      return (int) missing.stream().filter(BodyPart::limb).count();
    }

    public boolean armMissing() {
      return missing.contains(BodyPart.LEFT_ARM) || missing.contains(BodyPart.RIGHT_ARM);
    }

    public boolean legMissing() {
      return missing.contains(BodyPart.LEFT_LEG) || missing.contains(BodyPart.RIGHT_LEG);
    }

    public boolean headMissing() {
      return missing.contains(BodyPart.HEAD);
    }
  }

  public record Target(
      double distance,
      boolean inSight,
      float health,
      boolean windingUp,
      boolean running,
      boolean slowed,
      boolean airborne,
      boolean vampire,
      boolean hunter,
      boolean aware,
      boolean threatening,
      boolean healing,
      boolean ranged,
      boolean held) {

    public Target(
        final double distance,
        final boolean inSight,
        final float health,
        final boolean windingUp,
        final boolean running,
        final boolean slowed,
        final boolean airborne,
        final boolean vampire,
        final boolean hunter,
        final boolean aware,
        final boolean threatening) {
      this(
          distance,
          inSight,
          health,
          windingUp,
          running,
          slowed,
          airborne,
          vampire,
          hunter,
          aware,
          threatening,
          false,
          false,
          false);
    }

    public Target(final double distance, final boolean inSight, final float health) {
      this(distance, inSight, health, false, false, false, false, false, false);
    }

    public Target(
        final double distance,
        final boolean inSight,
        final float health,
        final boolean windingUp,
        final boolean running,
        final boolean slowed,
        final boolean airborne,
        final boolean vampire,
        final boolean hunter,
        final boolean aware) {
      this(
          distance, inSight, health, windingUp, running, slowed, airborne, vampire, hunter, aware,
          false);
    }

    public Target(
        final double distance,
        final boolean inSight,
        final float health,
        final boolean windingUp,
        final boolean running,
        final boolean slowed,
        final boolean airborne,
        final boolean vampire,
        final boolean hunter) {
      this(distance, inSight, health, windingUp, running, slowed, airborne, vampire, hunter, true);
    }
  }

  public record Place(
      double spotDistance,
      Route route,
      double homeDistance,
      double untilDawn,
      double light,
      double roomToFly) {

    public static final Place UNKNOWN = new Place(Double.NaN);

    public Place(final double spotDistance) {
      this(spotDistance, Route.UNKNOWN, Double.NaN, Double.NaN, Double.NaN, Double.NaN);
    }
  }

  public record Member(
      UUID id,
      double distance,
      float health,
      boolean underAttack,
      boolean healing,
      boolean fighting,
      boolean claimed,
      boolean held,
      boolean bleeding) {

    public Member(
        final UUID id,
        final double distance,
        final float health,
        final boolean underAttack,
        final boolean healing,
        final boolean fighting,
        final boolean claimed,
        final boolean held) {
      this(id, distance, health, underAttack, healing, fighting, claimed, held, false);
    }

    public Member(
        final UUID id,
        final double distance,
        final float health,
        final boolean underAttack,
        final boolean healing,
        final boolean fighting,
        final boolean claimed) {
      this(id, distance, health, underAttack, healing, fighting, claimed, false);
    }
  }

  public record Group(boolean known, List<Member> allies, List<Double> foeDistances) {

    public static final Group UNKNOWN = new Group(false, List.of(), List.of());

    public Group {
      allies = List.copyOf(allies);
      foeDistances = List.copyOf(foeDistances);
    }

    public static Group of(final List<Member> allies, final List<Double> foeDistances) {
      return new Group(true, allies, foeDistances);
    }

    public double alliesWithin(final double radius) {
      return known
          ? allies.stream().filter(ally -> ally.fighting() && ally.distance() <= radius).count()
          : Double.NaN;
    }

    public double idleAlliesWithin(final double radius) {
      return known
          ? allies.stream().filter(ally -> !ally.fighting() && ally.distance() <= radius).count()
          : Double.NaN;
    }

    public double foesWithin(final double radius) {
      return known ? foeDistances.stream().filter(foe -> foe <= radius).count() : Double.NaN;
    }

    public boolean allyFighting() {
      return allies.stream().anyMatch(Member::fighting);
    }

    public List<Member> helpable() {
      return allies.stream().filter(ally -> !ally.claimed()).toList();
    }
  }
}
