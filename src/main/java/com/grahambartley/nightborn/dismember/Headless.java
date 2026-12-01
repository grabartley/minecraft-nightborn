package com.grahambartley.nightborn.dismember;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.formview.Forms;
import com.grahambartley.nightborn.server.ServerConfigService;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class Headless {

  public static final Identifier FORM = Identifier.of(Nightborn.MOD_ID, "headless");
  public static final String NO_MOUTH = "nightborn.feeding.headless";

  private Headless() {}

  public static void register() {
    Forms.register(FORM, Headless::seen);
    HeadlessChat.register();
  }

  public static boolean on(final LivingEntity entity) {
    return entity.isAlive() && HeadlessRules.headless(Dismemberment.state(entity));
  }

  public static boolean finds(final MobEntity mob, final LivingEntity target) {
    return !on(mob)
        || HeadlessRules.hears(
            mob.squaredDistanceTo(target),
            ServerConfigService.current().dismemberment().headlessHearing(),
            target.isSneaking(),
            target == mob.getAttacker());
  }

  @Nullable
  public static <T> T voiced(final LivingEntity speaker, final T voice) {
    return on(speaker) ? null : voice;
  }

  private static boolean seen(final Entity entity) {
    return entity instanceof LivingEntity living && on(living);
  }
}
