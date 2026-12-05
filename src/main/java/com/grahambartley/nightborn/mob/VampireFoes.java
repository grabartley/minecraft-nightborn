package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.boss.BossTargets;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedRules;
import com.grahambartley.nightborn.downed.DownedState;
import com.grahambartley.nightborn.house.MemberLife;
import com.grahambartley.nightborn.mob.combat.FightBack;
import com.grahambartley.nightborn.nemesis.Nemeses;
import com.grahambartley.nightborn.vampire.Vampires;
import net.minecraft.entity.LivingEntity;

final class VampireFoes {

  private VampireFoes() {}

  static boolean fights(final VampireEntity vampire, final LivingEntity target) {
    final DownedState downed = Downed.state(vampire);
    return fights(
        BossTargets.keeperFoe(target, vampire::fights),
        VampireFeud.fights(
            Nemeses.isQuarry(vampire, target),
            Vampires.isVampire(target),
            FightBack.vampireAnswers(
                target == vampire.getAttacker(),
                DownedRules.helpless(downed),
                DownedRules.flees(downed) || ShadeRules.endangered(vampire))));
  }

  static boolean fights(final boolean keeperOfFoe, final boolean feud) {
    return keeperOfFoe || feud;
  }

  static boolean attacksOnSight(final VampireEntity vampire, final LivingEntity target) {
    return MemberLife.guards(vampire, target) || Nemeses.isQuarry(vampire, target);
  }
}
