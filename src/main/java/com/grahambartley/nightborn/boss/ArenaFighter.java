package com.grahambartley.nightborn.boss;

import java.util.Optional;

public interface ArenaFighter extends ArenaBoss {

  BossFight bossFight();

  Optional<BossFightPlan> plan();
}
