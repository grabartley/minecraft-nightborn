package com.grahambartley.nightborn.vampire;

import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.coffin.Rested;
import com.grahambartley.nightborn.config.NightbornConfig;
import com.grahambartley.nightborn.core.EyeGlow;
import com.grahambartley.nightborn.core.VampireCore;
import com.grahambartley.nightborn.dismember.Headless;
import com.grahambartley.nightborn.dismember.HeadlessRules;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.DownedState;
import com.grahambartley.nightborn.feeding.FeedingSessions;
import com.grahambartley.nightborn.guild.veteran.Grounding;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.mind.Glamour;
import com.grahambartley.nightborn.moment.Moments;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sun.SunBurn;
import com.grahambartley.nightborn.ward.Wards;
import com.grahambartley.nightborn.weakened.Weakened;
import com.grahambartley.nightborn.weakened.WeakenedPowers;
import net.minecraft.entity.LivingEntity;

public final class VampireTicker {

  private VampireTicker() {}

  public static void tick(final LivingEntity vampire) {
    if (!vampire.isAlive()) {
      VisibleStateAttachment.set(vampire, VisibleState.NONE);
      return;
    }
    final NightbornConfig config = ServerConfigService.current();
    Downed.tick(vampire, config.downed());
    SunBurn.tick(vampire, config.sun());
    if (!vampire.isAlive()) {
      return;
    }
    VampireCore.tick(vampire, config.core(), config.blood());
    Rested.tick(vampire, config.coffins());
    final DownedState downed = Downed.state(vampire);
    Wards.tick(vampire, config.wards());
    final boolean atCap = HeadlessRules.weakenedAtCap(downed != null, Headless.on(vampire));
    final int weakened = Weakened.tick(vampire, atCap, config.weakened());
    Levitation.tick(vampire, weakened, downed != null);
    BatForm.tick(vampire, downed != null && downed.isDowned());
    Grounding.tick(vampire);
    final boolean feeding = FeedingSessions.isFeeding(vampire);
    final boolean eyes =
        EyeGlow.glowing(
                feeding,
                FeedingSessions.ticksSinceFed(vampire, vampire.getWorld().getTime()),
                vampire.getHealth(),
                vampire.getMaxHealth())
            || EyeGlow.blazing(vampire)
            || Moments.eyesLit(vampire);
    Glamour.tick(vampire);
    final boolean glamoured = Glamour.on(vampire);
    VisibleStateAttachment.set(
        vampire,
        new VisibleState(
            eyes && !glamoured,
            feeding,
            downed != null && downed.isDowned(),
            glamoured ? 0 : weakened,
            !glamoured
                && WeakenedPowers.stopped(
                    Weakened.sources(vampire), downed != null, config.weakened().powersStopAt())));
  }
}
