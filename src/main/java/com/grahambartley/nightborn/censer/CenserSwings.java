package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.gear.HunterWeapons;
import com.grahambartley.nightborn.gear.SmokeRule;
import com.grahambartley.nightborn.guild.GuildFighter;
import com.grahambartley.nightborn.mixin.LivingEntityAccessor;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickForms;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class CenserSwings {

  private static final Map<LivingEntity, Long> LAST = new WeakHashMap<>();

  private CenserSwings() {}

  public static void swung(final LivingEntity holder, final Hand hand) {
    if (hand != Hand.MAIN_HAND || !(holder.getWorld() instanceof ServerWorld world)) {
      return;
    }
    final ItemStack censer = holder.getMainHandStack();
    if (!(censer.getItem() instanceof CenserFlailItem)
        || TrickComponents.form(censer) != TrickForm.LONG
        || !CenserComponents.burning(censer)) {
      return;
    }
    final TrickForms forms = TrickComponents.stats(censer).orElse(null);
    final SmokeRule rule =
        HunterWeapons.of(world.getRegistryManager(), censer).smoke().orElse(null);
    if (forms == null || rule == null) {
      return;
    }
    final long now = world.getTime();
    if (!SwingPace.counts(LAST.get(holder), now, forms.longForm().attackTicks())) {
      return;
    }
    LAST.put(holder, now);
    burn(holder, censer, rule);
    lay(world, holder, forms.longForm().reach(), rule);
  }

  static void burn(final LivingEntity holder, final ItemStack censer, final SmokeRule rule) {
    final Incense left = CenserComponents.incense(censer).burn();
    censer.set(CenserComponents.INCENSE, left);
    if (holder instanceof GuildFighter fighter && fighter.belt().burned(left)) {
      censer.set(CenserComponents.INCENSE, Incense.full(rule.incenseSwings()));
    }
  }

  private static void lay(
      final ServerWorld world,
      final LivingEntity holder,
      final double reach,
      final SmokeRule rule) {
    final Vec3d facing = Vec3d.fromPolar(0.0F, holder.getYaw());
    final Vec3d at = holder.getPos().add(facing.multiply(reach));
    final CenserSmokeEntity cloud =
        new CenserSmokeEntity(
            world, holder, rule, ((LivingEntityAccessor) holder).nightborn$handSwingDuration());
    cloud.refreshPositionAndAngles(at.x, holder.getY(), at.z, 0.0F, 0.0F);
    final List<CenserSmokeEntity> clouds =
        new ArrayList<>(
            world.getEntitiesByType(CenserEntities.CENSER_SMOKE, other -> other.ownedBy(holder)));
    clouds.add(cloud);
    SmokeCloud.overLimit(
            clouds,
            Comparator.comparingInt((CenserSmokeEntity other) -> other.age).reversed(),
            rule.limit())
        .forEach(CenserSmokeEntity::discard);
    world.spawnEntity(cloud);
  }
}
