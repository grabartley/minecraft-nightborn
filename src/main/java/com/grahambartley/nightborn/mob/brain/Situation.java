package com.grahambartley.nightborn.mob.brain;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.HandRules;
import java.util.List;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

public record Situation(
    Intent intent,
    Self self,
    @Nullable Target target,
    Place place,
    Group group,
    @Nullable Member ally) {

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
      Body body,
      boolean windowToolReady,
      boolean reloading,
      TrickReach trick) {}

  public record Body(BodyState state, boolean bleeding) {

    public static final Body WHOLE = new Body(BodyState.WHOLE, false);

    public int limbsMissing() {
      return state.limbsLost();
    }

    public boolean armMissing() {
      return !HandRules.bothArms(state);
    }

    public boolean legMissing() {
      return state.legLost();
    }

    public boolean headMissing() {
      return state.missing(BodyPart.HEAD);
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
      boolean held,
      boolean warding) {

    public Target(final double distance, final boolean inSight, final float health) {
      this(
          distance, inSight, health, false, false, false, false, false, false, true, false, false,
          false, false, false);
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
      boolean bleeding) {}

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
