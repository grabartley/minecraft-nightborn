package com.grahambartley.nightborn.skill;

import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.dismember.Headless;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.faith.Rebukes;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.moment.Moments;
import com.grahambartley.nightborn.seeker.Revelations;
import com.grahambartley.nightborn.seeker.TrueSights;
import com.grahambartley.nightborn.sun.DirectSun;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.trap.MarkedGrounds;
import com.grahambartley.nightborn.weakened.WeakenedPowers;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public final class PowerUse {

  public enum Verdict {
    READY,
    CRAMPED,
    NO_POWER,
    HELPLESS,
    HELD,
    HEADLESS,
    REBUKED,
    BARRED,
    REVEALED,
    GROUNDED,
    IN_WINGED_FORM,
    AS_A_BAT,
    WEAKENED,
    SUNLIT,
    COOLING,
    THIRSTY,
    NO_STAKE,
    UNLOADED,
    UNSEEN,
    NOWHERE,
    NO_GROUND,
    NO_SUBJECT,
    NO_SCENE,
    NO_CRUCIFIX,
    NO_WEAPON,
    TOO_HURT,
    SMOTHERED;

    public String translationKey() {
      return "nightborn.powers.verdict." + name().toLowerCase(Locale.ROOT);
    }
  }

  record Check(Verdict refusal, Predicate<PowerAttempt> stops) {}

  static final List<Check> CHECKS =
      List.of(
          new Check(
              Verdict.HELPLESS,
              attempt -> Downed.helpless(attempt.caster()) || Moments.locked(attempt.caster())),
          new Check(
              Verdict.HELD,
              attempt -> Holds.stopsPower(attempt.caster(), attempt.power().has(PowerGroup.MOVES))),
          new Check(
              Verdict.HEADLESS,
              attempt -> attempt.power().body().needsAHead() && Headless.on(attempt.caster())),
          new Check(Verdict.REBUKED, attempt -> Rebukes.silenced(attempt.caster())),
          new Check(Verdict.BARRED, attempt -> MarkedGrounds.bars(attempt.caster(), attempt.id())),
          new Check(
              Verdict.REVEALED,
              attempt ->
                  Revelations.bars(attempt.caster(), attempt.id())
                      || TrueSights.bars(attempt.caster(), attempt.id())),
          new Check(
              Verdict.GROUNDED,
              attempt ->
                  attempt.power().has(PowerTrait.LEAVES_THE_GROUND)
                      && Grounding.on(attempt.caster())),
          new Check(Verdict.IN_WINGED_FORM, attempt -> WingedForm.on(attempt.caster())),
          new Check(Verdict.AS_A_BAT, attempt -> BatForm.isBat(attempt.caster())),
          new Check(
              Verdict.WEAKENED,
              attempt ->
                  WeakenedPowers.stopped(attempt.caster(), Downed.state(attempt.caster()) != null)),
          new Check(
              Verdict.SUNLIT,
              attempt ->
                  attempt.power().has(PowerTrait.CHANGES_SHAPE)
                      && DirectSun.reaches(attempt.caster())),
          new Check(
              Verdict.COOLING,
              attempt ->
                  !FreePowers.free(attempt.caster(), attempt.id())
                      && PowerCooldownAttachment.get(attempt.caster())
                              .ticksLeft(attempt.id(), attempt.now())
                          > 0),
          new Check(
              Verdict.THIRSTY,
              attempt ->
                  BloodAttachment.get(attempt.caster())
                      < Powers.bloodCost(attempt.caster(), attempt.id(), attempt.power())));

  private PowerUse() {}

  static PowerAim aim(final PowerAttempt attempt) {
    return CHECKS.stream()
        .filter(check -> check.stops().test(attempt))
        .findFirst()
        .map(check -> PowerAim.refused(check.refusal()))
        .orElseGet(
            () ->
                PowerAim.all(
                    attempt.power().kinds().stream().map(kind -> kind.aim(attempt)).toList()));
  }
}
