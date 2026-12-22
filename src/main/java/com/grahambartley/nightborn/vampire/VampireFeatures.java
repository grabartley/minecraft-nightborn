package com.grahambartley.nightborn.vampire;

import com.grahambartley.nightborn.age.AgeDeeds;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.blood.BloodGiftEffect;
import com.grahambartley.nightborn.blood.BloodGiftGrants;
import com.grahambartley.nightborn.blood.BloodGifts;
import com.grahambartley.nightborn.blood.BloodItems;
import com.grahambartley.nightborn.blood.StarvingAttachment;
import com.grahambartley.nightborn.coffin.CoffinDayCycle;
import com.grahambartley.nightborn.coffin.CoffinRise;
import com.grahambartley.nightborn.coffin.RestedEffect;
import com.grahambartley.nightborn.command.NightbornCommand;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.downed.HardcoreVampireDeath;
import com.grahambartley.nightborn.faction.FactionPlayerList;
import com.grahambartley.nightborn.feeding.FeedingSessions;
import com.grahambartley.nightborn.feeding.TurningBiteToggle;
import com.grahambartley.nightborn.feeding.WitnessSight;
import com.grahambartley.nightborn.formview.FormViews;
import com.grahambartley.nightborn.gore.GoreEvents;
import com.grahambartley.nightborn.gore.GoreParticles;
import com.grahambartley.nightborn.levitation.Levitation;
import com.grahambartley.nightborn.network.NightbornPayloads;
import com.grahambartley.nightborn.oldblood.OldBloodBlocks;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.sickness.OldBloodSicknessAttachment;
import com.grahambartley.nightborn.sickness.OldBloodSicknessEffect;
import com.grahambartley.nightborn.sickness.SicknessTicker;
import com.grahambartley.nightborn.skill.SkillFeatures;
import com.grahambartley.nightborn.smoke.SmokeParticles;
import com.grahambartley.nightborn.vomit.VomitEffects;
import com.grahambartley.nightborn.weakened.Weakened;

public final class VampireFeatures {

  private VampireFeatures() {}

  public static void register() {
    NightbornPayloads.register();
    ServerConfigService.register();
    BloodAttachment.register();
    AgeDeeds.register();
    StarvingAttachment.register();
    Levitation.register();
    FormViews.register();
    BatForm.register();
    TurningBiteToggle.register();
    VomitEffects.register();
    GoreParticles.register();
    SmokeParticles.register();
    GoreEvents.register();
    Dismemberment.register();
    VisibleStateAttachment.register();
    OldBloodSicknessAttachment.register();
    SkillFeatures.register();
    Weakened.register();
    OldBloodSicknessEffect.register();
    BloodItems.register();
    BloodGifts.register();
    BloodGiftEffect.register();
    BloodGiftGrants.register();
    NightbornCommand.register();
    Downed.register();
    FeedingSessions.register();
    WitnessSight.register();
    SicknessTicker.register();
    OldBloodBlocks.register();
    HardcoreVampireDeath.register();
    FactionPlayerList.register();
    CoffinDayCycle.register();
    RestedEffect.register();
    CoffinRise.register();
  }
}
