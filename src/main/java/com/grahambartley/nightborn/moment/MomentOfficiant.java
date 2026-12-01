package com.grahambartley.nightborn.moment;

import com.grahambartley.nightborn.skill.PowerShow;
import net.minecraft.server.network.ServerPlayerEntity;

public interface MomentOfficiant extends PowerShow {

  void officiate(ServerPlayerEntity subject, MomentStance.Place place, int settleTicks, int ticks);

  void dismiss();
}
