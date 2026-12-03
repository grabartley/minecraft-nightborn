package com.grahambartley.nightborn.moment;

import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public final class MomentRuns {

  public static final class Run {

    @Nullable private LivingEntity officiant;
    private final Runnable landed;
    private final Set<EquipmentSlot> equipped = EnumSet.noneOf(EquipmentSlot.class);
    private boolean hasLanded;
    private boolean eyesLit;

    Run(@Nullable final LivingEntity officiant, final Runnable landed) {
      this.officiant = officiant;
      this.landed = landed;
    }

    public Optional<LivingEntity> officiant() {
      return Optional.ofNullable(officiant);
    }

    public boolean lostOfficiant() {
      return officiant != null && (officiant.isRemoved() || !officiant.isAlive());
    }

    public Set<EquipmentSlot> releaseOfficiant() {
      officiant = null;
      final Set<EquipmentSlot> held = Set.copyOf(equipped);
      equipped.clear();
      return held;
    }

    public void equipped(final EquipmentSlot slot) {
      equipped.add(slot);
    }

    public boolean eyesLit() {
      return eyesLit;
    }

    public void lightEyes() {
      eyesLit = true;
    }

    public void land() {
      if (!hasLanded) {
        hasLanded = true;
        landed.run();
      }
    }
  }

  private final Map<UUID, Run> runs = new ConcurrentHashMap<>();

  public Run begin(
      final UUID subject, @Nullable final LivingEntity officiant, final Runnable landed) {
    final Run run = new Run(officiant, landed);
    runs.put(subject, run);
    return run;
  }

  public Optional<Run> of(final UUID subject) {
    return Optional.ofNullable(runs.get(subject));
  }

  public Optional<Run> end(final UUID subject) {
    return Optional.ofNullable(runs.remove(subject));
  }

  public boolean officiating(final LivingEntity entity) {
    return runs.values().stream().anyMatch(run -> run.officiant == entity);
  }
}
