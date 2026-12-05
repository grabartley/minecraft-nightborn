package com.grahambartley.nightborn.mob.brain;

import com.grahambartley.nightborn.skill.MobPowerUse;
import com.grahambartley.nightborn.skill.PowerUse;
import com.grahambartley.nightborn.skill.Powers;
import com.grahambartley.nightborn.skill.SkillPower;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.mob.MobEntity;

public final class WindowTools {

  private WindowTools() {}

  public static boolean ready(final MobEntity mob, final List<ActionReadiness> actions) {
    return ready(Thinking.options(mob, false, Intent.FIGHT, actions), option -> opens(mob, option));
  }

  static boolean ready(
      final List<PowerChoice.Option> options, final Predicate<PowerChoice.Option> opens) {
    return options.stream()
        .anyMatch(
            option ->
                option.verdict() == PowerUse.Verdict.READY
                    && !option.running()
                    && opens.test(option));
  }

  static boolean opens(final MobEntity mob, final PowerChoice.Option option) {
    return option.action()
        ? MobActions.get(mob.getRegistryManager(), option.id())
            .map(MobAction::opensWindow)
            .orElse(false)
        : Powers.power(mob, option.id())
            .flatMap(SkillPower::mob)
            .map(MobPowerUse::opensWindow)
            .orElse(false);
  }
}
