package com.grahambartley.nightborn.blood;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.config.CoreSettings;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.mixin.LivingEntityAccessor;
import com.grahambartley.nightborn.servant.TargetRules;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

public final class Regaining {

  public static final AttachmentType<Float> OWED =
      AttachmentRegistry.create(Identifier.of(Nightborn.MOD_ID, "regain_owed"));

  private Regaining() {}

  public static boolean fighting(final LivingEntity vampire) {
    return Regain.fighting(
        vampire.getAttacker() != null,
        TargetRules.ownerStillFighting(vampire.age, vampire.getLastAttackTime()),
        vampire instanceof MobEntity mob && mob.getTarget() != null);
  }

  public static void tick(
      final LivingEntity vampire, final boolean mayHeal, final CoreSettings settings) {
    final int blood = BloodAttachment.get(vampire);
    final Regain regain =
        Regain.tick(
            Regain.regains(
                mayHeal,
                Holds.held(vampire).isPresent(),
                blood,
                vampire.getWorld().getTime()
                    - ((LivingEntityAccessor) vampire).nightborn$lastDamageTime(),
                settings.regainDelaySeconds()),
            vampire.getMaxHealth() - vampire.getHealth(),
            settings.regainHealthTenths(),
            settings.regainHealthPerBlood(),
            vampire.getAttachedOrElse(OWED, 0.0F));
    if (regain.heal() > 0.0F) {
      vampire.heal(regain.heal());
    }
    if (regain.bloodPaid() > 0) {
      BloodAttachment.set(vampire, Math.max(0, blood - regain.bloodPaid()));
    }
    if (regain.owed() != vampire.getAttachedOrElse(OWED, 0.0F)) {
      vampire.setAttached(OWED, regain.owed());
    }
  }
}
